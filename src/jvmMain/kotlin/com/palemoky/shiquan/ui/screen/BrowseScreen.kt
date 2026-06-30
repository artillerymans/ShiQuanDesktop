package com.palemoky.shiquan.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.palemoky.shiquan.data.api.*
import com.palemoky.shiquan.data.local.LocalPoetryDb
import com.palemoky.shiquan.data.local.PinyinUtil
import com.palemoky.shiquan.ui.components.ErrorBox
import com.palemoky.shiquan.ui.components.LoadingBox
import com.palemoky.shiquan.ui.components.PoemDetailPage
import com.palemoky.shiquan.ui.components.PoemWaterfallGrid
import com.palemoky.shiquan.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

/** 分类浏览页 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(app: AppViewModel) {
    val dynasties by app.dynasties.collectAsState()
    val types by app.types.collectAsState()
    val authors by app.authors.collectAsState()

    var detail by remember { mutableStateOf<CategoryDetail?>(null) }
    var selectedPoem by remember { mutableStateOf<PoemDto?>(null) }

    if (selectedPoem != null) {
        PoemDetailPage(selectedPoem!!, onBack = { selectedPoem = null })
        return
    }

    AnimatedContent(detail, transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) }, label = "browseDetail") { currentDetail ->
        if (currentDetail != null) {
            CategoryPoemList(currentDetail, { detail = null }, app) { selectedPoem = it }
        } else {
            CategoryListPage(dynasties, types, authors, app) { detail = it }
        }
    }
}

data class CategoryDetail(val title: String, val kind: String, val value: String)

@Composable
private fun CategoryListPage(
    dynasties: List<DynastyDto>, types: List<TypeDto>, authors: List<AuthorDto>,
    app: AppViewModel, onSelect: (CategoryDetail) -> Unit,
) {
    app.loadDynasties(); app.loadTypes(); app.loadAuthors()
    Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        CategoryColumn("朝代", dynasties.map { it.name to CategoryDetail(it.name, "dynasty", it.name) }, onSelect, Modifier.weight(1f))
        CategoryColumn("体裁", types.map { it.name to CategoryDetail(it.name, "type", it.name) }, onSelect, Modifier.weight(1f))
        AuthorColumnWithIndex(authors, onSelect, Modifier.weight(1f))
    }
}

@Composable
private fun CategoryColumn(
    title: String, items: List<Pair<String, CategoryDetail>>,
    onSelect: (CategoryDetail) -> Unit, modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxHeight()) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(items) { (label, detail) ->
                Surface(onClick = { onSelect(detail) }, shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Text(label, style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
        }
    }
}

/** 诗人列 — 拼音首字母分组 + 右侧圆形快速定位索引 */
@Composable
private fun AuthorColumnWithIndex(
    authors: List<AuthorDto>, onSelect: (CategoryDetail) -> Unit, modifier: Modifier = Modifier,
) {
    val grouped = remember(authors) {
        authors.map { PinyinUtil.firstLetter(it.name) to it }.sortedBy { it.first }
            .groupBy { it.first }.toSortedMap(compareBy { it })
    }
    val sectionIndices = remember(grouped) {
        val map = mutableMapOf<Char, Int>(); var index = 0
        grouped.forEach { (letter, list) -> map[letter] = index; index += 1 + list.size }; map
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Box(modifier) {
        Column(Modifier.fillMaxHeight()) {
            Text("诗人", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
            LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                grouped.forEach { (letter, list) ->
                    item(key = "header_$letter") {
                        Text(letter.toString(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 4.dp))
                    }
                    items(list, key = { "author_${it.second.id}" }) { (_, author) ->
                        Surface(onClick = { onSelect(CategoryDetail(author.name, "author", author.name)) },
                            shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(author.name, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.width(8.dp))
                                author.dynasty?.let { d -> Text("· ${d.name}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            }
                        }
                    }
                }
            }
        }

        // 右侧圆形快速定位索引
        if (grouped.isNotEmpty()) {
            Column(
                Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(end = 4.dp).width(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                grouped.keys.forEach { letter ->
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { sectionIndices[letter]?.let { idx -> scope.launch { listState.animateScrollToItem(idx) } } },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            letter.toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}

/** 二级：某分类下的诗词列表 — 瀑布流 + 分页 + 自动加载 */
@Composable
private fun CategoryPoemList(
    detail: CategoryDetail, onBack: () -> Unit, app: AppViewModel,
    onPoemClick: (PoemDto) -> Unit,
) {
    var poems by remember { mutableStateOf<List<PoemDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var page by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(false) }
    var total by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    fun loadPage(p: Int) {
        scope.launch {
            if (p == 1) { loading = true; error = null; poems = emptyList() }
            runCatching { LocalPoetryDb.searchByCategory(app.lang(), detail.kind, detail.value, p, 40) }
                .onSuccess { (data, pg) ->
                    total = runCatching { LocalPoetryDb.searchTotal(app.lang(), detail.value) }.getOrDefault(data.size)
                    if (p == 1) poems = data else poems = poems + data
                    page = pg.page; hasMore = pg.hasMore; loading = false
                }
                .onFailure { error = it.message; loading = false }
        }
    }

    LaunchedEffect(detail) { loadPage(1) }

    Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp)) {
        // 标题行
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "返回") }
            Spacer(Modifier.width(8.dp))
            Text(detail.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Text(when (detail.kind) { "dynasty" -> "朝代"; "type" -> "体裁"; "author" -> "诗人"; else -> "" },
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            if (total > 0) Text("共 $total 首", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(16.dp))

        when {
            loading -> LoadingBox(Modifier.fillMaxSize())
            error != null -> ErrorBox(error!!, onBack, Modifier.fillMaxSize())
            poems.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("该分类下暂无诗词", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> PoemWaterfallGrid(
                poems = poems, hasMore = hasMore, loading = loading,
                onLoadMore = { loadPage(page + 1) }, onPoemClick = onPoemClick,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
