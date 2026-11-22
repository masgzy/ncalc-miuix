package io.github.masgzy.ncalcplus

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import io.github.masgzy.ncalcplus.calc.CalculatorScreen
import io.github.masgzy.ncalcplus.graph.GraphScreen
import io.github.masgzy.ncalcplus.history.HistoryScreen
import io.github.masgzy.ncalcplus.settings.SettingsScreen
import io.github.masgzy.ncalcplus.tools.ToolsScreen
import io.github.masgzy.ncalcplus.ui.NavIcons
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold

private data class Tab(val icon: ImageVector, val labelRes: Int)

private val TABS = listOf(
    Tab(NavIcons.Calculator, R.string.nav_calculator),
    Tab(NavIcons.Graph, R.string.nav_graph),
    Tab(NavIcons.Tools, R.string.nav_tools),
    Tab(NavIcons.History, R.string.nav_history),
    Tab(NavIcons.Settings, R.string.nav_settings),
)

@Composable
fun AppRoot(app: AppViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = tab != 0) { tab = 0 }

    Scaffold(
        bottomBar = {
            NavigationBar {
                TABS.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = item.icon,
                        label = stringResource(item.labelRes),
                    )
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> CalculatorScreen(app, Modifier.fillMaxSize())
                1 -> GraphScreen(app, Modifier.fillMaxSize())
                2 -> ToolsScreen(app, Modifier.fillMaxSize())
                3 -> HistoryScreen(app, Modifier.fillMaxSize())
                else -> SettingsScreen(app, Modifier.fillMaxSize())
            }
        }
    }
}
