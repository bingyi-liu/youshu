package com.feiyu.youshu.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 底部四个 Tab。
 * 每个 Tab 对应一个 nested navigation graph：
 * route = 根页面，graphRoute = 该 Tab 的子图。
 * 这样切换 Tab 时 restoreState 只会恢复到子图的 startDestination（根页面），
 * 子页面（事由管理 / 关于 / 按人详情）不会被一并恢复。
 */
enum class Tab(
    val route: String,
    val graphRoute: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME("home", "home_graph", "首页", Icons.Outlined.Home),
    GIFT("gift", "gift_graph", "人情", Icons.Outlined.CardGiftcard),
    LOAN("loan", "loan_graph", "借贷", Icons.Outlined.AccountBalanceWallet),
    MINE("mine", "mine_graph", "我", Icons.Outlined.Person),
}
