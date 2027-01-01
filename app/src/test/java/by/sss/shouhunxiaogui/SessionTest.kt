package by.sss.shouhunxiaogui

import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.lang.reflect.Proxy
import java.nio.channels.FileChannel

class SessionTest {
    private class Field(override val scope:CoroutineScope, var contents:String="",val learn:Boolean=false):EditorHost {
        override val width=412
        override val hints by lazy {EmojiHints(File("src/main/assets/emoji.tsv").readLines().map {line->
            val f=line.split('\t')
            EmojiEntry(f[0].toInt(),f[1],f[2],emptyList())
        })}
        var composing=""
        var reads=0
        val learnedWords=mutableListOf<String>()
        val pairs=mutableListOf<String>()
        override fun recordPair(key:String){pairs.add(key)}
        override val engine=CompletableDeferred<CandidateRanker>()
        override var input:KeyboardInput?=null
        override val connection=Proxy.newProxyInstance(javaClass.classLoader,arrayOf(InputConnection::class.java)) {_,method,args ->
            when(method.name) {
                "deleteSurroundingText"->{contents=contents.dropLast(args[0] as Int);true}
                "commitText"->{ contents+=args[0].toString();composing="";true }
                "setComposingText"->{composing=args[0].toString();true}
                "finishComposingText"->{contents+=composing;composing="";true}
                "getTextBeforeCursor"->{reads++;(contents+composing).takeLast(args[0] as Int)}
                "getTextAfterCursor"->{reads++;""}
                "getSelectedText"->null
                "getCursorCapsMode"->0
                else->true
            }
        } as InputConnection
        override fun flag(key:String,default:Boolean)=if(key=="learning")learn else default
        override fun setLanguage(zh:Boolean)=Unit
        override fun learned()=emptyMap<String,Usage>()
        override fun phrases()=emptyMap<String,String>()
        override fun record(word:String){learnedWords.add(word)}
        fun bind(action:Int=4,type:Int=1):KeyboardInput {
            val e=KeyboardInput(this,EditorInfo().also {it.inputType=type;it.imeOptions=action})
            input=e;e.refresh();return e
        }
        fun ready(){
            val assets=File("src/main/assets")
            val ice=File(assets,"ice.lex").inputStream().channel.use {IcePack(it.map(FileChannel.MapMode.READ_ONLY,0,it.size()))}
            val nine=File(assets,"nine.lex").inputStream().channel.use {IcePack(it.map(FileChannel.MapMode.READ_ONLY,0,it.size()),2)}
            val wet=File(assets,"wetype.lex").inputStream().channel.use {IcePack(it.map(FileChannel.MapMode.READ_ONLY,0,it.size()),4)}
            engine.complete(CandidateRanker(PinyinEngine(File(assets,"pinyin.bin").readBytes()),ice,nine,wet))
        }
    }
    private suspend fun until(test:()->Boolean) {withTimeout(5000){while(!test())delay(5)}}
    @Test fun wetypeTypingAndLearning()=runBlocking {
        val f=Field(this,learn=true);f.ready();val e=f.bind()
        try {
            "wotinghaode".forEach {e.type(it.toString())}
            until{e.manager.shownCode=="wotinghaode"}
            assertTrue(e.manager.values.any {it.word=="我挺好的"})
            e.manager.selected(e.manager.values.first {it.word=="我挺好的"})
            val digits=NineDecoder.encode("nizaiganma")
            digits.forEach {e.nineDigit(it)}
            until{e.manager.shownCode==digits}
            assertTrue(e.manager.values.any {it.word=="你在干嘛"})
            e.manager.selected(e.manager.values.first {it.word=="你在干嘛"})
            assertEquals("我挺好的你在干嘛",f.contents)
            assertTrue(":我挺好的|你在干嘛" in f.pairs)
        } finally {e.manager.close()}
    }
    @Test fun nineTyping()=runBlocking {
        val f=Field(this,learn=true);f.ready();val e=f.bind()
        try {
            for((py,text) in listOf("nihao" to "你好","zhongguo" to "中国","qunzi" to "裙子","woaini" to "我爱你","xiexie" to "谢谢","pingguo" to "苹果","nihaozhongguo" to "你好中国")) {
                val digits=NineDecoder.encode(py)
                digits.forEach {e.nineDigit(it)}
                until{e.manager.shownCode==digits && e.manager.top()!=null}
                println("$py $digits ${f.composing} ${e.manager.values.take(7)}")
                if(py=="nihao" || py=="zhongguo" || py=="nihaozhongguo")assertEquals(text,e.manager.top()?.word)
                if(py=="qunzi")assertTrue(e.manager.values.any {it.emoji && it.word=="👗"})
                if(py!="nihaozhongguo") {
                    e.manager.selected(e.manager.values.first {it.word==text})
                    assertEquals("",e.raw)
                    assertTrue(f.contents.endsWith(text))
                } else {e.clearNine();assertEquals("",f.composing)}
            }
            assertTrue(":你好|中国" in f.pairs)
            assertTrue("你好" in f.learnedWords)
        } finally {e.manager.close()}
    }
    @Test fun nineSplitAndErase()=runBlocking {
        val f=Field(this);f.ready();val e=f.bind()
        try {
            "64426".forEach {e.nineDigit(it)}
            until{e.manager.shownCode=="64426"}
            assertTrue("ni" in e.manager.syllables)
            e.manager.pin("ni")
            until{e.manager.top()!=null}
            e.manager.selected(e.manager.values.first {it.word=="你" && it.used==2})
            assertEquals("426",e.raw)
            until{e.manager.shownCode=="426"}
            e.manager.selected(e.manager.values.first {it.word=="好"})
            assertEquals("你好",f.contents)
            e.nineDigit('6');e.nineDigit('4');e.erase();assertEquals("6",e.raw)
            e.clearNine();assertEquals("",e.raw);assertEquals("你好",f.contents)
            assertTrue(f.learnedWords.isEmpty() && f.pairs.isEmpty())
        } finally {e.manager.close()}
    }
    @Test fun movieCandidates()=runBlocking {
        val f=Field(this,learn=true);f.ready();val e=f.bind()
        try {
            for((code,icon) in listOf("qunzi" to "👗","pingguo" to "🍎","kaixin" to "😄","maomi" to "🐱")) {
                code.forEach {e.type(it.toString())}
                until{e.manager.shownCode==code}
                val list=e.manager.values
                println("$code ${list.take(10)}")
                assertFalse(list.first().emoji)
                if(code=="qunzi") assertEquals(listOf("裙子","👗"),list.take(2).map {it.word})
                val item=list.first {it.emoji && it.word==icon}
                assertEquals(code.length,item.used)
                e.manager.selected(item)
                assertEquals("",e.raw);assertEquals("",f.composing)
            }
            assertEquals("👗🍎😄🐱",f.contents)
            assertTrue(f.learnedWords.isEmpty())
            e.language(false)
            "apple".forEach {e.type(it.toString())}
            e.manager.selected(e.manager.values.first {it.emoji})
            assertEquals("👗🍎😄🐱🍎",f.contents)
        } finally {e.manager.close()}
    }
    @Test fun fastTyping()=runBlocking {
        val f=Field(this);val e=f.bind()
        try {
            repeat(15){for(code in listOf("nihao","zhongguo")){
                code.forEach {ch->e.manager.key(false){e.type(ch.toString())}}
                e.manager.key(true){e.space()}
            }}
            f.ready();until{f.contents.length==60}
            assertEquals("你好中国".repeat(15),f.contents);assertEquals("",f.composing)
            assertTrue(f.learnedWords.isEmpty())
        } finally {e.manager.close()}
    }
    @Test fun partialAndContinue()=runBlocking {
        val f=Field(this,learn=true);f.ready();val e=f.bind()
        try {
            "nihao".forEach {e.type(it.toString())};until{e.manager.top()?.word=="你好"}
            e.manager.selected(e.manager.values.first {it.word=="你"})
            assertEquals("你",f.contents);assertEquals("hao",f.composing);until{e.manager.top()?.word=="好"}
            e.space();until{e.manager.top()?.used==0};assertEquals("你好",f.contents);assertTrue(e.manager.values.size>5)
            assertEquals(listOf("你","好"),f.learnedWords)
            e.type("n");e.type("i");e.erase();assertEquals("n",f.composing);e.erase();assertEquals("",f.composing)
        } finally {e.manager.close()}
    }
    @Test fun existingSearchAndClear()=runBlocking {
        val f=Field(this,"今天");f.ready();val e=f.bind()
        try {
            until{e.manager.values.any {it.word=="天气"}}
            f.contents="";e.selectionChanged(0,0,-1);until{e.manager.values.map {it.word}==Reference.presets}
        }finally{e.manager.close()}
        val search=f.bind(3)
        try{delay(80);assertTrue(search.manager.values.isEmpty());search.type("n");until{search.manager.top()?.word=="你"}}finally{search.manager.close()}
    }
    @Test fun passwordIsolation()=runBlocking {
        val f=Field(this,learn=true);f.ready();val e=f.bind(1,129)
        try{e.type("x");delay(80);assertEquals(0,f.reads);assertTrue(e.manager.values.isEmpty());assertTrue(f.learnedWords.isEmpty());assertEquals("x",f.contents)}finally{e.manager.close()}
    }
    @Test fun switchFieldWhileBusy()=runBlocking {
        val f=Field(this);val old=f.bind()
        try {
            for(ch in "nihao")old.manager.key(false){old.type(ch.toString())}
            old.manager.key(true){old.space()}
            old.finish();old.manager.close();f.contents=""
            val active=f.bind(3)
            try {
                f.ready();delay(100);assertEquals("",f.contents);assertTrue(active.manager.values.isEmpty())
            }finally{active.manager.close()}
        }finally{old.manager.close()}
    }
    @Test fun rapidDeleteComposition()=runBlocking {
        val f=Field(this);f.ready();val e=f.bind()
        try {
            val raw="zhonghuarenmingongheguo"
            raw.forEach {e.type(it.toString())};repeat(raw.length) {e.erase()}
            until {e.manager.top()?.used==0};assertEquals("",e.raw);assertEquals("",f.composing);assertEquals(Reference.presets,e.manager.values.map{it.word})
        } finally {e.manager.close()}
    }
    @Test fun vivoLauncherSearch()=runBlocking {
        val f=Field(this);f.ready()
        for(t in listOf(0,17,177,0x80001)) {
            val e=KeyboardInput(f,EditorInfo().apply {packageName="com.vivo.globalsearch";inputType=t;imeOptions=3})
            f.input=e;f.contents="";e.refresh()
            try {
                assertEquals(Scene.SEARCH,e.scene);assertFalse(e.direct);assertTrue(e.privateMode)
                e.language(false);assertFalse(e.zh);e.language(true);assertTrue(e.zh)
                e.type("n");e.type("i");assertEquals("",f.composing);assertEquals("ni",e.raw)
                until {e.manager.values.any {it.word=="你"}}
                e.choose(e.manager.values.first {it.word=="你"});assertEquals("你",f.contents)
            } finally {e.manager.close()}
        }
    }
    @Test fun gesturesAndPrivacy()=runBlocking {
        val f=Field(this,"之前🙂");f.ready();val e=f.bind()
        e.type("n");e.clearField();assertEquals("",f.contents);assertEquals("",e.raw)
        e.paste("原样粘贴 abc");assertEquals("原样粘贴 abc",f.contents);e.manager.close()
        val locked=f.bind(3,129)
        assertTrue(locked.direct && locked.secret);locked.language(true);assertFalse(locked.zh)
        locked.paste("no");assertEquals("原样粘贴 abc",f.contents);locked.manager.close()
    }
}
