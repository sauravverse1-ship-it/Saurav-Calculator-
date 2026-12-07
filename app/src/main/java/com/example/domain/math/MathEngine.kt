package com.example.domain.math

import com.example.data.GroupingStyle
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class MathErrorCode {
    DIVIDE_BY_ZERO,
    DOMAIN_ERROR,
    OVERFLOW,
    SYNTAX_ERROR
}

sealed class MathResult {
    data class Success(val value: BigDecimal, val rawDouble: Double) : MathResult()
    data class Error(val message: String, val code: MathErrorCode) : MathResult()
}

private sealed class Token {
    data class Number(val raw: String, val value: BigDecimal) : Token()
    data class Operator(val symbol: String) : Token()
    data class Function(val name: String) : Token()
    data object LeftParen : Token()
    data object RightParen : Token()
    data object Factorial : Token()
    data object Percent : Token()
    data class Constant(val name: String) : Token()
}

/**
 * Pure Kotlin, zero-eval recursive-descent mathematical expression evaluator.
 * Uses BigDecimal (DECIMAL128) for exact basic arithmetic and high-precision Double
 * for transcendental scientific functions.
 */
object MathEngine {
    private val MC = MathContext(34, RoundingMode.HALF_UP)
    private val ZERO = BigDecimal.ZERO
    private val HUNDRED = BigDecimal(100)
    private val MAX_MAGNITUDE = 1e300

    private val FUNCTIONS = setOf(
        "sin", "cos", "tan",
        "asin", "acos", "atan",
        "sinh", "cosh", "tanh",
        "log", "ln", "sqrt", "cbrt", "abs", "exp"
    )

    fun evaluate(expression: String, useRadians: Boolean = false, autoCloseParens: Boolean = true): MathResult {
        val cleaned = normalizeExpression(expression)
        if (cleaned.isBlank()) {
            return MathResult.Success(ZERO, 0.0)
        }

        val tokens = try {
            tokenize(cleaned, autoCloseParens)
        } catch (e: ParseException) {
            return MathResult.Error(e.message ?: "Syntax error", e.code)
        }

        if (tokens.isEmpty()) {
            return MathResult.Success(ZERO, 0.0)
        }

        val expandedTokens = insertImplicitMultiplication(tokens)

        return try {
            val parser = Parser(expandedTokens, useRadians)
            val result = parser.parseExpression()
            if (parser.hasMore()) {
                return MathResult.Error("Syntax error", MathErrorCode.SYNTAX_ERROR)
            }
            val cleanedBd = sanitizeBigDecimal(result)
            val d = cleanedBd.toDouble()
            if (d.isNaN()) {
                MathResult.Error("Undefined result", MathErrorCode.DOMAIN_ERROR)
            } else if (d.isInfinite() || abs(d) > MAX_MAGNITUDE) {
                MathResult.Error("Number overflow", MathErrorCode.OVERFLOW)
            } else {
                MathResult.Success(cleanedBd, d)
            }
        } catch (e: ParseException) {
            MathResult.Error(e.message ?: "Syntax error", e.code)
        } catch (_: ArithmeticException) {
            MathResult.Error("Division by zero", MathErrorCode.DIVIDE_BY_ZERO)
        } catch (_: NumberFormatException) {
            MathResult.Error("Overflow", MathErrorCode.OVERFLOW)
        }
    }

