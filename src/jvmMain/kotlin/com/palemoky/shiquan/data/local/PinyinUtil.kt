package com.palemoky.shiquan.data.local

import net.sourceforge.pinyin4j.PinyinHelper
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType

/** 拼音工具 — 获取汉字/词组的首字母 */
object PinyinUtil {

    private val format = HanyuPinyinOutputFormat().apply {
        caseType = HanyuPinyinCaseType.UPPERCASE
        toneType = HanyuPinyinToneType.WITHOUT_TONE
    }

    /** 获取字符串的拼音首字母，如 "李白" → "L" */
    fun firstLetter(text: String): Char {
        for (ch in text) {
            if (ch in '\u4E00'..'\u9FFF') {
                val pinyin = runCatching {
                    PinyinHelper.toHanyuPinyinStringArray(ch, format)?.firstOrNull()
                }.getOrNull()
                if (!pinyin.isNullOrEmpty()) return pinyin[0].uppercaseChar()
            } else if (ch.isLetter()) {
                return ch.uppercaseChar()
            }
        }
        return '#'
    }

    /** 获取完整拼音，如 "李白" → "LIBAI" */
    fun fullPinyin(text: String): String {
        return text.map { ch ->
            if (ch in '\u4E00'..'\u9FFF') {
                runCatching { PinyinHelper.toHanyuPinyinStringArray(ch, format)?.firstOrNull() }
                    .getOrNull() ?: ch.toString()
            } else ch.toString()
        }.joinToString("")
    }
}
