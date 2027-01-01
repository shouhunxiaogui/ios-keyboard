package by.sss.shouhunxiaogui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*

import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalConfiguration

import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import io.github.neoruaa.glasmio.ui.controlLensBackground

internal val LocalCaps=staticCompositionLocalOf<ImageBitmap?> {null}
@Composable internal fun ModernSymbol(index:Int,fg:Color,modifier:Modifier=Modifier,scale:Float=1f){
    val caps=LocalCaps.current ?: return
    val filter=remember(fg){ColorFilter.tint(fg)}
    Canvas(modifier) {
        val actual=minOf(48.dp.toPx()*scale,size.width*(if(index==33)1.17f else 1.58f),size.height*(if(index==31 || index==32)1.57f else 1.36f)).toInt().coerceAtLeast(1)
        drawImage(caps,IntOffset(index%8*144,index/8*144),IntSize(144,144),IntOffset((size.width.toInt()-actual)/2,(size.height.toInt()-actual)/2),IntSize(actual,actual),colorFilter=filter,filterQuality=FilterQuality.Medium)
    }
}

@Composable internal fun BoxScope.ModernLabel(id:String,label:String,level:Int,fg:Color,zh:Boolean,find:Boolean,composing:Boolean) {
    val compact=LocalConfiguration.current.screenHeightDp<500 || LocalConfiguration.current.screenWidthDp>LocalConfiguration.current.screenHeightDp
    val scale=if(compact).82f else LocalSizeFactor.current.coerceIn(.94f,1.08f)
    val index=when {
        label.length==1 && label[0] in 'a'..'z' && id==label->"qwertyuiopasdfghjklzxcvbnm".indexOf(label[0])
        id=="shift" && level==0->26
        id=="delete"->27
        id=="emoji"->28
        id=="123"->29
        id=="enter" && (label=="换行" || label=="return")->30
        id=="globe"->31
        id=="space" && label=="空格"->33
        else->-1
    }
    if(index>=0)ModernSymbol(index,fg,Modifier.fillMaxSize(),scale)
    else if(id=="shift")Glyph(id,fg,23.dp*scale,level)
    else {
        val font=when {
            id.startsWith("stroke:")->24f
            id.startsWith("nine")->if(label.length>3)19f else 21f
            id.length==1->if(label[0].isUpperCase())22.5f else 23f
            id=="space"->18f
            label.length>=4->15.5f
            else->17.5f
        }
        Text(KeyAlign.label(label),color=fg,fontSize=(font*scale).sp,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
    if(id=="space" && zh && !find && !composing && label=="空格") {
        Text("拼",fontSize=10.sp,color=fg.copy(alpha=.25f),modifier=Modifier.align(Alignment.BottomEnd).padding(end=6.dp,bottom=3.dp))
    }
}

@Composable internal fun AppearanceButton(ink:Ink,scene:GlassScene,modifier:Modifier,onChange:(Boolean)->Unit) {
    val versions=remember {listOf(false to "iOS 18",true to "iOS 27")}
    val narrow=LocalConfiguration.current.screenWidthDp<355
    val width=if(narrow)126.dp else 142.dp
    val enabled=ink.liquid && ink.tune.enabled
    val selected=ink.liquid
    val optics=if(enabled)ink.tune.appearance else remember {io.github.neoruaa.glasmio.core.GlassAppearance(liquidGlassEnabled=false,reduceTransparency=true)}
    val source=if(ink.liquid)scene.combined else io.github.neoruaa.glasmio.glass.render.backdrops.rememberCanvasBackdrop(Color.White)
    CompositionLocalProvider(io.github.neoruaa.glasmio.core.LocalGlassAppearance provides optics) {
        Box(modifier.width(width).height(48.dp),contentAlignment=Alignment.Center) {
            io.github.neoruaa.glasmio.ui.GlasmioSegmentedControl(
                items=versions,selected=selected,onSelected={if(it!=selected)onChange(it)},height=34.dp,
                backdrop=source,modifier=Modifier.fillMaxWidth(),
                itemContent={version,checked->
                    val color=if(checked)ink.text else ink.muted.copy(.77f)
                    val density=androidx.compose.ui.platform.LocalDensity.current
                    val font=(if(narrow)12f else 13f)/density.fontScale.coerceAtLeast(1f)
                    Text(if(version)"iOS 27" else "iOS 18",fontSize=font.sp,fontWeight=if(checked)FontWeight.SemiBold else FontWeight.Medium,color=color,maxLines=1)
                }
            )
        }
    }
}

@Composable internal fun LiquidSwitch(on:Boolean,title:String,action:()->Unit) {
    val current by rememberUpdatedState(action)
    io.github.neoruaa.glasmio.ui.GlasmioSwitch(
        checked=on,
        modifier=Modifier.semantics {contentDescription=title},
        onCheckedChange={next->if(next!=on)current()}
    )
}

@Composable internal fun Modifier.settingsCard(ink:Ink,fill:Color,legacy:Int=12):Modifier {
    if(!ink.liquid)return clip(RoundedCornerShape(legacy.dp)).background(Color(0xfff5f5f8))
    val shape=remember {RoundedCornerShape(24.dp)}
    val layer=fill.copy(alpha=if(ink.tune.enabled).24f+.66f*ink.tune[Dial.Panels] else 1f)
    return glassPane(ink,24.dp,fill,LocalLiquidScene.current?.field,large=true).clip(shape).controlLensBackground(shape){drawRect(layer)}
}
