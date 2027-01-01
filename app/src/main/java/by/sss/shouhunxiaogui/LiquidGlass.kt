package by.sss.shouhunxiaogui

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.layer.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.foundation.shape.CircleShape
import io.github.neoruaa.glasmio.glass.render.drawPlainBackdrop
import io.github.neoruaa.glasmio.glass.render.effects.lens
import kotlin.math.roundToInt
import androidx.compose.ui.unit.*
import io.github.neoruaa.glasmio.glass.*
import io.github.neoruaa.glasmio.core.*
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.*
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.glass.pressHighlightSpring

internal const val ThemeKey="ios27Glass"
internal val LocalPlateFoot=staticCompositionLocalOf {0.dp}
internal object ModernMetrics {
    fun candidateHeight(frame:Reference.Frame)=if(frame.compact)frame.head else 47.5f*frame.zoom
    fun footCurve(frame:Reference.Frame,width:Float)=if(frame.compact)0f else minOf(61f*frame.zoom,width*.15f)
    fun inset(width:Float)=(5.65f-(width-402f)*.057f).coerceIn(3.45f,6f)
    fun frame(width:Float,screen:Float,density:Float,nav:Float,profile:Int):Reference.Frame {
        val old=Reference.layout(width,screen,density,nav,profile)
        if(old.compact)return old
        val scale=minOf(density.coerceIn(width/440f,width/402f),screen/693f,density*1.26f).coerceAtLeast(0.1f)
        val zoom=when(profile){0->.94f;2->1.06f;3->1.115f;else->1f}
        val foot=(74.5f+((width/scale-402f)/19f).coerceIn(0f,2f))*zoom
        val bottom=(foot-nav/scale).coerceAtLeast(42f)
        return Reference.Frame(scale,56f*zoom,(37f*zoom).coerceAtLeast(36f),bottom,minOf(34.5f*zoom,bottom-14f),false,zoom)
    }
}

internal class GlassScene(val field:LayerBackdrop,val content:LayerBackdrop,val combined:Backdrop) {
    val layer get()=content.graphicsLayer
}
internal val LocalLiquidScene=staticCompositionLocalOf<GlassScene?>{null}
@Composable internal fun rememberScene():GlassScene {
    val field=rememberStaticLayerBackdrop()
    val content=rememberLayerBackdrop()
    val combined=rememberCombinedBackdrop(field,content)
    return remember(field,content,combined){GlassScene(field,content,combined)}
}

internal fun Modifier.captureGlass(scene:GlassScene,active:Boolean)=if(active && Build.VERSION.SDK_INT>=31) layerBackdrop(scene.content,reuseContent=true).trackBackdropPosition(scene.content) else this

@Composable internal fun LiquidHost(ink:Ink,scene:GlassScene,settings:Boolean=false,content:@Composable ()->Unit) {
    CompositionLocalProvider(LocalKeyEdges provides remember {io.github.neoruaa.glasmio.glass.render.highlight.GlassHighlightCache(24)},LocalLiquidScene provides scene,LocalGlassAppearance provides ink.tune.appearance,LocalGlassColors provides remember(ink.dark){defaultGlassColors(ink.dark)}) {
        GlasmioBackdropProvider(scene.field) {
            if(settings) {
                Box(Modifier.fillMaxSize()) {
                    if(ink.liquid)SettingsWallpaper(ink,Modifier.matchParentSize().layerBackdrop(scene.field,reuseContent=true).trackBackdropPosition(scene.field))
                    else Box(Modifier.matchParentSize().background(Color.White))
                    content()
                }
            } else if(!ink.liquid) {
                Box(Modifier.fillMaxWidth()) {content()}
            } else {
                val t=ink.tune
                val light=remember {PlateLight()}
                val outline=plateOutline(t)
                val interactive=t.appearance.usesRefraction
                val frame=Modifier.fillMaxWidth().plateLip(ink,outline).clip(outline)
                Box(if(interactive)frame.trackLight(light) else frame) {
                    KeyboardPlate(ink,scene.field,outline)
                    val keys=Modifier.fillMaxWidth()
                    Box(if(interactive)keys.layerBackdrop(scene.content,reuseContent=true) else keys) {content()}
                    if(interactive)PlateResponse(ink,scene.content,light)
                }
            }
        }
    }
}

