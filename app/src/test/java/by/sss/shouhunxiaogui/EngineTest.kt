package by.sss.shouhunxiaogui

import java.io.File
import java.nio.channels.FileChannel
import org.junit.Assert.*
import org.junit.Test

class EngineTest {
    private val root=File("src/main/assets")
    private val ice=File(root,"ice.lex").inputStream().channel.use { IcePack(it.map(FileChannel.MapMode.READ_ONLY,0,it.size())) }
    private val wet=File(root,"wetype.lex").inputStream().channel.use {IcePack(it.map(FileChannel.MapMode.READ_ONLY,0,it.size()),4)}
    private val ranker=CandidateRanker(PinyinEngine(File(root,"pinyin.bin").readBytes()),ice,null,wet)
    @Test fun attachedWords() {
        assertTrue(ice.lookup(0,"wotinghaode").none {it.first=="我挺好的"})
        assertTrue(wet.lookup(0,"wotinghaode").any {it.first=="我挺好的"})
        assertTrue(wet.lookup(1,"wthd").isNotEmpty())
        assertTrue(wet.lookup(2,"woting").isNotEmpty())
        assertTrue(wet.after("我挺").any {it.first=="好的"})
        assertTrue("好的" in run("","我挺"))
        assertEquals("我挺好的",run("wotinghaode").first())
    }
    private fun run(code:String,left:String="",scene:Scene=Scene.CHAT)=ranker.rank(Request(code,left,"",scene)).map {it.word}
    @Test fun completion(){
        for(code in ('a'..'z').map {it.toString()}+listOf("ni","nih","niha","zh","zho","wo","woa","xie")) {
            val choices=run(code);println("$code ${choices.size} ${choices.take(6)}");assertTrue(code,choices.size>=5);assertEquals(choices.distinct(),choices)
        }
    }
    @Test fun exactAndSplit(){
        for((code,word) in mapOf("n" to "你","nihao" to "你好","zhongguo" to "中国","nihaozhongguo" to "你好中国","woaini" to "我爱你","jintiantianqihenhao" to "今天天气很好","yinhang" to "银行","chongqing" to "重庆","nh" to "你好","sns" to "说你是")) {val result=run(code);println("$code ${result.take(6)}");assertEquals(code,word,result.first())}
        assertTrue("你好" in run("nihoa"))
        assertTrue("中国" in run("zg"))
    }
    @Test fun contextual(){
        for(s in listOf("你","你好","今天","中国","我今天","今天天气很好")) {val words=run("",s);println("$s -> ${words.take(6)}");assertTrue(words.size>=6)}
        assertTrue("好" in run("","你"));assertNotEquals(run("shi",""),run("shi","老"))
        assertTrue(run("","",Scene.SEARCH).isEmpty());assertTrue(run("n","",Scene.SEARCH).size>4)
        assertEquals(Reference.presets,run(""));assertTrue(run("abc","",Scene.SECRET).isEmpty())
    }
    @Test fun personalization(){
        val r=Request("ni","","",Scene.CHAT);val list=ranker.rank(r);val alt=list[1].word
        assertEquals(alt,ranker.rank(r.copy(habits=mapOf(alt to Usage(100,r.now)))).first().word)
        assertEquals("测试短语",ranker.rank(r.copy(custom=mapOf("ni" to "测试短语"))).first().word)
    }
    @Test fun scenes(){
        assertEquals(Scene.SEARCH,SceneDetector.detect(1,3,""));assertEquals(Scene.SEARCH,SceneDetector.detect(1,4,"搜索联系人"));assertEquals(Scene.CHAT,SceneDetector.detect(65,1,""));assertEquals(Scene.CHAT,SceneDetector.detect(1,4,""));assertEquals(Scene.SECRET,SceneDetector.detect(129,3,""));assertEquals(Scene.LOGIN,SceneDetector.detect(1,1,"用户名"));assertEquals(Scene.EMAIL,SceneDetector.detect(33,1,""));assertEquals(Scene.LINK,SceneDetector.detect(17,1,""));assertEquals(Scene.NUMBER,SceneDetector.detect(2,1,""))
    }
    @Test fun habitualSuggestions() {
        val habits=mapOf("常用" to Usage(8,System.currentTimeMillis()),":晚上|散步" to Usage(8,System.currentTimeMillis()))
        assertTrue(ranker.rank(Request("","","",Scene.CHAT,habits=habits)).take(5).any {it.word=="常用"})
        assertEquals("散步",ranker.rank(Request("","晚上","",Scene.CHAT,habits=habits)).first().word)
        assertTrue(ranker.rank(Request("","晚上","",Scene.SECRET,habits=habits)).isEmpty())
    }
    @Test fun rapid(){
        val phrase="jintiantianqihenhao"
        val times=List(300) {i-> val s=phrase.take(i%phrase.length+1);val t=System.nanoTime();val r=ranker.rank(Request(s,"你好","",Scene.CHAT));assertTrue(r.all {it.used in 1..s.length});System.nanoTime()-t }.sorted()
        println("300 lookups p50=${times[150]/1000} us p95=${times[285]/1000} us")
    }
}
