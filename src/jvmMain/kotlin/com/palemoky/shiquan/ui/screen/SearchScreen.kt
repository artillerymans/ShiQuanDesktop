package com.palemoky.shiquan.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.unit.dp
import com.palemoky.shiquan.data.api.PoemDto
import com.palemoky.shiquan.ui.components.EmptyBox
import com.palemoky.shiquan.ui.components.ErrorBox
import com.palemoky.shiquan.ui.components.LoadingBox
import com.palemoky.shiquan.ui.components.PoemDetailPage
import com.palemoky.shiquan.ui.components.PoemWaterfallGrid
import com.palemoky.shiquan.ui.viewmodel.SearchViewModel

/** 全文搜索页 — 瀑布流 + 自动加载 + 详情页 */
@Composable
fun SearchScreen(vm: SearchViewModel) {
    val state by vm.state.collectAsState()
    var selectedPoem by remember { mutableStateOf<PoemDto?>(null) }

    // 详情页优先
    if (selectedPoem != null) {
        PoemDetailPage(selectedPoem!!, onBack = { selectedPoem = null })
        return
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp)) {
        // 搜索栏
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = state.query, onValueChange = vm::updateQuery,
                modifier = Modifier.weight(1f).onKeyEvent { if (it.key == Key.Enter) { vm.search(); true } else false },
                placeholder = { Text("输入关键词检索，如「李白」「春风得意」「明月」") },
                singleLine = true, leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "搜索") },
                shape = MaterialTheme.shapes.large,
            )
            FilledTonalButton(onClick = vm::search) {
                Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp)); Text("检索")
            }
        }

        Spacer(Modifier.height(16.dp))

        if (state.error != null && state.results.isEmpty()) { ErrorBox(state.error!!); return }
        if (state.results.isEmpty() && !state.loading) {
            EmptyBox("输入关键词，从 37 万首诗词中检索。\n1 字即可搜索，如「李」「白」「春风」。"); return
        }

        // 统计行
        if (state.results.isNotEmpty() || state.loading) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (state.totalResults > 0) {
                    Text("共 ${state.totalResults} 首诗词", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (state.hasMore) { Spacer(Modifier.width(8.dp)); Text("· 已加载 ${state.results.size} 首", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline) }
                } else {
                    Text("已找到 ${state.results.size} 首诗词", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // 瀑布流 + 自动加载
        PoemWaterfallGrid(
            poems = state.results, hasMore = state.hasMore, loading = state.loading,
            onLoadMore = vm::next, onPoemClick = { selectedPoem = it },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
