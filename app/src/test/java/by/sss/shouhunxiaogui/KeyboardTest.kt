package by.sss.shouhunxiaogui

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class KeyboardTest {
    private val assets=File("src/main/assets")
    private val engine by lazy { PinyinEngine(File(assets,"pinyin.bin").readBytes()) }
    @Test fun exact() {
        for((code,value) in mapOf("nihao" to "你好","woaini" to "我爱你","zhongguo" to "中国","xiexie" to "谢谢","lv" to "绿","nihaoshijie" to "你好世界","zhongwenshurufa" to "中文输入法")) assertEquals(code,Choice(value,code.length),engine.choices(code).first())
    }
    @Test fun segment() {
        assertEquals("你好中国",engine.choices("nihaozhongguo").first().word)
        assertTrue(Choice("你",2) in engine.choices("nihao"))
        assertTrue(Choice("nihao",5) in engine.choices("nihao"))
        assertTrue(engine.choices("").isEmpty())
        assertTrue(engine.choices("shi").size>10)
        assertEquals("qqqq",engine.choices("qqqq").first().word)
    }
    @Test fun hideEmoji() {
        for(zh in listOf(false,true))for(page in listOf(Page.NUM,Page.MORE,Page.ABC))for(show in listOf(true,false)) {
            val tail=KeyboardLayout.rows(page,zh,0,true,false,false,false,false,false,false,false,show).last()
            for(row in listOf(tail,NineLayout.bottom(show))) {
                assertEquals(show,row.any {it.id=="emoji"})
                assertEquals(10.0,row.sumOf {it.units.toDouble()},.001)
                assertEquals(1,row.count {it.id=="space"})
            }
        }
    }
    @Test fun symbolEscape() {
        for(p in listOf(Page.MORE,Page.NUM)) for(z in listOf(true,false)) {
            val r=KeyboardLayout.rows(p,z,0,true,false,false,false,false,false,false,false)
            assertEquals(4,r.size)
            for(id in listOf("delete","space","ABC","enter",if(p==Page.NUM) "#+=" else "123")) assertEquals(1,r.flatten().count {it.id==id})
            for(row in r)assertEquals(10.0,row.sumOf {it.units.toDouble()},.001)
        }
    }
    @Test fun letters() {
        for(i in 0..2) {
            val keys=KeyboardLayout.rows(Page.ABC,false,i,true,false,false,false,false,false,false,false).flatten().map {it.id}
            assertEquals(('a'..'z').joinToString(""),keys.filter {it.length==1}.sorted().joinToString(""))
        }
        assertTrue("É" in KeyboardLayout.variants("E"))
    }
    @Test fun pad() {
        val keys=KeyboardLayout.rows(Page.PAD,false,0,true,false,false,true,false,false,false,false).flatten().map {it.id}
        assertEquals(12,keys.size); assertTrue("emoji" !in keys); assertTrue("delete" in keys);assertTrue((0..9).all {it.toString() in keys})
    }
    @Test fun shift() {
        val s=ShiftState()
        assertEquals(1,s.tap(1000));assertEquals(0,s.tap(1550));assertEquals(1,s.tap(2250));assertEquals(2,s.tap(2400));assertEquals(2,s.reset());assertEquals(0,s.tap(2600))
    }
    @Test fun punctuation() {
        assertTrue(Typing.period("a ",265));assertFalse(Typing.period(". ",265));assertFalse(Typing.period("a ",500));assertFalse(Typing.period("  ",56))
        assertEquals("The",Typing.correct("Teh")); assertNull(Typing.correct("THE"));assertTrue("hello" in Typing.predict("hel","",false))
    }
    @Test fun emoji() {
        val list=File(assets,"emoji.tsv").readLines().map {val f=it.split('\t');EmojiEntry(f[0].toInt(),f[1],f[2],f.last().split(' '))}
        assertTrue(list.size>1800);assertEquals(list.size,list.distinctBy {it.value}.size)
        for(i in 1..8) assertTrue(EmojiCatalog.search(list,"",i).isNotEmpty())
        for(q in listOf("smile","xiao","笑")) assertTrue(EmojiCatalog.search(list,q,1).isNotEmpty())
        assertTrue(list.first {it.value=="👍"}.variants.size>=5)
    }
}
