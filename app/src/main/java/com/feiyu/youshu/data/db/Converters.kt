package com.feiyu.youshu.data.db

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

class Converters {

    private val json = Json { ignoreUnknownKeys = true }

    // 时间一律存 ISO-8601 字符串：定宽格式保证字典序 == 时间序，ORDER BY 直接可用
    @TypeConverter
    fun localDateTimeToString(v: LocalDateTime?): String? = v?.toString()

    @TypeConverter
    fun stringToLocalDateTime(s: String?): LocalDateTime? = s?.let(LocalDateTime::parse)

    @TypeConverter
    fun localDateToString(v: LocalDate?): String? = v?.toString()

    @TypeConverter
    fun stringToLocalDate(s: String?): LocalDate? = s?.let(LocalDate::parse)

    @TypeConverter
    fun instantToString(v: Instant?): String? = v?.toString()

    @TypeConverter
    fun stringToInstant(s: String?): Instant? = s?.let(Instant::parse)

    // 凭证图片路径列表：JSON 一列存完，图片只出现在详情视图、永不参与查询
    @TypeConverter
    fun imagesToJson(v: List<String>): String = json.encodeToString(v)

    @TypeConverter
    fun jsonToImages(s: String): List<String> = json.decodeFromString(s)
}
