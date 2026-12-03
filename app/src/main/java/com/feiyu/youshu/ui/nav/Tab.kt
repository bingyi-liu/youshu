package com.feiyu.youshu.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

/** 底部四个 Tab；中心 ⊕ 是动作不是目的地 */
enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "首页", Icons.Outlined.Home),
    GIFT("gift", "人情", Icons.Outlined.CardGiftcard),
    LOAN("loan", "借贷", Icons.Outlined.AccountBalanceWallet),
    MINE("mine", "我", Icons.Outlined.Person),
}
