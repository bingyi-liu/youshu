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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.ui.detail.EntryDetailScreen
import com.feiyu.youshu.ui.entry.EntrySheet
import com.feiyu.youshu.ui.gift.GiftScreen
import com.feiyu.youshu.ui.home.HomeScreen
import com.feiyu.youshu.ui.loan.LoanScreen
import com.feiyu.youshu.ui.mine.MineScreen
import com.feiyu.youshu.ui.nav.Tab
import com.feiyu.youshu.ui.nav.YouShuBottomBar
import com.feiyu.youshu.ui.person.PersonDetailScreen

/**
 * 应用根：Scaffold + 底部四槽导航（含中心 ⊕）+ 记一笔弹层。
 *
 * 导航采用「每个 Tab 一个 nested graph」的结构：
 * 切换 Tab 走 graphRoute，restoreState 只会恢复到该图的 startDestination（根页面），
 * 因此子页面（事由管理 / 关于 / 按人详情）在跨 Tab 切换时自动关闭。
 */
@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()

    // 当前目的地所属的 Tab（顶层 detail/person 不属于任何 Tab，会得到 null）
    val routeTab = Tab.entries.firstOrNull { tab ->
        backStack?.destination?.hierarchy?.any { it.route == tab.graphRoute } == true
    }
    // 记住最后停留的 Tab：进顶层详情页时底部导航不会失去高亮
    var lastTab by rememberSaveable { mutableStateOf(Tab.HOME) }
    LaunchedEffect(routeTab) { routeTab?.let { lastTab = it } }
    val currentTab = routeTab ?: lastTab

    var showEntrySheet by rememberSaveable { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<Entry?>(null) }

    val switchTab: (Tab) -> Unit = { tab ->
        nav.navigate(tab.graphRoute) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
        // 关键：restoreState 恢复的是整个图的栈（含事由管理/按人详情等子页面），
        // 并非只回到 startDestination。这里再强制退回 Tab 根。
        nav.popBackStack(tab.route, inclusive = false)
    }

    Scaffold(
        bottomBar = {
            YouShuBottomBar(
                current = currentTab,
                onSelect = switchTab,
                onAdd = {
                    editingEntry = null
                    showEntrySheet = true
                },
            )
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Tab.HOME.graphRoute,
            modifier = Modifier.padding(padding),
            // 统一转场：短促淡入淡出 + 轻微位移，避免 Material 默认缩放的闪烁
            enterTransition = {
                fadeIn(animationSpec = tween(180)) + slideInHorizontally(
                    initialOffsetX = { it / 28 },
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                )
            },
            exitTransition = { fadeOut(animationSpec = tween(120)) },
            popEnterTransition = {
                fadeIn(animationSpec = tween(180)) + slideInHorizontally(
                    initialOffsetX = { -it / 28 },
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                )
            },
            popExitTransition = { fadeOut(animationSpec = tween(120)) },
        ) {
            // ---------- 首页 ----------
            navigation(startDestination = Tab.HOME.route, route = Tab.HOME.graphRoute) {
                composable(Tab.HOME.route) {
                    HomeScreen(
                        onOpenPerson = { name -> nav.navigate("person/${Uri.encode(name)}") },
                        onOpenTab = switchTab,
                    )
                }
            }

            // ---------- 人情（含按人详情）----------
            navigation(startDestination = Tab.GIFT.route, route = Tab.GIFT.graphRoute) {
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
            }

            // ---------- 借贷（复用按人详情 / 详情）----------
            navigation(startDestination = Tab.LOAN.route, route = Tab.LOAN.graphRoute) {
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
            }

            // ---------- 我（含事由管理 / 关于 / 开源声明）----------
            navigation(startDestination = Tab.MINE.route, route = Tab.MINE.graphRoute) {
                composable(Tab.MINE.route) {
                    MineScreen(
                        onOpenAbout = { nav.navigate("about") },
                        onOpenOccasions = { nav.navigate("occasions") },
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

            // ---------- 顶层：详情 / 按人详情（人情、借贷共用）----------
            // 不放在 tab 图内，否则从借贷进详情会把「人情」图一起压栈。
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
            composable(
                route = "detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) {
                EntryDetailScreen(
                    onBack = { nav.popBackStack() },
                    onEdit = { e ->
                        editingEntry = e
                        showEntrySheet = true
                    },
                )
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
