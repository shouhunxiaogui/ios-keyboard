package by.sss.shouhunxiaogui

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlinx.coroutines.*

class InputExtrasTest {
    @Test fun strokeSequences() {
        val index=StrokeIndex(File("src/main/assets/stroke.lex").readBytes())
        for((seq,char) in mapOf("h" to "一","szhs" to "中","pspzspn" to "你","zphzzh" to "好","sz?h" to "日","hspn" to "木"))assertTrue(seq+char,char in index.lookup(seq))
        assertTrue(index.lookup("").isEmpty())
    }
    @Test fun strokeShapes() {
        fun path(first:Offset?=null,last:Offset?=null)=StrokePath.read(listOfNotNull(Offset.Zero,first,last),1f)
        assertEquals('n',path())
        assertEquals('h',path(Offset(66f,3f)))
        assertEquals('s',path(Offset(2f,60f)))
        assertEquals('p',path(Offset(-42f,55f)))
        assertEquals('n',path(Offset(43f,60f)))
        assertEquals('z',path(Offset(45f,0f),Offset(45f,55f)))
    }
    @Test fun numberLayouts() {
        val grid=KeyboardLayout.digits(true)
        assertEquals(listOf("123","456","789"),grid.take(3).map {r->r.take(3).joinToString(""){it.id}})
        val classic=KeyboardLayout.rows(Page.NUM,true,0,true,false,false,false,false,false,false,false)
        assertEquals("1234567890",classic.first().joinToString(""){it.id})
        assertTrue(listOf("0","ABC","delete","#+=").all {id->grid.flatten().any {it.id==id}})
    }
    @Test fun doubleDeleteAndCancellation()=runBlocking {
        val gate=DeleteGate()
        var deletes=0
        gate.tap(this){deletes++}
        assertTrue(gate.pause());gate.discard();gate.flush()
        assertEquals(0,deletes)
        gate.tap(this){deletes++};gate.flush();gate.flush()
        assertEquals(1,deletes)
        val finished=CompletableDeferred<Unit>()
        gate.tap(this){deletes++;finished.complete(Unit)}
        withTimeout(2000){finished.await()};assertEquals(2,deletes)
        gate.tap(this,300L){deletes++};assertFalse(gate.pause(580L));assertEquals(3,deletes)
        assertTrue(gate.armed(-144f,3f,2f));assertFalse(gate.armed(-45f,3f,2f));assertFalse(gate.armed(-146f,90f,2f))
    }
    @Test fun clipsDoNotLearnSecrets(){
        val shelf=ClipShelf()
        shelf.collect(listOf("hello","123456"),true,5)
        assertEquals(listOf("secret"),shelf.collect(listOf("secret"),false,10))
        assertEquals(listOf("hello"),shelf.collect(emptyList(),true,40))
        assertTrue(shelf.collect(emptyList(),true,600050).isEmpty())
    }
    @Test fun remixMapping(){
        assertEquals("😘",EmojiText.map("mua"))
        assertEquals("❤️",EmojiText.map("love"))
        assertEquals("a",KeyAlign.label("a"))
    }
}
