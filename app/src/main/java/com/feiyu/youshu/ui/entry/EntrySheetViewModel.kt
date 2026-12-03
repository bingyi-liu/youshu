package com.feiyu.youshu.ui.entry

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feiyu.youshu.data.EntryStore
import com.feiyu.youshu.data.ImageStore
import com.feiyu.youshu.data.OccasionStore
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import com.feiyu.youshu.domain.centsToPlain
import com.feiyu.youshu.domain.parseAmountToCents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class EntrySheetViewModel @Inject constructor(
    private val store: EntryStore,
    private val imageStore: ImageStore,
    private val occasionStore: OccasionStore,
) : ViewModel() {

    enum class Domain { GIFT, LOAN }

    data class FormState(
        val domain: Domain = Domain.GIFT,
        val kind: Kind? = Kind.GIFT_IN,
        val amountText: String = "",
        val person: String = "",
        val occasion: String? = null,
        val customOccasion: String = "",
        val dueDate: LocalDate? = null,
        val occurredAt: LocalDateTime = LocalDateTime.now(),
        val note: String = "",
        val allPersons: List<String> = emptyList(),
        /** 事由候选，来自数据库 */
        val occasions: List<String> = emptyList(),
        val error: String? = null,
        val amountInvalid: Boolean = false,
        val editingId: Long = 0,
        val images: List<String> = emptyList(),
        /** 编辑前的原始凭证列表（用于识别被移除的图片并回收文件） */
        val originalImages: List<String> = emptyList(),
        val pendingUris: List<Uri> = emptyList(),
        val createdAt: java.time.Instant = java.time.Instant.now(),
    )

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    /** 保存完成后的事件：null = 无提示；非 null = 需要 Toast 的提醒文案 */
    private val _saved = MutableSharedFlow<String?>()
    val saved: SharedFlow<String?> = _saved.asSharedFlow()

    init {
        viewModelScope.launch {
            occasionStore.ensureSeeded()
            occasionStore.observeNames().collect { names ->
                _state.update { it.copy(occasions = names) }
            }
        }
        viewModelScope.launch {
            store.observePersons().collect { names ->
                _state.update { it.copy(allPersons = names) }
            }
        }
    }

    fun setDomain(d: Domain) = _state.update {
        // 切换域时给一个合理默认：人情=收礼，借贷=借出
        val defaultKind = if (d == Domain.GIFT) Kind.GIFT_IN else Kind.LEND_OUT
        it.copy(domain = d, kind = defaultKind)
    }
    fun setKind(k: Kind) = _state.update { it.copy(kind = k) }
    fun setAmount(t: String) =
        _state.update {
            it.copy(
                amountText = t.filter { c -> c.isDigit() || c == '.' }.take(12),
                error = null,
                amountInvalid = false,
            )
        }

    fun setPerson(p: String) = _state.update { it.copy(person = p, error = null) }
    fun setOccasion(o: String?) = _state.update { it.copy(occasion = o, error = null) }
    fun setCustomOccasion(s: String) = _state.update { it.copy(customOccasion = s) }
    fun setDueDate(d: LocalDate?) = _state.update { it.copy(dueDate = d) }
    fun setOccurredAt(dt: LocalDateTime) = _state.update { it.copy(occurredAt = dt) }
    fun setNote(s: String) = _state.update { it.copy(note = s) }

    /** 追加待导入的凭证图（上限 9 张含已有） */
    fun addImageUris(uris: List<Uri>) = _state.update {
        val room = (9 - it.images.size - it.pendingUris.size).coerceAtLeast(0)
        it.copy(pendingUris = it.pendingUris + uris.take(room))
    }

    /** 移除待导入或已有的凭证 */
    fun removeImageAt(index: Int) = _state.update {
        if (index < it.images.size) {
            it.copy(images = it.images.toMutableList().apply { removeAt(index) })
        } else {
            it.copy(pendingUris = it.pendingUris.toMutableList().apply { removeAt(index - it.images.size) })
        }
    }

    /** 已存凭证的文件句柄（展示用） */
    fun imageFile(relativePath: String) = imageStore.fileFor(relativePath)

    /** 打开弹层时预填：entry 为 null 表示新建，重置表单 */
    fun prefill(entry: Entry?) {
        if (entry == null) {
            _state.update { FormState(allPersons = it.allPersons, occasions = it.occasions) }
            return
        }
        val preset = entry.occasion != null && entry.occasion in OCCASION_PRESETS
        _state.update {
            FormState(
                domain = if (entry.kind.isGift) Domain.GIFT else Domain.LOAN,
                kind = entry.kind,
                amountText = centsToPlain(entry.amountCents),
                person = entry.person,
                occasion = when {
                    entry.occasion == null -> null
                    preset -> entry.occasion
                    else -> CUSTOM_OCCASION
                },
                customOccasion = if (preset || entry.occasion == null) "" else entry.occasion!!,
                dueDate = entry.dueDate,
                occurredAt = entry.occurredAt,
                note = entry.note ?: "",
                allPersons = it.allPersons,
                editingId = entry.id,
                images = entry.images,
                originalImages = entry.images,
                createdAt = entry.createdAt,
            )
        }
    }

    /** 保存；校验失败仅置错误，成功发出 saved 事件并重置表单 */
    fun save() {
        val s = _state.value
        val cents = parseAmountToCents(s.amountText)
        val person = s.person.trim()
        val kind = s.kind

        val error = when {
            kind == null -> "请选择类型"
            cents == null || cents <= 0 -> "金额无效"
            person.isEmpty() -> "请输入姓名"
            s.domain == Domain.GIFT && s.occasion == null -> "请选择事由"
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(error = error, amountInvalid = cents == null || cents <= 0) }
            return
        }

        val occasion = when {
            s.domain == Domain.LOAN -> null
            s.occasion == CUSTOM_OCCASION -> s.customOccasion.trim().ifEmpty { "未分类" }
            else -> s.occasion
        }

        viewModelScope.launch {
            var notice: String? = null
            val savedId = store.save(
                Entry(
                    id = s.editingId,
                    kind = kind!!,
                    person = person,
                    amountCents = cents!!,
                    occasion = occasion,
                    occurredAt = s.occurredAt,
                    dueDate = if (s.domain == Domain.LOAN) s.dueDate else null,
                    note = s.note.trim().ifEmpty { null },
                    images = s.images,
                    createdAt = s.createdAt,
                )
            )
            // 编辑时被移除的旧凭证：回收文件
            if (s.editingId != 0L) {
                val removed = s.originalImages - s.images.toSet()
                if (removed.isNotEmpty()) imageStore.deleteFiles(removed)
            }
            // 新凭证图片落盘后回写路径；失败张数显式提示
            if (s.pendingUris.isNotEmpty()) {
                val outcome = imageStore.importImages(savedId, s.pendingUris)
                if (outcome.imported.isNotEmpty()) {
                    store.save(
                        Entry(
                            id = savedId,
                            kind = kind,
                            person = person,
                            amountCents = cents,
                            occasion = occasion,
                            occurredAt = s.occurredAt,
                            dueDate = if (s.domain == Domain.LOAN) s.dueDate else null,
                            note = s.note.trim().ifEmpty { null },
                            images = s.images + outcome.imported,
                            createdAt = s.createdAt,
                        )
                    )
                }
                if (outcome.failed > 0) notice = "${outcome.failed} 张凭证导入失败"
            }
            // 自定义事由自动入库，下次可直接选
            runCatching { occasion?.let { occasionStore.ensureExists(it) } }
            _state.value = FormState(
                allPersons = _state.value.allPersons,
                occasions = _state.value.occasions,
            )
            _saved.emit(notice)
        }
    }

    companion object {
        const val CUSTOM_OCCASION = "__custom__"
        val OCCASION_PRESETS = listOf("结婚", "满月", "乔迁", "寿宴", "升学", "白事", "压岁", "节日")
    }
}
