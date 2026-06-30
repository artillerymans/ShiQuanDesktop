package com.palemoky.shiquan.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.palemoky.shiquan.data.api.PoemDto
import com.palemoky.shiquan.ui.components.ErrorBox
import com.palemoky.shiquan.ui.components.LoadingBox
import com.palemoky.shiquan.ui.components.PoemCard
import com.palemoky.shiquan.ui.components.PoemDetailPage
import com.palemoky.shiquan.ui.components.SelectableChip
import com.palemoky.shiquan.ui.viewmodel.RandomViewModel

/** 随机诗词页 — 左筛选面板 + 右诗词展示 + 详情页 */
@Composable
fun RandomScreen(vm: RandomViewModel) {
    val state by vm.state.collectAsState()
    var selectedPoem by remember { mutableStateOf<PoemDto?>(null) }

    // 详情页优先
    if (selectedPoem != null) {
        PoemDetailPage(selectedPoem!!, onBack = { selectedPoem = null })
        return
    }

    Row(Modifier.fillMaxSize()) {
        // ── 左侧：筛选面板 ──
        Column(Modifier.width(260.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp)) {
            Text("筛选条件", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            FilterGroup("朝代", listOf("先秦","两汉","魏晋","南北朝","隋","唐","五代","宋","元","清"), state.dynasty,
                { d -> val s = vm.state.value; vm.setFilter(s.author, d, s.type) })
            Spacer(Modifier.height(20.dp))
            FilterGroup("体裁", listOf("唐诗","宋词","元曲","诗经","楚辞","乐府诗","五言绝句","七言绝句","五言律诗","七言律诗","五代词","论语","四书五经"), state.type,
                { t -> val s = vm.state.value; vm.setFilter(s.author, s.dynasty, t) })
        }

        // ── 右侧：诗词展示 ──
        Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedContent(Triple(state.loading, state.error, state.poem),
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) }, label = "poemTransition") { (loading, error, poem) ->
                when {
                    loading -> LoadingBox(Modifier.fillMaxWidth().height(400.dp))
                    error != null -> ErrorBox(error, vm::fetch, Modifier.fillMaxWidth().height(400.dp))
                    poem != null -> PoemCard(poem, showId = true, onOpenDetail = { selectedPoem = poem })
                    else -> {}
                }
            }
            Spacer(Modifier.height(24.dp))
            FilledTonalButton(onClick = vm::fetch) {
                Icon(Icons.Outlined.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp)); Text("换一首")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(title: String, options: List<String>, selected: String?, onSelect: (String?) -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SelectableChip("不限", selected == null, { onSelect(null) })
            options.forEach { opt -> SelectableChip(opt, selected == opt, { onSelect(opt) }) }
        }
    }
}
