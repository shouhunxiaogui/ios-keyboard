package by.sss.shouhunxiaogui

import java.nio.ByteBuffer
import kotlin.math.*

internal enum class Scene { NORMAL, CHAT, SEARCH, LOGIN, EMAIL, LINK, SECRET, NUMBER }
internal object SceneDetector {
    fun detect(type:Int,action:Int,hint:String):Scene {
        val kind=type and 0xff0
        val cls=type and 15
        val label=hint.trim().lowercase()
        return when {
            cls==2 && kind==16 || cls==1 && kind in listOf(128,144,224) -> Scene.SECRET
            cls in 2..4 -> Scene.NUMBER
            (cls==1 || type==0) && (action==3 || label.startsWith("搜") || label.startsWith("search") || label=="查询") -> Scene.SEARCH
            cls!=1 -> Scene.LOGIN
            kind==32 || kind==208 -> Scene.EMAIL
            kind==16 -> Scene.LINK
            kind==176 || label in listOf("username","user name","用户名","账号","帐号","登录名","请输入用户名","请输入账号") -> Scene.LOGIN
            kind==160 -> Scene.SEARCH
            action==4 || kind==64 || type and 0x20000!=0 && label.contains("聊天") || label.contains("消息") || label.contains("message") || label=="发送" || label=="回复" -> Scene.CHAT
            else -> Scene.NORMAL
        }
    }
}

internal data class Usage(val hits:Int,val time:Long) {
    fun bonus(now:Long):Double = 3.5*ln(1.0+hits)+4.2*exp(-max(0L,now-time)/604800000.0)
}
internal data class Request(val code:String,val left:String,val right:String,val scene:Scene,val fuzzy:Boolean=true,val habits:Map<String,Usage> = emptyMap(),val custom:Map<String,String> = emptyMap(),val now:Long=System.currentTimeMillis())

internal class IcePack(private val data:ByteBuffer,tables:Int=5) {
    private val offsets=IntArray(tables)
    init {
        var p=0
        for(i in offsets.indices) {
            offsets[i]=p+4
            val length=data.getInt(p)
            require(length>=8 && data.getInt(p+4) in 1..1200000 && p+4+length<=data.limit())
            p+=4+length
        }
        require(p==data.limit())
    }
    fun lookup(table:Int,key:String,limit:Int=25):List<Pair<String,Int>> {
        if(key.isEmpty())return emptyList()
        val first=offsets[table]
        val count=data.getInt(first)
        val base=first+8+count*4
        var low=0;var high=count-1
        while(low<=high) {
            val mid=(low+high) ushr 1
            val index=first+4+mid*4
            val start=base+data.getInt(index)
            var k=0
            while(k<key.length && data[start+k].toInt()==key[k].code)k++
            val diff=data[start+k].toInt()-(key.getOrNull(k)?.code ?: 0)
            if(diff<0)low=mid+1 else if(diff>0)high=mid-1 else {
                val end=base+data.getInt(index+4)
                val buf=data.duplicate()
                var p=start+k+1
                return buildList {
                    while(p+4<end && size<limit) {
                        val freq=data.getInt(p);p+=4
                        val off=p
                        while(p<end && data[p].toInt()!=0)p++
                        val bytes=ByteArray(p-off)
                        buf.position(off);buf.get(bytes)
                        add(bytes.toString(Charsets.UTF_8) to freq);p++
                    }
                }
            }
        }
        return emptyList()
    }
    private fun hex(s:String):String {
        val chars="0123456789abcdef"
        return buildString {for(b in s.toByteArray()){val v=b.toInt() and 255;append(chars[v ushr 4]);append(chars[v and 15])}}
    }
    fun after(s:String)=lookup(3,hex(s),25)
    fun before(s:String)=lookup(4,hex(s),12)
}

