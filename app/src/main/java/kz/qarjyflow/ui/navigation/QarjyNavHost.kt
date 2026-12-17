package kz.qarjyflow.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kz.qarjyflow.R
import kz.qarjyflow.ui.add.AddTransactionRoute
import kz.qarjyflow.ui.analytics.AnalyticsRoute
import kz.qarjyflow.ui.home.HomeRoute
import kz.qarjyflow.ui.rates.RatesRoute

/** Экрандардың маршруттары. sealed class: when-де бәрі тексеріледі. */
sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Analytics : Screen("analytics")
    data object Rates : Screen("rates")
    data object AddTransaction : Screen("add")
}

private data class TabItem(val screen: Screen, @StringRes val label: Int, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Screen.Home, R.string.nav_home, Icons.Default.Home),
    TabItem(Screen.Analytics, R.string.nav_analytics, Icons.Default.PieChart),
    TabItem(Screen.Rates, R.string.nav_rates, Icons.Default.CurrencyExchange)
)

/** Single-activity: барлық экран бір NavHost ішінде ауысады (7-дәріс). */
@Composable
fun QarjyNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = tabs.any { tab -> currentDestination?.route == tab.screen.route }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0), // жүйелік жолақтарды ішкі экрандар өзі ескереді
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy?.any { it.route == tab.screen.route } == true,
                            onClick = {
                                navController.navigate(tab.screen.route) {
                                    // Back стек өсіп кетпеуі және әр таб өз күйін сақтауы үшін
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label)) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            composable(Screen.Home.route) {
                HomeRoute(onAddClick = { navController.navigate(Screen.AddTransaction.route) })
            }
            composable(Screen.Analytics.route) { AnalyticsRoute() }
            composable(Screen.Rates.route) { RatesRoute() }
            composable(Screen.AddTransaction.route) {
                AddTransactionRoute(onBack = { navController.popBackStack() })
            }
        }
    }
}
