package io.github.masgzy.ncalcplus.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.masgzy.ncalcplus.AppViewModel
import io.github.masgzy.ncalcplus.R
import io.github.masgzy.ncalcplus.calc.MatrixOp
import io.github.masgzy.ncalcplus.calc.SolveResult
import io.github.masgzy.ncalcplus.convert.UnitConverterContent
import io.github.masgzy.ncalcplus.ui.AccentButton
import io.github.masgzy.ncalcplus.ui.ChipsRow
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Utility tab: equation solving, matrix operations, unit conversion. */
@Composable
fun ToolsScreen(app: AppViewModel, modifier: Modifier = Modifier) {
    var tool by rememberSaveable { mutableIntStateOf(0) }
    Column(modifier) {
        TopAppBar(title = stringResource(R.string.nav_tools))
        ChipsRow(
            labels = listOf(
                stringResource(R.string.tool_solve),
                stringResource(R.string.tool_matrix),
                stringResource(R.string.tool_convert),
            ),
            selectedIndex = tool,
            onSelect = { tool = it },
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 4.dp),
        )
        Box(Modifier.fillMaxSize()) {
            when (tool) {
                0 -> SolvePanel(app, Modifier.fillMaxSize())
                1 -> MatrixPanel(app, Modifier.fillMaxSize())
                else -> UnitConverterContent(app, Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun SolvePanel(app: AppViewModel, modifier: Modifier = Modifier) {
    var input by rememberSaveable { mutableStateOf("x^2-4=0") }
    var numeric by rememberSaveable { mutableStateOf(false) }
    var result by remember { mutableStateOf<SolveResult?>(null) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = TextFieldValue(input),
                onValueChange = { updated -> input = updated.text.take(80) },
                label = stringResource(R.string.solve_label),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        ChipsRow(
            labels = listOf(
                stringResource(R.string.solve_exact),
                stringResource(R.string.solve_decimal),
            ),
            selectedIndex = if (numeric) 1 else 0,
            onSelect = {
                numeric = it == 1
                if (result != null) result = app.evaluator.solve(input, numeric)
            },
        )
        AccentButton(
            label = stringResource(R.string.solve_run),
            onClick = { result = app.evaluator.solve(input, numeric) },
            modifier = Modifier.fillMaxWidth(),
        )
        result?.let { r ->
            Card(modifier = Modifier.fillMaxWidth()) {
                val text = when (r) {
                    is SolveResult.Ok -> r.text
                    SolveResult.None -> stringResource(R.string.solve_no_result)
                    SolveResult.Invalid -> stringResource(R.string.solve_invalid)
                    is SolveResult.Error -> r.message
                }
                Text(
                    text = text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (r is SolveResult.Ok) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MatrixPanel(app: AppViewModel, modifier: Modifier = Modifier) {
    var input by rememberSaveable { mutableStateOf("1,2;3,4") }
    var opIndex by rememberSaveable { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<String?>(null) }
    var invalid by remember { mutableStateOf(false) }

    fun run(index: Int) {
        opIndex = index
        val op = MatrixOp.entries[index]
        val computed = app.evaluator.matrix(input, op)
        invalid = computed == null
        result = computed
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = TextFieldValue(input),
                onValueChange = { updated -> input = updated.text.take(80) },
                label = stringResource(R.string.matrix_label),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        ChipsRow(
            labels = listOf(
                stringResource(R.string.matrix_det),
                stringResource(R.string.matrix_inv),
                stringResource(R.string.matrix_transpose),
                stringResource(R.string.matrix_rref),
            ),
            selectedIndex = opIndex,
            onSelect = { run(it) },
        )
        if (invalid) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.invalid_value),
                    fontSize = 15.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        } else if (result != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = result.orEmpty(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
