package com.feiyu.youshu.ui

import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.ui.entry.EntrySheet
import com.feiyu.youshu.ui.gift.GiftScreen
import com.feiyu.youshu.ui.home.HomeScreen
import com.feiyu.youshu.ui.loan.LoanScreen
import com.feiyu.youshu.ui.mine.MineScreen
import com.feiyu.youshu.ui.nav.Tab
import com.feiyu.youshu.ui.nav.YouShuBottomBar
import com.feiyu.youshu.ui.person.PersonDetailScreen

/**
 * 应用根：Scaffold + 底部五槽导航（含中心 ⊕）+ 记一笔弹层。
 * 单 Activity，四个目的地；按人详情等后续接入同一 NavHost。
 */
@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentTab = Tab.entries.firstOrNull { it.route == backStack?.destination?.route } ?: Tab.HOME
    var showEntrySheet by rememberSaveable { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<Entry?>(null) }

    Scaffold(
        bottomBar = {
            YouShuBottomBar(
                current = currentTab,
                onSelect = { tab ->
                    // 若当前停留在该 tab 的子页面（如「事由管理」），先退回 tab 根，
                    // 否则 restoreState 会把子页面一并恢复回来。
                    val popped = nav.popBackStack(tab.route, inclusive = false)
                    if (!popped) {
                        nav.navigate(tab.route) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onAdd = {
                    editingEntry = null
                    showEntrySheet = true
                },
            )
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Tab.HOME.route,
            modifier = Modifier.padding(padding),
            // 统一转场：只做短促的淡入淡出 + 极小位移，避免 Material 默认的缩放闪烁
            enterTransition = {
                fadeIn(animationSpec = tween(180)) + slideInHorizontally(
                    initialOffsetX = { it / 28 },
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(120))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(180)) + slideInHorizontally(
                    initialOffsetX = { -it / 28 },
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(120))
            },
        ) {
            composable(Tab.HOME.route) {
                HomeScreen(
                    onOpenPerson = { name -> nav.navigate("person/${Uri.encode(name)}") },
                    onOpenTab = { tab ->
                        nav.navigate(tab.route) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(Tab.GIFT.route) {
                GiftScreen(
                    onEditEntry = { e ->
                        editingEntry = e
                        showEntrySheet = true
                    },
                    onOpenDetail = { e -> nav.navigate("detail/${e.id}") },
                    onOpenPerson = { name -> nav.navigate("person/${Uri.encode(name)}") },
                )
            }
            composable(Tab.LOAN.route) {
                LoanScreen(
                    onEditEntry = { e ->
                        editingEntry = e
                        showEntrySheet = true
                    },
                    onOpenDetail = { e -> nav.navigate("detail/${e.id}") },
                    onOpenPerson = { name -> nav.navigate("person/${Uri.encode(name)}") },
                )
            }
            composable(
                route = "person/{name}",
                arguments = listOf(navArgument("name") { type = NavType.StringType }),
            ) {
                PersonDetailScreen(
                    onEditEntry = { e ->
                        editingEntry = e
                        showEntrySheet = true
                    },
                    onBack = { nav.popBackStack() },
                )
            }
            composable(Tab.MINE.route) {
                MineScreen(
                    onOpenAbout = { nav.navigate("about") },
                    onOpenOccasions = { nav.navigate("occasions") },
                )
            }
            composable(
                route = "detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) {
                com.feiyu.youshu.ui.detail.EntryDetailScreen(
                    onBack = { nav.popBackStack() },
                    onEdit = { e ->
                        editingEntry = e
                        showEntrySheet = true
                    },
                )
            }
            composable("occasions") {
                com.feiyu.youshu.ui.occasion.OccasionScreen(onBack = { nav.popBackStack() })
            }
            composable("about") {
                com.feiyu.youshu.ui.about.AboutScreen(
                    onBack = { nav.popBackStack() },
                    onOpenLicenses = { nav.navigate("licenses") },
                )
            }
            composable("licenses") {
                com.feiyu.youshu.ui.about.OssLicensesScreen(onBack = { nav.popBackStack() })
            }
        }
    }

    if (showEntrySheet) {
        EntrySheet(
            initial = editingEntry,
            onDismiss = {
                showEntrySheet = false
                editingEntry = null
            },
        )
    }
}
