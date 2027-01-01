package by.sss.shouhunxiaogui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

@Composable
internal fun Candidates(ink:Ink,values:List<Choice>,zh:Boolean,raw:String,height:Dp,expand:()->Unit,choose:(Choice)->Unit) {
    Row(Modifier.fillMaxWidth().height(height),verticalAlignment=Alignment.CenterVertically) {
        if(zh && values.isNotEmpty()) {
            val scroll=rememberLazyListState()
            LaunchedEffect(raw){ if(scroll.firstVisibleItemIndex!=0 || scroll.firstVisibleItemScrollOffset!=0)scroll.scrollToItem(0) }
            run {
                LazyRow(Modifier.weight(1f).fillMaxHeight(),state=scroll,contentPadding=PaddingValues(start=if(ink.liquid && raw.isBlank() && values.size in 1..8) 17.dp else 0.dp),verticalAlignment=Alignment.CenterVertically) {
                    itemsIndexed(values) { i,c ->
                        val active=i==0 && raw.isNotEmpty()
                        Box(Modifier.width(((Reference.cell(c)/3f+if(ink.liquid)1f else 0f)*LocalSizeFactor.current.coerceAtMost(1.075f)).coerceAtMost(280f).dp).fillParentMaxHeight().clickable {choose(c)}.padding(horizontal=2.dp,vertical=3.dp),contentAlignment=Alignment.Center) {
                            Box(Modifier.fillMaxWidth().heightIn(max=36.dp).fillMaxHeight().clip(RoundedCornerShape(if(ink.liquid)8.dp else 5.dp)).then(if(active && ink.liquid) Modifier.background(ink.normal) else Modifier.background(if(active) (if(ink.dark) ink.normal else Color(0xfff9f8fd)) else Color.Transparent)),contentAlignment=Alignment.Center) {
                                Text(c.word,modifier=Modifier.offset(y=if(c.emoji) 0.dp else if(ink.liquid)2.dp else 2.8.dp),color=ink.text,fontSize=if(c.emoji) 20.sp else if(c.word==raw) 16.sp else if(ink.liquid)18.7.sp else 18.3.sp*LocalSizeFactor.current.coerceAtMost(1.11f),maxLines=1,overflow=TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
            Box(Modifier.width(44.dp).fillMaxHeight().semantics {contentDescription="展开候选词"}.clickable {expand()},contentAlignment=Alignment.Center) {Glyph("down",ink.text,22.dp)}
        } else if(values.isNotEmpty()) {
            repeat(3) { i->
                if(i!=0) Box(Modifier.width(.6.dp).height(24.dp).background(ink.special.copy(alpha=.6f)))
                val c=values.getOrNull(i)
                Box(Modifier.weight(1f).fillMaxHeight().clickable(enabled=c!=null) {c?.let(choose)},contentAlignment=Alignment.Center) {Text(c?.word.orEmpty(),fontSize=if(c?.emoji==true) 21.sp else 17.sp,maxLines=1,overflow=TextOverflow.Ellipsis,color=ink.text)}
            }
        }
    }
}

@Composable
internal fun ExpandedCandidates(ink:Ink,values:List<Choice>,raw:String,compact:Boolean,close:()->Unit,choose:(Choice)->Unit) {
    val batches=remember(values) { Reference.rows(values) }
    val base=if(ink.liquid)Color.Transparent else if(ink.dark) ink.base else Color(0xffcfd2d9)
    val size=if(compact) 35.dp else 44.dp
    Row(Modifier.fillMaxSize().background(base)) {
        LazyColumn(Modifier.weight(1f).fillMaxHeight()) {
            itemsIndexed(batches) { index,row ->
                Row(Modifier.fillMaxWidth().height(if(index==0 && !compact) 47.dp else size)) {
                    row.forEachIndexed { j,c ->
                        val on=index==0 && j==0 && raw.isNotEmpty()
                        Box(Modifier.weight(1f).fillMaxHeight().clickable {choose(c)}.padding(3.dp).background(if(on) ink.panel else Color.Transparent,RoundedCornerShape(6.dp)),contentAlignment=Alignment.Center) {
                            Text(c.word,color=ink.text,fontSize=if(c.emoji) 21.sp else 18.3.sp*LocalSizeFactor.current.coerceAtMost(1.11f),maxLines=1,overflow=TextOverflow.Ellipsis)
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(.35.dp).background(ink.shadow.copy(alpha=.8f)))
            }
        }
        Box(Modifier.width(44.dp).height(size).semantics {contentDescription="收起候选词"}.clickable {close()},contentAlignment=Alignment.Center) {Glyph("up",ink.text,22.dp)}
    }
}

@Composable
internal fun ManagedBar(ink:Ink,board:BoardGesture,manager:CandidateManager,zh:Boolean,height:Dp,expand:()->Unit,choose:(Choice)->Unit) {
    Candidates(ink,if(board.pad)emptyList() else manager.values,zh,manager.shownCode,height,expand,choose)
}
