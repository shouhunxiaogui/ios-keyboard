package by.sss.shouhunxiaogui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot

class MainActivity:ComponentActivity() {
    private val art by lazy {androidx.lifecycle.ViewModelProvider(this)[SettingsArt::class.java]}
    private val choosePhoto=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()){uri->
        if(uri!=null)art.select(uri)
    }
    private var epoch by mutableIntStateOf(0)
    override fun onResume() {super.onResume();epoch++}
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SettingsScreen(epoch) }
    }
    @Composable
    private fun SettingsScreen(version:Int) {
        val systemDark=isSystemInDarkTheme()
        var modern by remember {mutableStateOf(options.getBoolean(ThemeKey,true))}
        val dark=modern && systemDark
        SideEffect {
            val bars=androidx.core.view.WindowCompat.getInsetsController(window,window.decorView)
            bars.isAppearanceLightStatusBars=!dark
            bars.isAppearanceLightNavigationBars=!dark
        }
        var revision by remember {mutableIntStateOf(0)}
        val settings=remember(revision,version){options.all}
        val optics=remember(settings){Optics.read(settings)}
        val ink=remember(dark,modern,optics){Ink(dark,liquid=modern,tune=optics)}
        val scene=rememberScene()
        val bg=if(dark) Color.Black else Color.White
        val card=if(dark) Color(0xff1c1c1e) else Color.White
        val imm=getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        val enabled=remember(version) {imm.enabledInputMethodList.any {it.packageName==packageName}}
        val selected=remember(version) {Settings.Secure.getString(contentResolver,Settings.Secure.DEFAULT_INPUT_METHOD)?.substringBefore('/')==packageName}
        var page by rememberSaveable {mutableStateOf(if(intent.getBooleanExtra("author",false)) "作者信息" else "键盘")}

        val root=page=="键盘"
        fun parent(route:String)=when(route) {
            "键盘尺寸","中文布局","英文布局","输入语言","单手键盘"->"语言与布局"
            "遮罩颜色"->"高斯模糊"
            else->"键盘"
        }
        fun back(){page=parent(page)}
        val homeScroll=rememberScrollState()
        BackHandler(!root){back()}
        val layouts=listOf("QWERTY","AZERTY","QWERTZ")
        val sizes=listOf("紧凑","标准","大","特大")
        val hands=listOf("关闭","靠左","靠右")

        fun change(key:String,v:Boolean){options.edit().putBoolean(key,v).apply();revision++}
        fun select(key:String,v:Int){options.edit().putInt(key,v).apply();revision++}
        val mode=settings["strokeMode"] as? Int ?: 0
        val layoutName=when {mode==1 && settings["strokeDraw"]==true->"笔画";mode==2 && settings["strokeFive"]==true->"五笔画";settings["nine"]==true->"九宫格";else->"全键盘"}
        fun pinyin(nine:Boolean){select("strokeMode",0);change("nine",nine);change("zh",true)}
        CompositionLocalProvider(LocalArt provides if(modern)art.photo else null,LocalWash provides (settings["settingsWash"] as? Int ?: 30)) {
        LiquidHost(ink,scene,true) {
        Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding().pointerInput(page) {
            if(page!="键盘") {
                var distance=0f
                var active=false
                detectHorizontalDragGestures(onDragStart={active=it.x<36.dp.toPx();distance=0f},onDragEnd={if(active && distance>75.dp.toPx()) back()}) {_,dx->distance+=dx}
            }
        }) {




            val navigation=updateTransition(targetState=page,label="settings navigation")
            Box(Modifier.fillMaxSize().clipToBounds().captureGlass(scene,modern && android.os.Build.VERSION.SDK_INT>=31)) {
            navigation.AnimatedContent(modifier=Modifier.fillMaxSize(),transitionSpec={
                val direction=if(parent(initialState)==targetState)-1 else 1
                val motion=tween<IntOffset>(268,easing=CubicBezierEasing(.24f,.72f,.28f,1f))
                (slideInHorizontally(motion){direction*it} togetherWith slideOutHorizontally(motion){-direction*it}).using(null)
            }) {p->
                BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
                val materialPage=p=="液态玻璃"
                val pinned=materialPage && maxHeight>=460.dp
                val topSpace=if(modern)66.dp else 54.dp
                if(pinned)Box(Modifier.fillMaxWidth().padding(start=16.dp,end=16.dp,top=topSpace)){MaterialStrip(ink)}
                Column(Modifier.fillMaxSize().padding(top=if(pinned)topSpace+132.dp else 0.dp).clipToBounds().verticalScroll(if(p=="键盘")homeScroll else rememberScrollState()).padding(start=16.dp,end=16.dp,top=if(pinned)0.dp else topSpace,bottom=20.dp)) {
                    if(materialPage && !pinned)MaterialStrip(ink)
                    @Composable fun section(title:String,content:@Composable ColumnScope.()->Unit) {
                        Text(title,color=ink.text.copy(.82f),fontWeight=FontWeight.Medium,fontSize=14.sp,modifier=Modifier.padding(start=14.dp,top=10.dp,bottom=7.dp))
                        Column(Modifier.fillMaxWidth().settingsCard(ink,card),content=content)
                        Spacer(Modifier.height(10.dp))
                    }
                    @Composable fun row(name:String,summary:String="",flag:Boolean?=null,check:Boolean?=null,action:()->Unit) {
                        val source=remember {MutableInteractionSource()}
                        val separate=flag!=null && modern
                        val line=if(separate)Modifier else Modifier.semantics {if(flag!=null)toggleableState=ToggleableState(flag)}.clickable(interactionSource=source,indication=LocalIndication.current,role=if(flag==null) Role.Button else Role.Switch,onClick=action)
                        Row(Modifier.fillMaxWidth().then(line).heightIn(min=52.dp).padding(horizontal=15.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
                            val label=if(separate)Modifier.clickable(interactionSource=source,indication=null,onClick=action).heightIn(min=42.dp) else Modifier
                            Box(Modifier.weight(1f).then(label).padding(end=8.dp),contentAlignment=Alignment.CenterStart) {
                                Text(name,fontSize=17.sp,color=ink.text)
                            }
                            if(flag!=null && modern)LiquidSwitch(flag,name,action) else if(flag!=null) {
                                val x by animateDpAsState(if(flag) 20.dp else 0.dp,spring(.82f,620f),label="toggle")
                                val color by animateColorAsState(if(flag) Color(0xff34c759) else if(dark) Color(0xff39393d) else Color(0xffe5e5ea),tween(145),label="track")
                                Box(Modifier.size(51.dp,31.dp).background(color,CircleShape).padding(2.dp)) {Box(Modifier.offset(x=x).size(27.dp).shadow(2.dp,CircleShape).background(Color.White))}
                            } else if(check!=null) {if(check) Glyph("check",ink.blue,20.dp)} else {
                                if(summary.isNotBlank()) Text(summary,color=ink.muted,fontSize=14.sp,maxLines=1,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis,modifier=Modifier.widthIn(max=124.dp));Glyph("right",ink.muted.copy(alpha=.63f),17.dp)
                            }
                        }
                        Box(Modifier.padding(start=15.dp).fillMaxWidth().height(.5.dp).background(ink.shadow.copy(alpha=.28f)))
                    }
                    @Composable fun toggle(name:String,key:String,default:Boolean=true){
                        val on=settings[key] as? Boolean ?: default
                        row(name,flag=on){
                            if(on && (key=="strokeDraw" && mode==1 || key=="strokeFive" && mode==2))select("strokeMode",0)
                            change(key,!on)
                        }
                    }
                    @Composable fun level(title:String,key:String,default:Int) {LevelRow(title,settings[key] as? Int ?: default,ink){select(key,it)}}
                    @Composable fun explanation(text:String) {Text(text,color=ink.muted,fontSize=13.sp,lineHeight=18.sp,modifier=Modifier.padding(start=15.dp,end=12.dp,bottom=8.dp))}
                    when(p) {
                        "液态玻璃" -> MaterialSettings(ink,::select,{Optics.matchReference(options);revision++},{Optics.pick(options,it);revision++},{Optics.pick(options,Finish.Auto,true);revision++},{change(Optics.enable,!optics.enabled)})
                        "开源许可" -> LicenseScreen(ink)
                        "键盘" -> {
                            section("系统输入法") {
                                row("启用键盘",if(enabled) "已启用" else "未启用") {startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))}
                                row("切换输入法",if(selected) "正在使用" else "选择键盘") {imm.showInputMethodPicker()}
                                row("试打","预览输入效果") {page="试打"}
                            }
                            section("外观与布局") {
                                row("键盘样式",if(modern)"iOS 27" else "iOS 18") {page="键盘样式"}
                                if(modern)row("液态玻璃",if(!optics.enabled)"已关闭" else optics.style.title.substringBefore(" ·")){page="液态玻璃"}
                                else row("高斯模糊",if(settings["blur_strength"]==0)"已关闭" else "已开启"){page="高斯模糊"}
                                if(modern)row("设置页背景",if(art.photo!=null)"自定义" else "默认"){page="设置页背景"}
                                row("语言与布局",layoutName){page="语言与布局"}
                            }
                            section("输入与交互") {
                                row("键入与纠错","中英文"){page="键入与纠错"}
                                row("手势与剪贴板"){page="手势与剪贴板"}
                                row("键盘反馈","声音与触感"){page="键盘反馈"}
                                row("语音听写",if(settings["dictation"]!=false)"已开启" else "已关闭"){page="语音听写"}
                                row("词频与自定义短语"){page="中文词库"}
                            }
                            section("关于") {
                                row("作者信息","酷安芷甜"){page="作者信息"}
                                row("开源许可","Glasmio"){page="开源许可"}
                            }
                        }
                        "键盘样式" -> {
                            section("选择外观") {
                                row("iOS 27 · 液态玻璃",check=modern){modern=true;change(ThemeKey,true)}
                                row("iOS 18 · 经典",check=!modern){modern=false;change(ThemeKey,false)}
                            }
                            explanation("两种外观共用语言、词库和键入设置。液态玻璃与经典高斯模糊分别保存。")
                        }
                        "设置页背景" -> if(modern) {
                            Box(Modifier.fillMaxWidth().padding(top=10.dp).height(208.dp).clip(RoundedCornerShape(24.dp))) {
                                SettingsWallpaper(ink,Modifier.matchParentSize(),raw=true)
                                Text(if(art.busy)"正在处理…" else if(art.photo==null)"默认背景" else "自定义背景",color=Color.White,fontSize=14.sp,modifier=Modifier.align(Alignment.BottomStart).padding(14.dp).background(Color.Black.copy(.38f),CircleShape).padding(horizontal=14.dp,vertical=7.dp))
                            }
                            section("背景图片") {
                                row("从相册选择"){if(!art.busy)runCatching {choosePhoto.launch("image/*")}.onFailure {android.widget.Toast.makeText(this@MainActivity,"没有可用的图片选择器",android.widget.Toast.LENGTH_SHORT).show()}}
                                row("恢复默认背景"){if(!art.busy){art.reset();select("settingsWash",30)}}
                            }
                            section("文字可读性"){level("背景遮罩浓度","settingsWash",30)}
                            explanation("图片居中裁切，只用于设置页面，原图不会被修改。自定义背景仅保存在本机。")
                        }
                        "语言与布局" -> {
                            section("键盘布局") {
                                row("键盘尺寸",sizes[(settings["sizeProfile"] as? Int ?: 1).coerceIn(0,3)]){page="键盘尺寸"}
                                row("单手键盘",hands[(settings["hand"] as? Int ?: 0).coerceIn(0,2)]){page="单手键盘"}
                                toggle("显示表情按钮","showEmoji")
                                toggle("九宫格数字","gridDigits",false)
                            }
                            explanation("开启九宫格数字后，轻点 123 显示数字小键盘。")
                            section("输入语言") {
                                row("上次使用的语言",if(settings["zh"]!=false)"简体中文" else "English"){page="输入语言"}
                                row("中文布局",layoutName){page="中文布局"}
                                row("英文布局",layouts[(settings["scheme"] as? Int ?: 0).coerceIn(0,2)]){page="英文布局"}
                            }
                            section("中文扩展") {
                                toggle("笔画输入","strokeDraw",false)
                                toggle("五笔画输入","strokeFive",false)
                            }
                            explanation("开启后，在中文布局或长按地球菜单中选择。笔画支持逐笔书写，五笔画使用横、竖、撇、捺、折。")
                        }
                        "键入与纠错" -> {
                            section("通用") {
                                toggle("字符预览","preview")
                                toggle("智能标点","smart_punctuation")
                                toggle("句号快捷键","period")
                                toggle("预测文本","prediction")
                            }
                            section("中文输入") {toggle("模糊拼音与错拼提示","fuzzy")}
                            explanation("关闭预测不影响拼音选字。")
                            section("英文输入") {
                                toggle("自动大写","auto_capitalize")
                                toggle("自动纠错","autocorrect")
                                toggle("英文空格转换表情","emojiWords")
                            }
                        }
                        "手势与剪贴板" -> {
                            section("输入手势") {
                                toggle("滑动输入","swipe_enabled")
                                toggle("左滑删除键清空文本","eraseSlide",false)
                            }
                            explanation("滑动输入适用于中英文全键盘。左滑至删除键变红后松开清空，滑回可取消。")
                            section("剪贴板") {toggle("双击删除键打开剪贴板","clipDouble",false)}
                            explanation("仅打开、刷新或确认删除时访问系统剪贴板。轻点内容粘贴，右侧删除单条。最近记录仅保存在内存中，密码框不可用。")
                        }
                        "高斯模糊" -> {
                            section("iOS 18 · 键盘背景") {
                                val strength=settings["blur_strength"] as? Int ?: 50
                                row("高斯模糊",flag=strength>0) {
                                    if(strength>0) {select("lastBlur",strength);select("blur_strength",0)}
                                    else select("blur_strength",(settings["lastBlur"] as? Int ?: 50).coerceIn(1,100))
                                }
                                if(strength>0){
                                    level("模糊强度","blur_strength",50)
                                    level("遮罩浓度","blur_mask_alpha",70)
                                    row("遮罩颜色",listOf("自动","浅色","深色")[(settings["blur_mask"] as? Int ?: 0).coerceIn(0,2)]) {page="遮罩颜色"}
                                }
                            }
                            explanation("跨窗口模糊需要 Android 12 或更高版本及系统支持。模糊不可用时自动切换为实色背景。")
                        }
                        "语音听写" -> {
                            section("离线听写") {
                                toggle("显示听写按钮","dictation")
                                toggle("听写开始与结束提示音","voiceSounds")
                                val permission=checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED && settings["voiceAccepted"]==true
                                row("麦克风权限",if(permission) "已授权" else "未授权") {
                                    if(settings["voiceAccepted"]==true) startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:$packageName")))
                                    else startActivity(Intent(this@MainActivity,VoicePermissionActivity::class.java))
                                }
                            }
                            explanation("使用内置离线模型，识别语言随中英文键盘切换，不保存录音。")
                        }
                        "作者信息" -> {
                            Column(Modifier.fillMaxWidth().settingsCard(ink,card,14)) {
                                fun openLink(address:String) {
                                    val url=android.net.Uri.parse(address)
                                    runCatching {startActivity(Intent(Intent.ACTION_VIEW,url))}.onFailure {
                                        android.widget.Toast.makeText(this@MainActivity,"没有可打开该链接的应用",android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                                row("酷安芷甜","酷安主页") {openLink("https://www.coolapk.com/u/44410258")}
                                row("加入交流群","QQ群") {openLink("https://qm.qq.com/q/O37tmX74wQ")}
                            }
                            section("简介说明:") {
                                listOf(
                                    "从0开始1:1对照ios键盘打造",
                                    "不是魔改键盘也不是任何一款键盘",
                                    "加入了微信输入法的词库打字更顺手一点",
                                    "禁止将该软件进行倒卖行为",
                                    "需要魔改或二改通知我一声",
                                    "如果你在抖音/快手/b站等视频平台发布我的作品那么请你标明出处，不标=4000+=后续我的软件全部收费使用，这样对谁都不好好吧"
                                ).forEachIndexed {i,line->
                                    Text(line,modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=9.dp),fontSize=16.sp,lineHeight=24.sp,color=if(i==3) Color(0xffff453a) else ink.text)
                                }
                            }
                        }
                        "遮罩颜色" -> section("键盘背景"){listOf("自动 · 跟随系统","浅色","深色").forEachIndexed { i,text->row(text,check=i==(settings["blur_mask"] ?: 0)){select("blur_mask",i)} }}
                        "键盘反馈" -> section("键入时") {
                            toggle("按键声音","sound")
                            level("按键声音音量","key_sound_volume",100)
                            toggle("触感反馈","haptic")
                        }
                        "单手键盘" -> section("布局"){hands.forEachIndexed { i,s->row(s,check=i==(settings["hand"] ?: 0)){select("hand",i)} }}
                        "键盘尺寸" -> section("竖屏键盘高度和字号") {sizes.forEachIndexed { i,s->row(s,check=i==(settings["sizeProfile"] ?: 1)){select("sizeProfile",i)} }}
                        "中文布局" -> section("简体中文") {
                            row("全键盘",check=layoutName=="全键盘"){pinyin(false)}
                            row("九宫格",check=layoutName=="九宫格"){pinyin(true)}
                            if(settings["strokeDraw"]==true)row("笔画",check=layoutName=="笔画"){select("strokeMode",1);change("zh",true)}
                            if(settings["strokeFive"]==true)row("五笔画",check=layoutName=="五笔画"){select("strokeMode",2);change("zh",true)}
                        }
                        "英文布局" -> section("English (US)"){layouts.forEachIndexed {i,s->row(s,check=i==(settings["scheme"] ?: 0)){select("scheme",i)} }}
                        "输入语言" -> section("普通输入框默认使用") {
                            row("简体中文 · 全键盘拼音",check=settings["zh"]!=false && layoutName=="全键盘"){pinyin(false)}
                            row("简体中文 · 九宫格拼音",check=settings["zh"]!=false && layoutName=="九宫格"){pinyin(true)}
                            if(settings["strokeDraw"]==true)row("简体中文 · 笔画",check=settings["zh"]!=false && layoutName=="笔画"){select("strokeMode",1);change("zh",true)}
                            if(settings["strokeFive"]==true)row("简体中文 · 五笔画",check=settings["zh"]!=false && layoutName=="五笔画"){select("strokeMode",2);change("zh",true)}

                            row("English (US)",check=settings["zh"]==false){change("zh",false)}
                        }
                        "中文词库" -> {
                            val active=settings["learning"]!=false
                            section("本地中文词库") {
                                Text("微信输入法词条与原有词库联合匹配，支持全拼、简拼、九宫格和后续联想。",color=ink.text,fontSize=15.sp,lineHeight=22.sp,modifier=Modifier.padding(15.dp))
                            }
                            section("仅限本机") {
                                row("记忆常用字词和搭配",flag=active){change("learning",!active)}
                                row("清除已学词频") {
                                    frostPrompt("清除已学词频？","不会删除自定义短语。","清除",true){UserLexicon.clear(this@MainActivity);revision++}
                                }
                            }
                            Text("开启后只在本机记录所选的 1 至 8 字中文候选、相邻选词搭配、次数和最近使用时间，不保存输入框内容或原始拼音。搜索、密码、用户名及禁止学习的输入框不参与。",color=ink.muted,fontSize=13.sp,modifier=Modifier.padding(12.dp))
                            var code by remember {mutableStateOf("")}
                            var phrase by remember {mutableStateOf("")}
                            section("自定义短语") {
                                listOf("拼音或缩写，如 wdz","上屏文字").forEachIndexed {i,hint->
                                    val v=if(i==0)code else phrase
                                    BasicTextField(v,{ if(i==0)code=it.lowercase().filter {ch->ch in 'a'..'z'}.take(32) else phrase=it.take(40) },Modifier.fillMaxWidth().padding(16.dp),textStyle=TextStyle(color=ink.text,fontSize=17.sp),keyboardOptions=KeyboardOptions(keyboardType=if(i==0) KeyboardType.Ascii else KeyboardType.Text),singleLine=true,cursorBrush=SolidColor(ink.blue),decorationBox={ inner->Box {if(v.isEmpty()) Text(hint,color=ink.muted,fontSize=16.sp);inner()} })
                                }
                                Text("保存短语",color=if(code.isNotBlank() && phrase.isNotBlank())ink.blue else ink.muted,modifier=Modifier.fillMaxWidth().clickable(enabled=code.isNotBlank() && phrase.isNotBlank()){UserLexicon.put(this@MainActivity,code,phrase);code="";phrase="";revision++}.padding(16.dp))
                            }
                            val entries=remember(revision){UserLexicon.entries(this@MainActivity)}
                            if(entries.isNotEmpty())section("已保存 · 点击删除"){ entries.forEach { (k,v)->row(v,k) {
                                frostPrompt("删除短语？","将从自定义短语中移除「$v」。","删除",true){UserLexicon.put(this@MainActivity,k,"");revision++}
                            } } }
                        }
                        "试打" -> {
                            section("使用当前系统输入法，离开后清空") {
                                listOf("发送消息" to KeyboardType.Text,"搜索" to KeyboardType.Text,"用户名" to KeyboardType.Text,"输入中英文或表情" to KeyboardType.Text,"输入小数" to KeyboardType.Decimal,"输入电话号码" to KeyboardType.Phone,"输入邮箱地址" to KeyboardType.Email).forEach { (hint,type)->
                                    var text by remember {mutableStateOf("")}
                                    BasicTextField(text,{text=it},Modifier.fillMaxWidth().padding(16.dp),textStyle=TextStyle(color=ink.text,fontSize=17.sp),keyboardOptions=KeyboardOptions(keyboardType=type,imeAction=when(hint) {"发送消息"->androidx.compose.ui.text.input.ImeAction.Send;"搜索"->androidx.compose.ui.text.input.ImeAction.Search;else->androidx.compose.ui.text.input.ImeAction.Default}),singleLine=type!=KeyboardType.Text || hint=="搜索" || hint=="发送消息",cursorBrush=SolidColor(ink.blue),decorationBox={ inner->Box {if(text.isEmpty()) Text(hint,color=ink.muted,fontSize=16.sp);inner()} })
                                }
                            }
                        }
                    }
                }
            }
            }
            }
            val top=if(modern)Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=5.dp).height(52.dp).lens(ink,26.dp,card.copy(.89f),scene,14.dp) else Modifier.fillMaxWidth().height(50.dp).background(bg)
            Box(top.pointerInput(Unit){detectTapGestures(onTap={})},contentAlignment=Alignment.Center) {
                navigation.AnimatedContent(modifier=Modifier.fillMaxSize(),transitionSpec={
                    (fadeIn(tween(145,70)) togetherWith fadeOut(tween(100))).using(null)
                }) {title->
                Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
                if(title!="键盘") Row(Modifier.align(Alignment.CenterStart).clickable(enabled=title==page){back()}.padding(10.dp),verticalAlignment=Alignment.CenterVertically) {Glyph("left",ink.blue,21.dp);Text(if(parent(title)=="键盘")"键盘" else "返回",color=ink.blue,fontSize=17.sp)}
                val narrow=androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp<346 || androidx.compose.ui.platform.LocalDensity.current.fontScale>1.25f
                if(title=="键盘") {
                    Row(Modifier.fillMaxWidth().padding(start=15.dp,end=9.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text(if(narrow)"键盘设置" else getString(R.string.app_name),color=ink.text,fontSize=if(narrow)16.sp else 17.sp,maxLines=1,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f).padding(end=6.dp),overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        AppearanceButton(ink,scene,Modifier) {next->
                            if(page==title){modern=next;change(ThemeKey,next)}
                        }
                    }
                } else Text(title,color=ink.text,fontSize=if(narrow)15.sp else 17.sp,maxLines=1,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(horizontal=72.dp),overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                }
            }
        }
    }
    }
    }
}
