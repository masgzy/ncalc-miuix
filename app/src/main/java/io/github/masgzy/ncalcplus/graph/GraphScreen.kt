package io.github.masgzy.ncalcplus.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.masgzy.ncalcplus.AppViewModel
import io.github.masgzy.ncalcplus.R
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.PI

/** Fixed plotting window. */
private const val X_MIN = -6.283185307179586
private const val X_MAX = 6.283185307179586
private const val SAMPLES = 240

@Composable
fun GraphScreen(app: AppViewModel, modifier: Modifier = Modifier) {
    var input by rememberSaveable { mutableStateOf("sin(x)") }
    var points by remember { mutableStateOf<List<Double?>>(emptyList()) }

    // Debounced sampling: run after typing pauses, not on every keystroke.
    LaunchedEffect(input, app.degreeMode) {
        delay(300)
        points = app.evaluator.sample(input, app.degreeMode, X_MIN, X_MAX, SAMPLES)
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
                PlotCanvas(points, Modifier.fillMaxSize())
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
            text = stringResource(R.string.graph_range),
            fontSize = 11.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(start = 16.dp, top = 2.dp, bottom = 8.dp),
        )
    }
}

@Composable
private fun PlotCanvas(points: List<Double?>, modifier: Modifier = Modifier) {
    val curveColor = MiuixTheme.colorScheme.primary
    val gridColor = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.25f)
    val axisColor = MiuixTheme.colorScheme.onSurfaceVariantSummary

    Canvas(modifier) {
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
        if (X_MIN < 0 && X_MAX > 0) {
            val x0 = (0.0 - X_MIN) / (X_MAX - X_MIN) * size.width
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
