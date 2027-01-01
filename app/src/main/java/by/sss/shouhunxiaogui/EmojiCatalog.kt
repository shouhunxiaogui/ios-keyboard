package by.sss.shouhunxiaogui

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale

internal data class EmojiEntry(
    val group: Int,
    val value: String,
    val searchText: String,
    val variants: List<String>
)

internal object EmojiCatalog {
    @Volatile
    private var cache: List<EmojiEntry>? = null

    fun load(context: Context): List<EmojiEntry> {
        cache?.let { return it }
        synchronized(this) {
            cache?.let { return it }
            val list = ArrayList<EmojiEntry>()
            runCatching {
                BufferedReader(InputStreamReader(context.applicationContext.assets.open("emoji.tsv"), Charsets.UTF_8)).useLines { lines ->
                    lines.forEach { line ->
                        val fields = line.split('\t')
                        if (fields.size >= 3) {
                            val group = fields[0].toIntOrNull() ?: 0
                            val value = fields[1]
                            val text = fields[2].lowercase(Locale.ROOT)
                            val variants = fields.getOrNull(3).orEmpty().split(' ').filter { it.isNotEmpty() }
                            if (group > 0 && value.isNotEmpty()) list += EmojiEntry(group, value, text, variants)
                        }
                    }
                }
            }
            cache = list.distinctBy { it.value }
            return cache.orEmpty()
        }
    }

    fun search(entries: List<EmojiEntry>, query: String, group: Int): List<EmojiEntry> {
        val q = query.trim().lowercase(Locale.ROOT)
        return entries.asSequence()
            .filter { group == 0 || it.group == group }
            .filter { q.isEmpty() || it.searchText.contains(q) || categoryAlias(q, it.value) }
            .toList()
    }

    private fun categoryAlias(query: String, value: String): Boolean {
        return when (query) {
            "笑", "开心", "快乐" -> value in setOf("😀", "😃", "😄", "😁", "😆", "😂", "🤣", "😊", "🙂")
            "爱", "喜欢" -> value in setOf("❤️", "😍", "🥰", "😘", "💕", "💖", "💗", "💘")
            "哭", "难过" -> value in setOf("😢", "😭", "🥺", "😞", "😔")
            "手", "动作" -> value in setOf("👍", "👎", "👏", "🙏", "👌", "✌️", "🤝", "👋")
            "动物" -> value in setOf("🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼")
            "食物" -> value in setOf("🍎", "🍕", "🍔", "🍜", "🍩", "☕", "🍣")
            else -> false
        }
    }
}