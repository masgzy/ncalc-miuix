package io.github.masgzy.ncalcplus.calc

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.masgzy.ncalcplus.AppViewModel
import io.github.masgzy.ncalcplus.R
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val MAIN_ROWS = listOf(
    listOf("C", "⌫", "(", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", ")", "="),
)

private val SCI_ROWS = listOf(
    listOf("sin(", "cos(", "tan(", "√("),
    listOf("ln(", "log(", "π", "^"),
)

@Composable
fun CalculatorScreen(app: AppViewModel, modifier: Modifier = Modifier) {
    var input by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(app.pendingExpression) {
        app.consumePending()?.let { input = it }
    }

    Column(modifier) {
        DisplayCard(
            input = input,
            result = remember(input, app.degreeMode) { app.evaluator.evaluate(input, app.degreeMode) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
        Keypad(
            input = input,
            vibration = app.vibration,
            degreeMode = app.degreeMode,
            onToggleDegree = { app.updateDegreeMode(!app.degreeMode) },
            onInput = { input = it },
            onEquals = {
                when (val result = app.evaluator.evaluate(input, app.degreeMode)) {
                    is EvalResult.Success -> {
                        app.addHistory(input, result.display)
                        input = result.display
                    }
                    else -> Unit
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(2.4f)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun DisplayCard(input: String, result: EvalResult, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = input.ifEmpty { "0" },
                autoSize = TextAutoSize.StepBased(14.sp, 30.sp, 1.sp),
                maxLines = 2,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
            )
            val preview = when (result) {
                is EvalResult.Success -> if (input.isNotEmpty() && result.display != input) result.display else ""
                else -> ""
            }
            if (preview.isNotEmpty()) {
                Text(
                    text = "= $preview",
                    fontSize = 15.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

@Composable
private fun Keypad(
    input: String,
    vibration: Boolean,
    degreeMode: Boolean,
    onToggleDegree: () -> Unit,
    onInput: (String) -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var sci by rememberSaveable { mutableStateOf(false) }

    fun press(label: String) {
        if (vibration) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        when (label) {
            "C" -> onInput("")
            "⌫" -> if (input.isNotEmpty()) onInput(input.dropLast(1))
            "=" -> onEquals()
            else -> onInput(input + label)
        }
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().height(30.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KeyCell(
                label = stringResource(R.string.func_toggle),
                onClick = { sci = !sci },
                selected = sci,
                fontSize = 13.sp,
                modifier = Modifier.width(64.dp).fillMaxHeight(),
            )
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable(onClick = onToggleDegree)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(if (degreeMode) R.string.deg_mode else R.string.rad_mode),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.primary,
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        val rows = if (sci) SCI_ROWS + MAIN_ROWS else MAIN_ROWS
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { label ->
                    KeyCell(
                        label = label,
                        onClick = { press(label) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyCell(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    fontSize: TextUnit = if (label.length > 2) 16.sp else 20.sp,
) {
    val scheme = MiuixTheme.colorScheme
    val isAccent = selected || label == "="
    val isOperator = !isAccent && (
        label == "C" || label == "⌫" || label in setOf("(", ")", "÷", "×", "−", "+", "^", "π") ||
            label.length > 1
        )
    val container = if (isAccent) scheme.primary else scheme.surface
    val content = when {
        isAccent -> Color.White
        isOperator -> scheme.primary
        else -> scheme.onSurface
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
    }
}
