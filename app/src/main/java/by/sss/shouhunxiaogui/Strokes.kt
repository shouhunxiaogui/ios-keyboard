package by.sss.shouhunxiaogui

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import kotlin.math.*

internal class StrokeIndex(private val data:ByteArray) {
    fun lookup(query:String):List<String> {
        if(query.isEmpty())return emptyList()
        val exact=LinkedHashSet<String>()
        val prefix=LinkedHashSet<String>()
        var p=0
        while(p<data.size) {
            val n=data[p].toInt() and 255
            val start=p+4
            p=start+n
            if(n<query.length || (n>query.length && prefix.size>=128))continue
            var i=0
            while(i<query.length && (query[i]=='?' || query[i].code==data[start+i].toInt()))i++
            if(i!=query.length)continue
            val cp=((data[start-3].toInt() and 255) shl 16) or ((data[start-2].toInt() and 255) shl 8) or (data[start-1].toInt() and 255)
            val value=String(Character.toChars(cp))
            if(n==query.length)exact.add(value) else prefix.add(value)
            if(exact.size>=128)break
        }
        return (exact.take(4)+prefix.take(12)+exact+prefix).distinct().take(160)
    }
}

internal object StrokePath {
    const val letters="hspnz?"
    const val symbols="一丨丿丶乛？"
    fun label(code:String)=code.map {symbols[letters.indexOf(it)]}.joinToString("")
    fun read(points:List<Offset>,unit:Float):Char {
        if(points.size<2)return 'n'
        val a=points.first()
        val b=points.last()
        val d=b-a
        val len=d.getDistance()
        val length=points.zipWithNext {u,v->(u-v).getDistance()}.sumOf {it.toDouble()}.toFloat()
        if(length<9*unit)return 'n'
        if(length>len*1.45f)return 'z'
        val bend=points.maxOf {p->abs((p.x-a.x)*d.y-(p.y-a.y)*d.x)}/len.coerceAtLeast(1f)
        if(bend>max(5*unit,len*.16f))return 'z'
        if(abs(d.y)<abs(d.x)*.48f)return 'h'
        if(abs(d.x)<abs(d.y)*.28f)return 's'
        return if(d.x*d.y<0f)'p' else 'n'
    }
}

@Composable
internal fun StrokeKeyboard(ink:Ink,board:BoardGesture,service:IOSKeyboardService,e:KeyboardInput,mode:Int,header:Dp,pitch:Dp,code:String,change:(String)->Unit,press:(String,Boolean)->Unit) {
    val result by produceState<Pair<String,List<String>>?>(null,code) {
        if(code.isNotEmpty()) {
            val index=service.strokes.await()
            value=code to withContext(Dispatchers.Default){index.lookup(code)}
        }
    }
    val words=result?.takeIf { it.first==code }?.second.orEmpty()
    val current by rememberUpdatedState(code)
    fun add(c:Char){if(current.length<84)change(current+c)}
    fun choose(word:String) {if(service.input!==e)return;change("");e.type(word,true)}
    fun dispatch(id:String,exact:Boolean) {
        when {
            id.startsWith("stroke:")->add(id.last())
            id=="resetStroke"->change("")
            id=="delete" && code.isNotEmpty()->change(code.dropLast(1))
            (id=="space" || id=="enter") && code.isNotEmpty()->words.firstOrNull()?.let(::choose)
            else->press(id,exact)
        }
    }
    @Composable fun RowScope.button(id:String,label:String,weight:Float=1f) {
        KeySurface(id,label,Modifier.weight(weight).fillMaxHeight(),ink,board,0,false,emptyList(),id=="enter" && code.isEmpty() && e.enter.isNotBlank() && e.sendEnabled,service,e,::dispatch)
    }
    Column(Modifier.fillMaxWidth().height(pitch*4+header)) {
        Row(Modifier.fillMaxWidth().height(header).padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically) {
            if(code.isEmpty()) Text(if(mode==1) "按笔顺逐笔书写，点按可输入点" else "按笔顺输入，未知笔画用 ？",color=ink.muted,fontSize=14.sp,modifier=Modifier.padding(start=8.dp))
            else {
                Text(StrokePath.label(code.takeLast(6)),color=ink.blue,fontSize=15.sp,maxLines=1,modifier=Modifier.padding(horizontal=6.dp))
                Box(Modifier.width(.5.dp).height(22.dp).background(ink.muted.copy(alpha=.35f)))
                if(words.isEmpty() && result?.first==code)Text("无匹配，试试重输",color=ink.muted,fontSize=14.sp,modifier=Modifier.padding(start=12.dp))
                else key(code) {LazyRow(Modifier.fillMaxHeight().weight(1f),verticalAlignment=Alignment.CenterVertically){
                    items(words){word->Box(Modifier.widthIn(min=44.dp).fillMaxHeight().clickable {service.tick("candidate");choose(word)},contentAlignment=Alignment.Center){Text(word,fontSize=23.sp,color=ink.text)}}
                }}
            }
        }
        Row(Modifier.fillMaxWidth().weight(3f).padding(horizontal=1.5.dp)) {
            Column(Modifier.weight(3f).fillMaxHeight()) {
                if(mode==1) {
                    val points=remember {mutableStateListOf<Offset>()}
                    Box(Modifier.fillMaxSize().padding(3.dp).background(if(ink.liquid)ink.normal else ink.normal.copy(.86f),androidx.compose.foundation.shape.RoundedCornerShape(if(ink.liquid)16.dp else 9.dp)).pointerInput(e){
                        awaitEachGesture {
                            val down=awaitFirstDown();down.consume();points.clear();points.add(down.position)
                            try {
                                while(true) {
                                    val p=awaitPointerEvent().changes.firstOrNull {it.id==down.id} ?: break
                                    if(p.isConsumed)break
                                    p.consume()
                                    if((p.position-points.last()).getDistance()>=2*density && points.size<512)points.add(p.position)
                                    if(!p.pressed) {
                                        service.speech.keepDraft();service.tick("stroke");add(StrokePath.read(points,density));break
                                    }
                                }
                            } finally {points.clear()}
                        }
                    },contentAlignment=Alignment.Center) {
                        if(points.isEmpty()) Text("笔画",color=ink.muted.copy(alpha=.28f),fontSize=32.sp)
                        Canvas(Modifier.fillMaxSize()) {
                            val faint=ink.muted.copy(alpha=.12f)
                            drawLine(faint,Offset(center.x,0f),Offset(center.x,size.height))
                            drawLine(faint,Offset(0f,center.y),Offset(size.width,center.y))
                            for(i in 1 until points.size)drawLine(ink.blue,points[i-1],points[i],4.dp.toPx(),StrokeCap.Round)
                        }
                    }
                } else {
                    repeat(2){r->Row(Modifier.fillMaxWidth().weight(1f)){repeat(3){c->
                        val index=r*3+c
                        button("stroke:"+StrokePath.letters[index],StrokePath.symbols[index].toString())
                    }}}
                    Row(Modifier.fillMaxWidth().weight(1f)){listOf("，","。","？").forEach {button(it,it)}}
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                listOf("delete" to "删除","resetStroke" to "重输",(if(mode==1) "stroke:?" to "？" else "latin9" to "英文")).forEach {(id,title)->Row(Modifier.weight(1f)){button(id,title)}}
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal=1.5.dp)) {
            button("123","123",1.7f);button("pinyin","拼音",1.7f)
            button("space",if(code.isNotEmpty()) "选定" else "空格",4.3f)
            button("enter",if(code.isNotEmpty()) "确认" else e.enter.ifEmpty {"换行"},2.3f)
        }
    }
}
