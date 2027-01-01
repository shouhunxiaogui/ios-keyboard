package by.sss.shouhunxiaogui

import android.content.Context
import androidx.compose.runtime.*
import java.io.FileInputStream
import java.nio.channels.FileChannel
import java.util.ArrayDeque
import kotlinx.coroutines.*

internal object UserLexicon {
    private val legal=Regex("[一-鿿]{1,8}|:[一-鿿]{1,4}[|][一-鿿]{1,4}")
    private fun store(c:Context)=c.getSharedPreferences("phrase_usage",Context.MODE_PRIVATE)
    private fun custom(c:Context)=c.getSharedPreferences("custom_phrases",Context.MODE_PRIVATE)
    fun entries(c:Context)=custom(c).all.mapValues {it.value.toString()}
    fun put(c:Context,key:String,word:String) {
        if(!key.matches(Regex("[a-z]{1,32}")))return
        val edit=custom(c).edit()
        if(word.isBlank())edit.remove(key) else edit.putString(key,word.trim().take(40))
        edit.apply()
    }
    @Synchronized fun clear(c:Context)=store(c).edit().clear().apply()
    fun read(c:Context):Map<String,Usage> = store(c).all.mapNotNull { (s,v)->
        val n=v as? Long ?: return@mapNotNull null
        s to Usage((n and 1023).toInt(),n ushr 10)
    }.toMap()
    @Synchronized fun learn(c:Context,s:String) {
        if(!legal.matches(s))return
        val db=store(c)
        val n=((db.getLong(s,0) and 1023)+1).coerceAtMost(256)
        val edit=db.edit().putLong(s,(System.currentTimeMillis() shl 10) or n)
        if(db.all.size>=2048 && !db.contains(s)) {
            val now=System.currentTimeMillis()
            read(c).entries.sortedBy {it.value.bonus(now)}.take(128).forEach {edit.remove(it.key)}
        }
        edit.apply()
    }
}

internal fun openEngine(c:Context):CandidateRanker {
    val base=PinyinEngine(c.assets.open("pinyin.bin").use {it.readBytes()})
    val pack=runCatching {
        c.assets.openFd("ice.lex").use { fd->
            FileInputStream(fd.fileDescriptor).channel.use { channel->
                IcePack(channel.map(FileChannel.MapMode.READ_ONLY,fd.startOffset,fd.length))
            }
        }
    }.getOrNull()
    val nine=c.assets.openFd("nine.lex").use {fd->
        FileInputStream(fd.fileDescriptor).channel.use {channel->IcePack(channel.map(FileChannel.MapMode.READ_ONLY,fd.startOffset,fd.length),2)}
    }
    val wet=c.assets.openFd("wetype.lex").use {fd->
        FileInputStream(fd.fileDescriptor).channel.use {channel->IcePack(channel.map(FileChannel.MapMode.READ_ONLY,fd.startOffset,fd.length),4)}
    }
    val ranker=CandidateRanker(base,pack,nine,wet)
    base.syllables("n");base.completions("ni")
    ranker.rank(Request("n","","",Scene.CHAT))
    return ranker
}

internal class CandidateManager(private val service:EditorHost,private val editor:KeyboardInput) {

