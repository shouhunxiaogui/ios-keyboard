package by.sss.shouhunxiaogui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import kotlin.math.*

internal val LocalSizeFactor=staticCompositionLocalOf {1f}

internal class Ink(val dark:Boolean,val windowGlass:Boolean=false,val liquid:Boolean=false,val tune:Optics=Optics()) {
    val base=if(windowGlass)Color.Transparent else if(dark) Color(0xff29292b) else Color(0xffd3d4dc)
    val normal=if(liquid) (if(dark) Color(0xff5b5b60) else Color(0xfffbfcfe)) else if(dark) Color(0xff6b6b6d) else Color.White
    val special=if(liquid) (if(dark)Color(0xff47474d) else Color(0xfff3f4f8)) else if(dark) Color(0xff454547) else Color(0xffacb0be)
    val text=if(dark) Color.White else Color.Black
    val muted=if(liquid)(if(dark) Color(0xffececf1) else Color(0xff34343a)) else if(dark) Color(0xffccd0d4) else Color(0xff52555e)
    val shadow=if(dark) Color(0xff111113) else Color(0xff818389)
    val pad=if(dark) Color(0xff49494c) else Color(0xffe8e9ec)
    val panel=if(dark) Color(0xff353537) else Color(0xfff7f8fa)
    val blue=if(dark) Color(0xff0a84ff) else Color(0xff007aff)
}

@Composable
internal fun Glyph(id:String,tint:Color,side:Dp=24.dp,level:Int=0) {
    val resource=when(id) {
        "globe" -> R.drawable.ref_globe
        "mic" -> R.drawable.ref_mic
        "delete" -> R.drawable.ref_delete
        "shift" -> if(level==0) R.drawable.ref_shift else 0
        "emoji" -> R.drawable.ref_emoji
        "up","down" -> R.drawable.ref_down
        else -> 0
    }
    if(resource!=0) {
        val ratio=when(id){"globe"->.88f;"mic"->.92f;"shift"->.89f;"delete"->.93f;"emoji"->.86f;else->.68f}
        Image(painterResource(resource),null,Modifier.size(side*ratio).rotate(if(id=="up") 180f else 0f),colorFilter=ColorFilter.tint(tint))
        return
    }
    Canvas(Modifier.size(side)) {
        val k=size.width/24f
        scale(k,k,Offset.Zero) {
            val pen=Stroke(1.6f,cap=StrokeCap.Round,join=StrokeJoin.Round)
            fun line(a:Float,b:Float,c:Float,d:Float) = drawLine(tint,Offset(a,b),Offset(c,d),1.6f,StrokeCap.Round)
            fun oval(x:Float,y:Float,w:Float,h:Float)=drawOval(tint,Offset(x,y),Size(w,h),style=pen)
            when(id) {
                "shift" -> {
                    val h=if(level==2) 17.5f else 21f
                    val arrow=Path().apply { moveTo(2f,11.6f);lineTo(12f,2f);lineTo(22f,11.6f);lineTo(17.3f,11.6f);lineTo(17.3f,h);lineTo(6.7f,h);lineTo(6.7f,11.6f);close() }
                    drawPath(arrow,tint,style=if(level==0) pen else Fill)
                    if(level==2) line(6.7f,21f,17.3f,21f)
                }
                "search" -> {oval(3f,3f,13f,13f);line(14.5f,14.5f,21f,21f)}
                "clock" -> {oval(2f,2f,20f,20f);line(12f,5.5f,12f,12f);line(12f,12f,16f,14f)}
                "left" -> {line(15f,4f,7f,12f);line(7f,12f,15f,20f)}
                "right" -> {line(9f,4f,17f,12f);line(17f,12f,9f,20f)}
                "check" -> {line(4f,12f,10f,18f);line(10f,18f,21f,5f)}
                "layout" -> {
                    drawRoundRect(tint,Offset(1f,5f),Size(22f,14f),CornerRadius(2f),style=pen)
                    val x=if(level==1) 4f else if(level==2) 9f else 6.5f
                    repeat(4) {i->repeat(2){j->drawCircle(tint,.93f,Offset(x+i*3.5f,9f+j*3f))}}
                    line(x+2f,15.5f,x+8.5f,15.5f)
                }
            }
        }
    }
}

