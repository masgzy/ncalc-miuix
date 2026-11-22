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

    fun evaluate(input: String): EvalResult {
        val expr = toSymja(input) ?: return EvalResult.Empty
        return try {
            val exact = engine.eval(expr).toString()
            if (exact.matches(INTEGER_REGEX)) {
                EvalResult.Success(groupDigits(exact))
            } else {
                // Numeric approximation via Symja's N(), like the original ncalc did.
                val numeric = engine.eval("N($expr)").toString()
                val value = numeric.toDoubleOrNull()
                EvalResult.Success(when {
                    value != null -> formatNumber(value)
                    else -> exact
                })
            }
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
    }
}
