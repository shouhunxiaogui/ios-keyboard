package by.sss.shouhunxiaogui

internal class EmojiHints(entries:List<EmojiEntry>) {
    private val words=HashMap<String,String>()
    private val english=HashMap<String,String>()
    private val roman=HashMap<String,String>()
    init {
        for(entry in entries) {
            val tokens=entry.searchText.split(' ')
            val chinese=tokens.takeWhile { it.isNotEmpty() && it.all { ch->ch in '一'..'鿿' } }
            val suffix=if(chinese.size*2<=tokens.size) chinese.size else 0
            for(term in chinese) words.putIfAbsent(term,entry.value)
            for(term in tokens.drop(chinese.size).dropLast(suffix)) {
                if(term.length>2 && term.all { it in 'a'..'z' }) english.putIfAbsent(term,entry.value)
            }
            for(term in tokens.takeLast(suffix)) {
                if(term.length>=4 && term.all { it in 'a'..'z' }) roman.putIfAbsent(term,entry.value)
            }
        }
        if(entries.isNotEmpty()) {
            words.putAll(mapOf("钱" to "💰","跑" to "🏃","笑哭" to "😂","哈哈" to "😄","开心" to "😄","大笑" to "😆","哭" to "😭","爱" to "❤️","爱心" to "❤️","心" to "❤️","喜欢" to "🥰","狗" to "🐶","猫" to "🐱","苹果" to "🍎","赞" to "👍","好的" to "👌","谢谢" to "🙏","生日" to "🎂","生日快乐" to "🎂","你好" to "👋","再见" to "👋","晚安" to "🌙","玫瑰" to "🌹","裙子" to "👗","牛奶" to "🥛","咖啡" to "☕","中国" to "🇨🇳"))
            english.putAll(mapOf("apple" to "🍎","cat" to "🐱","dog" to "🐶","dress" to "👗","heart" to "❤️","love" to "❤️","hello" to "👋","happy" to "😃","smile" to "😊","thanks" to "🙏","birthday" to "🎂"))
        }
    }
    fun latin(word:String,list:List<Choice>):List<Choice> {
        val value=english[word.lowercase()] ?: return list
        return list.take(2)+Choice(value,0,true)
    }
    fun han(code:String,list:List<Choice>,previous:String):List<Choice> {
        if(code.isEmpty()) {
            val value=words[previous] ?: return list
            return listOf(Choice(value,0,true))+list
        }
        if(list.isEmpty())return list
        val output=ArrayList<Choice>(list.size+3)
        val seen=HashSet<String>()
        val short=code.length==1 || code.length==2 && code.none {it in "aeiouv"}
        for((index,c) in list.withIndex()) {
            output.add(c)
            if(index>=7 || c.used!=code.length || c.word==code || seen.size==3)continue
            val v=words[c.word] ?: continue
            if(index>0 && !short && c.word.length==1 && roman[code]!=v)continue
            if(seen.add(v)) output.add(Choice(v,c.used,true))
        }
        if(seen.isEmpty() && list[0].word!=code)roman[code]?.let {output.add(1,Choice(it,code.length,true))}
        return output
    }
    companion object { val empty=EmojiHints(emptyList()) }
}
