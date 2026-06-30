package com.palemoky.shiquan.data.api

import com.palemoky.shiquan.data.local.LocalPoetryDb

/** 统一数据访问 — 纯本地 SQLite，无 HTTP 请求 */
object PoetryApi {

    class ApiException(val code: String, message: String) : Exception(message)

    // ── 随机诗词 ──

    suspend fun random(
        lang: Lang,
        author: String? = null,
        dynasty: String? = null,
        type: String? = null,
    ): PoemDto {
        val result = when {
            author != null -> LocalPoetryDb.randomByAuthor(lang, author)
            dynasty != null -> LocalPoetryDb.randomByDynasty(lang, dynasty)
            type != null -> LocalPoetryDb.randomByType(lang, type)
            else -> LocalPoetryDb.random(lang)
        }
        return result ?: throw ApiException("NO_DATA", "无数据返回")
    }

    // ── 全文搜索（不限字数，1 字即可查） ──

    suspend fun search(
        lang: Lang,
        query: String,
        page: Int = 1,
        pageSize: Int = 40,
    ): Pair<List<PoemDto>, Pagination> {
        if (query.isEmpty()) return emptyList<PoemDto>() to Pagination(page, pageSize, false)
        return LocalPoetryDb.search(lang, query, page, pageSize)
    }

    // ── 诗人列表 ──

    suspend fun authors(lang: Lang, page: Int = 1, pageSize: Int = 50): Pair<List<AuthorDto>, Pagination> {
        return LocalPoetryDb.authors(lang, page, pageSize)
    }

    suspend fun allAuthors(lang: Lang): List<AuthorDto> {
        return LocalPoetryDb.allAuthors(lang)
    }

    // ── 朝代 / 体裁 / 统计 ──

    suspend fun dynasties(lang: Lang): List<DynastyDto> {
        return LocalPoetryDb.dynasties(lang)
    }

    suspend fun types(lang: Lang): List<TypeDto> {
        return LocalPoetryDb.types(lang)
    }

    suspend fun stats(lang: Lang): StatsDto {
        return LocalPoetryDb.stats(lang) ?: StatsDto(0, 0, 0, 0)
    }

    fun close() {
        LocalPoetryDb.close()
    }
}
