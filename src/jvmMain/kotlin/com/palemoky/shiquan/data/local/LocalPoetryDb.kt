package com.palemoky.shiquan.data.local

import com.palemoky.shiquan.data.api.*
import kotlinx.serialization.json.Json
import java.sql.Connection
import java.sql.DriverManager

/**
 * 本地 SQLite 数据库访问层。
 * 首次启动时从 classpath 复制 poetry.db 到用户数据目录，后续直接读取。
 */
object LocalPoetryDb {

    private var connection: Connection? = null

    /** 初始化：查找 poetry.db 并复制到用户数据目录，打开连接 */
    fun init() {
        val dbDir = java.io.File(System.getProperty("user.home"), ".shiquan")
        dbDir.mkdirs()
        val dbFile = java.io.File(dbDir, "poetry.db")

        // 若用户目录已有有效 DB，直接使用
        if (dbFile.exists() && dbFile.length() > 1_000_000) {
            openConnection(dbFile)
            return
        }

        // 查找源 DB 文件（多路径）
        val sourceDb = findSourceDb()
        if (sourceDb != null) {
            // 复制到用户数据目录
            sourceDb.inputStream().use { input ->
                dbFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            openConnection(dbFile)
            return
        }

        // 尝试从 classpath 复制（适用于打包在 JAR 内的小 DB）
        val resource = Thread.currentThread().contextClassLoader.getResourceAsStream("database/poetry.db")
        if (resource != null) {
            resource.use { input ->
                dbFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            openConnection(dbFile)
        }
        // 都找不到 → isAvailable = false，纯本地模式无数据
    }

    /** 多路径查找源 DB 文件 */
    private fun findSourceDb(): java.io.File? {
        val candidates = mutableListOf<java.io.File>()

        // 1. 当前工作目录 / database 子目录
        candidates.add(java.io.File("database/poetry.db"))
        candidates.add(java.io.File("poetry.db"))

        // 2. JAR 所在目录（打包分发时 DB 放在应用旁边）
        val jarPath = LocalPoetryDb::class.java.protectionDomain.codeSource?.location?.toURI()?.let {
            java.io.File(it).parentFile
        }
        if (jarPath != null) {
            candidates.add(java.io.File(jarPath, "database/poetry.db"))
            candidates.add(java.io.File(jarPath, "poetry.db"))
            candidates.add(java.io.File(jarPath.parentFile, "database/poetry.db"))
        }

        // 3. 项目根目录（开发模式）
        val projectDir = System.getProperty("user.dir")
        candidates.add(java.io.File(projectDir, "database/poetry.db"))
        candidates.add(java.io.File(projectDir, "poetry.db"))

        return candidates.firstOrNull { it.exists() && it.length() > 1_000_000 }
    }

    private fun openConnection(dbFile: java.io.File) {
        connection = DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}")
    }

    val isAvailable: Boolean get() = connection != null

    fun close() {
        connection?.close()
        connection = null
    }

    // ── 查询方法 ──

    fun random(lang: Lang): PoemDto? {
        val conn = connection ?: return null
        val table = poemsTable(lang)
        val sql = """
            SELECT p.id, p.title, p.content, a.id, a.name, d.id, d.name, t.id, t.name
            FROM $table p
            JOIN ${authorsTable(lang)} a ON p.author_id = a.id
            LEFT JOIN ${dynastiesTable(lang)} d ON p.dynasty_id = d.id
            LEFT JOIN ${typesTable(lang)} t ON p.type_id = t.id
            ORDER BY RANDOM() LIMIT 1
        """.trimIndent()
        return conn.prepareStatement(sql).executeQuery().use { rs ->
            if (rs.next()) rs.toPoemDto() else null
        }
    }

    fun randomByDynasty(lang: Lang, dynasty: String): PoemDto? {
        val conn = connection ?: return null
        val table = poemsTable(lang)
        val sql = """
            SELECT p.id, p.title, p.content, a.id, a.name, d.id, d.name, t.id, t.name
            FROM $table p
            JOIN ${authorsTable(lang)} a ON p.author_id = a.id
            LEFT JOIN ${dynastiesTable(lang)} d ON p.dynasty_id = d.id
            LEFT JOIN ${typesTable(lang)} t ON p.type_id = t.id
            WHERE d.name = ?
            ORDER BY RANDOM() LIMIT 1
        """.trimIndent()
        return conn.prepareStatement(sql).apply { setString(1, dynasty) }
            .executeQuery().use { rs -> if (rs.next()) rs.toPoemDto() else null }
    }

    fun randomByType(lang: Lang, type: String): PoemDto? {
        val conn = connection ?: return null
        val table = poemsTable(lang)
        val sql = """
            SELECT p.id, p.title, p.content, a.id, a.name, d.id, d.name, t.id, t.name
            FROM $table p
            JOIN ${authorsTable(lang)} a ON p.author_id = a.id
            LEFT JOIN ${dynastiesTable(lang)} d ON p.dynasty_id = d.id
            LEFT JOIN ${typesTable(lang)} t ON p.type_id = t.id
            WHERE t.name = ?
            ORDER BY RANDOM() LIMIT 1
        """.trimIndent()
        return conn.prepareStatement(sql).apply { setString(1, type) }
            .executeQuery().use { rs -> if (rs.next()) rs.toPoemDto() else null }
    }

    fun randomByAuthor(lang: Lang, author: String): PoemDto? {
        val conn = connection ?: return null
        val table = poemsTable(lang)
        val sql = """
            SELECT p.id, p.title, p.content, a.id, a.name, d.id, d.name, t.id, t.name
            FROM $table p
            JOIN ${authorsTable(lang)} a ON p.author_id = a.id
            LEFT JOIN ${dynastiesTable(lang)} d ON p.dynasty_id = d.id
            LEFT JOIN ${typesTable(lang)} t ON p.type_id = t.id
            WHERE a.name = ?
            ORDER BY RANDOM() LIMIT 1
        """.trimIndent()
        return conn.prepareStatement(sql).apply { setString(1, author) }
            .executeQuery().use { rs -> if (rs.next()) rs.toPoemDto() else null }
    }

    fun search(lang: Lang, query: String, page: Int, pageSize: Int): Pair<List<PoemDto>, Pagination> {
        val conn = connection ?: return emptyList<PoemDto>() to Pagination(page, pageSize, false)
        val table = poemsTable(lang)
        val offset = (page - 1) * pageSize
        val like = "%$query%"
        val sql = """
            SELECT p.id, p.title, p.content, a.id, a.name, d.id, d.name, t.id, t.name
            FROM $table p
            JOIN ${authorsTable(lang)} a ON p.author_id = a.id
            LEFT JOIN ${dynastiesTable(lang)} d ON p.dynasty_id = d.id
            LEFT JOIN ${typesTable(lang)} t ON p.type_id = t.id
            WHERE p.title LIKE ? OR p.content LIKE ? OR a.name LIKE ?
            ORDER BY p.id LIMIT ? OFFSET ?
        """.trimIndent()
        val results = conn.prepareStatement(sql).apply {
            setString(1, like); setString(2, like); setString(3, like)
            setInt(4, pageSize); setInt(5, offset)
        }.executeQuery().use { rs -> rs.mapAll { it.toPoemDto() } }

        val countSql = "SELECT COUNT(*) FROM $table p JOIN ${authorsTable(lang)} a ON p.author_id = a.id WHERE p.title LIKE ? OR p.content LIKE ? OR a.name LIKE ?"
        val total = conn.prepareStatement(countSql).apply {
            setString(1, like); setString(2, like); setString(3, like)
        }.executeQuery().use { rs -> if (rs.next()) rs.getInt(1) else 0 }

        val hasMore = offset + pageSize < total
        return results to Pagination(page, pageSize, hasMore)
    }

    /** 获取搜索匹配总数 */
    fun searchTotal(lang: Lang, query: String): Int {
        val conn = connection ?: return 0
        val table = poemsTable(lang)
        val like = "%$query%"
        val sql = "SELECT COUNT(*) FROM $table p JOIN ${authorsTable(lang)} a ON p.author_id = a.id WHERE p.title LIKE ? OR p.content LIKE ? OR a.name LIKE ?"
        return conn.prepareStatement(sql).apply {
            setString(1, like); setString(2, like); setString(3, like)
        }.executeQuery().use { rs -> if (rs.next()) rs.getInt(1) else 0 }
    }

    /** 按分类查询诗词（朝代/体裁/作者），支持分页 */
    fun searchByCategory(lang: Lang, kind: String, value: String, page: Int, pageSize: Int): Pair<List<PoemDto>, Pagination> {
        val conn = connection ?: return emptyList<PoemDto>() to Pagination(page, pageSize, false)
        val table = poemsTable(lang)
        val offset = (page - 1) * pageSize
        val whereCol = when (kind) {
            "dynasty" -> "d.name"
            "type" -> "t.name"
            "author" -> "a.name"
            else -> return emptyList<PoemDto>() to Pagination(page, pageSize, false)
        }
        val sql = """
            SELECT p.id, p.title, p.content, a.id, a.name, d.id, d.name, t.id, t.name
            FROM $table p
            JOIN ${authorsTable(lang)} a ON p.author_id = a.id
            LEFT JOIN ${dynastiesTable(lang)} d ON p.dynasty_id = d.id
            LEFT JOIN ${typesTable(lang)} t ON p.type_id = t.id
            WHERE $whereCol = ?
            ORDER BY p.id LIMIT ? OFFSET ?
        """.trimIndent()
        val results = conn.prepareStatement(sql).apply {
            setString(1, value); setInt(2, pageSize); setInt(3, offset)
        }.executeQuery().use { rs -> rs.mapAll { it.toPoemDto() } }

        val countSql = "SELECT COUNT(*) FROM $table p JOIN ${authorsTable(lang)} a ON p.author_id = a.id LEFT JOIN ${dynastiesTable(lang)} d ON p.dynasty_id = d.id LEFT JOIN ${typesTable(lang)} t ON p.type_id = t.id WHERE $whereCol = ?"
        val total = conn.prepareStatement(countSql).apply { setString(1, value) }
            .executeQuery().use { rs -> if (rs.next()) rs.getInt(1) else 0 }

        return results to Pagination(page, pageSize, offset + pageSize < total)
    }

    fun authors(lang: Lang, page: Int, pageSize: Int): Pair<List<AuthorDto>, Pagination> {
        val conn = connection ?: return emptyList<AuthorDto>() to Pagination(page, pageSize, false)
        val table = authorsTable(lang)
        val offset = (page - 1) * pageSize
        val sql = "SELECT a.id, a.name, a.description, d.id, d.name FROM $table a LEFT JOIN ${dynastiesTable(lang)} d ON a.dynasty_id = d.id ORDER BY a.id LIMIT ? OFFSET ?"
        val results = conn.prepareStatement(sql).apply { setInt(1, pageSize); setInt(2, offset) }
            .executeQuery().use { rs ->
                rs.mapAll {
                    AuthorDto(
                        id = it.getLong(1), name = it.getString(2), description = it.getString(3),
                        dynasty = if (it.getLong(4) > 0) DynastyRef(it.getLong(4), it.getString(5)) else null
                    )
                }
            }
        val total = conn.prepareStatement("SELECT COUNT(*) FROM $table").executeQuery().use { rs -> if (rs.next()) rs.getInt(1) else 0 }
        return results to Pagination(page, pageSize, offset + pageSize < total)
    }

    fun allAuthors(lang: Lang): List<AuthorDto> {
        val conn = connection ?: return emptyList()
        val table = authorsTable(lang)
        val sql = "SELECT a.id, a.name, a.description, d.id, d.name FROM $table a LEFT JOIN ${dynastiesTable(lang)} d ON a.dynasty_id = d.id ORDER BY a.name"
        return conn.prepareStatement(sql).executeQuery().use { rs ->
            rs.mapAll {
                AuthorDto(
                    id = it.getLong(1), name = it.getString(2), description = it.getString(3),
                    dynasty = if (it.getLong(4) > 0) DynastyRef(it.getLong(4), it.getString(5)) else null
                )
            }
        }
    }

    fun dynasties(lang: Lang): List<DynastyDto> {
        val conn = connection ?: return emptyList()
        val sql = "SELECT id, name, name_en, start_year, end_year FROM ${dynastiesTable(lang)} ORDER BY id"
        return conn.prepareStatement(sql).executeQuery().use { rs ->
            rs.mapAll { DynastyDto(it.getLong(1), it.getString(2), it.getString(3), it.getObject(4)?.toString()?.toIntOrNull(), it.getObject(5)?.toString()?.toIntOrNull()) }
        }
    }

    fun types(lang: Lang): List<TypeDto> {
        val conn = connection ?: return emptyList()
        val sql = "SELECT id, name, category, lines, chars_per_line, description FROM ${typesTable(lang)} ORDER BY id"
        return conn.prepareStatement(sql).executeQuery().use { rs ->
            rs.mapAll { TypeDto(it.getLong(1), it.getString(2), it.getString(3), it.getObject(4)?.toString()?.toIntOrNull(), it.getObject(5)?.toString()?.toIntOrNull(), it.getString(6)) }
        }
    }

    fun stats(lang: Lang): StatsDto? {
        val conn = connection ?: return null
        val poems = conn.prepareStatement("SELECT COUNT(*) FROM ${poemsTable(lang)}").executeQuery().use { rs -> if (rs.next()) rs.getLong(1) else 0L }
        val authors = conn.prepareStatement("SELECT COUNT(*) FROM ${authorsTable(lang)}").executeQuery().use { rs -> if (rs.next()) rs.getLong(1) else 0L }
        val dynasties = conn.prepareStatement("SELECT COUNT(*) FROM ${dynastiesTable(lang)}").executeQuery().use { rs -> if (rs.next()) rs.getLong(1) else 0L }
        val types = conn.prepareStatement("SELECT COUNT(*) FROM ${typesTable(lang)}").executeQuery().use { rs -> if (rs.next()) rs.getLong(1) else 0L }
        return StatsDto(poems, authors, dynasties, types)
    }

    // ── 辅助 ──

    private fun poemsTable(lang: Lang) = if (lang == Lang.Hant) "poems_zh_hant" else "poems_zh_hans"
    private fun authorsTable(lang: Lang) = if (lang == Lang.Hant) "authors_zh_hant" else "authors_zh_hans"
    private fun dynastiesTable(lang: Lang) = if (lang == Lang.Hant) "dynasties_zh_hant" else "dynasties_zh_hans"
    private fun typesTable(lang: Lang) = if (lang == Lang.Hant) "poetry_types_zh_hant" else "poetry_types_zh_hans"

    private fun java.sql.ResultSet.toPoemDto(): PoemDto {
        val contentStr = getString(3)
        val contentLines = try {
            Json { ignoreUnknownKeys = true }.decodeFromString<List<String>>(contentStr)
        } catch (_: Exception) {
            contentStr.removeSurrounding("[", "]").split("\",\"").map { it.removeSurrounding("\"", "\"") }
        }
        return PoemDto(
            id = getLong(1), title = getString(2), content = contentLines,
            author = AuthorRef(getLong(4), getString(5)),
            dynasty = if (getLong(6) > 0) DynastyRef(getLong(6), getString(7)) else null,
            type = if (getLong(8) > 0) TypeRef(getLong(8), getString(9)) else null,
        )
    }

    private inline fun <T> java.sql.ResultSet.mapAll(block: (java.sql.ResultSet) -> T): List<T> {
        val list = mutableListOf<T>()
        while (next()) list.add(block(this))
        return list
    }
}