    private fun normalizeExpression(input: String): String {
        return input
            .replace(",", "")
            .replace(" ", "")
            .replace("×", "*")
            .replace("·", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("⁻¹", "^(-1)")
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
            .trim()
    }

    private fun tokenize(input: String, autoCloseParens: Boolean): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        var openParens = 0

        while (i < input.length) {
            val c = input[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    var hasDot = c == '.'
                    i++
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') {
                            if (hasDot) throw ParseException("Invalid decimal", MathErrorCode.SYNTAX_ERROR)
                            hasDot = true
                        }
                        i++
                    }
                    // Handle scientific E notation like 1.5E-4 or 2E10
                    if (i < input.length && (input[i] == 'E')) {
                        val expStart = i
                        var j = i + 1
                        if (j < input.length && (input[j] == '+' || input[j] == '-')) j++
                        val digitsStart = j
                        while (j < input.length && input[j].isDigit()) j++
                        if (j > digitsStart) {
                            i = j
                        } else {
                            i = expStart
                        }
                    }
                    val raw = input.substring(start, i)
                    val bd = try {
                        BigDecimal(if (raw == ".") "0" else raw, MC)
                    } catch (_: NumberFormatException) {
                        throw ParseException("Invalid number", MathErrorCode.SYNTAX_ERROR)
                    }
                    tokens.add(Token.Number(raw, bd))
                }
                c == 'π' -> {
                    tokens.add(Token.Constant("π"))
                    i++
                }
                c == '(' -> {
                    openParens++
                    tokens.add(Token.LeftParen)
                    i++
                }
                c == ')' -> {
                    if (openParens <= 0) throw ParseException("Unmatched parenthesis", MathErrorCode.SYNTAX_ERROR)
                    openParens--
                    tokens.add(Token.RightParen)
                    i++
                }
                c == '!' -> {
                    tokens.add(Token.Factorial)
                    i++
                }
                c == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }
                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    tokens.add(Token.Operator(c.toString()))
                    i++
                }
                c.isLetter() -> {
                    val start = i
                    while (i < input.length && input[i].isLetter()) i++
                    val word = input.substring(start, i).lowercase()
                    when {
                        word == "pi" -> tokens.add(Token.Constant("π"))
                        word == "e" -> tokens.add(Token.Constant("e"))
                        word == "mod" -> tokens.add(Token.Operator("mod"))
                        word in FUNCTIONS -> tokens.add(Token.Function(word))
                        else -> throw ParseException("Unknown token: $word", MathErrorCode.SYNTAX_ERROR)
                    }
                }
                else -> throw ParseException("Unexpected symbol: $c", MathErrorCode.SYNTAX_ERROR)
            }
        }

        if (openParens > 0) {
            if (autoCloseParens) {
                repeat(openParens) { tokens.add(Token.RightParen) }
            } else {
                throw ParseException("Unclosed parenthesis", MathErrorCode.SYNTAX_ERROR)
            }
        }
        return tokens
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.size < 2) return tokens
        val out = mutableListOf<Token>()
        for (idx in tokens.indices) {
            val current = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevCanEndValue = prev is Token.Number ||
                    prev is Token.Constant ||
                    prev is Token.RightParen ||
                    prev is Token.Factorial ||
                    prev is Token.Percent
                val currCanStartValue = current is Token.LeftParen ||
                    current is Token.Function ||
                    current is Token.Constant ||
                    (current is Token.Number && (prev is Token.RightParen || prev is Token.Constant || prev is Token.Factorial || prev is Token.Percent))
                if (prevCanEndValue && currCanStartValue) {
                    out.add(Token.Operator("*"))
                }
            }
            out.add(current)
        }
        return out
    }

    private class ParseException(message: String, val code: MathErrorCode) : RuntimeException(message)

    private class Parser(
        private val tokens: List<Token>,
        private val useRadians: Boolean
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        // Expression := Term ( ('+' | '-') Term )*
        // Special calculator rule: A + B% => A + (A * B / 100), A - B% => A - (A * B / 100)
        fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (true) {
                val tok = peek()
                if (tok is Token.Operator && (tok.symbol == "+" || tok.symbol == "-")) {
                    consume()
                    val (rightVal, wasTrailingPercent) = parseTermWithPercentFlag()
                    left = if (wasTrailingPercent) {
                        val delta = left.multiply(rightVal, MC)
                        if (tok.symbol == "+") left.add(delta, MC) else left.subtract(delta, MC)
                    } else {
                        if (tok.symbol == "+") left.add(rightVal, MC) else left.subtract(rightVal, MC)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTermWithPercentFlag(): Pair<BigDecimal, Boolean> {
            val startPos = pos
            val value = parseTerm()
            // Check if the term was a single primary/unary with a trailing '%' (e.g. 10%)
            val endedWithPercent = pos > startPos && tokens[pos - 1] is Token.Percent
            return value to endedWithPercent
        }

        // Term := Power ( ('*' | '/' | 'mod') Power )*
        private fun parseTerm(): BigDecimal {
            var left = parseUnary()
            while (true) {
                val tok = peek()
                if (tok is Token.Operator && (tok.symbol == "*" || tok.symbol == "/" || tok.symbol == "mod")) {
                    consume()
                    val right = parseUnary()
                    left = when (tok.symbol) {
                        "*" -> left.multiply(right, MC)
                        "/" -> {
                            if (right.compareTo(ZERO) == 0) {
                                throw ParseException("Division by zero", MathErrorCode.DIVIDE_BY_ZERO)
                            }
                            left.divide(right, MC)
                        }
                        "mod" -> {
                            if (right.compareTo(ZERO) == 0) {
                                throw ParseException("Division by zero", MathErrorCode.DIVIDE_BY_ZERO)
                            }
                            left.remainder(right, MC)
                        }
                        else -> left
                    }
                } else {
                    break
                }
            }
            return left
        }

        // Unary := ('+' | '-') Unary | Power
        private fun parseUnary(): BigDecimal {
            val tok = peek()
            if (tok is Token.Operator && tok.symbol == "+") {
                consume()
                return parseUnary()
            }
            if (tok is Token.Operator && tok.symbol == "-") {
                consume()
                return parseUnary().negate()
            }
            return parsePower()
        }

        // Power := Postfix ('^' Unary)?   (right-associative)
        private fun parsePower(): BigDecimal {
            val base = parsePostfix()
            val tok = peek()
            if (tok is Token.Operator && tok.symbol == "^") {
                consume()
                val exponent = parseUnary()
                return computePower(base, exponent)
            }
            return base
        }

        // Postfix := Primary ('!' | '%')*
        private fun parsePostfix(): BigDecimal {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Factorial -> {
                        consume()
                        value = computeFactorial(value)
                    }
                    is Token.Percent -> {
                        consume()
                        value = value.divide(HUNDRED, MC)
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): BigDecimal {
            val tok = peek() ?: throw ParseException("Incomplete expression", MathErrorCode.SYNTAX_ERROR)
            return when (tok) {
                is Token.Number -> {
                    consume()
                    tok.value
                }
                is Token.Constant -> {
                    consume()
                    when (tok.name) {
                        "π" -> BigDecimal(PI.toString(), MC)
                        "e" -> BigDecimal(E.toString(), MC)
                        else -> ZERO
                    }
                }
                is Token.LeftParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() !is Token.RightParen) {
                        throw ParseException("Missing closing parenthesis", MathErrorCode.SYNTAX_ERROR)
                    }
                    consume()
                    inner
                }
                is Token.Function -> {
                    consume()
                    val arg = if (peek() is Token.LeftParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() !is Token.RightParen) {
                            throw ParseException("Missing closing parenthesis", MathErrorCode.SYNTAX_ERROR)
                        }
                        consume()
                        inner
                    } else {
                        parseUnary()
                    }
                    evaluateFunction(tok.name, arg)
                }
                else -> throw ParseException("Unexpected expression syntax", MathErrorCode.SYNTAX_ERROR)
            }
        }

        private fun computePower(base: BigDecimal, exponent: BigDecimal): BigDecimal {
            // Exact integer power for small exponents
            if (exponent.stripTrailingZeros().scale() <= 0) {
                val intExp = exponent.toLong()
                if (intExp in 0..999) {
                    return try {
                        base.pow(intExp.toInt(), MC)
                    } catch (_: ArithmeticException) {
                        throw ParseException("Number overflow", MathErrorCode.OVERFLOW)
                    }
                }
            }
            val b = base.toDouble()
            val e = exponent.toDouble()
            if (b < 0.0 && e != floor(e)) {
                throw ParseException("Complex root undefined", MathErrorCode.DOMAIN_ERROR)
            }
            val res = b.pow(e)
            if (res.isNaN()) throw ParseException("Undefined power", MathErrorCode.DOMAIN_ERROR)
            if (res.isInfinite()) throw ParseException("Number overflow", MathErrorCode.OVERFLOW)
            return BigDecimal(res.toString(), MC)
        }

        private fun computeFactorial(value: BigDecimal): BigDecimal {
            val d = value.toDouble()
            if (d < 0.0 || d != floor(d)) {
                throw ParseException("Factorial requires integer ≥ 0", MathErrorCode.DOMAIN_ERROR)
            }
            if (d > 170.0) {
                throw ParseException("Factorial overflow", MathErrorCode.OVERFLOW)
            }
            val n = d.roundToLong().toInt()
            var acc = BigDecimal.ONE
            for (k in 2..n) {
                acc = acc.multiply(BigDecimal(k), MC)
            }
            return acc
        }

        private fun evaluateFunction(name: String, arg: BigDecimal): BigDecimal {
            val x = arg.toDouble()
            val rad = if (useRadians) x else Math.toRadians(x)

            val res: Double = when (name) {
                "sin" -> cleanTrigZero(sin(rad))
                "cos" -> cleanTrigZero(cos(rad))
                "tan" -> {
                    val c = cleanTrigZero(cos(rad))
                    if (abs(c) < 1e-15) throw ParseException("tan undefined at 90°", MathErrorCode.DOMAIN_ERROR)
                    cleanTrigZero(tan(rad))
                }
                "asin" -> {
                    if (x < -1.0 || x > 1.0) throw ParseException("Domain [-1, 1]", MathErrorCode.DOMAIN_ERROR)
                    val out = asin(x)
                    if (useRadians) out else Math.toDegrees(out)
                }
                "acos" -> {
                    if (x < -1.0 || x > 1.0) throw ParseException("Domain [-1, 1]", MathErrorCode.DOMAIN_ERROR)
                    val out = acos(x)
                    if (useRadians) out else Math.toDegrees(out)
                }
                "atan" -> {
                    val out = atan(x)
                    if (useRadians) out else Math.toDegrees(out)
                }
                "sinh" -> sinh(x)
                "cosh" -> cosh(x)
                "tanh" -> tanh(x)
                "log" -> {
                    if (x <= 0.0) throw ParseException("Log requires x > 0", MathErrorCode.DOMAIN_ERROR)
                    log10(x)
                }
                "ln" -> {
                    if (x <= 0.0) throw ParseException("Ln requires x > 0", MathErrorCode.DOMAIN_ERROR)
                    ln(x)
                }
                "sqrt" -> {
                    if (x < 0.0) throw ParseException("Sqrt requires x ≥ 0", MathErrorCode.DOMAIN_ERROR)
                    sqrt(x)
                }
                "cbrt" -> cbrt(x)
                "abs" -> abs(x)
                "exp" -> exp(x)
                else -> throw ParseException("Unknown function", MathErrorCode.SYNTAX_ERROR)
            }

            if (res.isNaN()) throw ParseException("Domain error", MathErrorCode.DOMAIN_ERROR)
            if (res.isInfinite()) throw ParseException("Number overflow", MathErrorCode.OVERFLOW)
            return BigDecimal(res.toString(), MC)
        }

        private fun cleanTrigZero(v: Double): Double = if (abs(v) < 1e-14) 0.0 else v
    }

    private fun sanitizeBigDecimal(bd: BigDecimal): BigDecimal {
        if (bd.compareTo(ZERO) == 0) return ZERO
        // Eliminate floating point dust from transcendental conversions (e.g. 0.49999999999999994 -> 0.5)
        val rounded = bd.round(MathContext(14, RoundingMode.HALF_UP)).stripTrailingZeros()
        return if (rounded.compareTo(ZERO) == 0) ZERO else rounded
    }
}

