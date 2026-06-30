package com.palemoky.shiquan.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.palemoky.shiquan.data.api.PoemDto

/** 诗词卡片 — 鼠标可拖选文本复制 + 右上角展开详情按钮 */
@Composable
fun PoemCard(
    poem: PoemDto,
    modifier: Modifier = Modifier,
    showId: Boolean = false,
    onOpenDetail: (() -> Unit)? = null,
) {
    ElevatedCard(
        modifier = modifier.widthIn(max = 640.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            // 可拖选文本区域（先渲染，在下层）
            SelectionContainer {
                Column(
                    modifier = Modifier.padding(horizontal = 40.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = poem.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        poem.dynasty?.let { dynasty ->
                            SuggestionChip(onClick = {}, label = { Text(dynasty.name, style = MaterialTheme.typography.labelSmall) }, modifier = Modifier.height(28.dp))
                        }
                        poem.type?.let { type ->
                            SuggestionChip(onClick = {}, label = { Text(type.name, style = MaterialTheme.typography.labelSmall) }, modifier = Modifier.height(28.dp))
                        }
                        Text(text = poem.author.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.secondary)
                    }

                    Spacer(Modifier.height(24.dp))

                    poem.content.forEach { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 1.dp),
                        )
                    }

                    if (showId) {
                        Spacer(Modifier.height(20.dp))
                        Surface(modifier = Modifier.align(Alignment.End), color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.extraSmall) {
                            Text(text = "№ ${poem.id}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                }
            }

            // 右上角展开详情按钮（后渲染，在上层，可接收点击）
            if (onOpenDetail != null) {
                IconButton(
                    onClick = onOpenDetail,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(28.dp),
                ) {
                    Icon(
                        Icons.Outlined.OpenInFull,
                        contentDescription = "查看详情",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
    }
}
