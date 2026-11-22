package io.github.masgzy.ncalcplus.calc

import org.matheclipse.core.eval.ExprEvaluator
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

sealed interface EvalResult {
    data object Empty : EvalResult
    data class Success(val display: String) : EvalResult
    data class Error(val message: String) : EvalResult
}

sealed interface SolveResult {
    data class Ok(val text: String) : SolveResult
    data object None : SolveResult
    data object Invalid : SolveResult
    data class Error(val message: String) : SolveResult
}

enum class MatrixOp { DET, INVERSE, TRANSPOSE, RREF }

/** Formats a double with grouping; switches to scientific notation for extremes. */
fun formatNumber(value: Double): String {
    if (value.isNaN()) return "NaN"
    if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
    val magnitude = abs(value)
    if (magnitude != 0.0 && (magnitude >= 1.0E12 || magnitude < 1.0E-9)) {
        return String.format(Locale.US, "%.6g", value)
    }
    val format = DecimalFormat("#,##0.############", DecimalFormatSymbols(Locale.US))
    return format.format(value)
}

/**
 * Thin wrapper around the Symja CAS engine (prebuilt AAR from the original ncalc).
 * Display symbols (× ÷ − π √) are mapped to Symja syntax before evaluation.
 */
class Evaluator {

    private val engine = ExprEvaluator()

    fun evaluate(input: String, degreeMode: Boolean = false): EvalResult {
        val mapped = toSymja(input) ?: return EvalResult.Empty
        val expr = if (degreeMode) convertTrigToDegrees(mapped) else mapped
        return try {
            val exact = engine.eval(expr).toString()
            if (exact.matches(INTEGER_REGEX)) {
                return EvalResult.Success(groupDigits(exact))
            }
            // Numeric approximation via Symja's N(), like the original ncalc did.
            val numeric = engine.eval("N($expr)").toString()
            val value = numeric.toDoubleOrNull()
            EvalResult.Success(when {
                value != null -> formatNumber(value)
                else -> exact
            })
        } catch (t: Throwable) {
            EvalResult.Error(t.message?.take(120) ?: "error")
        }
    }

    /** Maps display operators/symbols to Symja syntax; null when blank. */
    fun toSymja(input: String): String? {
        val expr = input
            .replace(",", "")
            .replace(" ", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "Pi")
            .replace("√", "sqrt")
            .replace("ln(", "\u0001") // placeholder so the next rule does not touch it
            .replace("log(", "Log10(")
            .replace("\u0001", "log(")
            .trim()
        return expr.ifEmpty { null }
    }

    // ---- plotting ----

    /**
     * Samples y = f(x) over [xMin, xMax]; null marks points where the
     * expression is undefined (drawn as gaps in the curve).
     */
    fun sample(input: String, degreeMode: Boolean, xMin: Double, xMax: Double, count: Int = 240): List<Double?> {
        val mapped = toSymja(input) ?: return emptyList()
        val expr = if (degreeMode) convertTrigToDegrees(mapped) else mapped
        if (!expr.contains('x')) return emptyList()
        return (0..count).map { i ->
            val x = xMin + (xMax - xMin) * i / count
            val y = try {
                val replaced = VARIABLE_REGEX.replace(expr) { "($x)" }
                engine.eval("N($replaced)").toString().toDoubleOrNull()
            } catch (t: Throwable) {
                null
            }
            if (y != null && y.isFinite()) y else null
        }
    }

    // ---- equation solving ----

    /** Solves one equation or a ';' separated system in the detected variables. */
    fun solve(input: String): SolveResult {
        val equations = input.split(';').mapNotNull { part ->
            val mapped = toSymja(part) ?: return@mapNotNull null
            when {
                mapped.contains("==") -> mapped
                mapped.contains("=") -> mapped.replace("=", "==")
                else -> "$mapped==0" // bare expression: solve == 0
            }
        }
        val vars = equations.flatMap { SOLUTION_VAR_REGEX.findAll(it).map { m -> m.value } }
            .distinct()
            .filter { it != "e" }
            .sorted()
        if (equations.isEmpty() || vars.isEmpty()) return SolveResult.Invalid
        val varSpec = if (vars.size == 1) vars[0] else "{" + vars.joinToString(",") + "}"
        val call = if (equations.size == 1) {
            "Solve(${equations[0]}, $varSpec)"
        } else {
            "Solve({${equations.joinToString(",")}}, $varSpec)"
        }
        return try {
            val raw = engine.eval(call).toString()
            if (raw.replace(" ", "").replace("\n", "") == "{}") {
                SolveResult.None
            } else {
                SolveResult.Ok(prettifySolution(raw))
            }
        } catch (t: Throwable) {
            SolveResult.Error(t.message?.take(120) ?: "error")
        }
    }

