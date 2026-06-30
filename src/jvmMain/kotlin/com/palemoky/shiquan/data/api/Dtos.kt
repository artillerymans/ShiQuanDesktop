package com.palemoky.shiquan.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** 简繁语言枚举 */
enum class Lang(val value: String, val label: String) {
    Hans("zh-Hans", "简"),
    Hant("zh-Hant", "繁");

    fun toggle(): Lang = if (this == Hans) Hant else Hans
}

/** 诗人 */
@Serializable
data class AuthorDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val dynasty: DynastyRef? = null,
)

@Serializable
data class DynastyRef(val id: Long, val name: String)

@Serializable
data class TypeRef(val id: Long, val name: String)

/** 朝代 */
@Serializable
data class DynastyDto(
    val id: Long,
    val name: String,
    @SerialName("name_en") val nameEn: String? = null,
    @SerialName("start_year") val startYear: Int? = null,
    @SerialName("end_year") val endYear: Int? = null,
)

/** 体裁 */
@Serializable
data class TypeDto(
    val id: Long,
    val name: String,
    val category: String? = null,
    val lines: Int? = null,
    @SerialName("chars_per_line") val charsPerLine: Int? = null,
    val description: String? = null,
)

/** 诗词 */
@Serializable
data class PoemDto(
    val id: Long,
    val title: String,
    val content: List<String>,
    val author: AuthorRef,
    val dynasty: DynastyRef? = null,
    val type: TypeRef? = null,
)

@Serializable
data class AuthorRef(val id: Long, val name: String)

/** 统计 */
@Serializable
data class StatsDto(
    val poems: Long,
    val authors: Long,
    val dynasties: Long,
    val types: Long,
)

/** 分页 */
@Serializable
data class Pagination(
    val page: Int,
    @SerialName("pageSize") val pageSize: Int,
    @SerialName("hasMore") val hasMore: Boolean,
)

/** API 信封：成功时填 data，失败时填 error */
@Serializable
data class ApiResponse<T>(
    val data: T? = null,
    val error: ApiError? = null,
    val pagination: Pagination? = null,
    val lang: String? = null,
)

@Serializable
data class ApiError(val code: String, val message: String)

/** 列表响应：data 为列表，pagination 同级 */
@Serializable
data class ApiListResponse<T>(
    val data: List<T> = emptyList(),
    val error: ApiError? = null,
    val pagination: Pagination? = null,
    val lang: String? = null,
)
