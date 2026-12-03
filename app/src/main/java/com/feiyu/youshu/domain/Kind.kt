package com.feiyu.youshu.domain

/**
 * 记录类型。符号约定：正号 = 对方欠我 / 我净收，负号 = 我欠对方 / 我净送。
 * 借贷余额 = Σ(amountCents × sign)，一条公式覆盖全部场景。
 */
enum class Kind(val sign: Int, val label: String) {
    /** 人情 · 收礼 */
    GIFT_IN(+1, "收礼"),

    /** 人情 · 送礼 */
    GIFT_OUT(-1, "送礼"),

    /** 借出（对方欠我） */
    LEND_OUT(+1, "借出"),

    /** 借入（我欠对方） */
    LEND_IN(-1, "借入"),

    /** 还我（对方还款，抵减对方欠款） */
    REPAY_RECEIVED(-1, "还我"),

    /** 我还（我还款，抵减我的欠款） */
    REPAY_PAID(+1, "我还");

    val isGift: Boolean get() = this == GIFT_IN || this == GIFT_OUT
    val isLoan: Boolean get() = !isGift

    companion object {
        val GIFT_KINDS: Set<Kind> = setOf(GIFT_IN, GIFT_OUT)
        val LOAN_KINDS: Set<Kind> = entries.filter { it.isLoan }.toSet()
    }
}

/** 资金是否流出（送礼/借出/我还）；与 sign 的「债权」语义区分 */
fun Kind.isMoneyOut(): Boolean = when (this) {
    Kind.GIFT_OUT, Kind.LEND_OUT, Kind.REPAY_PAID -> true
    else -> false
}
