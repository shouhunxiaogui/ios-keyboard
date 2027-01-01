package by.sss.shouhunxiaogui

import org.junit.Assert.*
import org.junit.Test

class PrismTest {
    @Test fun plateDoesNotCaptureKeys() {
        val code=java.io.File("src/main/java/by/sss/shouhunxiaogui/LiquidGlass.kt").readText()
        val pass=code.substringAfter("fun BoxScope.KeyboardPlate(").substringBefore("fun BoxScope.PanelPlate")
        assertTrue(pass.contains("optic.background(substrate)"))
        assertFalse(pass.contains("scene.content"))
        assertFalse(pass.contains("content()"))
        assertFalse(BoardEdgeProgram.contains("first+px"))
    }
    @Test fun opticalLayerHasPassthrough() {
        assertTrue(BoardEdgeProgram.contains("half4 original = plate.eval(p)"))
        assertTrue(BoardEdgeProgram.contains("return original;"))
        assertTrue(BoardEdgeProgram.contains("!corner && p.y>reach"))
    }
    @Test fun referencePortrait() {
        for(nav in listOf(0f,48f,84f)) {
            val frame=ModernMetrics.frame(1320f,2868f,3f,nav,1)
            val header=ModernMetrics.candidateHeight(frame)
            assertEquals(1044f,(frame.step*4+frame.bottom+header)*frame.scale+nav,.01f)
            assertEquals(168f,(3f+header+5.5f)*frame.scale,.01f)
            assertEquals(183f,ModernMetrics.footCurve(frame,440f)*frame.scale,.01f)
        }
    }
    @Test fun landscapeDoesNotCutOffButtons() {
        val frame=ModernMetrics.frame(2868f,1320f,3f,0f,1)
        assertEquals(0f,ModernMetrics.footCurve(frame,956f),.01f)
        assertEquals(frame.head,ModernMetrics.candidateHeight(frame),.01f)
    }
    @Test fun compactHeaderKeepsKeyPitch() {
        for(profile in 0..3) {
            val frame=ModernMetrics.frame(1200f,2670f,3f,60f,profile)
            assertTrue(frame.head in 36f..42f)
            assertEquals(56f*frame.zoom,frame.step,.001f)
            assertTrue(frame.head>29f)
        }
    }
    @Test fun perimeterUsesDisplacedSamplesWithoutBlackFill() {
        assertTrue(BoardEdgeProgram.contains("plate.eval(q+blur+dispersion)"))
        assertTrue(BoardEdgeProgram.contains("plate.eval(q-blur-dispersion)"))
        assertFalse(BoardEdgeProgram.contains("shadowParams"))
        assertFalse(BoardEdgeProgram.contains("float4 shade"))
    }
}
