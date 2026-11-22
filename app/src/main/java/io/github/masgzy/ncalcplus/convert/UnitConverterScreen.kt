package io.github.masgzy.ncalcplus.convert

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import io.github.masgzy.ncalcplus.calc.formatNumber
import io.github.masgzy.ncalcplus.ui.ChipsRow
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun UnitConverterScreen(app: AppViewModel, modifier: Modifier = Modifier) {
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var valueText by rememberSaveable { mutableStateOf("1") }
    var fromIndex by rememberSaveable { mutableIntStateOf(0) }
    var toIndex by rememberSaveable { mutableIntStateOf(1) }

    val category = Units.categories[categoryIndex.coerceIn(0, Units.categories.lastIndex)]
    LaunchedEffect(categoryIndex) {
        fromIndex = 0
        toIndex = 1
    }

    val value = valueText.replace(",", "").toDoubleOrNull()
    val from = category.units.getOrNull(fromIndex) ?: category.units.first()
    val to = category.units.getOrNull(toIndex) ?: category.units.last()
    val converted = value?.let { Units.convert(category, from, to, it) }

    Column(modifier) {
        TopAppBar(title = stringResource(R.string.nav_convert))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChipsRow(
                labels = Units.categories.map { stringResource(it.nameRes) },
                selectedIndex = categoryIndex,
                onSelect = { categoryIndex = it },
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = TextFieldValue(valueText),
                    onValueChange = { updated ->
                        valueText = updated.text.filter { it.isDigit() || it == '.' || it == '-' }.take(18)
                    },
                    label = stringResource(R.string.converter_value),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            SmallTitle(stringResource(R.string.converter_from))
            ChipsRow(
                labels = category.units.map { it.symbol },
                selectedIndex = fromIndex.coerceIn(0, category.units.lastIndex),
                onSelect = { fromIndex = it },
            )
            SmallTitle(stringResource(R.string.converter_to))
            ChipsRow(
                labels = category.units.map { it.symbol },
                selectedIndex = toIndex.coerceIn(0, category.units.lastIndex),
                onSelect = { toIndex = it },
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(
                        text = if (value != null && converted != null) {
                            "${formatNumber(value)} ${from.symbol} ="
                        } else {
                            stringResource(R.string.invalid_value)
                        },
                        fontSize = 14.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Text(
                        text = if (converted != null) "${formatNumber(converted)} ${to.symbol}" else "—",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
