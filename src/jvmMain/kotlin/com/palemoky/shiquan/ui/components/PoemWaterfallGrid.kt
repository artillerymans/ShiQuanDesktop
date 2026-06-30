package com.palemoky.shiquan.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.palemoky.shiquan.data.api.PoemDto

/** 诗词瀑布流网格 — 双列 + 滚动到底自动加载 */
@Composable
fun PoemWaterfallGrid(
    poems: List<PoemDto>,
    hasMore: Boolean,
    loading: Boolean,
    onLoadMore: () -> Unit,
    onPoemClick: (PoemDto) -> Unit,
    modifier: Modifier = Modifier,
) {
    var triggeredLoad by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        items(poems, key = { it.id }) { poem ->
            PoemCard(poem, onOpenDetail = { onPoemClick(poem) })
        }
        if (loading) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                LoadingBox(Modifier.height(120.dp))
            }
        }
        if (!loading && hasMore && poems.isNotEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                LaunchedEffect(Unit) {
                    if (!triggeredLoad) { triggeredLoad = true; onLoadMore() }
                }
                Box(Modifier.fillMaxWidth().height(1.dp))
            }
        }
        if (!hasMore && poems.isNotEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                    Text("— 已展示全部 —", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}
