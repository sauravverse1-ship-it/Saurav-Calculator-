package com.example

import com.example.data.GroupingStyle
import com.example.domain.math.BitwiseOp
import com.example.domain.math.DateCalculatorEngine
import com.example.domain.math.MathEngine
import com.example.domain.math.MathErrorCode
import com.example.domain.math.MathResult
import com.example.domain.math.NumberBase
import com.example.domain.math.NumberFormatter
import com.example.domain.math.PercentageEngine
import com.example.domain.math.ProgrammerEngine
import com.example.domain.math.SimpleDate
import com.example.domain.math.UnitCategory
import com.example.domain.math.UnitConverterEngine
import com.example.domain.math.WordSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class MathEngineTest {

    private fun evalPlain(expr: String, rad: Boolean = false): String {
        val res = MathEngine.evaluate(expr, useRadians = rad)
        assertTrue("Expected success for '$expr' but got $res", res is MathResult.Success)
        return NumberFormatter.formatPlainNumber((res as MathResult.Success).value)
    }

    @Test
    fun basicArithmeticAndFloatingPointAccuracy() {
        assertEquals("121146470", evalPlain("12626×9595"))
        assertEquals("0.3", evalPlain("0.1+0.2"))
        assertEquals("14", evalPlain("2+3×4"))
        assertEquals("20", evalPlain("(2+3)×4"))
        assertEquals("2.5", evalPlain("5÷2"))
        assertEquals("220", evalPlain("200+10%"))
        assertEquals("180", evalPlain("200−10%"))
        assertEquals("50", evalPlain("100×50%"))
    }

    @Test
    fun scientificFunctionsAndImplicitMultiplication() {
        assertEquals("0.5", evalPlain("sin(30)", rad = false))
        assertEquals("0", evalPlain("cos(90)", rad = false))
        assertEquals("1", evalPlain("tan(45)", rad = false))
        assertEquals("30", evalPlain("asin(0.5)", rad = false))
        assertEquals("1", evalPlain("sin(π/2)", rad = true))
        assertEquals("2", evalPlain("log(100)"))
        assertEquals("1", evalPlain("ln(e)"))
        assertEquals("120", evalPlain("5!"))
        assertEquals("1", evalPlain("0!"))
        assertEquals("512", evalPlain("2^3^2"))
        assertEquals("9", evalPlain("√81"))
        assertEquals("3", evalPlain("∛27"))
        assertEquals("14", evalPlain("2(3+4)"))
        assertEquals("25", evalPlain("(2+3)(1+4)"))
    }

    @Test
    fun errorDetection() {
        val divZero = MathEngine.evaluate("10÷0")
        assertTrue(divZero is MathResult.Error && divZero.code == MathErrorCode.DIVIDE_BY_ZERO)

        val negSqrt = MathEngine.evaluate("√(-9)")
        assertTrue(negSqrt is MathResult.Error && negSqrt.code == MathErrorCode.DOMAIN_ERROR)

        val badLog = MathEngine.evaluate("log(0)")
        assertTrue(badLog is MathResult.Error && badLog.code == MathErrorCode.DOMAIN_ERROR)
    }

    @Test
    fun numberFormattingAndExtraEngines() {
        assertEquals(
            "121,146,470",
            NumberFormatter.formatResult(BigDecimal("121146470"), GroupingStyle.COMMA)
        )
        assertEquals(
            "121 146 470",
            NumberFormatter.formatResult(BigDecimal("121146470"), GroupingStyle.SPACE)
        )

        // Programmer
        val xorVal = ProgrammerEngine.applyOp(0xFF, 0x0F, BitwiseOp.XOR, WordSize.BYTE)
        assertEquals(0xF0L, xorVal)
        assertEquals("F0", ProgrammerEngine.formatInBase(xorVal!!, NumberBase.HEX, WordSize.BYTE))

        // Percentage
        assertEquals(36.0, PercentageEngine.percentOf(15.0, 240.0), 1e-9)
        assertEquals(25.0, PercentageEngine.percentChange(80.0, 100.0)!!, 1e-9)

        // Temperature conversion
        val tempUnits = UnitConverterEngine.unitsByCategory[UnitCategory.TEMPERATURE]!!
        assertEquals(212.0, UnitConverterEngine.convert(100.0, tempUnits[0], tempUnits[1], UnitCategory.TEMPERATURE), 1e-9)

        // Date diff
        val diff = DateCalculatorEngine.difference(SimpleDate(2026, 1, 1), SimpleDate(2026, 1, 31))
        assertEquals(30L, diff.totalDays)
    }
}
