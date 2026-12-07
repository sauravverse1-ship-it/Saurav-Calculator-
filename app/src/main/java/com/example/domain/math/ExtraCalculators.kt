package com.example.domain.math

import java.util.Calendar
import kotlin.math.abs

// --- PROGRAMMER MODE ---

enum class NumberBase(val label: String, val radix: Int) {
    HEX("HEX", 16),
    DEC("DEC", 10),
    OCT("OCT", 8),
    BIN("BIN", 2)
}

enum class WordSize(val label: String, val bits: Int) {
    QWORD("64-bit", 64),
    DWORD("32-bit", 32),
    WORD("16-bit", 16),
    BYTE("8-bit", 8)
}

enum class BitwiseOp(val symbol: String) {
    ADD("+"),
    SUB("−"),
    MUL("×"),
    DIV("÷"),
    AND("AND"),
    OR("OR"),
    XOR("XOR"),
    LSH("<<"),
    RSH(">>")
}

object ProgrammerEngine {
    fun maskValue(value: Long, wordSize: WordSize): Long {
        return when (wordSize) {
            WordSize.QWORD -> value
            WordSize.DWORD -> value and 0xFFFFFFFFL
            WordSize.WORD -> value and 0xFFFFL
            WordSize.BYTE -> value and 0xFFL
        }
    }

    fun applyOp(a: Long, b: Long, op: BitwiseOp, wordSize: WordSize): Long? {
        val raw = when (op) {
            BitwiseOp.ADD -> a + b
            BitwiseOp.SUB -> a - b
            BitwiseOp.MUL -> a * b
            BitwiseOp.DIV -> if (b == 0L) return null else a / b
            BitwiseOp.AND -> a and b
            BitwiseOp.OR -> a or b
            BitwiseOp.XOR -> a xor b
            BitwiseOp.LSH -> a shl (b.toInt().coerceIn(0, 63))
            BitwiseOp.RSH -> a ushr (b.toInt().coerceIn(0, 63))
        }
        return maskValue(raw, wordSize)
    }

    fun bitwiseNot(value: Long, wordSize: WordSize): Long = maskValue(value.inv(), wordSize)

    fun toggleBit(value: Long, bitIndex: Int, wordSize: WordSize): Long {
        if (bitIndex !in 0 until wordSize.bits) return value
        return maskValue(value xor (1L shl bitIndex), wordSize)
    }

    fun formatInBase(value: Long, base: NumberBase, wordSize: WordSize): String {
        val masked = maskValue(value, wordSize)
        return when (base) {
            NumberBase.HEX -> java.lang.Long.toUnsignedString(masked, 16).uppercase()
                .chunkedReversed(4, " ")
            NumberBase.DEC -> if (wordSize == WordSize.QWORD) {
                masked.toString()
            } else {
                java.lang.Long.toUnsignedString(masked, 10)
            }
            NumberBase.OCT -> java.lang.Long.toUnsignedString(masked, 8)
                .chunkedReversed(3, " ")
            NumberBase.BIN -> java.lang.Long.toUnsignedString(masked, 2)
                .chunkedReversed(4, " ")
        }
    }

    private fun String.chunkedReversed(size: Int, separator: String): String {
        if (length <= size) return this
        return reversed().chunked(size).joinToString(separator).reversed()
    }
}

// --- PERCENTAGE CALCULATOR ---

enum class PercentageTool(val title: String, val subtitle: String) {
    PERCENT_OF("X% of Y", "Find a percentage of a value"),
    WHAT_PERCENT("X is ?% of Y", "Find the ratio as a percentage"),
    PERCENT_CHANGE("% Change", "Increase or decrease between values"),
    DISCOUNT_TIP("Adjust by %", "Apply + / − percentage delta")
}

object PercentageEngine {
    fun percentOf(percent: Double, base: Double): Double = (percent / 100.0) * base
    fun whatPercent(part: Double, total: Double): Double? = if (total == 0.0) null else (part / total) * 100.0
    fun percentChange(from: Double, to: Double): Double? = if (from == 0.0) null else ((to - from) / abs(from)) * 100.0
    fun applyIncrease(base: Double, percent: Double): Double = base * (1.0 + percent / 100.0)
    fun applyDecrease(base: Double, percent: Double): Double = base * (1.0 - percent / 100.0)
}

// --- UNIT CONVERTER ---

enum class UnitCategory(val title: String) {
    LENGTH("Length"),
    MASS("Mass"),
    TEMPERATURE("Temp"),
    AREA("Area"),
    VOLUME("Volume"),
    SPEED("Speed"),
    DATA("Data"),
    TIME("Time")
}

data class UnitItem(
    val id: String,
    val name: String,
    val symbol: String,
    val toBaseFactor: Double
)

