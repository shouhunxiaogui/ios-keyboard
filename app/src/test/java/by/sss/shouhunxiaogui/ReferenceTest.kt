package by.sss.shouhunxiaogui

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlin.math.abs

class ReferenceTest {
    @Test fun comparison() {
        for(nav in listOf(0f,56f)){
            val frame=Reference.layout(971f,2160f,2.6f,nav,1)
            val top=2160f-nav-(frame.head+frame.step*4+frame.bottom)*frame.scale
            val first=top+(frame.head+(Reference.pitch-Reference.face)/6*frame.zoom)*frame.scale
            assertEquals(1477f,first,3f)
            assertEquals(130.5f,frame.step*frame.scale,1f)
            assertEquals(104f,Reference.face/3f*frame.zoom*frame.scale,2f)
        }
    }
    @Test fun movieBounds() {
        val frame=Reference.layout(884f,1920f,2.5f,48f)
        val top=1920f-48f-(frame.step*4+frame.head+frame.bottom)*frame.scale
        assertEquals(1226f,top,1f)
        val first=top+frame.scale*(frame.head+(Reference.pitch-Reference.face)/6f)
        repeat(4){assertEquals(1332f+it*112.4f,first+it*frame.step*frame.scale,1f)}
        assertEquals(90f,Reference.face/3f*frame.scale,1f)
        assertEquals(96f,Reference.circle*frame.scale,.1f)
        assertEquals(85.5f,Reference.bottomIconX/3*frame.scale,1f)
        assertEquals(173f,(Reference.cell("裙子")+Reference.cell(Choice("👗",5,true))/2f)*frame.scale/3f,1f)
    }
    @Test fun screenshotBounds() {
        for ((w,h,top) in listOf(Triple(1289f,2800f,1788f),Triple(1280f,2780f,1776f),Triple(588f,1280f,820f))) {
            for (nav in listOf(0f, w*.055f)) {
                val f=Reference.layout(w,h,w/430f,nav)
                val y=h-(f.head+f.step*4+f.bottom)*f.scale-nav
                assertTrue(abs(top-y)<2.5f)
                assertTrue(abs(y+(f.head+4*f.step+f.iconY)*f.scale-(h-120f*w/1289f))<1f)
            }
        }
    }
    @Test fun keyPositions() {
        val f=Reference.layout(1289f,2800f,3f,72f)
        repeat(4){row->assertEquals(1942f+row*164f,1788f+f.scale*(f.head+row*f.step+(Reference.pitch-Reference.face)/6),.5f)}
        assertTrue(Reference.layout(2400f,1080f,3f,52f).compact)
    }
    @Test fun presets() {
        val words=Typing.predict("","",true)
        val rows=Reference.rows(words.map{Choice(it,0)})
        assertEquals(listOf(6,6,4),rows.map {it.size})
        assertEquals("我你这不那嘿没白有什么一在怎么可以是QQ",rows.flatten().joinToString(""){it.word})
        assertEquals(228f,Reference.cell("说你是"),.1f)
    }
    @Test fun initials() {
        val dict=PinyinEngine(File("src/main/assets/pinyin.bin").readBytes())
        assertEquals(listOf("说你是","是你说","遂宁市","是女生","是女神"),dict.choices("sns").take(5).map {it.word})
    }
    @Test fun spaceWidth() {
        val row=KeyboardLayout.rows(Page.ABC,true,0,true,false,false,false,false,false,false,false).last()
        assertEquals(listOf("123","emoji","space","enter"),row.map {it.id})
        assertEquals(5f,row[2].units,.01f)
    }
}
