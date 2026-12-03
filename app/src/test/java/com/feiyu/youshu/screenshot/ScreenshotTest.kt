package com.feiyu.youshu.screenshot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.ui.theme.CardShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.feiyu.youshu.ui.gift.GiftContent
import com.feiyu.youshu.ui.gift.GiftViewModel
import com.feiyu.youshu.ui.home.HomeContent
import com.feiyu.youshu.ui.home.HomeViewModel
import com.feiyu.youshu.ui.loan.LoanContent
import com.feiyu.youshu.ui.loan.LoanViewModel
import com.feiyu.youshu.ui.mine.MineContent
import com.feiyu.youshu.ui.mine.MineViewModel
import com.feiyu.youshu.ui.nav.Tab
import com.feiyu.youshu.ui.nav.YouShuBottomBar
import com.feiyu.youshu.ui.theme.YouShuTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 截图渲染（JVM + Roborazzi，无需模拟器）。
 * 用真实 Scaffold 布局，保证截图与运行时一致（含底部导航占位）。
 * 输出：app/build/outputs/roborazzi/ 下的 png
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    /** 用真实 Scaffold 渲染：内容区 + 底部导航，与 AppRoot 一致 */
    private fun shoot(name: String, tab: Tab, content: @Composable () -> Unit) {
        composeRule.setContent {
            YouShuTheme(darkTheme = false) {
                Scaffold(
                    bottomBar = { YouShuBottomBar(tab, {}, {}) },
                    containerColor = MaterialTheme.colorScheme.background,
                ) { padding ->
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        content()
                    }
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    private fun homeState() = HomeViewModel.HomeUiState(
        giftYearInCents = SampleData.giftReport.totalInCents,
        giftYearOutCents = SampleData.giftReport.totalOutCents,
        giftYearNetCents = SampleData.giftReport.netCents,
        loanOutCents = SampleData.loanReport.totalReceivableCents,
        loanInCents = SampleData.loanReport.totalPayableCents,
        overduePersons = SampleData.loanReport.byPerson.filter { it.overdue },
        recent = SampleData.entries.take(10),
        loading = false,
    )

    @Test
    fun home() = shoot("01-home", Tab.HOME) {
        HomeContent(homeState(), {}, {})
    }

    @Test
    fun giftLedger() = shoot("02-gift-ledger", Tab.GIFT) {
        GiftContent(
            state = GiftViewModel.GiftUiState(
                entries = SampleData.gifts,
                report = SampleData.giftReport,
                persons = SampleData.gifts.map { it.person }.distinct(),
                occasions = SampleData.gifts.mapNotNull { it.occasion }.distinct(),
                loading = false,
            ),
            onViewChange = {}, onRangeChange = {},
            onTogglePerson = {}, onClearPersons = {},
            onToggleOccasion = {}, onClearOccasions = {},
            onSelectKind = {}, onClearKinds = {}, onEditEntry = {}, onOpenDetail = {}, onDelete = {}, onOpenPerson = {},
        )
    }

    @Test
    fun giftFiltered() = shoot("02b-gift-filtered", Tab.GIFT) {
        GiftContent(
            state = GiftViewModel.GiftUiState(
                entries = SampleData.gifts.filter { it.person == "张三" },
                report = SampleData.giftReport,
                persons = SampleData.gifts.map { it.person }.distinct(),
                occasions = SampleData.gifts.mapNotNull { it.occasion }.distinct(),
                personFilter = setOf("张三"),
                loading = false,
            ),
            onViewChange = {}, onRangeChange = {},
            onTogglePerson = {}, onClearPersons = {},
            onToggleOccasion = {}, onClearOccasions = {},
            onSelectKind = {}, onClearKinds = {}, onEditEntry = {}, onOpenDetail = {}, onDelete = {}, onOpenPerson = {},
        )
    }

    @Test
    fun giftStats() = shoot("03-gift-stats", Tab.GIFT) {
        GiftContent(
            state = GiftViewModel.GiftUiState(
                view = GiftViewModel.View.STATS,
                entries = SampleData.gifts,
                report = SampleData.giftReport,
                persons = SampleData.gifts.map { it.person }.distinct(),
                occasions = SampleData.gifts.mapNotNull { it.occasion }.distinct(),
                loading = false,
            ),
            onViewChange = {}, onRangeChange = {},
            onTogglePerson = {}, onClearPersons = {},
            onToggleOccasion = {}, onClearOccasions = {},
            onSelectKind = {}, onClearKinds = {}, onEditEntry = {}, onOpenDetail = {}, onDelete = {}, onOpenPerson = {},
        )
    }

    @Test
    fun loanLedger() = shoot("04-loan-ledger", Tab.LOAN) {
        LoanContent(
            state = LoanViewModel.LoanUiState(
                entries = SampleData.loans,
                report = SampleData.loanReport,
                persons = SampleData.loans.map { it.person }.distinct(),
                loading = false,
            ),
            onViewChange = {}, onRangeChange = {},
            onTogglePerson = {}, onClearPersons = {},
            onSelectKind = {}, onClearKinds = {}, onEditEntry = {}, onOpenDetail = {}, onDelete = {}, onOpenPerson = {},
        )
    }

    @Test
    fun loanStats() = shoot("05-loan-stats", Tab.LOAN) {
        LoanContent(
            state = LoanViewModel.LoanUiState(
                view = LoanViewModel.View.STATS,
                entries = SampleData.loans,
                report = SampleData.loanReport,
                persons = SampleData.loans.map { it.person }.distinct(),
                loading = false,
            ),
            onViewChange = {}, onRangeChange = {},
            onTogglePerson = {}, onClearPersons = {},
            onSelectKind = {}, onClearKinds = {}, onEditEntry = {}, onOpenDetail = {}, onDelete = {}, onOpenPerson = {},
        )
    }

    @Test
    fun personDetail() = shoot("07-person", Tab.GIFT) {
        com.feiyu.youshu.ui.person.PersonDetailContent(
            state = PersonDetailStub.state(),
            onEditEntry = {}, onBack = {},
            onViewChange = {}, onRangeChange = {}, onToggleOccasion = {}, onClearOccasions = {},
            onSelectKind = {}, onClearKinds = {},
        )
    }

    @Test
    fun entrySheet() = shoot("10-entry", Tab.GIFT) {
        EntrySheetPreview()
    }

    @Test
    fun detail() = shoot("09-detail", Tab.GIFT) {
        com.feiyu.youshu.ui.detail.EntryDetailContentForPreview(
            entry = SampleData.entries.first { it.images.isNotEmpty() || it.occasion != null },
        )
    }

    @Test
    fun about() = shoot("08-about", Tab.MINE) {
        com.feiyu.youshu.ui.about.AboutContentForPreview()
    }

    @Test
    fun occasions() = shoot("12-occasions", Tab.MINE) {
        OccasionPreview()
    }

    @Test
    fun mine() = shoot("06-mine", Tab.MINE) {
        MineContent(
            state = MineViewModel.MineUiState(
                entryCount = SampleData.entries.size,
                personCount = SampleData.entries.map { it.person }.distinct().size,
            ),
            message = null,
        )
    }
}

/** 记一笔弹层的预览包装（截图用，不依赖 ViewModel） */
@androidx.compose.runtime.Composable
fun EntrySheetPreview() {
    com.feiyu.youshu.ui.entry.EntrySheetBody(
        state = com.feiyu.youshu.ui.entry.EntrySheetViewModel.FormState(
            amountText = "1000",
            person = "张三",
            occasion = "结婚",
            kind = com.feiyu.youshu.domain.Kind.GIFT_IN,
            note = "大学同学",
        ),
        actions = com.feiyu.youshu.ui.entry.EntrySheetActions(),
    )
}

/** 事由管理页的预览（不依赖 ViewModel） */
@Composable
fun OccasionPreview() {
    data class RowItem(val name: String, val builtIn: Boolean)
    val items = listOf(
        RowItem("结婚", true), RowItem("满月", true), RowItem("乔迁", true),
        RowItem("同学生日", false), RowItem("公司年会", false),
    )
    LazyColumn(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(item.name, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text(
                    if (item.builtIn) "内置" else "自定义",
                    fontSize = 11.sp,
                    color = if (item.builtIn) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