object UnitConverterEngine {
    val unitsByCategory: Map<UnitCategory, List<UnitItem>> = mapOf(
        UnitCategory.LENGTH to listOf(
            UnitItem("m", "Meters", "m", 1.0),
            UnitItem("km", "Kilometers", "km", 1000.0),
            UnitItem("cm", "Centimeters", "cm", 0.01),
            UnitItem("mm", "Millimeters", "mm", 0.001),
            UnitItem("mi", "Miles", "mi", 1609.344),
            UnitItem("yd", "Yards", "yd", 0.9144),
            UnitItem("ft", "Feet", "ft", 0.3048),
            UnitItem("in", "Inches", "in", 0.0254)
        ),
        UnitCategory.MASS to listOf(
            UnitItem("kg", "Kilograms", "kg", 1.0),
            UnitItem("g", "Grams", "g", 0.001),
            UnitItem("mg", "Milligrams", "mg", 1e-6),
            UnitItem("lb", "Pounds", "lb", 0.45359237),
            UnitItem("oz", "Ounces", "oz", 0.028349523125),
            UnitItem("t", "Metric Tons", "t", 1000.0)
        ),
        UnitCategory.TEMPERATURE to listOf(
            UnitItem("c", "Celsius", "°C", 1.0),
            UnitItem("f", "Fahrenheit", "°F", 1.0),
            UnitItem("k", "Kelvin", "K", 1.0)
        ),
        UnitCategory.AREA to listOf(
            UnitItem("m2", "Square Meters", "m²", 1.0),
            UnitItem("km2", "Square Km", "km²", 1_000_000.0),
            UnitItem("ft2", "Square Feet", "ft²", 0.09290304),
            UnitItem("acre", "Acres", "ac", 4046.8564224),
            UnitItem("ha", "Hectares", "ha", 10_000.0)
        ),
        UnitCategory.VOLUME to listOf(
            UnitItem("l", "Liters", "L", 1.0),
            UnitItem("ml", "Milliliters", "mL", 0.001),
            UnitItem("gal", "US Gallons", "gal", 3.785411784),
            UnitItem("qt", "US Quarts", "qt", 0.946352946),
            UnitItem("cup", "US Cups", "cup", 0.2365882365),
            UnitItem("floz", "Fluid Oz", "fl oz", 0.02957352956)
        ),
        UnitCategory.SPEED to listOf(
            UnitItem("kmh", "Km / hour", "km/h", 1.0 / 3.6),
            UnitItem("mph", "Miles / hour", "mph", 0.44704),
            UnitItem("ms", "Meters / sec", "m/s", 1.0),
            UnitItem("kn", "Knots", "kn", 0.514444)
        ),
        UnitCategory.DATA to listOf(
            UnitItem("b", "Bytes", "B", 1.0),
            UnitItem("kb", "Kilobytes", "KB", 1024.0),
            UnitItem("mb", "Megabytes", "MB", 1024.0 * 1024.0),
            UnitItem("gb", "Gigabytes", "GB", 1024.0 * 1024.0 * 1024.0),
            UnitItem("tb", "Terabytes", "TB", 1024.0 * 1024.0 * 1024.0 * 1024.0)
        ),
        UnitCategory.TIME to listOf(
            UnitItem("s", "Seconds", "s", 1.0),
            UnitItem("min", "Minutes", "min", 60.0),
            UnitItem("hr", "Hours", "hr", 3600.0),
            UnitItem("day", "Days", "d", 86400.0),
            UnitItem("wk", "Weeks", "wk", 604800.0)
        )
    )

    fun convert(value: Double, from: UnitItem, to: UnitItem, category: UnitCategory): Double {
        if (from.id == to.id) return value
        if (category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.id) {
                "c" -> value
                "f" -> (value - 32.0) * 5.0 / 9.0
                "k" -> value - 273.15
                else -> value
            }
            return when (to.id) {
                "c" -> celsius
                "f" -> celsius * 9.0 / 5.0 + 32.0
                "k" -> celsius + 273.15
                else -> celsius
            }
        }
        val base = value * from.toBaseFactor
        return base / to.toBaseFactor
    }
}

// --- DATE & TIME CALCULATOR (API 24+ SAFE) ---

data class SimpleDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<SimpleDate> {

    override fun compareTo(other: SimpleDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun formatted(): String {
        val monthNames = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val m = monthNames[(month - 1).coerceIn(0, 11)]
        return "$m $day, $year"
    }

    fun toEpochDay(): Long {
        val y = year.toLong()
        val m = month.toLong()
        val d = day.toLong()
        val adjY = y - if (m <= 2) 1 else 0
        val era = (if (adjY >= 0) adjY else adjY - 399) / 400
        val yoe = adjY - era * 400
        val doy = (153 * (m + if (m > 2) -3 else 9) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    companion object {
        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun daysInMonth(year: Int, month: Int): Int {
            return when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
                else -> 30
            }
        }
    }
}

data class DateDiffResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val remainingDaysAfterWeeks: Long,
    val totalHours: Long,
    val totalMinutes: Long
)

object DateCalculatorEngine {
    fun difference(start: SimpleDate, end: SimpleDate): DateDiffResult {
        val earlier = if (start <= end) start else end
        val later = if (start <= end) end else start
        val totalDays = later.toEpochDay() - earlier.toEpochDay()

        var y = later.year - earlier.year
        var m = later.month - earlier.month
        var d = later.day - earlier.day
        if (d < 0) {
            m -= 1
            val prevMonth = if (later.month == 1) 12 else later.month - 1
            val prevYear = if (later.month == 1) later.year - 1 else later.year
            d += SimpleDate.daysInMonth(prevYear, prevMonth)
        }
        if (m < 0) {
            y -= 1
            m += 12
        }

        return DateDiffResult(
            years = y.coerceAtLeast(0),
            months = m.coerceAtLeast(0),
            days = d.coerceAtLeast(0),
            totalDays = totalDays,
            totalWeeks = totalDays / 7L,
            remainingDaysAfterWeeks = totalDays % 7L,
            totalHours = totalDays * 24L,
            totalMinutes = totalDays * 24L * 60L
        )
    }

    fun shiftDate(
        base: SimpleDate,
        years: Int,
        months: Int,
        weeks: Int,
        days: Int,
        add: Boolean
    ): SimpleDate {
        val sign = if (add) 1 else -1
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, base.year)
            set(Calendar.MONTH, base.month - 1)
            set(Calendar.DAY_OF_MONTH, base.day)
            add(Calendar.YEAR, years * sign)
            add(Calendar.MONTH, months * sign)
            add(Calendar.DAY_OF_MONTH, (weeks * 7 + days) * sign)
        }
        return SimpleDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }
}
