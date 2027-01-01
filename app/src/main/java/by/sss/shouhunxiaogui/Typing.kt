package by.sss.shouhunxiaogui

internal class ShiftState {
    var mode = 0
    private var last = -1000L
    fun tap(now: Long): Int {
        mode = when {
            mode == 2 -> 0
            now-last in 1..320 -> 2
            else -> 1-mode
        }
        last = if (mode == 2) -1000L else now
        return mode
    }
    fun reset(capitalize: Boolean = false): Int {
        last = -1000L
        if (mode != 2) mode = if (capitalize) 1 else 0
        return mode
    }
}

internal object Typing {
    private val fixes = "teh:the adn:and taht:that thier:their hte:the tehre:there thsi:this tihe:the dont:don't cant:can't wont:won't didnt:didn't doesnt:doesn't isnt:isn't im:I'm ive:I've youre:you're theyre:they're becuase:because recieve:receive wierd:weird adress:address freind:friend whcih:which alot:a_lot plese:please hellp:hello helo:hello helllo:hello wrld:world wrold:world yuo:you yuor:your thnks:thanks tommorow:tomorrow whats:what's hwo:how abotu:about woud:would coud:could goign:going".split(' ').associate { it.substringBefore(':') to it.substringAfter(':').replace('_',' ') }
    private val words = "the to and a of in is you that it for on with this be are my good have I me thanks how what when where hello help here there today tomorrow night morning afternoon happy birthday want time really will can do not about right now yes no love like would think know see soon one two three get got come home work friend family from all was just some thing please make more much also well first back because people world why phone new test text keyboard send message sorry thank great done going fine okay your welcome day later let's could should need I'm I'll I've don't can't don't what's you're we'll we're never always sometimes next after over then before go too any by way who they we she his her him he us very little another take said so has look down call may more today free sure goodnight beautiful best still did around again nice much tonight meeting lunch dinner email name apple app have having had if only keep last long check something tell wait morning week year start coming ready really sorry hope happy laugh dog cat heart smile enjoy just music class school water weather please little how who where when now travel coffee".split(' ').distinct()
    private val next = mapOf("i" to "am will have", "how" to "are do is", "thank" to "you", "good" to "morning night afternoon", "see" to "you the it", "hello" to "world there everyone", "are" to "you we they", "you" to "are can have", "to" to "the be do", "happy" to "birthday new holidays", "我" to "是 想 也", "你好" to "呀 吗 世界", "谢谢" to "你 大家 啦", "今天" to "天气 晚上 是", "明天" to "见 早上 再说", "中国" to "人 人民 文化", "好的" to "呀 谢谢 没问题")
    val neutral="的 是 我 在 有 了 这 他 不 和 就 可以 为 也 要 到 说".split(' ')
    private val transitions by lazy {
        val corpus=listOf(
            "你 好 吗","你 在 干嘛 呢","你 吃饭 了 吗","你 现在 在 哪儿","你 今天 有空 吗","你 什么 时候 回来","你 也 是 吗","你 好 呀","你 说 得 对",
            "我 觉得 还 不错","我 也 是 这么 想 的","我 现在 在 路上","我 马上 就 到 了","我 等 一下 再 说","我 刚刚 看到 消息","我 知道 了","我 已经 到 家 了","我 不 知道 怎么 说",
            "今天 天气 很好 适合 出去 玩","天气 很好 我们 出去 走走 吧","天气 很好 要不要 一起 出去","今天 晚上 一起 吃饭 吗","明天 早上 几点 出发","明天 见 晚安","晚安 好梦",
            "刚才 在 忙 没 看到","我 看 一下 稍等","等 我 一下 马上 来","有 时间 再 聊","没 关系 慢慢 来","不好意思 刚 看到","谢谢 你 辛苦 了","辛苦 了 早点 休息","没问题 到时候 见",
            "哈哈 哈哈 笑死 我 了","真的 太 好笑 了","可以 发 给 我 吗","发 个 位置 给 我","我 给 你 发 过去","你 在 哪 里","你 好 很高兴 认识 你","你 好 有 什么 可以 帮 你"
        )
        val counts=mutableMapOf<String,MutableMap<String,Int>>()
        for(line in corpus) {
            val words=line.split(' ')
            for(i in 1 until words.size) {
                val left=words.take(i).joinToString("")
                for(n in 1..minOf(4,left.length)) {
                    val row=counts.getOrPut(left.takeLast(n)){mutableMapOf()}
                    for(j in 1..minOf(3,words.size-i)) {
                        val chunk=words.drop(i).take(j).joinToString("")
                        if(chunk.length<=6)row[chunk]=(row[chunk] ?: 0)+4-j
                    }
                }
            }
        }
        counts.mapValues {(_,v)->v.entries.sortedByDescending {it.value}.map {it.key}.take(8)}
    }
    fun continuation(s:String)=(next[s]?.split(' ').orEmpty()+transitions[s].orEmpty()).distinct()
    fun correct(s:String):String? {
        if (s.length > 1 && s.all { it.isUpperCase() }) return null
        val v = fixes[s.lowercase()] ?: return null
        return if (s.first().isUpperCase()) v.replaceFirstChar { it.uppercase() } else v
    }
    fun predict(word:String, previous:String, zh:Boolean):List<String> {
        if (word.isEmpty() && zh) return next[previous]?.split(' ') ?: Reference.presets
        if (word.isEmpty()) return (next[previous.lowercase()] ?: "I The I'm").split(' ')
        return (listOfNotNull(word,correct(word)) + words.asSequence().filter { it.startsWith(word,true) }.take(4).map { if (word.first().isUpperCase()) it.replaceFirstChar { c -> c.uppercase() } else it }.toList()).distinct().take(3)
    }
    fun period(before: String, elapsed:Long) = elapsed in 1..350 && before.endsWith(" ") && before.getOrNull(before.length-2)?.isLetterOrDigit() == true
}
