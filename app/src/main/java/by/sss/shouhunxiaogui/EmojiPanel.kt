package by.sss.shouhunxiaogui

import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch
import kotlin.math.*

@Composable
private fun SearchBox(ink:Ink,query:String,modifier:Modifier) {
    Row(modifier.clip(RoundedCornerShape(if(ink.liquid)22.dp else 10.dp)).prism(ink,if(ink.liquid)22.dp else 10.dp,if(ink.dark) ink.special else Color.White).padding(horizontal=9.dp),verticalAlignment=Alignment.CenterVertically) {
        Glyph("search",ink.muted,18.dp)
        Text(query.ifEmpty { "搜索表情符号" },modifier=Modifier.padding(start=5.dp),fontSize=16.sp,color=if(query.isBlank()) ink.muted else ink.text,maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}

@Composable
private fun CategoryIcon(id:Int,ink:Ink) {
    val color=ink.muted
    if(id<2) {Glyph(if(id==0) "clock" else "emoji",color,21.dp);return}
    Canvas(Modifier.size(21.dp)) {
        val k=size.width/24f
        scale(k,k,Offset.Zero) {
            val pen=Stroke(1.55f,cap=StrokeCap.Round,join=StrokeJoin.Round)
            fun line(a:Float,b:Float,c:Float,d:Float)=drawLine(color,Offset(a,b),Offset(c,d),1.55f,StrokeCap.Round)
            fun oval(x:Float,y:Float,w:Float,h:Float)=drawOval(color,Offset(x,y),Size(w,h),style=pen)
            fun dot(x:Float,y:Float)=drawCircle(color,1.25f,Offset(x,y))
            when(id) {
                2->{
                    oval(3.3f,6f,17.4f,15f);dot(8.3f,12f);dot(15.7f,12f);dot(12f,15f)
                    drawArc(color,75f,249f,false,Offset(1.6f,3f),Size(7f,7f),style=pen)
                    drawArc(color,216f,243f,false,Offset(15.4f,3f),Size(7f,7f),style=pen)
                    oval(8.4f,13.4f,7.2f,5.3f)
                }
                3->{
                    drawPath(Path().apply {moveTo(12f,7f);cubicTo(-2f,2f,3f,23.5f,10f,21f);lineTo(12f,20.5f);cubicTo(19.8f,25f,27f,2f,12f,7f);close()},color,style=pen)
                    line(12f,7f,10f,3f);drawPath(Path().apply {moveTo(12f,6f);quadraticTo(13f,1f,18f,1.5f);quadraticTo(17f,5f,12f,6f)},color)
                }
                4->{oval(2f,2f,20f,20f);line(2f,12f,22f,12f);line(12f,2f,12f,22f);drawPath(Path().apply { moveTo(5f,5f);quadraticTo(12f,12f,5f,19f);moveTo(19f,5f);quadraticTo(12f,12f,19f,19f) },color,style=pen)}
                5->{
                    drawRoundRect(color,Offset(2f,10f),Size(20f,8f),CornerRadius(2f),style=pen)
                    line(4f,10f,6.5f,4f);line(6.5f,4f,17.5f,4f);line(17.5f,4f,20f,10f);dot(6f,14f);dot(18f,14f);line(5f,18f,5f,21f);line(19f,18f,19f,21f)
                }
                6->{drawPath(Path().apply {moveTo(9f,17f);cubicTo(9f,14f,5f,13f,5f,9f);cubicTo(5f,-.2f,19f,-.2f,19f,9f);cubicTo(19f,13f,15f,14f,15f,17f);close()},color,style=pen);line(9.6f,19.5f,14.4f,19.5f);line(11f,22f,13f,22f)}
                7->{drawPath(Path().apply {moveTo(12f,21f);cubicTo(-8f,8f,7f,-2f,12f,7f);cubicTo(17f,-2f,32f,8f,12f,21f);close()},color,style=pen)}
                8->{line(5f,3f,5f,22f);drawPath(Path().apply {moveTo(5f,4f);cubicTo(11f,0f,14f,8f,20f,4f);lineTo(20f,14.5f);cubicTo(14f,18.5f,11f,10.5f,5f,14.5f)},color,style=pen)}
            }
        }
    }
}

@Composable
internal fun SearchPanel(ink:Ink,q:String,catalog:List<EmojiEntry>,head:Dp,foot:Dp,back:()->Unit,send:(String)->Unit) {
    val filtered=remember(catalog,q) { EmojiCatalog.search(catalog,q,0) }
    Row(Modifier.fillMaxWidth().height(head).padding(horizontal=8.dp,vertical=3.dp),verticalAlignment=Alignment.CenterVertically) {
        SearchBox(ink,q,Modifier.weight(1f).fillMaxHeight())
        Text("取消",fontSize=16.sp,color=ink.blue,modifier=Modifier.clickable { back() }.padding(horizontal=10.dp))
    }
    if(filtered.isEmpty()) Box(Modifier.height(foot).fillMaxWidth(),contentAlignment=Alignment.Center) {Text("未找到表情符号",color=ink.muted)}
    else key(q) { LazyRow(Modifier.height(foot).fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        items(filtered) { entry-> Box(Modifier.width(46.dp).fillParentMaxHeight().clickable {send(entry.value)},contentAlignment=Alignment.Center) {Text(entry.value,fontSize=28.sp)} }
    } }
}

private data class Strip(val group:Int,val entries:List<EmojiEntry>)

@Composable
internal fun EmojiPanel(ink:Ink,service:IOSKeyboardService,editor:KeyboardInput,group:Int,setGroup:(Int)->Unit,recent:List<String>,modifier:Modifier,search:()->Unit,send:(String)->Unit,back:()->Unit) {
    val titles=listOf("最近使用","笑脸与人物","动物与自然","食物与饮料","活动","旅行与地点","物品","符号","旗帜")
    val compact=LocalConfiguration.current.screenHeightDp<500
    val lines=if(compact) 3 else 4
    val scope=rememberCoroutineScope()
    val catalog=service.catalog
    val grouped=remember(catalog) {catalog.groupBy {it.group}}
    val recentList=remember(recent,catalog) {recent.map {v->catalog.firstOrNull {it.value==v || v in it.variants}?.copy(value=v) ?: EmojiEntry(0,v,v,emptyList())}}
    val strips=remember(grouped,recentList,lines) {buildList<Strip> {
        for (i in titles.indices) {
            val list=if(i==0) recentList else grouped[i].orEmpty()
            if(i==0 && list.isEmpty())repeat(4){add(Strip(0,emptyList()))}
            else list.chunked(lines).forEach {add(Strip(i,it))}
        }
    }}
    val starts=remember(strips) { titles.indices.map {id->strips.indexOfFirst {it.group==id}.coerceAtLeast(0)} }
    val scroller=rememberLazyListState(initialFirstVisibleItemIndex=starts[group])
    var variants by remember {mutableStateOf<List<String>>(emptyList())}
    val current by remember(strips) {derivedStateOf {strips.getOrNull(scroller.firstVisibleItemIndex)?.group ?: group}}
    LaunchedEffect(catalog.isNotEmpty()) {if(catalog.isNotEmpty())scroller.scrollToItem(starts[group])}
    LaunchedEffect(current) {if(catalog.isNotEmpty())setGroup(current)}
    val rise=remember {Animatable(6f)}
    LaunchedEffect(Unit){rise.animateTo(0f,spring(.9f,520f))}
    Box(modifier.fillMaxWidth().graphicsLayer {translationY=rise.value*density}) {
        Column(Modifier.fillMaxSize()) {
            SearchBox(ink,"",Modifier.fillMaxWidth().padding(horizontal=11.dp,vertical=5.dp).height(if(compact) 25.dp else 34.dp).clickable {service.tick("search");search()})
            if(!compact) Spacer(Modifier.height(10.dp))
            LazyRow(Modifier.fillMaxWidth().weight(1f).pointerInput(scroller) {
                detectVerticalDragGestures { change,dy->change.consume();scroller.dispatchRawDelta(-dy*1.4f) }
            },contentPadding=PaddingValues(horizontal=6.dp),state=scroller) {
                itemsIndexed(strips,key={i,col-> if(col.group==0) "recent:$i" else "${col.group}:${col.entries.first().value}"}) { index,strip->
                    Column(Modifier.width(if(compact) 39.dp else 51.dp).fillParentMaxHeight()) {
                        repeat(lines) { row ->
                            val entry=strip.entries.getOrNull(row)
                            when {
                                entry!=null -> {
                                    val interaction=remember(entry.value) {androidx.compose.foundation.interaction.MutableInteractionSource()}
                                    val down by interaction.collectIsPressedAsState()
                                    val factor by animateFloatAsState(if(down) 1.19f else 1f,spring(.72f,900f),label="pick")
                                    Box(Modifier.fillMaxWidth().weight(1f).combinedClickable(interactionSource=interaction,indication=null,onLongClick=if(entry.variants.isEmpty()) null else ({service.tick("hold");variants=(listOf(entry.value)+entry.variants).distinct()})) {send(entry.value)},contentAlignment=Alignment.Center) {Text(entry.value,fontSize=if(compact) 22.sp else 34.sp,maxLines=1,modifier=Modifier.scale(factor))}
                                }
                                strip.group==0 && recentList.isEmpty() && row==1 -> Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center) { Text("暂无记录"[index].toString(),color=ink.muted,fontSize=14.sp) }
                                else -> Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().height(if(compact) 33.dp else 44.dp).padding(horizontal=4.dp),verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.width(45.dp).fillMaxHeight().clickable {service.tick("ABC");back()},contentAlignment=Alignment.Center) {Text(if(editor.zh) "拼音" else "ABC",fontSize=15.sp,color=ink.text)}
                titles.forEachIndexed { i,title->
                    Box(Modifier.weight(1f).fillMaxHeight().semantics {contentDescription=title;selected=current==i}.clickable {service.tick("category");scope.launch { scroller.animateScrollToItem(starts[i]) }},contentAlignment=Alignment.Center) {
                        Box(Modifier.size(30.dp).background(if(i==current) ink.special.copy(alpha=.8f) else Color.Transparent,CircleShape),contentAlignment=Alignment.Center){CategoryIcon(i,ink)}
                    }
                }
                val board=remember{BoardGesture().apply {standalone=true}}
                KeySurface("delete","删除",Modifier.width(42.dp).fillMaxHeight(),ink,board,0,false,emptyList(),false,service,editor) {_,_->editor.erase()}
            }
        }
        if(variants.isNotEmpty()) {
            Box(Modifier.matchParentSize().background(Color.Black.copy(.12f)).clickable {variants=emptyList()})
            Row(Modifier.align(Alignment.Center).widthIn(max=295.dp).fillMaxWidth(.95f).shadow(6.dp,RoundedCornerShape(if(ink.liquid)23.dp else 14.dp)).prism(ink,if(ink.liquid)23.dp else 14.dp,ink.panel).padding(4.dp)) {
                variants.forEach { v->Box(Modifier.height(46.dp).weight(1f).clickable {send(v);variants=emptyList()},contentAlignment=Alignment.Center) {Text(v,fontSize=26.sp)} }
            }
        }
    }
}