internal data class Bubble(val rect:Rect,val items:List<String>,val left:Float,val cell:Float,val selected:Int=0)
internal class BoardGesture {
    var popup by mutableStateOf<Bubble?>(null)
    var pad by mutableStateOf(false)
    var searching=false
    var selecting=false
    var menu by mutableStateOf(false)
    var standalone=false
    val touch=MenuTouch()
    var nine=false
    var symbols=false
    var width by mutableIntStateOf(0)
    var origin=Offset.Zero
}

@Composable
internal fun Preview(board:BoardGesture,ink:Ink) {
    val bubble=board.popup ?: return
    val many=bubble.items.size>1
    val density=LocalDensity.current
    val rect=bubble.rect
    val height=with(density){min(50.dp.toPx(),rect.top-1f).coerceAtLeast(29.dp.toPx())}
    val w=bubble.cell*bubble.items.size
    val growth=remember(many,rect.left,rect.top) { Animatable(if(many) .74f else .90f) }
    LaunchedEffect(growth) { growth.animateTo(1f,spring(.77f,1250f)) }
    val left=rect.left-bubble.left
    val right=rect.right-bubble.left
    val shape=remember(rect,w,height,bubble.left) { object:Shape {
        override fun createOutline(size:Size,layoutDirection:LayoutDirection,density:Density):Outline {
            val r=with(density){9.dp.toPx()}
            val a=height-r*1.35f
            val b=size.height
            return Outline.Generic(Path().apply {
                moveTo(r,0f);lineTo(w-r,0f);quadraticTo(w,0f,w,r);lineTo(w,a)
                cubicTo(w,height+r*.5f,right,height-r*.4f,right,height+r)
                lineTo(right,b-r*.6f);quadraticTo(right,b,right-r*.6f,b);lineTo(left+r*.6f,b);quadraticTo(left,b,left,b-r*.6f);lineTo(left,height+r)
                cubicTo(left,height-r*.4f,0f,height+r*.5f,0f,a);lineTo(0f,r);quadraticTo(0f,0f,r,0f);close()
            })
        }
    } }
    Box(Modifier.offset { IntOffset(bubble.left.roundToInt(),(rect.top-height).roundToInt()) }
        .requiredSize(with(density){w.toDp()},with(density){(height+rect.height).toDp()})
        .graphicsLayer { transformOrigin=TransformOrigin(((left+right)/2/w).coerceIn(0f,1f),1f);scaleY=growth.value;scaleX=growth.value }
        .shadow(5.dp,shape,false).then(Modifier.background(ink.normal,shape))) {
        Row(Modifier.fillMaxWidth().height(with(density){height.toDp()}).padding(vertical=3.dp)) {
            bubble.items.forEachIndexed { index,value->
                val active=many && index==bubble.selected
                Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal=1.dp).background(if(active) ink.blue else Color.Transparent,RoundedCornerShape(6.dp)),contentAlignment=Alignment.Center) {
                    Text(value,color=if(active) Color.White else ink.text,fontSize=if(value.length>2) 15.sp else if(many) 21.sp else if(ink.liquid)with(density){(height.toDp().value*.64f).coerceIn(20f,32f).sp} else if(with(density){height.toDp()}<40.dp) 25.sp else 32.sp,maxLines=1)
                }
            }
        }
    }
}