object NumberFormatter {

    fun formatResult(
        value: BigDecimal,
        groupingStyle: GroupingStyle = GroupingStyle.COMMA,
        decimalPrecision: Int = -1, // -1 = Auto
        forceScientific: Boolean = false
    ): String {
        val absVal = value.abs()
        val isZero = value.compareTo(BigDecimal.ZERO) == 0
        if (isZero) {
            return if (decimalPrecision > 0) {
                "0." + "0".repeat(decimalPrecision)
            } else {
                "0"
            }
        }

        val useSci = forceScientific ||
            absVal >= BigDecimal("1E12") ||
            (absVal > BigDecimal.ZERO && absVal < BigDecimal("1E-7"))

        if (useSci) {
            val scale = if (decimalPrecision in 0..10) decimalPrecision else 6
            val formatted = String.format(java.util.Locale.US, "%.${scale}E", value.toDouble())
            val parts = formatted.split("E")
            if (parts.size == 2) {
                val mantissa = if (decimalPrecision < 0) {
                    parts[0].trimEnd('0').trimEnd('.')
                } else {
                    parts[0]
                }
                val expInt = parts[1].toIntOrNull() ?: 0
                return "${mantissa}×10^$expInt"
            }
            return formatted
        }

        val normalized = if (decimalPrecision in 0..10) {
            value.setScale(decimalPrecision, RoundingMode.HALF_UP)
        } else {
            value.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
        }

        val plain = normalized.toPlainString()
        val isNegative = plain.startsWith("-")
        val unsigned = if (isNegative) plain.substring(1) else plain
        val dotIndex = unsigned.indexOf('.')
        val intPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
        val fracPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""

        val groupedInt = applyGrouping(intPart, groupingStyle)
        return (if (isNegative) "-" else "") + groupedInt + fracPart
    }

