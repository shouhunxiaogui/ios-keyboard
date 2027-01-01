package by.sss.shouhunxiaogui

import android.os.Build
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import io.github.neoruaa.glasmio.glass.render.backdrops.*

@Composable internal fun MaterialStrip(saved:Ink) {
    val live=OpticsDraft.resolve(saved.tune)
    val ink=remember(saved,live){if(live==saved.tune)saved else Ink(saved.dark,liquid=saved.liquid,tune=live)}
    val previewScene=rememberScene()
    Box(Modifier.fillMaxWidth().height(132.dp).padding(horizontal=6.dp,vertical=8.dp)) {
        LiquidHost(ink,previewScene) {
            Column(Modifier.fillMaxSize().padding(horizontal=10.dp,vertical=6.dp)) {
                Row(Modifier.fillMaxWidth().weight(1f),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceEvenly) {
                    listOf("你","好","今天","一起","去").forEach { Text(it,fontSize=16.sp,color=ink.text) }
                }
                Row(Modifier.fillMaxWidth().height(47.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    listOf("q","w","e","r","t","y").forEach {letter->
                        Box(Modifier.weight(1f).fillMaxHeight(),contentAlignment=Alignment.Center) {
                            GlassKeyFace(ink,ink.normal,false,false)
                            Text(letter,fontSize=23.sp,color=ink.text)
                        }
                    }
                }
            }
        }
    }
}

@Composable internal fun MaterialSettings(ink:Ink,save:(String,Int)->Unit,match:()->Unit,choose:(Finish)->Unit,reset:()->Unit,toggle:()->Unit) {
    val t=ink.tune
    val card=if(ink.dark)Color(0xff292a30) else Color.White
    @Composable fun caption(title:String) {Text(title,fontSize=13.sp,fontWeight=FontWeight.Medium,color=ink.muted,modifier=Modifier.padding(start=15.dp,top=17.dp,bottom=7.dp))}
    @Composable fun group(title:String,entries:List<Dial>){
        caption(title)
        Column(Modifier.fillMaxWidth().settingsCard(ink,card)) {
            entries.forEach {d->key(d) {LevelRow(d.title,t.level(d),ink,d){save(d.key,it)}}}
        }
    }
    val message=when {
        !ink.liquid->"当前是 iOS 18。参数已保存，在首页切换到 iOS 27 后生效。"
        !t.enabled->"液态玻璃已关闭，使用实色材质。"
        Build.VERSION.SDK_INT<33->"本设备使用兼容材质。完整的实时折射需要 Android 13 或更高版本。"
        else->"切换材质会更新底板不透明度和扩散。拖动滑块实时预览，松手保存。"
    }
    Text(message,fontSize=13.sp,lineHeight=18.sp,color=ink.muted,modifier=Modifier.padding(horizontal=14.dp,vertical=8.dp))
    Column(Modifier.fillMaxWidth().settingsCard(ink,card)) {
        Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.weight(1f).heightIn(min=44.dp).clickable(onClick=toggle),contentAlignment=Alignment.CenterStart) {
                Text("液态玻璃",fontSize=17.sp,color=ink.text)
            }
            LiquidSwitch(t.enabled,"液态玻璃",toggle)
        }
    }
    Spacer(Modifier.height(12.dp))
    Column(Modifier.fillMaxWidth().settingsCard(ink,card)) {
        MaterialChoice(ink,choose)
    }
    if(ink.liquid) {
        Text("应用 iOS 27 参考配色与边缘",color=ink.blue,fontSize=16.sp,modifier=Modifier.padding(top=12.dp).fillMaxWidth().settingsCard(ink,card).clickable(onClick=match).padding(17.dp))
        Text("底板 96% · 键帽 100% · 恢复默认光影、折射和顶部圆角",fontSize=13.sp,color=ink.muted,modifier=Modifier.padding(horizontal=14.dp,vertical=6.dp))
    }
    group("浮层透明度 · 向左更实，向右更透",listOf(Dial.Clipboard,Dial.Globe))
    group("键盘底板",listOf(Dial.Base,Dial.Fog,Dial.Material,Dial.Corners))
    group("透镜与折射",listOf(Dial.Frost,Dial.Bend,Dial.Depth))
    group("光影",listOf(Dial.Highlight,Dial.Direction,Dial.Rim,Dial.Shadow))
    group("玻璃键帽",listOf(Dial.Keys,Dial.Round,Dial.Spring))
    group("设置界面",listOf(Dial.Panels))
    Text("恢复自动材质和默认参数",color=ink.blue,fontSize=16.sp,modifier=Modifier.padding(top=16.dp).fillMaxWidth().settingsCard(ink,card).clickable {reset()}.padding(17.dp))
}

@Composable internal fun LicenseScreen(ink:Ink) {
    val context=LocalContext.current
    val notice=remember {context.assets.open("licenses/Glasmio-NOTICE.txt").bufferedReader().use {it.readText()}}
    val license=remember {context.assets.open("licenses/Glasmio-Apache-2.0.txt").bufferedReader().use {it.readText()}}
    val card=if(ink.dark) Color(0xff212229) else Color.White
    SelectionContainer {
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(12.dp)){
            Column(Modifier.fillMaxWidth().settingsCard(ink,card).padding(18.dp)){
                Text("Glasmio",fontSize=23.sp,fontWeight=FontWeight.SemiBold,color=ink.text)
                Text("本应用使用 Glasmio 的液态玻璃渲染、材质及交互实现。",fontSize=15.sp,color=ink.text,modifier=Modifier.padding(vertical=8.dp))
                Text(notice.substringBefore("# Third-party notices").trim(),color=ink.text,fontSize=14.sp,lineHeight=21.sp)
            }
            Column(Modifier.fillMaxWidth().settingsCard(ink,card).padding(18.dp)) {
                Text("第三方致谢",fontWeight=FontWeight.SemiBold,color=ink.text,fontSize=18.sp)
                Text("AndroidLiquidGlass · Copyright 2025 Kyant\nCopyright 2026 Glasmio contributors\nCapsule 2.1.3、Shapes 1.2.1 · Kyant\n均采用 Apache License 2.0。",color=ink.text,fontSize=14.sp,lineHeight=21.sp,modifier=Modifier.padding(top=8.dp))
            }
            Column(Modifier.fillMaxWidth().background(card.copy(alpha=.94f),RoundedCornerShape(22.dp)).padding(18.dp)) {
                Text("Apache License 2.0",fontSize=19.sp,fontWeight=FontWeight.SemiBold,color=ink.text,modifier=Modifier.padding(bottom=12.dp))
                license.split("\n\n").forEach {para->Text(para,fontSize=14.sp,lineHeight=20.sp,color=ink.text,modifier=Modifier.padding(bottom=10.dp))}
            }
        }
    }
}
