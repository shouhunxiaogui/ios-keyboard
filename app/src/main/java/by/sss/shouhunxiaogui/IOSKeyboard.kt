package by.sss.shouhunxiaogui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*

import androidx.compose.ui.semantics.*
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

@Composable
internal fun IOSKeyboard(service:IOSKeyboardService,e:KeyboardInput) {
    val dark=isSystemInDarkTheme()
    val glass=service.blurActive
    val modern=service.modern
    val optics=if(modern)OpticsDraft.resolve(service.optics) else service.optics
    val ink=remember(dark,glass,modern,optics){Ink(dark,glass,modern,optics)}
    val scene=rememberScene()
    val d=LocalDensity.current
    val screen = LocalConfiguration.current.screenHeightDp*d.density
    val nav = WindowInsets.navigationBars.getBottom(d).toFloat()
    BoxWithConstraints(Modifier.fillMaxWidth().background(if(modern)Color.Transparent else ink.base)) {
        val width=constraints.maxWidth.coerceAtLeast(1).toFloat()
        val profile=service.options.getInt("sizeProfile",1)
        val base=if(modern)ModernMetrics.frame(width,screen,d.density,nav,profile) else Reference.layout(width,screen,d.density,nav,profile)
        val sculpt=modern && optics.enabled && !base.compact
        val hasCandidates by remember(e){derivedStateOf {e.manager.values.isNotEmpty() || e.composing}}
        val fullHead=if(sculpt)ModernMetrics.candidateHeight(base) else base.head
        val frame=if(sculpt && hasCandidates)base.copy(head=fullHead) else base
        val clearance=if(sculpt)(3f+fullHead-frame.head).dp else 0.dp
        val footCurve=if(sculpt)ModernMetrics.footCurve(frame,width/frame.scale).dp else 0.dp
        val unit=remember(frame.scale){Density(frame.scale,1f)}
        CompositionLocalProvider(LocalPlateFoot provides footCurve,LocalDensity provides if(modern)unit else d) {
            Box(Modifier.fillMaxWidth().padding(top=clearance)) {
                LiquidHost(ink,scene) {
                    Box(Modifier.fillMaxWidth().navigationBarsPadding()) {
                        CompositionLocalProvider(LocalCaps provides if(modern) ImageBitmap.imageResource(R.drawable.liquid_caps) else null,LocalLiquidScene provides scene,LocalSizeFactor provides frame.zoom,LocalLayoutDirection provides LayoutDirection.Ltr,LocalDensity provides unit) {
                            KeyboardBody(service,e,ink,frame)
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun KeyboardBody(service:IOSKeyboardService,e:KeyboardInput,ink:Ink,frame:Reference.Frame) {
    val compact=frame.compact
    val board=remember { BoardGesture() }
    val prefs=service.options
    var hand by remember { mutableIntStateOf(prefs.getInt("hand",0)) }
    var page by remember { mutableStateOf(if(e.numeric) Page.PAD else Page.ABC) }
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var group by remember { mutableIntStateOf(if(prefs.getString("recent",null).isNullOrEmpty() || e.privateMode) 1 else 0) }
    var recent by remember { mutableStateOf(if(e.privateMode) emptyList() else prefs.getString("recent","").orEmpty().split(' ').filter(String::isNotEmpty)) }
    var uppercaseSearch by remember { mutableStateOf(false) }
    val header=frame.head.dp
    val landscape=BlurCompat.isLandscape()
    val inlineGlobe=landscape && !e.secret && !e.numeric && prefs.getBoolean("showEmoji",true)

    val pitch=frame.step.dp
    val emojiPage=page==Page.EMOJI || page==Page.FIND
    val extra by animateFloatAsState(if(emojiPage && !compact) 48f else 0f,tween(170,easing=FastOutSlowInEasing),label="height")

    val surface=if(ink.liquid)Color.Transparent else if(emojiPage && !ink.dark) Color(0xffeaebf2) else ink.base
    val showPreview=KeyboardPrefs.preview(service) && !e.secret && !e.numeric
    val scheme=if(e.zh) 0 else prefs.getInt("scheme",0)
    val smart=KeyboardPrefs.smartPunctuation(service)
    val manager=e.manager
    var showEmoji by remember {mutableStateOf(prefs.getBoolean("showEmoji",true))}
    DisposableEffect(prefs) {
        val listener=android.content.SharedPreferences.OnSharedPreferenceChangeListener {db,key->
            if(key=="showEmoji")showEmoji=db.getBoolean(key,true)
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {prefs.unregisterOnSharedPreferenceChangeListener(listener)}
    }
    var nine by remember {mutableStateOf(prefs.getBoolean("nine",false))}
    val drawEnabled=prefs.getBoolean("strokeDraw",false)
    val fiveEnabled=prefs.getBoolean("strokeFive",false)
    var strokeMode by remember(drawEnabled,fiveEnabled) {mutableIntStateOf(when(prefs.getInt("strokeMode",0)){1->if(drawEnabled)1 else 0;2->if(fiveEnabled)2 else 0;else->0})}
    var code by remember(e.zh,strokeMode){mutableStateOf("")}
    val stroke=strokeMode!=0 && page==Page.ABC && e.zh && !e.direct
    val keypad=nine && page==Page.ABC && e.zh && !e.direct && !stroke
    var classicNumber by remember(page) {mutableStateOf(false)}
    val digits=page==Page.NUM && !classicNumber && prefs.getBoolean("gridDigits",false)
    val needsFooter=!inlineGlobe || stroke || digits || page==Page.EMOJI
    val foot=if(compact && needsFooter)37.dp else frame.bottom.dp
    val height=pitch*4+header+foot+extra.dp
    board.nine=keypad || digits || stroke
    val showClips=service.showClips && !e.numeric && !e.secret
    SideEffect {
        service.swipeHost?.useCenters(ink.liquid)
        service.allowSwipe=page==Page.ABC && !board.nine && !expanded && !board.menu && !showClips && scheme==0
        service.clearStrokes={code=""}
    }
    board.symbols=(page==Page.NUM || page==Page.MORE) && smart && e.zh
    SideEffect { board.searching=page==Page.FIND }
    val handWidth by animateFloatAsState(if(hand==0) 1f else .84f,spring(.93f,450f),label="hand")
    fun alignHand(value:Int) {hand=value;prefs.edit().putInt("hand",value).apply();board.menu=false}
    fun navigate(next:Page) {
        board.popup=null;board.pad=false;expanded=false;board.menu=false
        service.showClips=false
        if(next!=Page.ABC)code=""
        if(next!=Page.FIND) {query="";uppercaseSearch=false}
        if(next!=Page.ABC) e.flush()
        page=next
    }
    fun rememberEmoji(value:String) {
        if(!e.privateMode) {
            recent=(listOf(value)+recent).distinct().take(40)
            prefs.edit().putString("recent",recent.joinToString(" ")).apply()
        }
    }
    fun emoji(value:String) {
        service.speech.keepDraft()
        service.tick("emoji")
        e.type(value,true)
        rememberEmoji(value)
    }
    fun select(c:Choice) {
        service.tick("candidate")
        if(!manager.selected(c))return
        if(c.emoji) rememberEmoji(c.word)
        expanded=false
    }
    val actions=remember(e,drawEnabled,fiveEnabled) {buildList {
        add("键盘设置…")
        if(!e.direct){add("简体拼音 · 全键盘");add("简体拼音 · 九宫格");if(drawEnabled)add("简体中文 · 笔画");if(fiveEnabled)add("简体中文 · 五笔画");add("English (US)")}
        if(!e.secret && !e.numeric)add("表情符号")
        add("系统输入法…")

    }}
    fun menuAction(i:Int) {
        board.menu=false
        service.tick("menu")
        if(i>=10){alignHand(i-10);return}
        val name=actions.getOrNull(i) ?: return
        manager.key(true) {
            when(name) {
                "键盘设置…"->{e.flush();service.settings()}

                "系统输入法…"->{e.flush();service.picker()}
                "表情符号"->navigate(Page.EMOJI)
                else->{
                    val chinese=name.startsWith("简体")
                    if(chinese){
                        strokeMode=when { name.endsWith("五笔画")->2;name.endsWith("笔画")->1;else->0 }
                        if(strokeMode==0)nine=name.endsWith("九宫格")
                        prefs.edit().putBoolean("nine",nine).putInt("strokeMode",strokeMode).apply()
                    }
                    e.language(chinese);navigate(Page.ABC)
                }
            }
        }
    }
    fun perform(id:String,exact:Boolean) {
        if(service.input !== e) return
        if(page==Page.FIND) {
            when(id) {
                "enter","emoji" -> navigate(Page.EMOJI)
                "delete" -> query=query.dropLast(1)
                "shift" -> uppercaseSearch=!uppercaseSearch
                "space" -> query=(query+" ").take(40)
                else -> {query=(query+if(uppercaseSearch) id.uppercase() else id).take(40);uppercaseSearch=false}
            }
            return
        }
        if(id.startsWith("nine")) {
            if(id=="nine1")e.separateNine()
            else e.nineDigit(id.last())
            return
        }
        when(id) {
            "globe" -> {if(!e.direct)e.language(!e.zh) else service.picker();navigate(Page.ABC)}
            "pinyin" -> {strokeMode=0;prefs.edit().putInt("strokeMode",0).apply();navigate(Page.ABC)}
            "clear9" -> e.clearNine()
            "latin9" -> {e.language(false);navigate(Page.ABC)}
            "delete" -> e.erase()
            "shift" -> e.toggleShift()
            "enter" -> if(page==Page.PAD && e.enter.isBlank()) service.requestHideSelf(0) else e.submit()
            "space" -> { e.space(); if(page!=Page.ABC) navigate(Page.ABC) }
            "emoji" -> navigate(Page.EMOJI)
            "ABC" -> navigate(Page.ABC)
            "123" -> navigate(Page.NUM)
            "#+=" -> if(digits)classicNumber=true else navigate(Page.MORE)
            else -> {
                e.type(if(e.shift!=0 && page==Page.ABC && !exact) id.uppercase() else id,exact)
                if((page==Page.NUM || page==Page.MORE) && id in listOf("'","，","。","！","？")) navigate(Page.ABC)
            }
        }
    }
    fun press(id:String,exact:Boolean) {
        val waits=(!(id.startsWith("nine") && id!="nine1" && e.raw.length<48) && id!="clear9" && id!="delete" && id!="shift" && !(id.length==1 && id[0] in 'a'..'z' && !exact && e.shift==0 && e.raw.length<48))
        manager.key(waits) {perform(id,exact)}
    }

    val frost=if(board.menu || showClips) (if(ink.liquid)0.dp else 9.dp) else 0.dp

    Box(Modifier.fillMaxWidth().background(surface),contentAlignment=Alignment.BottomCenter) {
        Box(Modifier.widthIn(max=790.dp).fillMaxWidth().height(height).onGloballyPositioned { board.width=it.size.width;board.origin=it.positionInRoot() }) {
            val find=page==Page.FIND
            val area=Modifier.align(if(hand==2) Alignment.CenterEnd else Alignment.CenterStart).fillMaxWidth(handWidth).fillMaxHeight()
            if(hand!=0) Box(Modifier.align(if(hand==1) Alignment.CenterEnd else Alignment.CenterStart).fillMaxWidth(.16f).fillMaxHeight().clickable {alignHand(0)},contentAlignment=Alignment.Center) { Glyph(if(hand==1) "right" else "left",ink.muted,28.dp) }
            Column(area.blur(frost)) {
                if(expanded && manager.values.isNotEmpty() && e.zh && page!=Page.EMOJI && !find) {
                    val reveal=remember { Animatable(0f) }
                    LaunchedEffect(Unit){reveal.animateTo(1f,tween(145,easing=LinearOutSlowInEasing))}
                    Box(Modifier.fillMaxWidth().weight(1f).graphicsLayer { translationY=-(1f-reveal.value)*10.dp.toPx();alpha=.7f+.3f*reveal.value }) {
                        ExpandedCandidates(ink,manager.values,manager.shownCode,compact,{service.tick("collapse");expanded=false}) {select(it)}
                    }
                } else if(stroke) {
                    StrokeKeyboard(ink,board,service,e,strokeMode,header,pitch,code,{code=it},::press)
                } else if(page==Page.EMOJI) {
                    EmojiPanel(ink,service,e,group,{group=it},recent,Modifier.weight(1f),{navigate(Page.FIND)},::emoji,{navigate(Page.ABC)})
                } else {
                    if(find) {
                        SearchPanel(ink,query,service.catalog,header,foot+extra.dp,{navigate(Page.EMOJI)},::emoji)
                    } else if(page==Page.PAD) {
                        Row(Modifier.fillMaxWidth().height(header).padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically) {
                            val shortcuts=when {e.phone->listOf("+","#",",",";");e.date->listOf(":","-",".");e.signed && e.decimal->listOf("-");else->emptyList()}
                            shortcuts.forEach { v-> Box(Modifier.width(46.dp).fillMaxHeight().clickable {service.tick(v);e.type(v)},contentAlignment=Alignment.Center) {Text(v,color=ink.text,fontSize=21.sp)} }
                            Spacer(Modifier.weight(1f))
                            if(shortcuts.isNotEmpty() || e.decimal || e.signed) Text(e.enter.ifBlank { "完成" },color=ink.blue,fontSize=17.sp,modifier=Modifier.clickable { service.tick("enter");if(e.enter.isBlank()) service.requestHideSelf(0) else e.submit() }.padding(horizontal=14.dp,vertical=6.dp))
                        }
                    } else {
                        if(service.speech.active) Spacer(Modifier.height(header)) else Row(Modifier.fillMaxWidth().height(header),verticalAlignment=Alignment.CenterVertically) {
                            if(e.localComposition && e.composing) Text(manager.pinned.ifEmpty {e.raw}.takeLast(10),color=ink.blue,fontSize=14.sp,maxLines=1,modifier=Modifier.widthIn(max=108.dp).padding(horizontal=7.dp))
                            Box(Modifier.weight(1f)) {ManagedBar(ink,board,manager,e.zh,header,{service.tick("expand");expanded=true}) { select(it) }}
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(pitch*4)) {
                        if(keypad) NinePad(ink,board,service,e,showEmoji,::press) else {
                        val level=if(find) (if(uppercaseSearch) 1 else 0) else e.shift
                        val rows=remember(page,e.zh,scheme,smart,showEmoji,digits) {if(digits) KeyboardLayout.digits(e.zh) else KeyboardLayout.rows(page,e.zh,scheme,smart,e.email,e.uri,e.secret,e.phone,e.decimal,e.signed,e.date,showEmoji)}
                        val transition=remember(page,e.zh,digits) { Animatable(.8f) }
                        LaunchedEffect(transition) {transition.animateTo(1f,tween(75,easing=LinearOutSlowInEasing))}
                        Column(Modifier.fillMaxSize().padding(horizontal=if(ink.liquid && !compact) ModernMetrics.inset((board.width/frame.scale).takeIf {it>0} ?: 420f).dp else 1.5.dp).graphicsLayer {alpha=transition.value}) {
                            rows.forEachIndexed { i,row ->
                                Row(Modifier.fillMaxWidth().weight(1f)) {
                                    val indent=i==1 && row.size==9
                                    if(indent) Spacer(Modifier.weight(.5f))
                                    row.forEach { k->key(k.id,i,page) {
                                        val id=if(inlineGlobe && k.id=="emoji" && !find) "globe" else k.id
                                        val label=when(id) {
                                            "#+="->if(digits)"符号" else id
                                            "ABC" -> if(e.zh) "拼音" else "ABC"
                                            "space" -> if(e.composing) "选定" else if(e.zh && !find) "空格" else "space"
                                            "enter" -> when {find->"完成";e.composing->"确认";e.enter.isNotEmpty()->e.enter;page==Page.PAD->"完成";e.zh->"换行";else->"return"}
                                            "globe"->"切换键盘";"shift"->"Shift";"emoji"->"表情符号";"delete"->"删除"
                                            else -> if(level>0 && id.length==1 && id[0].isLetter()) id.uppercase() else id
                                        }
                                        val opts=remember(label,page){when {page==Page.PAD || find-> emptyList();id=="." && (e.uri || e.email)->listOf(".",".com",".net",".cn",".org"); else->KeyboardLayout.variants(label)}}
                                        KeySurface(id,label,Modifier.weight(k.units).fillMaxHeight(),ink,board,level,showPreview,opts,id=="enter" && (find || e.enter.isNotEmpty() && !e.composing && e.sendEnabled),service,e,::press)
                                    }}
                                    if(indent) Spacer(Modifier.weight(.5f))
                                }
                            }
                        }
                        }
                    }
                }
                if(!find && needsFooter) {
                    Row(Modifier.fillMaxWidth().height(foot).padding(horizontal=if(compact) 10.dp else if(ink.liquid)14.5.dp else (Reference.bottomIconX/3f-28f).dp),verticalAlignment=Alignment.CenterVertically) {
                        GlobeKey(board,ink,frame,{
                            service.speech.keepDraft()
                            board.touch.reset()
                            service.tick("hold")
                            board.menu=true
                        },::menuAction) {
                            service.speech.keepDraft()
                            service.tick("globe")
                            manager.key(true) {
                                when {
                                    page==Page.EMOJI->navigate(Page.ABC)
                                    e.direct->service.picker()
                                    else->{e.language(!e.zh);navigate(Page.ABC)}
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        if(!e.secret && !e.numeric && e.scene!=Scene.LOGIN && prefs.getBoolean("dictation",true)) {
                            MicKey(service.speech,ink,frame) {
                                if(service.speech.active) service.speech.stop()
                                else manager.key(true) {
                                    expanded=false
                                    if(page==Page.EMOJI)navigate(Page.ABC)
                                    e.flush()
                                    service.dictate()
                                }
                            }
                        } else Box(Modifier.width(56.dp).fillMaxHeight().clickable {service.requestHideSelf(0)},contentAlignment=Alignment.Center) {Glyph("down",ink.muted)}
                    }
                }
            }
            Preview(board,ink)
            if(showClips) {
                Box(Modifier.matchParentSize().clickable(interactionSource=remember {androidx.compose.foundation.interaction.MutableInteractionSource()},indication=null){service.showClips=false})
                val plate=if(ink.liquid) Modifier.padding(6.dp).clip(RoundedCornerShape(24.dp)) else Modifier.background(ink.panel.copy(alpha=if(android.os.Build.VERSION.SDK_INT>=31).82f else .98f))
                Box(Modifier.fillMaxSize().then(plate)) {
                    if(ink.liquid)PanelPlate(ink,Dial.Clipboard,24.dp)
                    Clips(service,e,ink,Modifier.fillMaxSize()){service.showClips=false}
                }
            }
            if(board.menu) Box(Modifier.matchParentSize().clickable(interactionSource=remember {androidx.compose.foundation.interaction.MutableInteractionSource()},indication=null) {board.menu=false})
            androidx.compose.animation.AnimatedVisibility(board.menu,Modifier.align(Alignment.BottomStart).padding(8.dp),enter=scaleIn(tween(155),.75f,TransformOrigin(.16f,1f))+fadeIn(tween(75)),exit=scaleOut(tween(115),.85f,TransformOrigin(.16f,1f))+fadeOut(tween(100))) {
                val radius=if(ink.liquid)24.dp else 16.dp
                Box(Modifier.widthIn(max=264.dp).fillMaxWidth().heightIn(max=height-16.dp).shadow(10.dp,RoundedCornerShape(radius),clip=true)) {
                    if(ink.liquid)PanelPlate(ink,Dial.Globe,radius) else Box(Modifier.matchParentSize().background(ink.panel.copy(alpha=if(android.os.Build.VERSION.SDK_INT>=31).85f else .98f)))
                    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=5.dp,vertical=4.dp)) {
                    actions.forEachIndexed { i,name ->
                        val active=when(name){"简体拼音 · 全键盘" -> e.zh && strokeMode==0 && !nine && page!=Page.EMOJI;"简体拼音 · 九宫格" -> e.zh && strokeMode==0 && nine && page!=Page.EMOJI;"简体中文 · 笔画"->e.zh && strokeMode==1;"简体中文 · 五笔画"->e.zh && strokeMode==2;"English (US)"->!e.zh && page!=Page.EMOJI;"表情符号"->page==Page.EMOJI;else->false}
                        val hovered=board.touch.hover==i
                        Row(Modifier.fillMaxWidth().height(if(compact) 30.dp else minOf(43.dp,(height-71.dp)/actions.size).coerceAtLeast(34.dp)).onGloballyPositioned {board.touch.rows[i]=it.boundsInRoot()}.background(if(hovered) ink.blue else Color.Transparent, RoundedCornerShape(if(ink.liquid)13.dp else 0.dp)).clickable {menuAction(i)}.padding(horizontal=16.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text(name,color=if(hovered) Color.White else ink.text,fontSize=16.sp,modifier=Modifier.weight(1f))
                            if(active) Glyph("check",if(hovered) Color.White else ink.blue,19.dp)
                        }
                        Box(Modifier.padding(horizontal=14.dp).fillMaxWidth().height(.5.dp).background(ink.muted.copy(alpha=.16f)))
                    }
                    Row(Modifier.fillMaxWidth().height(42.dp)) {
                        listOf(1,0,2).forEach { v->
                            val hovered=board.touch.hover==10+v
                            Box(Modifier.weight(1f).fillMaxHeight().onGloballyPositioned {board.touch.rows[10+v]=it.boundsInRoot()}.background(if(hovered) ink.blue else Color.Transparent, RoundedCornerShape(if(ink.liquid)13.dp else 0.dp)).clickable {menuAction(10+v)},contentAlignment=Alignment.Center) {
                                Glyph("layout",if(hovered) Color.White else if(hand==v) ink.blue else ink.text,26.dp,v)
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}