internal class CandidateRanker(private val base:PinyinEngine,private val pack:IcePack?,nine:IcePack?=null,private val wet:IcePack?=null) {
    private val decoder=NineDecoder(base,pack,nine,wet)
    fun decode(r:Request,pin:String):NineResult {
        if(r.scene !in listOf(Scene.NORMAL,Scene.SEARCH,Scene.CHAT))return NineResult(emptyList(),emptyList(),"")
        return decoder.decode(r,pin,context(r))
    }
    private val initials=mapOf("n" to "ni na neng ne nian nin nei nan nv nong nuan","w" to "wo wei wan wen wang wu wai wo","h" to "hao he hai hui hua hen huan hou hong hu","z" to "zai zhe zhong zen zou zuo zhen zhi zi zui","s" to "shi shuo shen shang si song suan shu shou shui","v" to "lv nv lve nve","i" to "yi yin ying","u" to "wu yu")
    private val neighbors=listOf("zh" to "z","ch" to "c","sh" to "s","n" to "l","f" to "h")
    private fun alternatives(code:String):Set<String> = buildSet {
        if(code.length !in 2..20)return@buildSet
        for((a,b) in neighbors) when {
            code.startsWith(a)->add(b+code.drop(a.length))
            code.startsWith(b)->add(a+code.drop(b.length))
        }
        for(s in listOf("an","en","in")) when {code.endsWith(s)->add(code+"g");code.endsWith(s+"g")->add(code.dropLast(1))}
        if(code.endsWith("uen")) add(code.dropLast(3)+"un")
        if(code.length in 4..13)for(i in 1 until code.lastIndex) if(code[i]!=code[i+1])add(code.substring(0,i)+code[i+1]+code[i]+code.substring(i+2))
    }
    private fun context(r:Request):Map<String,Double> {
        val scores=HashMap<String,Double>()
        fun boost(s:String,v:Double) {if(v>(scores[s] ?: 0.0))scores[s]=v}
        val tail=r.left.trimEnd().takeLastWhile {it in '一'..'鿿'}.takeLast(4)
        for(n in tail.length downTo 1) {
            val suffix=tail.takeLast(n)
            wet?.after(suffix)?.take(if(n==1) 5 else 12)?.forEachIndexed {j,(text,f)->
                if(n>1 || f>=1000)boost(text,3.7*n+ln(f+1.0)*.78-j*.35-(text.length-2).coerceAtLeast(0)*.5)
            }
            pack?.after(suffix)?.forEachIndexed {j,(text,f)->boost(text,3.5*n+ln(f+1.0)*.72-j*.18)}
            if(r.scene==Scene.CHAT && n==tail.length && suffix.length>=2) {
                pack?.after(suffix.takeLast(2))?.take(4)?.forEachIndexed {j,(s,_)->boost(s,14.5-j)}
            }
            if(r.scene!=Scene.SEARCH) {
                Typing.continuation(suffix).forEachIndexed { j,s->boost(s,13.0+3*n-j) }
            }
        }
        for(n in 1..min(2,r.right.length))pack?.before(r.right.take(n))?.forEachIndexed {j,(s,f)-> boost(s,2.8*n+ln(f+1.0)*.57-j*.2)}
        if(tail.isNotEmpty())for((key,stat) in r.habits) {
            if(!key.startsWith(":") || stat.hits<1)continue
            val prefix=key.substringBefore('|').drop(1)
            if(tail.endsWith(prefix))boost(key.substringAfter('|'),(if(stat.hits>=2) 18.0 else 9.0)+stat.bonus(r.now))
        }
        return scores
    }
    fun rank(r:Request):List<Choice> {
        if(r.scene !in listOf(Scene.NORMAL,Scene.SEARCH,Scene.CHAT))return emptyList()
        val code=r.code.lowercase()
        val n=code.length
        val context=context(r)
        val out=linkedMapOf<String,Pair<Choice,Double>>()
        fun offer(s:String,score:Double,used:Int=n) {
            if(s.isEmpty() || used !in 0..n)return
            val habit=r.habits[s]?.bonus(r.now) ?: 0.0
            val link=if(n==0) 0.0 else (context[s] ?: 0.0)*.95
            val rating=score+habit+link
            if((out[s]?.second ?: -1e6)<rating)out[s]=Choice(s,used) to rating
        }
        if(code.isEmpty()) {
            if(r.left.isBlank() && r.right.isBlank()) {
                r.habits.entries.asSequence().filter {it.value.hits>=3 && !it.key.startsWith(":")}.sortedByDescending {it.value.bonus(r.now)}.take(4).forEach {offer(it.key,5.0)}
            }
            context.forEach { (s,v)->offer(s,12+v) }
            if(r.scene!=Scene.SEARCH) {
                val default=if(r.scene==Scene.CHAT) Reference.presets else Typing.neutral
                default.forEachIndexed {i,s->offer(s,10.0-i*.43)}
                if(r.scene==Scene.CHAT && r.left.isNotEmpty() && context.keys.none {it.length>1}) {
                    val ending=r.left.trimEnd().lastOrNull()
                    if(ending!=null && ending in "吗呢嘛呀啊吧了哦啦哈") offer("？",21.5)
                }
            }
        } else {
            val main=base.choices(code)
            val exact=base.lookup(code,75)
            val shortened=code.none {it in "aeiouv"} && n<=2 && code !in Reference.initials && code!="nh" && code!="zg"
            fun freq(f:Int)=ln(1.0+f.coerceAtMost(600000))*.83
            exact.forEachIndexed {i,(s,f)->offer(s,(if(shortened) 37 else 66)+freq(f)-i*.55+if(i==0) 2.6 else 0.0)}
            wet?.lookup(0,code,50)?.forEachIndexed {i,(s,f)->offer(s,65.3+freq(f)-i*.2)}
            pack?.lookup(0,code,32)?.forEachIndexed {i,(s,f)->offer(s,65.5+freq(f)-i*.19)}
            val first=main.firstOrNull()
            if(first!=null && first.used==n && first.word!=code && exact.isEmpty())offer(first.word,if(n==3 && first.word.length>1) 56.0 else 64.0)
            main.forEachIndexed {i,c->if(c.used<n && c.word!=code)offer(c.word,39.0+13.0*c.used/n-i*.32,c.used)}
            Reference.initials[code]?.forEachIndexed {i,w->offer(w,75.0-i*.4)}
            if(n>=2)wet?.lookup(1,code,18)?.forEachIndexed {i,(s,f)->offer(s,52.5+freq(f)-i*.26)}
            pack?.lookup(1,code,32)?.forEachIndexed {i,(s,f)->offer(s,53+freq(f)-i*.26)}
            if(n in 2..7)base.completions(code).forEachIndexed { i,(s,f)->
                val partial=if(code.length>=3 && exact.none { it.second>=10000 } && code.any {it in "aeiou"}) 65.5 else 53.5
                offer(s,if(f>=1500000) partial-i*.1-s.length*.18 else 46.0+freq(f)-i*.22)
            }
            if(n in 3..6)wet?.lookup(2,code,10)?.forEachIndexed {i,(s,f)->offer(s,45+freq(f)-i*.35-min(s.length,7)*.5)}
            val prefix=pack?.lookup(2,code,26).orEmpty()
            prefix.forEachIndexed {i,(s,f)->offer(s,44+freq(f)-i*.29-min(s.length,7)*.6)}
            if(n<=3) {
                val keys=initials[code]?.split(' ') ?: base.syllables(code)
                keys.take(22).forEachIndexed {idx,py->
                    base.lookup(py,4).forEachIndexed {j,(s,f)->if(s.length==1)offer(s,(if(n==1) 54.0 else if(code in listOf("zh","ch","sh")) 51.5 else 49.0)+freq(f)-idx*.52-j*.95)}
                }
            }
            if(r.fuzzy && n>=2)for(alt in alternatives(code)) {
                (base.lookup(alt,3)+pack?.lookup(0,alt,3).orEmpty()+wet?.lookup(0,alt,2).orEmpty()).forEachIndexed {i,(s,f)->offer(s,38.0+freq(f)-i*.38)}
            }
            r.custom[code]?.let {offer(it,105.0)}
            if(out.isEmpty())return listOf(Choice(code,n))
        }
        val limit=when {n==0->38;n<=2->85;else->105}
        val list=out.values.sortedByDescending {it.second}.take(limit).map {it.first}.toMutableList()
        if(code.isNotEmpty() && list.none {it.word==code})list.add(min(5,list.size),Choice(code,n))
        return list
    }
}