    fun formatPlainNumber(value: BigDecimal): String {
        return value.stripTrailingZeros().toPlainString()
    }

    fun formatScientificOnly(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0 × 10⁰"
        val formatted = String.format(java.util.Locale.US, "%.8E", value.toDouble())
        val parts = formatted.split("E")
        if (parts.size == 2) {
            val mantissa = parts[0].trimEnd('0').trimEnd('.')
            val expInt = parts[1].toIntOrNull() ?: 0
            return "$mantissa × 10^$expInt"
        }
        return formatted
    }

    /**
     * Formats raw numeric substrings inside an active expression string with grouping separators
     * while preserving operators and trailing decimals.
     */
    fun formatExpressionForDisplay(expression: String, groupingStyle: GroupingStyle): String {
        if (expression.isEmpty()) return ""
        if (groupingStyle == GroupingStyle.NONE) return expression

        val out = StringBuilder()
        var i = 0
        while (i < expression.length) {
            if (expression[i].isDigit()) {
                val start = i
                while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                    i++
                }
                val numToken = expression.substring(start, i)
                val dotIdx = numToken.indexOf('.')
                if (dotIdx >= 0) {
                    val intPart = numToken.substring(0, dotIdx)
                    val fracPart = numToken.substring(dotIdx)
                    out.append(applyGrouping(intPart, groupingStyle)).append(fracPart)
                } else {
                    out.append(applyGrouping(numToken, groupingStyle))
                }
            } else {
                out.append(expression[i])
                i++
            }
        }
        return out.toString()
    }

    fun applyGrouping(intDigits: String, groupingStyle: GroupingStyle): String {
        if (intDigits.length <= 3 || groupingStyle == GroupingStyle.NONE) return intDigits
        val sep = when (groupingStyle) {
            GroupingStyle.COMMA -> ','
            GroupingStyle.SPACE -> ' '
            GroupingStyle.NONE -> return intDigits
        }
        val sb = StringBuilder()
        val rem = intDigits.length % 3
        for (i in intDigits.indices) {
            if (i > 0 && (i - rem) % 3 == 0) {
                sb.append(sep)
            }
            sb.append(intDigits[i])
        }
        return sb.toString()
    }

    /**
     * Continued-fraction approximation for the Calculation Details popup.
     */
    fun toFractionString(value: Double, maxDenominator: Int = 10000): String? {
        if (value.isNaN() || value.isInfinite() || abs(value) > 1e9) return null
        val sign = if (value < 0) "-" else ""
        val x = abs(value)
        val whole = floor(x).toLong()
        val frac = x - whole
        if (frac < 1e-9) return null

        var h1 = 1L; var h2 = 0L
        var k1 = 0L; var k2 = 1L
        var b = frac
        repeat(20) {
            val a = floor(b).toLong()
            val auxH = h1; h1 = a * h1 + h2; h2 = auxH
            val auxK = k1; k1 = a * k1 + k2; k2 = auxK
            if (k1 > maxDenominator) return@repeat
            val approx = h1.toDouble() / k1.toDouble()
            if (abs(approx - frac) < 1e-7) {
                val totalNum = whole * k1 + h1
                return if (whole > 0) "$sign$totalNum/$k1  ($sign$whole $h1/$k1)" else "$sign$h1/$k1"
            }
            val diff = b - a
            if (diff < 1e-12) return@repeat
            b = 1.0 / diff
        }
        return null
    }
}
