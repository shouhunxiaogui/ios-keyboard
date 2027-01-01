package by.sss.shouhunxiaogui

import android.content.ClipboardManager
import android.content.ClipData
import android.content.ClipDescription
import android.os.Build
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import android.os.SystemClock
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import kotlin.math.abs

internal class DeleteGate {
    private var timer:Job?=null
    private var up=0L
    private var single:(()->Unit)?=null
    fun discard(){timer?.cancel();timer=null;single=null}
    fun flush(){val action=single;discard();action?.invoke()}
    fun pause(now:Long=SystemClock.uptimeMillis()):Boolean {
        if(now-up !in 0L..250L){flush();return false}
        timer?.cancel();timer=null;return single!=null
    }
    fun tap(scope:CoroutineScope,whenUp:Long=SystemClock.uptimeMillis(),action:()->Unit) {
        discard()
        single=action
        up=whenUp
        timer=scope.launch(start=CoroutineStart.UNDISPATCHED){delay(250);flush()}
    }
    fun armed(dx:Float,dy:Float,density:Float)=dx < -68f*density && abs(dy)<33f*density && -dx>2*abs(dy)
}

internal class ClipShelf {
    private val saved=mutableStateListOf<Pair<Long,String>>()
    private var purge:Job?=null
    fun expire(scope:CoroutineScope) {
        purge?.cancel()
        if(saved.isNotEmpty())purge=scope.launch {delay(600000);saved.clear()}
    }
    fun collect(texts:List<String>,remember:Boolean,now:Long):List<String> {
        saved.removeAll {now-it.first>600000}
        if(!remember)return texts
        texts.asReversed().forEach {s->
            if(s.length<=4096 && !s.all(Char::isDigit)) {
                saved.removeAll {it.second==s}
                saved.add(0,now to s)
            }
        }
        while(saved.size>10)saved.removeAt(saved.lastIndex)
        return (texts+saved.map {it.second}).distinct()
    }
    fun remove(value:String){saved.removeAll {it.second==value}}
    fun clear(){purge?.cancel();purge=null;saved.clear()}
}

private fun ClipData.texts()=(0 until minOf(itemCount,20)).mapNotNull {getItemAt(it).text?.toString()?.takeIf(String::isNotEmpty)}.distinct()

private fun ClipboardManager.removeCurrent(expected:ClipData,text:String):Boolean=runCatching {
    val live=primaryClip ?: return false
    if(Build.VERSION.SDK_INT>=26 && expected.description.timestamp!=live.description.timestamp)return false
    if(live.itemCount!=expected.itemCount || live.texts()!=expected.texts() || text !in live.texts())return false
    val remaining=(0 until live.itemCount).map {live.getItemAt(it)}.filterNot {it.text?.toString()==text}
    if(remaining.isEmpty()) {
        if(Build.VERSION.SDK_INT>=28)clearPrimaryClip() else setPrimaryClip(ClipData.newPlainText("",""))
    } else {
        val copy=ClipData(ClipDescription(live.description),remaining.first())
        remaining.drop(1).forEach {copy.addItem(it)}
        setPrimaryClip(copy)
    }
    true
}.getOrDefault(false)

