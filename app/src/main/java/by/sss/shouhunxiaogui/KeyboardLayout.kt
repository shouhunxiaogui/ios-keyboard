package by.sss.shouhunxiaogui

internal enum class Page { ABC, NUM, MORE, PAD, EMOJI, FIND }
internal data class Key(val id:String, val units:Float=1f)
internal object KeyboardLayout {
    fun rows(page:Page,zh:Boolean,scheme:Int,smart:Boolean,email:Boolean,uri:Boolean,secret:Boolean,phone:Boolean,decimal:Boolean,signed:Boolean,date:Boolean,showEmoji:Boolean=true): List<List<Key>> {
        fun letters(text:String) = text.map { Key(it.toString()) }
        val locale=zh && smart
        if(page==Page.PAD) {
            val aux=when { phone -> "*#+";date -> "/:-";decimal && signed -> ".-";decimal -> ".";signed -> "-";else -> "" }
            return listOf("123","456","789").map { letters(it) } + listOf(listOf(Key(if(aux.isEmpty()) "enter" else aux.take(1)),Key("0"),Key("delete")))
        }
        val rows = mutableListOf<List<Key>>()
        val abc=page==Page.ABC || page==Page.FIND
        if(abc) {
            val keys=when(scheme) { 1 -> listOf("azertyuiop","qsdfghjklm","wxcvbn");2 -> listOf("qwertzuiop","asdfghjkl","yxcvbnm");else -> listOf("qwertyuiop","asdfghjkl","zxcvbnm") }
            rows.add(letters(keys[0]))
            rows.add(letters(keys[1]))
            val side=(10-keys[2].length)/2f
            rows.add(listOf(Key("shift",side))+letters(keys[2])+Key("delete",side))
        } else {
            val more=page==Page.MORE
            rows.add(letters(if(more) "[]{}#%^*+=" else "1234567890"))
            rows.add(letters(when {more && locale-> "_\\|~<>€£&•";more-> "_\\|~<>€£¥•";locale->"-/:;()¥@'\"";else->"-/:;()$&@\""}))
            rows.add(listOf(Key(if(more) "123" else "#+=",if(locale) 1.33f else 1.45f))+letters(if(locale) "。，、？！." else ".,?!'").map { it.copy(units=if(locale) 7.34f/6 else 1.42f) }+Key("delete",if(locale) 1.33f else 1.45f))
        }
        val tail=mutableListOf<Key>()
        if(page==Page.FIND) return rows+listOf(listOf(Key("emoji",2.4f),Key("space",5.2f),Key("enter",2.4f)))
        tail.add(Key(if(abc) "123" else "ABC",if(secret) 2.5f else 1.25f))
        if(!secret && showEmoji) tail.add(Key("emoji",1.25f))
        if(email || uri) tail.add(Key(if(email) "@" else "/"))
        val right=email || uri
        tail.add(Key("space",5f+(if(!secret && !showEmoji) 1.25f else 0f)-(if(right) 1f else 0f)-(if(email || uri) 1f else 0f)))
        if(right) tail.add(Key("."))
        tail.add(Key("enter",2.5f))
        rows.add(tail)
        return rows
    }
    fun digits(zh:Boolean):List<List<Key>> {
        val side=listOf("delete",if(zh) "，" else ",","#+=")
        return listOf("123","456","789").mapIndexed { i,row->row.map {Key(it.toString())}+Key(side[i]) }+listOf(listOf(Key("ABC"),Key("0"),Key("."),Key("enter")))
    }
    fun variants(label:String):List<String> {
        val l=label.lowercase()
        val chars=when(l) {
            "0" -> "0°⁰"; "1" -> "1¹½⅓¼⅛"; "2" -> "2²⅔"; "3" -> "3³¾⅜"; "4" -> "4⁴"; "5" -> "5⁵⅝"; "6" -> "6⁶"; "7" -> "7⁷⅞"; "8" -> "8⁸"; "9" -> "9⁹"
            "¥","$","£","€" -> label+"$€£¥₩₹¢₽".replace(label,"")
            ",","，" -> label+"、。；？！,."; "。" -> "。.…·"; "?","？" -> "?¿？"; "!","！" -> "!¡！"; "%" -> "%‰‱"; "=" -> "=≠≈≡"; "+" -> "+±×÷"; "*" -> "*×★☆"; "@" -> "@＠"; "&" -> "&§"; "<" -> "<≤《〈"; ">" -> ">≥》〉"; "／" -> "／/\\"; "•" -> "•·©®™"; else -> ""
        }
        if(chars.isNotEmpty()) return chars.map { it.toString() }.distinct()
        val alt=letterOptions(l).ifEmpty { symbolOptions(l) }
        return if(label!=l) alt.map { it.uppercase() } else alt
    }
}
private fun letterOptions(value: String): List<String> = when (value) {
    "a" -> listOf("a", "á", "à", "â", "ä", "æ", "ã", "å", "ā")
    "c" -> listOf("c", "ç", "ć", "č")
    "e" -> listOf("e", "é", "è", "ê", "ë", "ē")
    "i" -> listOf("i", "í", "ì", "î", "ï", "ī")
    "l" -> listOf("l", "ł")
    "n" -> listOf("n", "ñ", "ń")
    "o" -> listOf("o", "ó", "ò", "ô", "ö", "œ", "õ", "ø", "ō")
    "s" -> listOf("s", "ß", "ś", "š")
    "u" -> listOf("u", "ú", "ù", "û", "ü", "ū")
    "y" -> listOf("y", "ý", "ÿ")
    "z" -> listOf("z", "ź", "ž")
    else -> emptyList()
}

private fun symbolOptions(value: String): List<String> = when (value) {
    "-" -> listOf("-", "–", "—", "•")
    "/" -> listOf("/", "\\")
    "'", "\"" -> listOf(value, "‘", "’", "“", "”")
    "." -> listOf(".", "…", "。", "，", "！", "？")
    else -> emptyList()
}