package com.palemoky.shiquan.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 中国传统色调 — 作为 M3 ColorScheme 的语义色源。
 * 所有组件通过 MaterialTheme.colorScheme 访问，不直接引用此对象。
 */
object InkPalette {
    // ── 品牌色 ──
    val DaiGreen = Color(0xFF3E5447)        // 黛青 — primary
    val DaiGreenLight = Color(0xFF6B8978)   // 黛青浅 — primaryContainer (dark)
    val DaiGreenSurface = Color(0xFFE0E9E4) // 黛青面 — primaryContainer (light)

    // ── 辅助色 ──
    val Zheshi = Color(0xFF8B5E3C)          // 赭石 — secondary
    val ZheshiLight = Color(0xFFB88A6A)     // 赭石浅 — secondaryContainer (dark)
    val ZheshiSurface = Color(0xFFF5EADB)   // 赭石面 — secondaryContainer (light)

    // ── 强调色 ──
    val Cinnabar = Color(0xFFB33A28)        // 朱砂 — tertiary / error
    val CinnabarLight = Color(0xFFD4644F)   // 朱砂浅 — tertiaryContainer (dark)
    val CinnabarSurface = Color(0xFFF8DAD4) // 朱砂面 — tertiaryContainer (light)

    // ── 中性色 ──
    val RicePaper = Color(0xFFFDF8EF)       // 米白宣纸 — background (light)
    val RicePaperDark = Color(0xFF1C1B17)   // 深墨 — background (dark)
    val Ink = Color(0xFF1C1B17)             // 墨黑 — onBackground (light)
    val InkOnDark = Color(0xFFE6E1D6)       // 墨上白 — onBackground (dark)
    val MutedLight = Color(0xFF49454F)      // 次要文字 (light)
    val MutedDark = Color(0xFFCAC4CF)       // 次要文字 (dark)
    val OutlineLight = Color(0xFF79747E)    // 描边 (light)
    val OutlineDark = Color(0xFF938F99)     // 描边 (dark)
    val SurfaceVariantLight = Color(0xFFE7E0DC) // 面变体 (light)
    val SurfaceVariantDark = Color(0xFF2B2926)  // 面变体 (dark)
    val Gold = Color(0xFFC8A961)            // 藤黄 — 仅用于装饰性点缀
}