@Composable
internal fun Clips(service:IOSKeyboardService,editor:KeyboardInput,ink:Ink,modifier:Modifier,close:()->Unit) {
    val manager=remember(service){service.getSystemService(ClipboardManager::class.java)}
    var snapshot by remember {mutableStateOf<ClipData?>(null)}
    var lines by remember {mutableStateOf<List<String>>(emptyList())}
    var current by remember {mutableIntStateOf(0)}
    var sensitive by remember {mutableStateOf(false)}
    var refresh by remember {mutableIntStateOf(0)}
    var pending by remember {mutableStateOf<String?>(null)}
    var error by remember {mutableStateOf(false)}
    val red=if(ink.dark)Color(0xffff6961) else Color(0xffc62927)
    LaunchedEffect(refresh) {
        if(editor.secret || editor.numeric || service.input!==editor){close();return@LaunchedEffect}
        val clip=runCatching {manager?.primaryClip}.getOrNull()
        snapshot=clip
        pending=null
        sensitive=clip?.description?.extras?.getBoolean("android.content.extra.IS_SENSITIVE",false)==true
        val texts=clip?.texts().orEmpty()
        current=texts.size
        lines=service.clips.collect(texts,!editor.privateMode && !sensitive,SystemClock.elapsedRealtime())
        service.clips.expire(service.scope)
    }
    fun remove(value:String,primary:Boolean) {
        if(service.input!==editor)return
        if(primary) {
            val match=snapshot
            if(match==null || manager?.removeCurrent(match,value)!=true) {
                error=true;refresh++;return
            }
            current=(current-1).coerceAtLeast(0)
            refresh++
        }
        service.clips.remove(value)
        lines=lines.filterNot {it==value}
        pending=null
        service.tick("delete")
    }
    Column(modifier.padding(horizontal=11.dp,vertical=5.dp)) {
        Row(Modifier.fillMaxWidth().height(44.dp),verticalAlignment=Alignment.CenterVertically) {
            Text("返回",color=ink.blue,fontSize=16.sp,modifier=Modifier.clickable {close()}.padding(10.dp))
            Spacer(Modifier.weight(1f))
            Text("剪贴板",fontSize=17.sp,color=ink.text,fontWeight=FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("刷新",color=ink.blue,fontSize=16.sp,modifier=Modifier.clickable {error=false;refresh++}.padding(10.dp))
        }
        if(error)Text("系统剪贴板已变化或不可写，未删除。",color=red,fontSize=13.sp,modifier=Modifier.padding(6.dp))
        if(lines.isEmpty())Box(Modifier.fillMaxWidth().weight(1f),contentAlignment=Alignment.Center){Text("剪贴板中没有文本",color=ink.muted,fontSize=15.sp)}
        else LazyColumn(Modifier.fillMaxWidth().weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)) {
            itemsIndexed(lines){i,text->
                val primary=i<current
                val confirming=primary && text==pending
                val tint=if(ink.dark) Color(0xff45454b) else Color.White
                val alpha=if(ink.liquid).97f-.42f*(1f-ink.tune.plateOpacity(Dial.Clipboard)) else .95f
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(if(ink.liquid)17.dp else 12.dp)).background(tint.copy(alpha))) {
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).clickable(enabled=!confirming,role=Role.Button,onClickLabel="粘贴") {
                            if(service.input===editor){service.tick("candidate");editor.manager.key(true){editor.paste(text)};close()}
                        }.padding(start=14.dp,end=6.dp,top=10.dp,bottom=10.dp)) {
                            Text(if(primary) "当前 · 轻点粘贴" else "最近使用",color=ink.blue,fontSize=12.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(if(sensitive) "••••••" else text.take(512),color=ink.text,fontSize=16.sp,lineHeight=21.sp,maxLines=if(confirming)1 else 3,overflow=TextOverflow.Ellipsis)
                        }
                        Text(if(confirming)"取消" else "删除",color=if(confirming)ink.blue else red,fontSize=15.sp,modifier=Modifier.clickable(role=Role.Button){
                            error=false
                            if(primary)pending=if(confirming)null else text else remove(text,false)
                        }.padding(horizontal=14.dp,vertical=15.dp))
                    }
                    if(confirming)Row(Modifier.fillMaxWidth().padding(start=14.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text("也将从系统剪贴板移除",fontSize=13.sp,color=ink.muted,modifier=Modifier.weight(1f))
                        Text("确认删除",fontSize=15.sp,color=red,modifier=Modifier.clickable(role=Role.Button){remove(text,true)}.padding(14.dp))
                    }
                }
            }
            if(lines.size>current)item {Text("清除最近记录",color=ink.blue,fontSize=15.sp,modifier=Modifier.clickable {service.clips.clear();lines=lines.take(current);pending=null}.padding(12.dp))}
        }
    }
}