    /** "{{x->-2},{x->2}}" -> "x = -2\nx = 2". */
    private fun prettifySolution(raw: String): String =
        raw.replace("\n", "")
            .replace("},{", "\n")
            .replace("{", "")
            .replace("}", "")
            .replace("->", " = ")
            .replace(",", "\n")
            .trim()

    // ---- matrix ----

    /** Input rows are ';' separated, cells ',' separated; numeric cells only. */
    fun matrix(input: String, op: MatrixOp): String? {
        val rows = input.split(';').map { row -> row.split(',').map { it.trim() } }
        if (rows.any { it.isEmpty() || it.any { cell -> cell.toDoubleOrNull() == null } }) return null
        val width = rows.first().size
        if (width == 0 || rows.any { it.size != width }) return null
        val matrix = rows.joinToString(",", "{", "}") { row -> row.joinToString(",", "{", "}") }
        val call = when (op) {
            MatrixOp.DET -> "Det($matrix)"
            MatrixOp.INVERSE -> "Inverse($matrix)"
            MatrixOp.TRANSPOSE -> "Transpose($matrix)"
            MatrixOp.RREF -> "RowReduce($matrix)"
        }
        return try {
            engine.eval(call).toString()
                .replace("\n", "")
                .replace(" ", "")
                .replace("},{", "},\n{")
        } catch (t: Throwable) {
            null
        }
    }

    // ---- degree mode ----

    /**
     * Symja trigonometry is radians-only; in DEG mode each sin(/cos(/tan(
     * argument is rewritten as (Pi/180)*(arg). Iterating handles nesting:
     * rewritten names are capitalized so they are never matched again.
     */
    private fun convertTrigToDegrees(expr: String): String {
        var result = expr
        while (true) {
            val match = findTrig(result) ?: return result
            val (name, index) = match
            val open = index + name.length - 1 // index of '('
            val close = findMatchingParen(result, open) ?: return result
            val arg = result.substring(open + 1, close)
            val capitalized = name.replaceFirstChar { it.uppercaseChar() }
            result = result.substring(0, index) + capitalized +
                "((Pi/180)*(" + arg + "))" + result.substring(close + 1)
        }
    }

    /** First lowercase sin(/cos(/tan( token not preceded by a letter (skips asin( etc). */
    private fun findTrig(s: String): Pair<String, Int>? {
        var from = 0
        while (from < s.length) {
            val best = listOf("sin(", "cos(", "tan(")
                .map { it to s.indexOf(it, from) }
                .filter { it.second >= 0 }
                .minByOrNull { it.second } ?: return null
            val (name, index) = best
            if (index > 0 && s[index - 1].isLetter()) {
                from = index + 1
                continue
            }
            return name to index
        }
        return null
    }

    private fun findMatchingParen(s: String, open: Int): Int? {
        var depth = 0
        for (i in open until s.length) {
            when (s[i]) {
                '(' -> depth++
                ')' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return null
    }

    private fun groupDigits(digits: String): String {
        val negative = digits.startsWith("-")
        val body = if (negative) digits.substring(1) else digits
        val builder = StringBuilder()
        for ((index, c) in body.withIndex()) {
            if (index > 0 && (body.length - index) % 3 == 0) builder.append(',')
            builder.append(c)
        }
        return (if (negative) "-" else "") + builder.toString()
    }

    private companion object {
        val INTEGER_REGEX = Regex("-?[0-9]+")
        val VARIABLE_REGEX = Regex("(?<![a-zA-Z])x(?![a-zA-Z])")
        val SOLUTION_VAR_REGEX = Regex("(?<![a-zA-Z])[a-z](?![a-zA-Z])")
    }
}
