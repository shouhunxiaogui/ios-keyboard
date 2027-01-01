package by.sss.shouhunxiaogui

import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import java.lang.reflect.Proxy
import org.junit.Assert.*
import org.junit.Test

class MaterialSyncTest {
    private val levels=mapOf(Finish.Auto to 80,Finish.Clear to 44,Finish.Small to 64,Finish.Medium to 84,Finish.Large to 94)

    @Test fun presetControlsTheEntirePlate(){
        for(dark in listOf(false,true)) {
            val under=if(dark)Color.White else Color(0xff92b488)
            val colors=levels.map { (style,level)->
                val value=Optics.read(mapOf(Optics.preset to style.ordinal))
                val plate=value.boardColor(dark)
                assertEquals(level,value.level(Dial.Base))
                assertEquals(level/100f,plate.alpha,.002f)
                assertEquals(style.keyFill,value.level(Dial.Keys))
                plate.compositeOver(under).toArgb()
            }
            assertEquals(5,colors.toSet().size)
        }
    }

    @Test fun liveDraftMatchesFinalKeyboard(){
        for(style in Finish.entries)for(d in Dial.entries){
            val start=mapOf(Optics.preset to style.ordinal)
            val saved=Optics.read(start)
            try {
                for(level in listOf(0,36,95,100)){
                    OpticsDraft.update(d,level)
                    val live=OpticsDraft.resolve(saved)
                    assertEquals(Optics.read(start+mapOf(d.key to level)),live)
                    assertEquals(level,live.level(d))
                }
            } finally {OpticsDraft.clear(d)}
            assertSame(saved,OpticsDraft.resolve(saved))
        }
    }

    @Test fun switchesResetOldTintAndKeepIndependentControls(){
        val db=mutableMapOf<String,Any>(Dial.Base.key to 0,Dial.Keys.key to 77,Dial.Corners.key to 54,Dial.Clipboard.key to 24,Dial.Globe.key to 6,Optics.enable to false)
        val type=SharedPreferences::class.java
        val editor=Proxy.newProxyInstance(type.classLoader,arrayOf(SharedPreferences.Editor::class.java)){proxy,method,args->
            when(method.name){
                "putInt","putBoolean"->{db[args!![0] as String]=args[1];proxy}
                "remove"->{db.remove(args!![0] as String);proxy}
                "apply"->null
                else->error(method.name)
            }
        }
        val prefs=Proxy.newProxyInstance(type.classLoader,arrayOf(type)){_,method,_->
            when(method.name){"edit"->editor;"getAll"->db.toMap();else->error(method.name)}
        } as SharedPreferences
        for(style in listOf(Finish.Large,Finish.Clear,Finish.Auto,Finish.Medium,Finish.Small)){
            db[Dial.Base.key]=0
            Optics.pick(prefs,style)
            val t=Optics.read(prefs.all)
            assertTrue(t.enabled)
            assertEquals(style,t.style)
            assertEquals(levels[style],t.level(Dial.Base))
            assertEquals(77,t.level(Dial.Keys))
            assertEquals(54,t.level(Dial.Corners))
            assertEquals(24,t.level(Dial.Clipboard))
            assertEquals(6,t.level(Dial.Globe))
        }
        Optics.matchReference(prefs)
        val ios=Optics.read(prefs.all)
        assertEquals(96,ios.level(Dial.Base))
        assertEquals(100,ios.level(Dial.Keys))
        assertEquals(76,ios.level(Dial.Corners))
        assertEquals(24,ios.level(Dial.Clipboard))
        assertEquals(6,ios.level(Dial.Globe))
        val plate=ios.boardColor(false).compositeOver(Color(0xff96959a))
        assertEquals(218f,255f*plate.red,2f)
        assertEquals(219f,255f*plate.green,2f)
        assertEquals(223f,255f*plate.blue,2f)
        Optics.pick(prefs,Finish.Auto,true)
        assertEquals(Optics.read(emptyMap<String,Any>()),Optics.read(prefs.all))
    }

    @Test fun alphaEndpointsAndDiffusion(){
        for(dark in listOf(true,false)){
            val base=Optics()
            val zero=base.copy(values=mapOf(Dial.Base to 0))
            val solid=base.copy(values=mapOf(Dial.Base to 100))
            assertEquals(0f,zero.boardColor(dark).alpha,0f)
            assertEquals(1f,solid.boardColor(dark).alpha,0f)
            assertEquals(1f,zero.copy(enabled=false).boardColor(dark).alpha,0f)
            assertEquals(solid.responseAlpha,zero.responseAlpha,0f)
            assertNotEquals(base.copy(values=mapOf(Dial.Fog to 0)).boardColor(dark),base.copy(values=mapOf(Dial.Fog to 100)).boardColor(dark))
        }
    }
}
