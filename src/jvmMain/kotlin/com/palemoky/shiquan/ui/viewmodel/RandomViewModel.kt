package com.palemoky.shiquan.ui.viewmodel

import com.palemoky.shiquan.data.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 随机诗词页状态 */
data class RandomState(
    val poem: PoemDto? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val author: String? = null,
    val dynasty: String? = null,
    val type: String? = null,
)

class RandomViewModel(private val app: AppViewModel) {
    private val _state = MutableStateFlow(RandomState())
    val state: StateFlow<RandomState> = _state.asStateFlow()

    init { fetch() }

    fun fetch() {
        val s = _state.value
        _state.value = s.copy(loading = true, error = null)
        app.scope().launch {
            runCatching { PoetryApi.random(app.lang(), s.author, s.dynasty, s.type) }
                .onSuccess { _state.value = RandomState(it, false, null, s.author, s.dynasty, s.type) }
                .onFailure { _state.value = s.copy(loading = false, error = it.message) }
        }
    }

    fun setFilter(author: String?, dynasty: String?, type: String?) {
        _state.value = _state.value.copy(author = author, dynasty = dynasty, type = type)
        fetch()
    }
}
