package by.sss.shouhunxiaogui

import kotlin.math.ln

internal data class NineResult(val choices:List<Choice>,val syllables:List<String>,val reading:String)
internal class NineDecoder(private val base:PinyinEngine,private val words:IcePack?,private val index:IcePack?,private val wet:IcePack?=null) {
    companion object {
        private const val digits="22233344455566677778889999"
        fun encode(s:String)=buildString {for(c in s)if(c in 'a'..'z')append(digits[c-'a'])}
    }
    private val chat=listOf("你","好","我","是","他","在","就","要","不","的","吗","了","去","这","有","说","还","都","没","来","想","看","和","人","会","吧","给","很","到","能","那","也","对","可以","你好","谢谢","好的","再见","知道","晚安").toSet()
    private fun weight(word:String,freq:Int):Double = ln(1.0+freq.coerceAtMost(1500000)) + if(word in chat) 2.4 else 0.0
    private val sounds by lazy {base.syllables("").filter {it.isNotEmpty()}.groupBy {encode(it)}}
    private val prefixes by lazy {
        val map=mutableMapOf<String,MutableList<String>>()
        base.syllables("").forEach {s->val code=encode(s);for(i in 1 until code.length)map.getOrPut(code.take(i)){mutableListOf()}.add(s)}
        map
    }
    fun decode(r:Request,pin:String,context:Map<String,Double>):NineResult {
        val code=r.code
        val n=code.length
        val candidates=linkedMapOf<String,Pair<Choice,Double>>()
        val readings=mutableMapOf<String,String>()
        val options=linkedSetOf<String>()
        val chosen=pin.takeIf {it.isNotEmpty() && (code.startsWith(encode(it)) || encode(it).startsWith(code))}.orEmpty()
        fun add(text:String,py:String,used:Int,rank:Double) {
            if(text.isEmpty() || used !in 1..n || !py.startsWith(chosen))return
            val score=rank+(r.habits[text]?.bonus(r.now) ?: 0.0)+(context[text] ?: 0.0)*.68
            if(score>(candidates[text]?.second ?: -1e6)) {
                candidates[text]=Choice(text,used) to score
                readings[text]=py
            }
        }
        fun collect(py:String,used:Int,weight:Double,abbr:Boolean=false,limit:Int=15) {
            if(!py.startsWith(chosen))return
            val matches=if(abbr) words?.lookup(1,py,limit).orEmpty() else base.lookup(py,limit)+words?.lookup(0,py,limit).orEmpty()
            wet?.lookup(if(abbr) 1 else 0,py,limit)?.forEachIndexed {i,(s,f)->add(s,py,used,weight+this.weight(s,f)-i*.17-.25)}
            matches.forEachIndexed {i,(s,f)->add(s,py,used,weight+this.weight(s,f)-i*.16)}
        }
        for(len in minOf(6,n) downTo 1)options.addAll(sounds[code.take(len)].orEmpty())
        options.addAll(prefixes[code].orEmpty().take(22))
        r.custom.forEach {(py,w)->if(encode(py)==code)add(w,py,n,130.0)}
        for(table in 0..1) {
            val full=table==0
            index?.lookup(table,code,50).orEmpty().asSequence().map {it.first}.filter {it.startsWith(chosen)}.take(if(full) 20 else 12).forEach {py->
                collect(py,n,if(full) 72.0 else if(n==2) 57.0 else 62.0,!full,if(full) 25 else 7)
            }
        }
        for(py in options) {
            val used=minOf(n,py.length)
            val score=when {
                py==chosen->if(used==n) 77.0 else 60.0
                py.length==n->72.0
                py.length>n->60.0-(py.length-n)*.9
                else->46.0+12.0*used/n
            }
            collect(py,used,score,limit=if(used==n) 42 else 8)
        }
        for(len in minOf(n-1,12) downTo 3) {
            index?.lookup(0,code.take(len),3).orEmpty().forEach {(py,_)->collect(py,len,45.0+13.0*len/n,limit=3)}
        }
        if(n>=4 && candidates.values.none {it.first.used==n && it.second>75}) {
            val best=DoubleArray(n+1){-1e6};best[0]=0.0
            val phrase=Array(n+1){""};val pinyin=Array(n+1){""}
            for(i in 0 until n)if(best[i]>-1e5) {
                fun step(j:Int,py:String,word:String,freq:Int) {
                    if(i==0 && chosen.isNotEmpty() && !py.startsWith(chosen))return
                    val score=best[i]+weight(word,freq)-19+minOf(4,word.length-1)*1.1
                    if(score>best[j]) {best[j]=score;phrase[j]=phrase[i]+word;pinyin[j]=pinyin[i]+py}
                }
                for(j in i+3..minOf(n,i+16)) {
                    if(i==0 && j==n)continue
                    for((py,_) in index?.lookup(0,code.substring(i,j),4).orEmpty()) {
                        for((word,f) in base.lookup(py,2)+words?.lookup(0,py,2).orEmpty()+wet?.lookup(0,py,2).orEmpty())if(word.length>1)step(j,py,word,f)
                    }
                }
                for(j in i+1..minOf(n,i+6))for(py in sounds[code.substring(i,j)].orEmpty().take(5)) {
                    if(i==0 && chosen.isNotEmpty() && chosen!=py)continue
                    val (word,f)=base.lookup(py,1).firstOrNull() ?: continue
                    step(j,py,word,f)
                }
            }
            if(phrase[n].isNotEmpty())add(phrase[n],pinyin[n],n,if(n>=7) 85.0 else 65.0)
        }
        val sorted=candidates.values.sortedByDescending {it.second}.take(100).map {it.first}.toMutableList()
        val top=sorted.firstOrNull()
        val reading=if(top!=null) readings.getValue(top.word)+code.drop(top.used) else code
        sorted.add(minOf(6,sorted.size),Choice(code,n))
        val ordered=options.sortedByDescending {if(reading.startsWith(it)) it.length else 0}
        return NineResult(sorted,ordered,reading)
    }
}
