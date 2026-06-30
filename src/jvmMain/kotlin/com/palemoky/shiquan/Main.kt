package com.palemoky.shiquan

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.palemoky.shiquan.data.local.LocalPoetryDb
import com.palemoky.shiquan.ui.screen.BrowseScreen
import com.palemoky.shiquan.ui.screen.RandomScreen
import com.palemoky.shiquan.ui.screen.SearchScreen
import com.palemoky.shiquan.ui.theme.ShiQuanTheme
import com.palemoky.shiquan.ui.viewmodel.AppViewModel
import com.palemoky.shiquan.ui.viewmodel.RandomViewModel
import com.palemoky.shiquan.ui.viewmodel.SearchViewModel
import java.awt.Dimension

/** 侧边栏导航项 */
enum class NavTab(
    val title: String,
    val icon: ImageVector,
) {
    RANDOM("随机", Icons.Outlined.Casino),
    SEARCH("搜索", Icons.Outlined.Search),
    BROWSE("分类", Icons.Outlined.Book),
}

@OptIn(ExperimentalMaterial3Api::class)
fun main() = application {
    // 初始化本地数据库
    LocalPoetryDb.init()

    val app = remember { AppViewModel() }
    val randomVm = remember { RandomViewModel(app) }
    val searchVm = remember { SearchViewModel(app) }
    val state by app.state.collectAsState()

    var tab by remember { mutableStateOf(NavTab.RANDOM) }

    // 窗口居中
    val windowState = rememberWindowState(width = 1100.dp, height = 760.dp)

    Window(
        onCloseRequest = { app.dispose(); exitApplication() },
        title = "诗泉",
        state = windowState,
    ) {
        // 启动后居中
        LaunchedEffect(Unit) {
            val screen = java.awt.Toolkit.getDefaultToolkit().screenSize
            val x = (screen.width - 1100) / 2
            val y = (screen.height - 760) / 2
            window.location = java.awt.Point(x, y)
        }
        window.minimumSize = Dimension(820, 600)

        ShiQuanTheme(useDark = state.dark) {
            Row(Modifier.fillMaxSize()) {
                // ── 左侧：导航侧边栏 ──
                NavigationSidebar(
                    selectedTab = tab,
                    onTabSelect = { tab = it },
                    stats = state.stats,
                    lang = state.lang,
                    dark = state.dark,
                    onToggleLang = app::toggleLang,
                    onToggleDark = app::toggleDark,
                )

                // ── 右侧：主内容区 ──
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
                    label = "pageTransition",
                ) { currentTab ->
                    when (currentTab) {
                        NavTab.RANDOM -> RandomScreen(randomVm)
                        NavTab.SEARCH -> SearchScreen(searchVm)
                        NavTab.BROWSE -> BrowseScreen(app)
                    }
                }
            }
        }
    }
}

/** 侧边栏 — 品牌标识 + 导航项 + 底部工具 */
@Composable
private fun NavigationSidebar(
    selectedTab: NavTab,
    onTabSelect: (NavTab) -> Unit,
    stats: com.palemoky.shiquan.data.api.StatsDto?,
    lang: com.palemoky.shiquan.data.api.Lang,
    dark: Boolean,
    onToggleLang: () -> Unit,
    onToggleDark: () -> Unit,
) {
    Surface(
        modifier = Modifier.width(220.dp).fillMaxHeight(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp,
    ) {
        Column(Modifier.fillMaxHeight()) {
            // 品牌区
            Column(
                Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            ) {
                Text(
                    "诗泉",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "素履往，独行愿",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 导航项
            Column(Modifier.padding(vertical = 8.dp)) {
                NavTab.entries.forEach { t ->
                    val selected = selectedTab == t
                    NavigationItem(
                        icon = t.icon,
                        label = t.title,
                        selected = selected,
                        onClick = { onTabSelect(t) },
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 底部：统计 + 工具
            Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                // 收录统计
                stats?.let { s ->
                    Text(
                        "诗 ${s.poems}　人 ${s.authors}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "代 ${s.dynasties}　体 ${s.types}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // 简繁 + 主题切换
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalButton(
                        onClick = onToggleLang,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(lang.label, style = MaterialTheme.typography.labelLarge)
                    }
                    IconButton(onClick = onToggleDark) {
                        Icon(
                            if (dark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (dark) "亮色" else "暗色",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

/** 单个导航项 — 选中时背景填充 + 图标高亮 */
@Composable
private fun NavigationItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor,
        )
    }
}
