package com.palemoky.shiquan.ui.viewmodel

import com.palemoky.shiquan.data.api.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** UI 全局状态 */
data class AppState(
    val lang: Lang = Lang.Hans,
    val dark: Boolean = false,
    val stats: StatsDto? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

class AppViewModel {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    /** 诗词详情片段缓存（朝代 / 体裁 / 作者列表） */
    private val _dynasties = MutableStateFlow<List<DynastyDto>>(emptyList())
    val dynasties: StateFlow<List<DynastyDto>> = _dynasties.asStateFlow()

    private val _types = MutableStateFlow<List<TypeDto>>(emptyList())
    val types: StateFlow<List<TypeDto>> = _types.asStateFlow()

    private val _authors = MutableStateFlow<List<AuthorDto>>(emptyList())
    val authors: StateFlow<List<AuthorDto>> = _authors.asStateFlow()

    init { loadStats() }

    fun toggleLang() {
        _state.value = _state.value.copy(lang = _state.value.lang.toggle())
        refresh()
    }

    fun toggleDark() = _state.update { copy(dark = !dark) }

    fun loadStats() {
        scope.launch {
            runCatching { PoetryApi.stats(_state.value.lang) }
                .onSuccess { _state.update { copy(stats = it, error = null) } }
                .onFailure { _state.update { copy(error = it.message) } }
        }
    }

    fun loadDynasties() {
        if (_dynasties.value.isNotEmpty()) return
        scope.launch {
            runCatching { PoetryApi.dynasties(_state.value.lang) }
                .onSuccess { _dynasties.value = it }
        }
    }

    fun loadTypes() {
        if (_types.value.isNotEmpty()) return
        scope.launch {
            runCatching { PoetryApi.types(_state.value.lang) }
                .onSuccess { _types.value = it }
        }
    }

    fun loadAuthors() {
        if (_authors.value.isNotEmpty()) return
        scope.launch {
            runCatching { PoetryApi.allAuthors(_state.value.lang) }
                .onSuccess { _authors.value = it }
        }
    }

    private fun refresh() {
        _dynasties.value = emptyList()
        _types.value = emptyList()
        _authors.value = emptyList()
        loadStats()
        loadDynasties()
        loadTypes()
        loadAuthors()
    }

    /** 子 ViewModel 共享的 scope 与当前 lang */
    fun scope(): CoroutineScope = scope
    fun lang(): Lang = _state.value.lang

    fun setLoading(v: Boolean) = _state.update { copy(loading = v) }
    fun setError(e: String?) = _state.update { copy(error = e) }

    fun dispose() {
        scope.cancel()
        PoetryApi.close()
    }

    private inline fun MutableStateFlow<AppState>.update(block: AppState.() -> AppState) {
        value = value.block()
    }
}
