package by.sss.shouhunxiaogui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*

internal class MenuTouch {
    val rows=mutableMapOf<Int,Rect>()
    var hover by mutableIntStateOf(-1)
    var origin=Offset.Zero
    fun reset() {hover=-1;rows.clear()}
}

@Composable
internal fun GlobeKey(board:BoardGesture,ink:Ink,frame:Reference.Frame,open:()->Unit,choose:(Int)->Unit,tap:()->Unit) {
    val touch=board.touch
    val scope=rememberCoroutineScope()
    val show by rememberUpdatedState(open)
    val pick by rememberUpdatedState(choose)
    val click by rememberUpdatedState(tap)
    var pressed by remember {mutableStateOf(false)}
    val dim by animateFloatAsState(if(pressed || board.menu) 1f else 0f,tween(if(pressed) 0 else 140),label="globe")
    Box(Modifier.width(56.dp).fillMaxHeight().semantics {
        contentDescription="切换键盘";role=Role.Button
        onClick {click();true};onLongClick("选择键盘") {show();true}
    }.onGloballyPositioned {touch.origin=it.positionInRoot()}.pointerInput(board) {
        awaitEachGesture {
            val down=awaitFirstDown()
            down.consume()
            pressed=true
            var held=false
            var dragged=false
            val job=scope.launch {
                delay(380)
                held=true
                show()
            }
            try {
                while(true) {
                    val change=awaitPointerEvent().changes.firstOrNull {it.id==down.id} ?: break
                    if(change.isConsumed)break
                    change.consume()
                    val pos=change.position
                    if(held) {
                        if((pos-down.position).getDistance()>9.dp.toPx())dragged=true
                        if(dragged)touch.hover=touch.rows.entries.firstOrNull {it.value.contains(pos+touch.origin)}?.key ?: -1
                    } else if(pos.x !in -12.dp.toPx()..size.width+12.dp.toPx() || pos.y !in -12.dp.toPx()..size.height+12.dp.toPx())break
                    if(!change.pressed) {
                        if(!held)click()
                        else if(dragged) {
                            if(touch.hover>=0)pick(touch.hover) else board.menu=false
                        }
                        break
                    }
                }
            } finally {job.cancel();pressed=false;touch.hover=-1}
        }
    },contentAlignment=Alignment.Center) {
        Box(Modifier.offset(y=(frame.iconY-frame.bottom/2+.75f).dp)) {
            if(ink.liquid && !frame.compact)ModernSymbol(31,lerp(ink.text,ink.muted,dim),Modifier.size(38.dp),frame.zoom) else Glyph("globe",lerp(ink.muted,Color.Black,dim*.85f),if(ink.liquid && !frame.compact)30.5.dp else if(frame.compact) 23.dp else (Reference.globeSize*frame.zoom.coerceAtMost(1.1f)/.88f).dp)
        }
    }
}

@Composable
internal fun MicKey(speech:Dictation,ink:Ink,frame:Reference.Frame,tap:()->Unit) {
    val source=remember {MutableInteractionSource()}
    val down by source.collectIsPressedAsState()
    val progress by animateFloatAsState(if(speech.active) 1f else 0f,tween(if(speech.active) 105 else 145),label="dictation")
    val diameter=if(frame.compact) 34.dp else Reference.circle.dp*frame.zoom.coerceAtMost(1.1f)
    val circle=if(ink.dark) Color(0xffd1d2da) else Color(0xff52555e)
    val icon=if(ink.dark && ink.liquid)Color(0xff1d1d20) else if(ink.dark) ink.base else Color(0xffd8dbe4)
    Box(Modifier.width(56.dp).fillMaxHeight().semantics {
        contentDescription=if(speech.active) "结束听写" else "语音输入"
        stateDescription=speech.status
    }.clickable(interactionSource=source,indication=null,role=Role.Button,onClick=tap),contentAlignment=Alignment.Center) {
        Box(Modifier.offset(y=(frame.iconY-frame.bottom/2-.25f).dp).requiredSize(diameter),contentAlignment=Alignment.Center) {
            Box(Modifier.fillMaxSize().graphicsLayer {alpha=progress;scaleX=.86f+.14f*progress;scaleY=scaleX}.background(circle,CircleShape))
            Box(Modifier.graphicsLayer {alpha=if(down) .38f else if(speech.processing) .7f else 1f}) {
                if(ink.liquid && !frame.compact)ModernSymbol(32,lerp(ink.text,icon,progress),Modifier.size(38.dp),frame.zoom) else Glyph("mic",lerp(ink.muted,icon,progress),if(ink.liquid && !frame.compact)30.dp else if(frame.compact) 23.dp else (Reference.micSize*frame.zoom.coerceAtMost(1.1f)/.92f).dp)
            }
        }
    }
}