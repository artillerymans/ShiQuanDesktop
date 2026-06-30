package com.palemoky.shiquan.ui.viewmodel

import com.palemoky.shiquan.data.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 搜索页状态 */
data class SearchState(
    val query: String = "",
    val results: List<PoemDto> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val totalResults: Int = 0,  // 总匹配数（本地 DB 可知）
    val isLocal: Boolean = false, // 数据来源是否为本地
)

class SearchViewModel(private val app: AppViewModel) {
    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()

    fun updateQuery(q: String) = _state.update { copy(query = q) }

    fun search() {
        val q = _state.value.query.trim()
        if (q.isEmpty()) {
            _state.update { copy(error = "请输入关键词", results = emptyList(), hasMore = false, totalResults = 0) }
            return
        }
        _state.update { copy(loading = true, error = null, page = 1, totalResults = 0, isLocal = false) }
        app.scope().launch {
            runCatching { PoetryApi.search(app.lang(), q, page = 1) }
                .onSuccess { (data, pg) ->
                    val local = com.palemoky.shiquan.data.local.LocalPoetryDb.isAvailable
                    val total = if (local) {
                        // 本地查询：估算总数 = 当前已加载 + (hasMore ? 未知 : 0)
                        // 首页直接用 data.size 作为下限，hasMore 表示还有更多
                        data.size
                    } else data.size
                    _state.update {
                        copy(results = data, loading = false, hasMore = pg.hasMore, page = pg.page,
                            totalResults = total, isLocal = local && data.isNotEmpty())
                    }
                    // 本地查询时，获取精确总数
                    if (local && data.isNotEmpty()) {
                        runCatching { LocalPoetryDb.searchTotal(app.lang(), q) }
                            .onSuccess { t -> _state.update { copy(totalResults = t) } }
                    }
                }
                .onFailure { _state.update { copy(loading = false, error = it.message) } }
        }
    }

    fun next() {
        if (!_state.value.hasMore) return
        val q = _state.value.query.trim()
        val nextPage = _state.value.page + 1
        _state.update { copy(loading = true) }
        app.scope().launch {
            runCatching { PoetryApi.search(app.lang(), q, page = nextPage) }
                .onSuccess { (data, pg) ->
                    _state.update {
                        copy(
                            results = results + data,
                            loading = false,
                            hasMore = pg.hasMore,
                            page = pg.page,
                        )
                    }
                }
                .onFailure { _state.update { copy(loading = false, error = it.message) } }
        }
    }

    private inline fun MutableStateFlow<SearchState>.update(block: SearchState.() -> SearchState) {
        value = value.block()
    }
}

// 避免循环引用，直接用 LocalPoetryDb
private val LocalPoetryDb = com.palemoky.shiquan.data.local.LocalPoetryDb