private class PlateLight {
    var position by mutableStateOf(Offset.Zero)
    var down by mutableStateOf(false)
}

private fun Modifier.trackLight(light:PlateLight)=pointerInput(light) {
    try {
        awaitPointerEventScope {
            while(true) {
                val event=awaitPointerEvent(PointerEventPass.Initial)
                val point=event.changes.lastOrNull {it.pressed}
                if(point!=null)light.position=point.position
                light.down=point!=null
            }
        }
    } finally {light.down=false}
}

@Composable private fun PlateResponse(ink:Ink,field:Backdrop,light:PlateLight) {
    val lift=animateFloatAsState(if(light.down)1f else 0f,if(light.down)tween(62) else pressHighlightSpring(),label="plate response")
    val active by remember {derivedStateOf {lift.value>.002f}}
    if(!active)return
    val t=ink.tune
    val extent=104.dp
    val highlight=remember {if(Build.VERSION.SDK_INT>=36)PressHighlightRenderer() else null}
    Box(Modifier.offset {
        val p=light.position
        IntOffset((p.x-extent.toPx()/2).roundToInt(),(p.y-extent.toPx()/2).roundToInt())
    }.size(extent).graphicsLayer {
        val d=lift.value.coerceIn(0f,1f)
        alpha=d*t.responseAlpha;scaleX=.86f+.14f*d;scaleY=scaleX
    }.drawPlainBackdrop(
        backdrop=field,shape={CircleShape},effects={
            lens(37.dp.toPx()*t[Dial.Depth],13.dp.toPx()*t[Dial.Bend],depthEffect=true,chromaticAberration=true,outerRefractionHeight=9.dp.toPx(),outerRefractionAmount=6.dp.toPx()*t[Dial.Bend])
        },onDrawSurface={
            val intensity=t[Dial.Highlight]*lift.value.coerceIn(0f,1f)
            if(highlight!=null && Build.VERSION.SDK_INT>=36) {
                highlight.draw(this,intensity,center,isDark=ink.dark,clear=t.style==Finish.Clear)
            } else {
                val shine=Color.White.copy(intensity*(if(ink.dark).18f else .28f))
                drawCircle(Brush.radialGradient(listOf(shine,Color.Transparent),radius=size.minDimension*.5f))
            }
        }
    ))
}

@Composable internal fun BoxScope.KeyboardPlate(ink:Ink,field:LayerBackdrop,outline:Shape) {
    val t=ink.tune
    val substrate=remember(t,ink.dark){t.boardColor(ink.dark)}
    val base=Modifier.matchParentSize().layerBackdrop(field,reuseContent=true)
    val optic=if(t.enabled)base.keyboardRim(ink,outline) else base
    Box(optic.background(substrate))
}

@Composable internal fun BoxScope.PanelPlate(ink:Ink,dial:Dial,radius:Dp) {
    val opacity=ink.tune.plateOpacity(dial)
    Box(Modifier.matchParentSize().graphicsLayer {alpha=opacity}.glassPane(ink,radius,ink.panel,LocalLiquidScene.current?.field,large=dial==Dial.Clipboard,paint=if(dial==Dial.Clipboard).76f else .62f))
}