    private val scope=CoroutineScope(service.scope.coroutineContext+SupervisorJob(service.scope.coroutineContext[Job]))
    private val actions=ArrayDeque<Pair<Boolean,()->Unit>>()
    private var generation=0L
    private var worker:Job?=null
    private var personalLoad:Job?=null
    private var resync:Job?=null
    private var waiting=false
    private var draining=false
    private var left=""
    private var right=""
    private var currentCode=""
    private var cached=emptyMap<String,Usage>()
    private var enabled=false
    private var custom=emptyMap<String,String>()
    private var lastChosen=""
    var syllables by mutableStateOf<List<String>>(emptyList())
        private set
    var pinned by mutableStateOf("")
        private set
    fun pin(py:String) {
        if(py !in syllables || editor.raw!=shownCode)return
        pinned=if(pinned==py) "" else py
        update()
    }
    fun clearPin(){pinned="";syllables=emptyList()}
    private var prediction=true
    private var fuzzy=true
    private var limit=100
    private val scene=editor.scene
    private val allowed get()=editor.predict && !editor.privateMode && scene in listOf(Scene.CHAT,Scene.NORMAL)
    private val live get()=service.input===editor && scope.isActive
    var values by mutableStateOf<List<Choice>>(emptyList())
        private set
    var shownCode by mutableStateOf("")
        private set
    fun start() {
        if(!live)return
        prediction=service.flag("prediction")
        fuzzy=service.flag("fuzzy",true)
        enabled=allowed && service.flag("learning",true)
        lastChosen=""
        limit=(service.width/4).coerceIn(48,105)
        cached=emptyMap();custom=emptyMap()
        if(editor.raw.isEmpty()) {
            left="";right=""
            if(editor.zh && editor.predict && prediction && scene!=Scene.SEARCH)values=(if(scene==Scene.CHAT) Reference.presets else Typing.neutral).map {Choice(it,0)}
            else values=emptyList()
        }
        update()
        sync(12)
        personalLoad?.cancel()
        if(allowed)personalLoad=scope.launch {
            val personal=withContext(Dispatchers.IO){(if(enabled)service.learned() else emptyMap()) to service.phrases()}
            if(live && (personal.first.isNotEmpty() || personal.second.isNotEmpty())) {cached=personal.first+cached;custom=personal.second;update()}
        }
    }
    fun close() {reset();scope.cancel()}
    fun reset() {
        clearPin();lastChosen="";generation++;worker?.cancel();personalLoad?.cancel();resync?.cancel();actions.clear();waiting=false
        left="";right="";currentCode="";cached=emptyMap();custom=emptyMap();values=emptyList();shownCode=""
    }
    fun sync(delayMs:Long=72) {
        if(!live || editor.direct || editor.raw.isNotEmpty() || !editor.predict || !prediction || !editor.zh)return
        resync?.cancel()
        resync=scope.launch {
            delay(delayMs)
            if(!live || editor.raw.isNotEmpty())return@launch
            val c=service.connection ?: return@launch
            val l=c.getTextBeforeCursor(26,0)?.toString() ?: return@launch
            val r=c.getTextAfterCursor(4,0)?.toString().orEmpty()
            if(l!=left || r!=right) {lastChosen="";left=l;right=r;update()}
        }
    }
    fun committed(value:String,learn:Boolean=false) {
        clearPin()
        left=(left+value).takeLast(26)
        if(learn && enabled && allowed && value.length in 1..8 && value.all {it in '一'..'鿿'}) {
            fun remember(key:String){
                val count=(cached[key]?.hits ?: 0)+1
                cached=cached+ (key to Usage(count,System.currentTimeMillis()))
                if(key.startsWith(":"))service.recordPair(key) else service.record(key)
            }
            remember(value)
            if(lastChosen.isNotEmpty() && value.length<=4)remember(":$lastChosen|$value")
            lastChosen=value.takeIf {it.length<=4}.orEmpty()
        } else lastChosen=""
        update();sync()
    }
    fun removed(before:String) {clearPin();lastChosen="";left=before.takeLast(26);update();sync()}
    fun key(needsChoice:Boolean,action:()->Unit) {
        if(!live)return
        actions.addLast(needsChoice to action)
        drain()
    }
    private fun drain() {
        if(draining)return
        draining=true
        try {
            while(live && actions.isNotEmpty()) {
                if(waiting && actions.first.first && editor.raw.isNotEmpty())break
                actions.removeFirst().second()
            }
        } finally {draining=false}
    }
    fun selected(c:Choice):Boolean {
        if(!live || currentCode!=editor.raw || shownCode!=currentCode || c !in values || actions.isNotEmpty())return false
        editor.choose(c)
        return true
    }
    fun top():Choice?=if(!waiting && editor.raw==shownCode)values.firstOrNull() else null
    fun update() {
        if(!live)return
        val code=editor.raw
        currentCode=code
        val keypad=code.isNotEmpty() && code.all {it in '2'..'9'}
        if(!keypad)clearPin()
        val filter=pinned
        val token=++generation
        worker?.cancel()
        waiting=false
        if(code.isEmpty() && (!editor.predict || !prediction || editor.direct)) {values=emptyList();shownCode="";drain();return}
        if(!editor.zh) {
            val blank=editor.word.isEmpty() && scene==Scene.SEARCH
            val words=Typing.predict(editor.word,editor.previous,false).map {Choice(it,0)}
            values=if(blank) emptyList() else service.hints.latin(editor.word,words)
            shownCode="";drain();return
        }
        if(code.isNotEmpty())resync?.cancel()
        val req=Request(code,if(editor.predict && prediction) left else "",if(editor.predict && prediction) right else "",scene,fuzzy,cached,custom)
        val index=if(prediction && editor.predict) service.hints else EmojiHints.empty
        val previous=editor.previous.takeIf { it.isNotEmpty() && left.endsWith(it) }.orEmpty()
        waiting=true
        worker=scope.launch {
            var nine:NineResult?=null
            val results=try {
                val engine=service.engine.await()
                withContext(Dispatchers.Default) {
                    val ranked=if(keypad) engine.decode(req,filter).also {nine=it}.choices else engine.rank(req)
                    index.han(code,ranked,previous).take(limit)
                }
            } catch(ex:CancellationException){throw ex} catch(ex:Exception){emptyList()}
            if(!live || token!=generation || editor.raw!=code)return@launch
            values=if(results.isEmpty() && code.isNotEmpty()) listOf(Choice(code,code.length)) else results
            syllables=nine?.syllables.orEmpty()
            nine?.reading?.let {editor.showReading(code,it)}
            shownCode=code;waiting=false
            drain()
        }
    }
}
