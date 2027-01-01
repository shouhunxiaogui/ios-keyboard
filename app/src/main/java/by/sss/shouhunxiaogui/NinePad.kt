package by.sss.shouhunxiaogui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

internal object NineLayout {
    val groups=listOf("分词","ABC","DEF","GHI","JKL","MNO","PQRS","TUV","WXYZ")
    val symbols=listOf("，","。","？","！","、","…","～","：","；","@","#","¥","（","）")
    val side=listOf("delete","clear9","latin9")
    fun bottom(showEmoji:Boolean)=if(!showEmoji)listOf(Key("123",1.5f),Key("space",6.5f),Key("enter",2f)) else listOf(Key("123",1.5f),Key("emoji",1.5f),Key("space",5f),Key("enter",2f))
}

@Composable
internal fun NinePad(ink:Ink,board:BoardGesture,service:IOSKeyboardService,e:KeyboardInput,showEmoji:Boolean,press:(String,Boolean)->Unit) {
    val manager=e.manager
    val choices=manager.syllables
    val active=e.composing && choices.isNotEmpty()
    val values=if(active) choices else NineLayout.symbols
    val scroll=rememberLazyListState()
    LaunchedEffect(manager.shownCode) {scroll.scrollToItem(0)}
    @Composable fun RowScope.button(id:String,label:String,units:Float=1f,variants:List<String> = emptyList()) {
        KeySurface(id,label,Modifier.weight(units).fillMaxHeight(),ink,board,0,false,variants,id=="enter" && !e.composing && e.enter.isNotBlank() && e.sendEnabled,service,e,press)
    }
    Column(Modifier.fillMaxSize().padding(horizontal=1.5.dp)) {
        Row(Modifier.fillMaxWidth().weight(3f)) {
            Box(Modifier.weight(1.55f).fillMaxHeight().padding(horizontal=3.dp,vertical=3.dp).background(ink.special,androidx.compose.foundation.shape.RoundedCornerShape(if(ink.liquid)10.dp else 6.dp))) {
                LazyColumn(Modifier.fillMaxSize(),state=scroll) {
                    items(values) { value->
                        val selected=active && manager.pinned==value
                        Box(Modifier.fillParentMaxWidth().fillParentMaxHeight(.25f).background(if(selected) ink.blue else Color.Transparent,RoundedCornerShape(6.dp)).clickable {
                            service.speech.keepDraft()
                            service.tick("candidate")
                            if(active)manager.pin(value) else press(value,true)
                        },contentAlignment=Alignment.Center) {
                            Text(value,fontSize=if(active && value.length>4) 14.sp else if(active) 17.sp else 21.sp,color=if(selected) Color.White else ink.text,maxLines=1,overflow=TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            Column(Modifier.weight(8.45f).fillMaxHeight()) {
                repeat(3) {row->
                    Row(Modifier.fillMaxWidth().weight(1f)) {
                        repeat(3) {col->
                            val index=row*3+col
                            val label=NineLayout.groups[index]
                            val variants=remember(index){if(index==0) listOf("1","'","-") else listOf((index+1).toString())+label.lowercase().map {it.toString()}}
                            button("nine${index+1}",label,2.15f,variants)
                        }
                        button(NineLayout.side[row],when(row){0->"删除";1->"重输";else->"英文"},2f)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f)) {
            NineLayout.bottom(showEmoji).forEach {key->
                val label=when(key.id){
                    "space"->if(e.composing) "选定" else "空格"
                    "enter"->if(e.composing) "确认" else e.enter.ifEmpty {"换行"}
                    "emoji"->"表情符号"
                    else->key.id
                }
                button(if(key.id=="emoji" && BlurCompat.isLandscape())"globe" else key.id,if(key.id=="emoji" && BlurCompat.isLandscape())"切换键盘" else label,key.units)
            }
        }
    }
}