package by.sss.shouhunxiaogui

import java.nio.ByteBuffer
import kotlin.math.ln

internal data class Choice(val word: String, val used: Int, val emoji:Boolean=false)

internal class PinyinEngine(private val bytes: ByteArray) {
    private val data = ByteBuffer.wrap(bytes)
    private val count = data.getInt(0)
    private val base = 8 + count * 4
    private fun start(i: Int) = base + data.getInt(4 + i * 4)
    init {
        require(count in 1..500000 && start(count) == bytes.size)
    }
    private fun find(key: String): Int {
        var lo = 0
        var hi = count - 1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            val offset = start(mid)
            var j = 0
            while (j < key.length && bytes[offset + j].toInt() == key[j].code) j++
            val d = bytes[offset + j].toInt() - (key.getOrNull(j)?.code ?: 0)
            when {
                d < 0 -> lo = mid + 1
                d > 0 -> hi = mid - 1
                else -> return mid
            }
        }
        return -1
    }
    private fun read(i: Int, length: Int, limit: Int): List<Pair<String,Int>> {
        if (i < 0) return emptyList()
        var p = start(i) + length + 1
        val end = start(i + 1)
        return buildList {
            while (p + 4 < end && size < limit) {
                val score = data.getInt(p)
                p += 4
                val s = p
                while (p < end && bytes[p].toInt() != 0) p++
                add(String(bytes, s, p - s, Charsets.UTF_8) to score)
                p++
            }
        }
    }
    private val common by lazy {
        val hits=mutableMapOf<String,MutableList<Pair<String,Int>>>()
        for(i in 0 until count) {
            val a=start(i);var p=a
            while(bytes[p].toInt()!=0)p++
            if(p-a<3 || data.getInt(p+1)<1500000)continue
            val key=String(bytes,a,p-a,Charsets.US_ASCII)
            val first=read(i,p-a,1).firstOrNull() ?: continue
            if(first.first.length<2)continue
            for(n in 2..minOf(7,key.length-1))hits.getOrPut(key.take(n)){mutableListOf()}.add(first)
        }
        hits
    }
    fun completions(key:String)=common[key].orEmpty()
    fun lookup(key:String,limit:Int)=read(find(key),key.length,limit)
    private val sounds by lazy {
        buildList {
            for(i in 0 until count){
                val a=start(i);var p=a
                while(p-a<=6 && bytes[p].toInt()!=0)p++
                if(p-a<=6 && p+8<start(i+1) && bytes[p+8].toInt()==0) add(String(bytes,a,p-a,Charsets.US_ASCII) to data.getInt(p+1))
            }
        }.sortedByDescending {it.second}.map {it.first}
    }
    fun syllables(prefix:String)=sounds.filter {it.startsWith(prefix)}
    fun choices(raw: String): List<Choice> {
        if (raw.isEmpty()) return emptyList()
        val key = raw.lowercase().take(48)
        val n = key.length
        val best = arrayOfNulls<String>(n + 1)
        val scores = DoubleArray(n + 1) { Double.NEGATIVE_INFINITY }
        best[0] = ""
        scores[0] = 0.0
        val prefixes = mutableListOf<Pair<Int,List<Pair<String,Int>>>>()
        for (i in 0 until n) {
            val prefix = best[i] ?: continue
            for (j in i+1..minOf(i + 36,n)) {
                val id = find(key.substring(i,j))
                if (id < 0) continue
                val list = read(id,j-i,if (i == 0) 100 else 1)
                val (word,weight) = list.firstOrNull() ?: continue
                if (i == 0) prefixes.add(j to list)
                val score = scores[i] + ln(weight + 1.0) - 19.0 - if (j-i == 1 && n>1) 2 else 0
                if (score > scores[j]) {
                    best[j] = prefix + word
                    scores[j] = score
                }
            }
        }
        val out = linkedMapOf<String,Choice>()
        fun add(text:String, len:Int) { out.putIfAbsent(text,Choice(text,len)) }
        Reference.initials[key]?.forEach { add(it,n) }
        best[n]?.let { add(it,n) }
        for ((used,list) in prefixes.asReversed()) list.take(5).forEach { add(it.first,used) }
        add(raw,raw.length)
        for ((used,list) in prefixes.asReversed()) list.forEach { add(it.first,used) }
        return out.values.take(110)
    }
}
