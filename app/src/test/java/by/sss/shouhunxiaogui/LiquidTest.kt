package by.sss.shouhunxiaogui

import java.io.File
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.glass.NavigationGlassMaterial
import org.junit.Assert.*
import org.junit.Test

class LiquidTest {
    private fun verify(width:Float,screen:Float,crop:Float,left:Float,first:Float,keyWidth:Float){
        for(nav in listOf(0f,48f,84f)){
            val f=ModernMetrics.frame(width,screen,3f,nav,1)
            val start=ModernMetrics.inset(width/f.scale)
            assertEquals(left,(start+3f)*f.scale,1f)
            assertEquals(keyWidth,(width-start*2*f.scale)/10-6f*f.scale,1f)
            val y=crop-(f.step*4+f.bottom-5.5f*f.zoom)*f.scale-nav
            assertEquals(first,y,1f)
            assertEquals(135f,(f.step-11f*f.zoom)*f.scale,.5f)
            assertEquals(168f,f.step*f.scale,.5f)
        }
    }
    @Test fun reference402(){verify(1206f,2622f,2622f,26f,1743f,99f)}
    @Test fun reference440(){verify(1320f,2868f,1651f,20f,766f,112f)}
    @Test fun sizeAndLandscape(){
        val steps=(0..3).map {ModernMetrics.frame(1080f,2256f,2.75f,66f,it).step}
        assertTrue(steps.zipWithNext().all {it.first<it.second})
        assertEquals(Reference.layout(2400f,1080f,3f,0f,1),ModernMetrics.frame(2400f,1080f,3f,0f,1))
        assertNotEquals(Reference.layout(1206f,2622f,3f,0f,1),ModernMetrics.frame(1206f,2622f,3f,0f,1))
    }
    @Test fun opticsAndCaps(){
        val root=File("src/main/java/io/github/neoruaa/glasmio/glass")
        val impl=File(root,"GlassSurface.kt").readText()
        assertTrue(impl.contains("nativeNavigationGlassFilter("))
        assertTrue(impl.contains("NativeGlassCompletion("))
        assertTrue(File(root,"GlassDiffusion.kt").length()>2000)
        assertTrue(File("src/main/java/by/sss/shouhunxiaogui/LiquidGlass.kt").readText().contains("navigationGlassBackgroundResolved("))
        assertTrue(File("src/main/res/drawable-nodpi/liquid_caps.png").length()>10000)
        assertTrue(File("src/main/assets/licenses/Glasmio-NOTICE.txt").readText().contains("NEORUAA"))
    }
    @Test fun realMaterialModes(){
        val presets=Finish.entries.mapNotNull {it.recipe}.toSet()
        assertEquals(NavigationGlassMaterial.entries.toSet(),presets)
        val auto=Optics()
        assertEquals(NavigationGlassMaterial.RegularSmall,auto.recipe(true,false))
        assertEquals(NavigationGlassMaterial.RegularLarge,auto.recipe(false,true))
        assertEquals(.5f,auto.appearance.resolvedGlassDiffusion,.001f)
        assertEquals(82.08f,auto.corners*3f,.01f)
        val clear=Optics.read(mapOf(Optics.preset to 1))
        assertEquals(NavigationGlassMaterial.Clear,clear.recipe(false,false))
        assertEquals(.44f,clear[Dial.Base],.001f)
        assertEquals(.8f,auto[Dial.Base],.001f)
        assertEquals(.1f,clear.appearance.resolvedGlassDiffusion,.001f)
    }
    @Test fun tuningLimits(){
        for(dial in Dial.entries){
            assertEquals(0,Optics.read(mapOf(dial.key to -11)).level(dial))
            assertEquals(100,Optics.read(mapOf(dial.key to 111)).level(dial))
        }
        assertEquals(Finish.Auto,Optics.read(mapOf(Optics.preset to 8)).style)
        assertEquals(17,Dial.entries.map{it.key}.distinct().size)
        assertFalse(Optics.read(mapOf(Optics.enable to false)).enabled)
    }
    @Test fun notices(){
        val text=File("../LICENSES/Apache-2.0.txt").readText()
        assertEquals(text,File("src/main/assets/licenses/Glasmio-Apache-2.0.txt").readText())
        assertTrue(text.contains("APPENDIX"))
        assertTrue(File("src/main/assets/licenses/Glasmio-NOTICE.txt").readText().contains("Copyright 2026 NEORUAA"))
        for(file in listOf("glass/GlassSurface.kt","icons/SfSymbol.kt"))assertTrue(File("src/main/java/io/github/neoruaa/glasmio/$file").readLines().first().contains("此文件已被修改"))
    }
    @Test fun independentMenusAndFinish(){
        for(style in Finish.entries) {
            val values=mapOf(Optics.preset to style.ordinal,Dial.Globe.key to 73,Dial.Clipboard.key to 5)
            val t=Optics.read(values)
            assertEquals(.95f,t.plateOpacity(Dial.Clipboard),.001f)
            assertEquals(.27f,t.plateOpacity(Dial.Globe),.001f)
            assertEquals(t,Optics.read(values+mapOf("blur_strength" to 100,"blur_mask_alpha" to 0,"blur_mask" to 2)))
            assertEquals(style.spread/12f,t.surfaceSoftness,.01f)
            assertEquals(0f,t.copy(enabled=false).surfaceSoftness,.01f)
            assertTrue(Dial.Globe.independent && Dial.Clipboard.independent)
        }
    }
    @Test fun individualDeleteAndRefresh(){
        val saved=ClipShelf()
        saved.collect(listOf("a","b","c"),true,1)
        saved.remove("b")
        assertEquals(listOf("a","c"),saved.collect(emptyList(),true,2))
        saved.remove("c")
        assertEquals(listOf("a"),saved.collect(listOf("a"),true,3))
        assertEquals(listOf("c","a"),saved.collect(listOf("c"),true,4))
    }
    @Test fun keyboardAndPreviewUseFusedGlass(){
        val src=File("src/main/java/by/sss/shouhunxiaogui")
        val impl=File(src,"LiquidGlass.kt").readText()
        val key=File(src,"KeyboardCrystal.kt").readText()
        assertTrue(key.contains("nativeFusedControlGlass("))
        assertTrue(key.contains("drawGlassHighlight("))
        assertTrue(File(src,"KeySurface.kt").readText().contains("GlassKeyFace("))
        assertTrue(File(src,"MaterialSettings.kt").readText().contains("GlassKeyFace("))
        assertTrue(impl.contains("KeyboardPlate(ink,scene.field,outline)"))
        assertFalse(File(src,"IOSKeyboard.kt").readText().contains("captureGlass("))
        assertFalse(File(src,"KeySurface.kt").readText().contains(".lens("))
        assertTrue(File("src/main/res/drawable-nodpi/settings_wallpaper.webp").length()>50000)
    }
    @Test fun plateAndLegacyIsolation(){
        val src=File("src/main/java/by/sss/shouhunxiaogui")
        val service=File(src,"IOSKeyboardService.kt").readText().substringAfter("private fun windowStyle()").substringBefore("private val lookListener")
        assertTrue(service.contains("setBackgroundBlurRadius(0)"))
        assertFalse(service.contains("isCrossWindowBlurEnabled"))
        assertTrue(service.contains("BlurCompat.apply(this)"))
        assertTrue(service.contains("clearFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND)"))
        val host=File(src,"LiquidGlass.kt").readText()
        assertTrue(host.contains("if(ink.liquid)SettingsWallpaper(ink,"))
        assertTrue(host.contains("Modifier.matchParentSize().background(Color.White)"))
        assertTrue(host.contains("PlateResponse(ink,scene.content,light)"))
        val t=Optics.read(mapOf(Dial.Frost.key to 0,Dial.Base.key to 0))
        assertEquals(0f,t.surfaceSoftness,.001f)
        assertEquals(1f,t.copy(enabled=false).plateAlpha,.001f)
    }
    @Test fun blurAndKeyLimits(){
        for(style in Finish.entries){
            val t=Optics(style)
            assertEquals(.65f,t.responseAlpha,.001f)
            assertEquals(0f,t.copy(enabled=false).responseAlpha,0f)
            assertEquals(0f,t.copy(values=mapOf(Dial.Material to 0)).responseAlpha,0f)
            assertEquals(13f,t.edgeReach,.001f)
            assertTrue(t.edgeMaterial in .28f..1f)
            assertEquals(style.base/100f,t.plateAlpha,0f)
            for(dark in listOf(true,false)){
                val a=(0..100).map {t.copy(values=mapOf(Dial.Keys to it)).capAlpha(dark,false)}
                assertEquals(0f,a.first(),.001f)
                assertEquals(1f,a.last(),.001f)
                assertTrue(a.zipWithNext().all {it.first<it.second})
                assertEquals(1f,t.capAlpha(dark,true),.001f)
                assertEquals(1f,t.copy(enabled=false).capAlpha(dark,false),.001f)
            }
        }
        assertTrue(Dial.Keys.independent)
        assertTrue(Optics(Finish.Clear).edgeMaterial<Optics(Finish.Large).edgeMaterial)
    }
    @Test fun noFixedBackdropAfterUpgrade(){
        for(style in Finish.entries){
            val old=mapOf(Optics.preset to style.ordinal,"lgBase" to 100,Dial.Keys.key to 78)
            val t=Optics.read(old)
            assertEquals(style.base/100f,t.plateAlpha,0f)
            assertEquals(.78f,t.capAlpha(false,false),.001f)
            assertEquals(.3f,Optics.read(old+mapOf(Dial.Base.key to 30)).plateAlpha,.001f)
            assertEquals(0f,Optics.read(old+mapOf(Dial.Frost.key to 0)).surfaceSoftness,.001f)
        }
        val src=File("src/main/java/by/sss/shouhunxiaogui")
        val paint=File(src,"KeyboardCrystal.kt").readText()+File(src,"LiquidGlass.kt").readText()
        assertFalse(paint.contains("crystalField"))
        assertFalse(paint.contains("plateUnderlay"))
        assertFalse(paint.contains("Brush.linearGradient"))
        assertFalse(paint.contains("if(t.plateAlpha==0f)"))
        assertTrue(File(src,"IOSKeyboardService.kt").readText().contains("ColorDrawable(android.graphics.Color.TRANSPARENT)"))
    }
    @Test fun topCornersMatchTheShader(){
        val density=androidx.compose.ui.unit.Density(3f)
        for(level in listOf(0,25,60,76,100)){
            val radius=Optics(values=mapOf(Dial.Corners to level)).corners
            val shape=keyboardOutline(radius.dp)
            val actual=io.github.neoruaa.glasmio.glass.render.optics.glassCornerRadii(shape,androidx.compose.ui.geometry.Size(1200f,1030f),androidx.compose.ui.unit.LayoutDirection.Ltr,density)
            assertArrayEquals(floatArrayOf(radius*3f,radius*3f,0f,0f),actual,.01f)
        }
    }
    @Test fun zeroTintKeepsGlass(){
        for(finish in Finish.entries){
            val clear=Optics(finish,values=mapOf(Dial.Base to 0))
            val full=Optics(finish,values=mapOf(Dial.Base to 100))
            assertEquals(0f,clear.plateAlpha,0f)
            assertEquals(1f,full.plateAlpha,0f)
            assertTrue(clear.corners>0f && clear.edgeReach>0f && clear.responseAlpha>0f)
            assertEquals(clear.edgeMaterial,full.edgeMaterial,0f)
            assertEquals(clear.responseAlpha,full.responseAlpha,0f)
            assertEquals(clear.edgeReach,full.edgeReach,0f)
            assertEquals(clear.corners,full.corners,0f)
        }
    }
    @Test fun layerSamplingOrder(){
        val src=File("src/main/java/by/sss/shouhunxiaogui")
        val paint=File(src,"LiquidGlass.kt").readText()
        val glass=paint.indexOf("KeyboardPlate(ink,scene.field,outline)")
        val base=paint.indexOf("keys.layerBackdrop(scene.content,reuseContent=true)",glass)
        val keys=paint.indexOf("content()",base)
        val response=paint.indexOf("if(interactive)PlateResponse(ink,scene.content,light)")
        assertTrue(glass>=0 && base>glass && keys>base && response>keys)
        assertFalse(paint.contains("plateAlpha>"))
        assertTrue(paint.contains("base.keyboardRim(ink,outline)"))
        assertTrue(paint.contains("layerBackdrop(field,reuseContent=true)"))
        assertFalse(paint.contains("drawLayer(source.graphicsLayer)"))
        assertTrue(paint.contains("alpha=d*t.responseAlpha"))
        assertTrue(BoardEdgeProgram.contains("nativeGlassDisplacement(field.x"))
        assertTrue(BoardEdgeProgram.contains("nativeCasdfHighlightCoverage(field.x"))
    }
    @Test fun referenceKeyLuminance(){
        val opacity=Optics().capAlpha(false,false)
        for(behind in listOf(202,209,218)){
            val Y=behind+(255-behind)*opacity
            assertTrue(Y in 250f..255f)
        }
    }
    @Test fun nativeControlIntegration(){
        val src=File("src/main/java/by/sss/shouhunxiaogui")
        val controls=File(src,"ModernControls.kt").readText()
        assertTrue(controls.contains("GlasmioSwitch("))
        assertTrue(controls.contains("GlasmioSegmentedControl("))
        assertTrue(File(src,"Frost.kt").readText().contains("GlasmioSlider("))
        val ui=File("src/main/java/io/github/neoruaa/glasmio/ui")
        assertTrue(File(ui,"GlassControls.kt").readText().contains("NativeControlLensStyle.SwitchThumb"))
        assertTrue(File(ui,"GlasmioSlider.kt").readText().contains("NativeControlLensStyle.SliderThumb"))
    }
}
