package by.sss.shouhunxiaogui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import io.github.neoruaa.glasmio.glass.rememberCrossWindowBackdrop

import io.github.neoruaa.glasmio.core.LocalGlassColors
import io.github.neoruaa.glasmio.glass.LocalGlassBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberCombinedBackdrop
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import io.github.neoruaa.glasmio.ui.LocalMenuPreviewRadius
import io.github.neoruaa.glasmio.ui.paddedMenuHeight
private val Finish.shortTitle get()=title.substringBefore(" ·")

@Composable private fun Wand(ink:Ink) {
    Canvas(Modifier.size(29.dp).background(ink.blue,RoundedCornerShape(8.dp))) {
        val k=size.width/29f
        fun line(x:Float,y:Float,u:Float,v:Float,width:Float) {
            drawLine(Color.White,Offset(x*k,y*k),Offset(u*k,v*k),width*k,StrokeCap.Round)
        }
        fun star(x:Float,y:Float,r:Float) {
            line(x-r,y,x+r,y,1.35f);line(x,y-r,x,y+r,1.35f)
        }
        val shape=Path().apply {
            moveTo(6.8f*k,20.5f*k);lineTo(17.5f*k,9.8f*k);lineTo(19.5f*k,11.8f*k);lineTo(8.8f*k,22.5f*k);close()
        }
        drawPath(shape,Color.White,style=Stroke(1.35f*k,join=StrokeJoin.Round))
        line(14.7f,12.6f,16.7f,14.6f,1.3f)
        star(9.1f,9.9f,2.5f);star(15f,5.8f,1.3f);star(21.8f,17.6f,1.9f)
    }
}

@Composable internal fun MaterialChoice(ink:Ink,choose:(Finish)->Unit) {
    val current=ink.tune.style
    var expanded by remember { mutableStateOf(false) }
    val scene=LocalLiquidScene.current
    val backdrop=if(scene==null)LocalGlassBackdrop.current else rememberCombinedBackdrop(
        rememberCrossWindowBackdrop(scene.field),rememberCrossWindowBackdrop(scene.content)
    )
    val density=LocalDensity.current
    val height=48.dp*density.fontScale.coerceIn(1f,1.45f)
    val listHeight=with(density){paddedMenuHeight(height.roundToPx()*Finish.entries.size)}
    Row(Modifier.fillMaxWidth().heightIn(min=54.dp).padding(horizontal=15.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
        Row(Modifier.weight(1f).heightIn(min=44.dp).clickable(interactionSource=null,indication=null,role=Role.Button,onClickLabel="选择玻璃材质"){expanded=true},verticalAlignment=Alignment.CenterVertically) {
            Wand(ink)
            Spacer(Modifier.width(11.dp))
            Text("玻璃材质",fontSize=17.sp,color=ink.text)
        }
        CompositionLocalProvider(LocalMenuPreviewRadius provides 19.dp) {
            GlasmioMenu(
                expanded=expanded,onExpandedChange={expanded=it},itemCount=Finish.entries.size,
                backdrop=backdrop,exportChildBackdrop=false,morphFromAnchor=true,
                menuWidth=260.dp,heightOverride=listHeight,reserveCheckmarkSpace=true,
                anchor={open->
                    Row(Modifier.heightIn(min=44.dp).semantics(mergeDescendants=true){stateDescription=current.shortTitle}
                        .clickable(interactionSource=null,indication=null,role=Role.Button,onClickLabel="选择玻璃材质",onClick=open)
                        .padding(start=10.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text(current.shortTitle,fontSize=16.sp,color=ink.blue,maxLines=1)
                        Spacer(Modifier.width(7.dp))
                        Canvas(Modifier.size(13.dp,18.dp)) {
                            val k=size.width/13f
                            val mark=Path().apply {
                                moveTo(2*k,6.6f*k);lineTo(6.5f*k,2.2f*k);lineTo(11*k,6.6f*k)
                                moveTo(2*k,11.4f*k);lineTo(6.5f*k,15.8f*k);lineTo(11*k,11.4f*k)
                            }
                            drawPath(mark,ink.blue,style=Stroke(1.65f*k,cap=StrokeCap.Round,join=StrokeJoin.Round))
                        }
                    }
                }
            ) {child,close->
                val scroll=rememberScrollState()
                Column(Modifier.verticalScroll(scroll,enabled=scroll.maxValue>0)) {
                    Finish.entries.forEach {item->
                        val checked=item==current
                        GlasmioMenuItem(title=item.shortTitle,checked=checked,backdrop=child,rowHeight=height,
                            fontWeight=if(checked)FontWeight.Medium else FontWeight.Normal,
                            onClick={close();if(!checked || !ink.tune.enabled)choose(item)},
                            trailing={
                                Text(if(item==Finish.Auto)"跟随尺寸" else item.title.substringAfter(" · "),fontSize=13.sp,
                                    color=LocalGlassColors.current.secondaryContent,maxLines=1,overflow=TextOverflow.Ellipsis,
                                    modifier=Modifier.widthIn(max=132.dp))
                            })
                    }
                }
            }
        }
    }
}
