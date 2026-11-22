package io.github.masgzy.ncalcplus.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.masgzy.ncalcplus.AppViewModel
import io.github.masgzy.ncalcplus.R
import io.github.masgzy.ncalcplus.calc.formatNumber
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Default plotting window and gesture limits. */
private const val DEFAULT_X_MIN = -6.283185307179586
private const val DEFAULT_X_MAX = 6.283185307179586
private const val SAMPLES = 240
private const val MIN_SPAN = 0.5
private const val MAX_SPAN = 200.0
private const val WINDOW_LIMIT = 1000.0

@Composable
fun GraphScreen(app: AppViewModel, modifier: Modifier = Modifier) {
    var input by rememberSaveable { mutableStateOf("sin(x)") }
    var xMin by rememberSaveable { mutableDoubleStateOf(DEFAULT_X_MIN) }
    var xMax by rememberSaveable { mutableDoubleStateOf(DEFAULT_X_MAX) }
    var points by remember { mutableStateOf<List<Double?>>(emptyList()) }

    // Debounced sampling: after typing pauses or gesture stops.
    LaunchedEffect(input, app.degreeMode, xMin, xMax) {
        delay(250)
        points = app.evaluator.sample(input, app.degreeMode, xMin, xMax, SAMPLES)
    }

    Column(modifier) {
        TopAppBar(title = stringResource(R.string.nav_graph))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            TextField(
                value = TextFieldValue(input),
                onValueChange = { updated -> input = updated.text.take(60) },
                label = stringResource(R.string.graph_hint),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            if (input.contains('x')) {
                PlotCanvas(
                    points = points,
                    xMin = xMin,
                    xMax = xMax,
                    onWindow = { newMin, newMax ->
                        xMin = newMin
                        xMax = newMax
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.graph_no_x),
                        fontSize = 14.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }
        Text(
            text = "x: ${formatNumber(xMin)} … ${formatNumber(xMax)}",
            fontSize = 11.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(start = 16.dp, top = 2.dp, bottom = 8.dp),
        )
    }
}

@Composable
private fun PlotCanvas(
    points: List<Double?>,
    xMin: Double,
    xMax: Double,
    onWindow: (Double, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val curveColor = MiuixTheme.colorScheme.primary
    val gridColor = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.25f)
    val axisColor = MiuixTheme.colorScheme.onSurfaceVariantSummary

    // Live reads inside the gesture handlers (pointerInput(Unit) never restarts).
    val currentMin by rememberUpdatedState(xMin)
    val currentMax by rememberUpdatedState(xMax)
    val currentOnWindow by rememberUpdatedState(onWindow)

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    val min = currentMin
                    val max = currentMax
                    val span = max - min
                    if (span <= 0) return@detectTransformGestures
                    // zoom anchored at the pinch centroid
                    val f = (centroid.x / size.width).coerceIn(0f, 1f).toDouble()
                    val anchor = min + f * span
                    val newSpan = (span / zoom).coerceIn(MIN_SPAN, MAX_SPAN)
                    var newMin = anchor - f * newSpan
                    // pan: content follows the finger
                    newMin -= pan.x * newSpan / size.width
                    var newMax = newMin + newSpan
                    if (newMin < -WINDOW_LIMIT) {
                        newMin = -WINDOW_LIMIT
                        newMax = newMin + newSpan
                    }
                    if (newMax > WINDOW_LIMIT) {
                        newMax = WINDOW_LIMIT
                        newMin = newMax - newSpan
                    }
                    currentOnWindow(newMin, newMax)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { currentOnWindow(DEFAULT_X_MIN, DEFAULT_X_MAX) })
            },
    ) {
        val valid = points.mapIndexedNotNull { i, y -> if (y != null) i to y else null }
        if (valid.size < 2) return@Canvas

        val ys = valid.map { it.second }
        // Robust vertical range: percentile-based so tan(x)-style spikes don't flatten the view.
        val sorted = ys.sorted()
        val lo = sorted[(sorted.size * 0.06).toInt().coerceAtMost(sorted.size - 1)]
        val hi = sorted[sorted.size - 1 - (sorted.size * 0.06).toInt().coerceAtMost(sorted.size - 1)]
        var yMin = lo
        var yMax = hi
        if (yMax - yMin < 1.0E-9) {
            yMin -= 1.0
            yMax += 1.0
        }
        val margin = (yMax - yMin) * 0.15
        yMin -= margin
        yMax += margin

        val n = (points.size - 1).coerceAtLeast(1)
        fun px(i: Int): Float = (i.toFloat() / n * size.width).coerceIn(0f, size.width)
        fun py(y: Double): Float = ((yMax - y) / (yMax - yMin) * size.height)
            .toFloat()
            .coerceIn(0f, size.height)

        // horizontal grid lines
        for (k in 1..4) {
            val yy = py(yMin + (yMax - yMin) * k / 5)
            drawLine(gridColor, Offset(0f, yy), Offset(size.width, yy), strokeWidth = 1f)
        }
        // vertical grid lines
        for (k in 1..7) {
            val xx = size.width * k / 8f
            drawLine(gridColor, Offset(xx, 0f), Offset(xx, size.height), strokeWidth = 1f)
        }
        // axes (when visible)
        if (yMin < 0 && yMax > 0) {
            val y0 = py(0.0)
            drawLine(axisColor, Offset(0f, y0), Offset(size.width, y0), strokeWidth = 2f)
        }
        if (xMin < 0 && xMax > 0) {
            val x0 = (0.0 - xMin) / (xMax - xMin) * size.width
            drawLine(axisColor, Offset(x0.toFloat(), 0f), Offset(x0.toFloat(), size.height), strokeWidth = 2f)
        }
        // curve, broken at undefined points
        val path = Path()
        var penDown = false
        points.forEachIndexed { i, y ->
            if (y == null) {
                penDown = false
                return@forEachIndexed
            }
            val x = px(i)
            val yy = py(y)
            if (penDown) {
                path.lineTo(x, yy)
            } else {
                path.moveTo(x, yy)
                penDown = true
            }
        }
        drawPath(path, curveColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}
