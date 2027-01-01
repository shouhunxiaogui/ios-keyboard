package by.sss.shouhunxiaogui

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.*
import androidx.compose.ui.geometry.Rect
import io.github.neoruaa.glasmio.ui.IosPopupPositionProvider
import io.github.neoruaa.glasmio.ui.menuSafeViewport
import io.github.neoruaa.glasmio.glass.LiquidMenuMorphMotion
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class ChoiceTest {
    private val normal=IntSize(400,840)
    private val size=IntSize(240,256)
    private fun position(anchor:IntRect,window:IntSize=normal,dir:LayoutDirection=LayoutDirection.Ltr):IntOffset {
        val viewport=menuSafeViewport(window,IntRect(0,0,0,0),null)
        val width=minOf(size.width,viewport.width)
        val height=minOf(size.height,viewport.height)
        val popup=IosPopupPositionProvider(height,width,12,viewport,false,false,null,false,Alignment.End,0,width,height,0,onAnchorOriginResolved={},onDirectionResolved={})
        return popup.calculatePosition(anchor,window,dir,IntSize(width,height))
    }
    @Test fun belowAtEnd(){
        val anchor=IntRect(22,160,378,215)
        assertEquals(IntOffset(138,160),position(anchor))
        assertEquals(IntOffset(22,160),position(anchor,dir=LayoutDirection.Rtl))
    }
    @Test fun aboveAndClamped(){
        val anchor=IntRect(20,715,397,770)
        assertEquals(IntOffset(148,514),position(anchor))
        assertEquals(IntOffset.Zero,position(anchor,IntSize(185,220)))
    }
    @Test fun morphAtBothEdges(){
        for(above in listOf(false,true)) {
            val y=if(above)708f else 126f
            val anchor=Rect(296f,y,366f,y+44f)
            val top=if(above)y+44f-260f else y
            val target=Rect(106f,top,366f,top+260f)
            val motion=LiquidMenuMorphMotion()
            motion.initialize(anchor,target,34f)
            motion.setOpeningDirection(above)
            motion.retarget(true)
            val frames=mutableSetOf<Rect>()
            repeat(25){motion.advanceBy(1f/120f);frames.add(motion.frame.bounds)}
            assertTrue(frames.size>8)
            assertFalse(motion.frame.bounds.isEmpty)
            val mid=motion.frame
            motion.retarget(false)
            assertEquals(mid,motion.frame)
            motion.advanceBy(.045f)
            motion.retarget(true)
            motion.advanceBy(2f)
            assertEquals(target,motion.frame.bounds)
            assertEquals(1f,motion.frame.contentProgress,.001f)
            motion.retarget(false)
            motion.advanceBy(2f)
            assertEquals(0f,motion.frame.contentProgress,.001f)
        }
    }
    @Test fun popupBackdropTracksBothLayers(){
        val src=File("src/main/java/by/sss/shouhunxiaogui")
        val host=File(src,"LiquidGlass.kt").readText()
        val menu=File(src,"MaterialChoice.kt").readText()
        for(layer in listOf("field","content")){
            assertTrue(host.contains("trackBackdropPosition(scene.$layer)"))
            assertTrue(menu.contains("rememberCrossWindowBackdrop(scene.$layer)"))
        }
        assertTrue(menu.contains("GlasmioMenu("))
        assertFalse(menu.contains("Popup("))
        assertTrue(menu.contains("morphFromAnchor=true"))
    }
    @Test fun keyboardSurfaceIsIndependent(){
        val src=File("src/main/java/by/sss/shouhunxiaogui")
        val preview=File(src,"MaterialSettings.kt").readText()
        assertFalse(preview.contains("SettingsWallpaper("))
        assertTrue(preview.contains("LiquidHost(ink,previewScene)"))
        assertTrue(preview.contains("MaterialChoice(ink,choose)"))
        val host=File(src,"LiquidGlass.kt").readText()
        assertFalse(host.contains("keyboardFilm"))
        assertTrue(host.contains("KeyboardPlate(ink,scene.field,outline)"))
        assertEquals(5,Finish.entries.size)
    }
}
