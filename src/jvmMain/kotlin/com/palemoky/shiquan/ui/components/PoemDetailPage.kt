package com.palemoky.shiquan.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.palemoky.shiquan.data.api.PoemDto

/** 诗词详情落地页 — 大字体沉浸式阅读，鼠标可自由选中文本复制 */
@Composable
fun PoemDetailPage(
    poem: PoemDto,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 80.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 顶栏
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "返回") }
            Spacer(Modifier.weight(1f))
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.extraSmall) {
                Text(text = "№ ${poem.id}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }

        Spacer(Modifier.height(32.dp))

        // 可选择区域
        SelectionContainer {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // 标题
                Text(text = poem.title, fontSize = 32.sp, lineHeight = 44.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Serif, color = MaterialTheme.colorScheme.onSurface)

                // 朝代 · 体裁 · 作者
                Row(modifier = Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    poem.dynasty?.let { SuggestionChip(onClick = {}, label = { Text(it.name) }, modifier = Modifier.height(32.dp)) }
                    poem.type?.let { SuggestionChip(onClick = {}, label = { Text(it.name) }, modifier = Modifier.height(32.dp)) }
                    Text(text = poem.author.name, fontSize = 18.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Serif, color = MaterialTheme.colorScheme.secondary)
                }

                Spacer(Modifier.height(48.dp))

                // 正文
                poem.content.forEach { line ->
                    Text(text = line, fontSize = 24.sp, lineHeight = 42.sp, fontWeight = FontWeight.Normal, fontFamily = FontFamily.Serif, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }

        Spacer(Modifier.height(60.dp))
    }
}
