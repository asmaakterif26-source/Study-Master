package com.example.domain

import kotlin.math.*

data class Fraction(val num: Long, val den: Long) {
    fun simplified(): Fraction {
        if (den == 0L) throw ArithmeticException("Division by zero")
        if (num == 0L) return Fraction(0, 1)
        val sign = if (den < 0) -1L else 1L
        val g = gcd(abs(num), abs(den))
        return Fraction(sign * num / g, abs(den) / g)
    }

    fun formatted(): String {
        val s = simplified()
        return if (s.den == 1L) "${s.num}" else "${s.num}/${s.den}"
    }

    fun toDecimal(): Double = num.toDouble() / den.toDouble()

    companion object {
        fun gcd(a: Long, b: Long): Long {
            var x = a; var y = b
            while (y != 0L) { val t = x % y; x = y; y = t }
            return if (x == 0L) 1L else x
        }
    }
}

object MathEngine {

    /**
     * Full recursive-descent scientific expression evaluator.
     * Supports: + - * / ^ %, parentheses, sin, cos, tan, asin, acos, atan, sqrt, log, ln, abs, pi, e
     */
    fun evaluateExpression(rawExpr: String, useDegrees: Boolean = true): Result<Double> {
        return try {
            val cleaned = rawExpr
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace("π", "pi")
                .replace(" ", "")
                .lowercase()
            if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Empty expression"))
            val parser = ExprParser(cleaned, useDegrees)
            val result = parser.parseExpression()
            if (parser.pos < cleaned.length) {
                return Result.failure(IllegalArgumentException("Unexpected token at '${cleaned.substring(parser.pos)}'"))
            }
            if (result.isNaN() || result.isInfinite()) {
                return Result.failure(ArithmeticException("Undefined result (e.g. division by zero)"))
            }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val rounded = if (abs(value - value.roundToLong()) < 1e-10 && abs(value) < 1e14) {
            value.roundToLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
        }
        return if (rounded == "-0") "0" else rounded
    }

    fun percentOf(percent: Double, total: Double): Double = (percent / 100.0) * total
    fun whatPercent(part: Double, total: Double): Double {
        if (total == 0.0) throw ArithmeticException("Total cannot be zero")
        return (part / total) * 100.0
    }
    fun percentChange(oldVal: Double, newVal: Double): Double {
        if (oldVal == 0.0) throw ArithmeticException("Initial value cannot be zero")
        return ((newVal - oldVal) / abs(oldVal)) * 100.0
    }

    fun computeFraction(a: Fraction, b: Fraction, op: String): Result<Fraction> = try {
        val raw = when (op) {
            "+" -> Fraction(a.num * b.den + b.num * a.den, a.den * b.den)
            "-" -> Fraction(a.num * b.den - b.num * a.den, a.den * b.den)
            "×", "*" -> Fraction(a.num * b.num, a.den * b.den)
            "÷", "/" -> {
                if (b.num == 0L) throw ArithmeticException("Cannot divide by zero fraction")
                Fraction(a.num * b.den, a.den * b.num)
            }
            else -> throw IllegalArgumentException("Unknown operator")
        }
        Result.success(raw.simplified())
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun circleArea(r: Double) = PI * r * r
    fun circleCircumference(r: Double) = 2 * PI * r
    fun rectangleArea(w: Double, h: Double) = w * h
    fun rectanglePerimeter(w: Double, h: Double) = 2 * (w + h)
    fun triangleArea(base: Double, height: Double) = 0.5 * base * height
    fun cylinderVolume(r: Double, h: Double) = PI * r * r * h
    fun sphereVolume(r: Double) = (4.0 / 3.0) * PI * r * r * r
    fun cubeVolume(side: Double) = side * side * side
    fun coneVolume(r: Double, h: Double) = (1.0 / 3.0) * PI * r * r * h

    enum class UnitCategory(val title: String, val units: List<String>) {
        LENGTH("Length", listOf("m", "km", "cm", "mm", "inch", "ft", "mile")),
        MASS("Mass", listOf("kg", "g", "mg", "lb", "oz")),
        TEMPERATURE("Temperature", listOf("°C", "°F", "K")),
        TIME("Time", listOf("sec", "min", "hr", "day")),
        AREA("Area", listOf("m²", "km²", "cm²", "ft²", "acre"))
    }

    fun convertUnit(value: Double, from: String, to: String, category: UnitCategory): Double {
        if (from == to) return value
        if (category == UnitCategory.TEMPERATURE) {
            val celsius = when (from) {
                "°C" -> value
                "°F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> value
            }
            return when (to) {
                "°C" -> celsius
                "°F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> celsius
            }
        }
        val toBase: Map<String, Double> = when (category) {
            UnitCategory.LENGTH -> mapOf(
                "m" to 1.0, "km" to 1000.0, "cm" to 0.01, "mm" to 0.001,
                "inch" to 0.0254, "ft" to 0.3048, "mile" to 1609.344
            )
            UnitCategory.MASS -> mapOf(
                "kg" to 1.0, "g" to 0.001, "mg" to 1e-6, "lb" to 0.45359237, "oz" to 0.0283495231
            )
            UnitCategory.TIME -> mapOf(
                "sec" to 1.0, "min" to 60.0, "hr" to 3600.0, "day" to 86400.0
            )
            UnitCategory.AREA -> mapOf(
                "m²" to 1.0, "km²" to 1_000_000.0, "cm²" to 0.0001, "ft²" to 0.09290304, "acre" to 4046.8564224
            )
            UnitCategory.TEMPERATURE -> emptyMap()
        }
        val baseVal = value * (toBase[from] ?: 1.0)
        return baseVal / (toBase[to] ?: 1.0)
    }

    private class ExprParser(private val s: String, private val useDegrees: Boolean) {
        var pos = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> break
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parsePower() }
                    '/' -> {
                        pos++
                        val d = parsePower()
                        if (d == 0.0) throw ArithmeticException("Division by zero")
                        x /= d
                    }
                    '%' -> { pos++; x = (x / 100.0) }
                    else -> break
                }
            }
            return x
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            if (pos < s.length && s[pos] == '^') {
                pos++
                val exp = parsePower()
                return base.pow(exp)
            }
            return base
        }

        private fun parseUnary(): Double {
            if (pos < s.length && s[pos] == '+') { pos++; return parseUnary() }
            if (pos < s.length && s[pos] == '-') { pos++; return -parseUnary() }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            if (pos >= s.length) throw IllegalArgumentException("Unexpected end of expression")
            if (s[pos] == '(') {
                pos++
                val v = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Missing closing ')'")
                pos++
                return v
            }
            if (s[pos].isDigit() || s[pos] == '.') {
                val start = pos
                while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
                return s.substring(start, pos).toDouble()
            }
            if (s[pos].isLetter()) {
                val start = pos
                while (pos < s.length && s[pos].isLetter()) pos++
                val name = s.substring(start, pos)
                if (name == "pi") return PI
                if (name == "e") return E
                val arg = if (pos < s.length && s[pos] == '(') {
                    pos++
                    val v = parseExpression()
                    if (pos < s.length && s[pos] == ')') pos++
                    v
                } else {
                    parseUnary()
                }
                val rad = if (useDegrees) Math.toRadians(arg) else arg
                return when (name) {
                    "sin" -> sin(rad)
                    "cos" -> cos(rad)
                    "tan" -> tan(rad)
                    "asin" -> if (useDegrees) Math.toDegrees(asin(arg)) else asin(arg)
                    "acos" -> if (useDegrees) Math.toDegrees(acos(arg)) else acos(arg)
                    "atan" -> if (useDegrees) Math.toDegrees(atan(arg)) else atan(arg)
                    "sqrt" -> {
                        if (arg < 0) throw ArithmeticException("Square root of negative number")
                        sqrt(arg)
                    }
                    "log" -> {
                        if (arg <= 0) throw ArithmeticException("Logarithm domain error")
                        log10(arg)
                    }
                    "ln" -> {
                        if (arg <= 0) throw ArithmeticException("Natural log domain error")
                        ln(arg)
                    }
                    "abs" -> abs(arg)
                    else -> throw IllegalArgumentException("Unknown function '$name'")
                }
            }
            throw IllegalArgumentException("Unexpected character '${s[pos]}'")
        }
    }
}