@Composable internal fun Modifier.glassPane(ink:Ink,radius:Dp,tint:Color,source:Backdrop?,large:Boolean=false,paint:Float?=null,contact:State<Float>?=null,point:Offset=Offset.Unspecified,solid:Boolean=false):Modifier {
    val t=ink.tune
    val shape=remember(radius){RoundedCornerShape(radius)}
    if(!ink.liquid || tint.alpha==0f)return background(tint,shape)
    val material=t.recipe(!large && radius<=15.dp,large)
    val amount=paint ?: if(solid)tint.alpha else t[Dial.Panels]
    if(source==null || !t.enabled || Build.VERSION.SDK_INT<31) {
        val alpha=if(!t.enabled || solid)1f else (.52f+amount*.46f)
        return background(tint.copy(alpha=alpha),shape).border(.6.dp,Color.White.copy(alpha=.52f*t[Dial.Highlight]),shape)
    }
    val renderer=rememberNavigationInnerShadows(true)
    val opacity=amount
    val opticalShape:Shape=remember(radius){ContinuousRoundedRectangle(radius)}
    val press:((Size)->SampledPressHighlight?)?=if(contact==null)null else { size->
        val p=contact.value.coerceIn(0f,1f)
        if(p==0f)null else {
            val f=if(point.isSpecified)Offset((point.x/size.width.coerceAtLeast(1f)).coerceIn(0f,1f),(point.y/size.height.coerceAtLeast(1f)).coerceIn(0f,1f)) else Offset(.5f,.5f)
            SampledPressHighlight(GlassPressHighlight(p,f,p,0f),Rect(Offset.Zero,size))
        }
    }
    val glow=remember(contact){if(contact!=null && Build.VERSION.SDK_INT>=36) PressHighlightRenderer() else null}
    val glowPass:(DrawScope.()->Unit)?=if(glow==null || contact==null)null else ({
        val position=if(point.isSpecified)point else center
        glow.draw(this,contact.value.coerceIn(0f,1f),position,isDark=ink.dark,clear=material==NavigationGlassMaterial.Clear)
    })
    return navigationGlassBackgroundResolved(
        backdrop=source,shape={opticalShape},containerColor=tint,navigationMaterial=true,innerShadows=renderer,
        isDark=ink.dark,appearance=t.appearance,material=material,pressProgressState=contact,
        blurRadius=if(t.level(Dial.Frost)==50)Dp.Unspecified else material.frostRadius*(2f*t[Dial.Frost]),
        materialPaintAlpha=t[Dial.Material],highlightAlphaMultiplier=t[Dial.Highlight],innerShadowAlpha=t[Dial.Rim],
        highlightAngle=(t[Dial.Direction]-.5f)*360f,shadowAlpha=t[Dial.Shadow]*(if(large).62f else .93f),
        lensScale=t[Dial.Bend]*2f,depthScale=(t[Dial.Depth]*2f).coerceAtLeast(.01f),
        sampledPressHighlight=press,pressOverlay=glowPass,fusePressOverlayIntoCompletion=true,overlayColor=tint.copy(alpha=opacity),
        overlayColorProvider=if(contact==null)null else ({tint.copy(alpha=opacity*(1f-.42f*contact.value.coerceIn(0f,1f)))})
    )
}

@Composable internal fun Modifier.prism(ink:Ink,radius:Dp,tint:Color,raised:Boolean=false,progress:State<Float>?=null,point:Offset=Offset.Unspecified):Modifier {
    return glassPane(ink,radius,tint,LocalLiquidScene.current?.field,contact=progress,point=point,solid=raised || radius<=15.dp)
}

@Composable internal fun Modifier.lens(ink:Ink,radius:Dp,base:Color,scene:GlassScene?=LocalLiquidScene.current,blur:Dp=8.dp):Modifier {
    if(!ink.liquid)return background(base,RoundedCornerShape(radius))
    return glassPane(ink,radius,base,scene?.combined,large=blur>=10.dp)
}

@Composable internal fun Modifier.cap(ink:Ink,bg:Color,pressed:Boolean,standalone:Boolean):Modifier {
    if(!ink.liquid)return drawBehind {if(!standalone)drawRoundRect(ink.shadow,Offset(0f,1.1.dp.toPx()),size,CornerRadius(5.4.dp.toPx()))}.background(bg,RoundedCornerShape(5.4.dp))
    val depth=animateFloatAsState(if(pressed)1f else 0f,if(pressed)tween(62) else pressHighlightSpring(),label="keyPress")
    val scale=ink.tune[Dial.Spring]*2f
    return graphicsLayer {
        val p=depth.value*scale
        scaleX=1f+.035f*p;scaleY=1f+.054f*p
        translationY=-1.4.dp.toPx()*p
    }
}