@Composable
internal fun KeySurface(id:String,label:String,modifier:Modifier,ink:Ink,board:BoardGesture,level:Int,preview:Boolean,options:List<String>,highlight:Boolean,service:IOSKeyboardService,editor:KeyboardInput,press:(String,Boolean)->Unit) {
    val scope=rememberCoroutineScope()
    val density=LocalDensity.current.density
    var pressed by remember { mutableStateOf(false) }
    var armed by remember { mutableStateOf(false) }
    var bounds by remember { mutableStateOf(Rect.Zero) }
    var job by remember { mutableStateOf<Job?>(null) }
    var consumed by remember { mutableStateOf(false) }
    val latest by rememberUpdatedState(press)
    val currentLabel by rememberUpdatedState(label)
    val currentOptions by rememberUpdatedState(options)
    val canPreview by rememberUpdatedState(preview)
    val special=id.length>1 && id!="space" && !id.startsWith("nine") && !id.startsWith("stroke:")
    val locked=id=="shift" && level>0
    val bg=when {armed->Color(0xffff453a);board.standalone && !pressed->Color.Transparent;board.pad->ink.pad;highlight->if(pressed) if(ink.liquid) Color(0xff0065d6) else ink.blue.copy(alpha=.65f) else ink.blue;locked->if(pressed) ink.pad else Color.White;ink.liquid->if(pressed) ink.special else ink.normal;special xor pressed->ink.special;else->ink.normal}
    val fg=when {armed->Color.White;id=="enter" && label=="发送" && !highlight->if(ink.dark) Color(0xffaaaaac) else Color(0xff555965);highlight->Color.White;locked->Color.Black;else->ink.text}
    fun show(items:List<String>) {
        val limit=(board.width-6*density).coerceAtLeast(1f)
        val cell=min(limit/items.size,if(items.any { it.length>2 }) 58*density else if(items.size>1) 37*density else max(bounds.width+20*density,52*density))
        val forward=bounds.center.x<board.width*.5f
        val values=if(forward) items else items.reversed()
        val index=if(forward) 0 else items.lastIndex
        val x=(bounds.center.x-(index+.5f)*cell).coerceIn(3*density,max(3*density,board.width-3*density-cell*items.size))
        board.popup=Bubble(bounds,values,x,cell,index)
    }
    fun clearTouch() {
        job?.cancel();job=null
        if(board.popup?.rect==bounds) board.popup=null
        if(id=="space" && pressed) { board.pad=false;board.selecting=false }
        pressed=false
    }
    DisposableEffect(id) { onDispose { clearTouch() } }
    
    val wideEdge=(id=="shift" || id=="delete" || id=="123" && board.symbols) && !editor.numeric && !board.nine
    val gap=if(wideEdge && board.symbols) 6.dp else if(wideEdge && ink.liquid) 10.8.dp else if(wideEdge) 14.5.dp else if(id=="#+=") 6.dp else 3.dp
    Box(modifier.onGloballyPositioned {
        if(id=="delete")service.deleteZone=it.boundsInRoot()
        if(ink.liquid && id.length==1 && id[0] in 'a'..'z') {
            val center=it.boundsInRoot().center
            service.swipeHost?.keyCenter(id[0]-'a',center.x,center.y)
        }
    }.semantics { contentDescription=label;role=Role.Button;onClick { service.tick(id);latest(id,false);true } }
        .pointerInput(id,board) {
            awaitEachGesture {
                val down=awaitFirstDown()
                down.consume()
                if(board.pad) { board.selecting=true;return@awaitEachGesture }
                service.speech.keepDraft()
                val origin=down.position
                var anchor=origin
                job?.cancel()
                board.popup=null
                pressed=true
                consumed=false
                service.tick(id)
                if(canPreview && id.length==1) show(listOf(currentLabel))
                if(id=="delete") {
                    val gate=service.edits
                    val canClear=!board.searching && service.options.getBoolean("eraseSlide",false)
                    val canClip=!board.searching && !editor.secret && !editor.numeric && service.options.getBoolean("clipDouble",false)
                    val second=canClip && gate.pause(down.uptimeMillis)
                    var moved=false
                    var resolved=false
                    if(!canClip && !canClear){latest(id,false);consumed=true}
                    job=scope.launch {
                        delay(510)
                        if(!pressed || moved || service.input!==editor)return@launch
                        gate.flush()
                        consumed=true
                        var n=0
                        while(isActive && pressed && service.input===editor) {
                            service.tick("repeat");latest(id,false);delay(if(n++<12)100L else 75L)
                        }
                    }
                    try {
                        while(true) {
                            val event=awaitPointerEvent()
                            val c=event.changes.firstOrNull { it.id==down.id } ?: break
                            if(c.isConsumed || event.changes.count {it.pressed}>1 || service.input!==editor)break
                            c.consume()
                            val delta=c.position-origin
                            if(abs(delta.y)>42*density || delta.x>42*density)break
                            if(delta.x < -20*density) {moved=true;job?.cancel()}
                            armed=canClear && !consumed && gate.armed(delta.x,delta.y,density)
                            if(!c.pressed) {
                                resolved=true
                                when {
                                    armed->{gate.discard();service.clearStrokes?.invoke();editor.clearField();service.tick("hold")}
                                    consumed || moved->gate.flush()
                                    second->{gate.discard();service.showClips=true}
                                    canClip->gate.tap(service.scope,c.uptimeMillis){if(service.input===editor)latest(id,false)}
                                    else->latest(id,false)
                                }
                                break
                            }
                        }
                    } finally {
                        if(second && !resolved)gate.discard()
                        armed=false;clearTouch()
                    }
                    return@awaitEachGesture
                }
                val variants=currentOptions
                if(!board.searching && (id=="space" || id=="emoji" || id=="globe" || variants.size>1)) {
                    job=scope.launch {
                        delay(if(id=="space")335L else 395L)
                        if(!pressed || service.input!==editor) return@launch
                        when {
                            id=="space" -> {board.pad=true;consumed=true;service.tick("hold")}
                            id=="emoji" || id=="globe" -> {board.menu=true;consumed=true;service.tick("hold")}
                            variants.size>1 -> {show(variants);consumed=true;service.tick("hold")}
                        }
                    }
                }
                try {
                    while(true) {
                        val event=awaitPointerEvent()
                        val change=event.changes.firstOrNull {it.id==down.id} ?: break
                        if(change.isConsumed) break
                        val pos=change.position
                        val pop=board.popup
                        change.consume()
                        if(board.pad && id=="space") {
                            if(event.changes.count { it.pressed }>1) board.selecting=true
                            val dx=((pos.x-anchor.x)/(8*density)).toInt()
                            val dy=((pos.y-anchor.y)/(19*density)).toInt()
                            if(dx!=0 || dy!=0) {
                                editor.move(dx,dy,board.selecting)
                                anchor+=Offset(dx*8*density,dy*19*density)
                            }
                        } else if(pop!=null && pop.rect==bounds && pop.items.size>1) {
                            if(pos.y>size.height+36*density) break
                            if(abs(pos.x-origin.x)>5*density || pos.y<0) {
                                val i=((bounds.center.x+pos.x-origin.x-pop.left)/pop.cell).toInt().coerceIn(pop.items.indices)
                                if(i!=pop.selected) board.popup=pop.copy(selected=i)
                            }
                        } else if(pos.x < -22*density || pos.x>size.width+22*density || abs(pos.y-origin.y)>58*density) break
                        if(!change.pressed) {
                            if(!board.pad) {
                                val visible=board.popup
                                if(visible!=null && visible.rect==bounds && visible.items.size>1) latest(visible.items[visible.selected],true)
                                else if(!consumed) latest(id,false)
                            }
                            break
                        }
                    }
                } finally {clearTouch()}
            }
        }.padding(start=if(id=="delete" && !board.standalone) gap else 3.dp,end=if(id=="shift" || id=="#+=" || id=="123" && board.symbols) gap else 3.dp)
        .padding(vertical=if(board.nine) (3f*LocalSizeFactor.current).dp else if(androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp<500) 3.dp else if(ink.liquid) 5.5.dp*LocalSizeFactor.current else ((Reference.pitch-Reference.face)/6f*LocalSizeFactor.current).dp)
        .onGloballyPositioned { val p=it.positionInRoot()-board.origin; bounds=Rect(p,it.size.toSize()) }
        .cap(ink,bg,pressed,board.standalone),contentAlignment=Alignment.Center) {
        if(ink.liquid && bg.alpha>0f)GlassKeyFace(ink,bg,pressed,armed || highlight || locked || board.pad)
        if(!board.pad) {
            if(ink.liquid) ModernLabel(id,label,level,fg,editor.zh,board.searching,editor.composing)
            else if(id=="emoji" || id=="globe" || id=="shift" || id=="delete") Glyph(id,fg,23.dp*LocalSizeFactor.current.coerceAtMost(1.11f),level)
            else if(id.startsWith("nine"))Text(label,fontSize=if(label.length==4) 20.sp else 21.sp,color=fg,maxLines=1)
            else if(id.startsWith("stroke:"))Text(label,fontSize=25.sp,color=fg,maxLines=1)
            else Text(KeyAlign.label(label),fontSize=when {id.length>1 -> if(label.length>=4) BlurCompat.keyLabelSize(15).sp else BlurCompat.keyLabelSizeDouble(15.5).sp;label.firstOrNull()?.isLowerCase()==true -> BlurCompat.keyLabelSize(24).sp;else -> BlurCompat.keyLabelSize(22).sp},color=fg,maxLines=1,overflow=TextOverflow.Ellipsis)
        }
    }
}

