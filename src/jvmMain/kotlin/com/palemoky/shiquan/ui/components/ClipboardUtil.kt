package com.palemoky.shiquan.ui.components

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

/** 复制文本到系统剪贴板 */
fun copyToClipboard(text: String) {
    val selection = StringSelection(text)
    Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, null)
}
