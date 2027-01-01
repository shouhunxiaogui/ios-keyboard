package by.sss.shouhunxiaogui

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import kotlin.math.*

internal fun Activity.frostPrompt(title:String,message:String,action:String,destructive:Boolean=false,cancel:()->Unit={},confirm:()->Unit) {
    val activity=this
    val dark=resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK==Configuration.UI_MODE_NIGHT_YES
    val dialog=Dialog(this,android.R.style.Theme_Material_Dialog_NoActionBar)
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
    val window=dialog.window ?: return
    val density=resources.displayMetrics.density
    fun px(n:Int)=(density*n).roundToInt()
    val modern=options.getBoolean(ThemeKey,true)
    val tune=Optics.read(options.all)
    val panel=LinearLayout(activity).apply {orientation=LinearLayout.VERTICAL}
    val foreground=if(dark)0xffffffff.toInt() else 0xff121216.toInt()
    val blue=if(dark)0xff409cff.toInt() else 0xff007aff.toInt()
    val separator=if(dark)0x44eeeeee else 0x383c3c43
    fun label(value:String,sp:Float,bold:Boolean,color:Int=foreground)=TextView(activity).apply {
        text=value;textSize=sp;gravity=Gravity.CENTER;setTextColor(color)
        if(bold)typeface=Typeface.create("sans-serif-medium",Typeface.NORMAL)
        includeFontPadding=false
    }
    val body=LinearLayout(this).apply {orientation=LinearLayout.VERTICAL;setPadding(px(17),px(19),px(17),px(19))}
    body.addView(label(title,17f,true),-1,-2)
    body.addView(label(message,13.5f,false).apply {setPadding(0,px(7),0,0);setLineSpacing(density*2f,1f)},-1,-2)
    val scroller=ScrollView(this).apply {addView(body,-1,-2);isVerticalScrollBarEnabled=false}
    panel.addView(scroller,LinearLayout.LayoutParams(-1,-2,1f))
    panel.addView(View(this).apply {setBackgroundColor(separator)},-1,max(1,px(1)/2))
    val buttons=LinearLayout(this)
    fun button(text:String,color:Int,bold:Boolean,click:()->Unit) {
        val view=label(text,17f,bold,color)
        view.minHeight=px(46)
        view.background=android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x23808080),android.graphics.drawable.ColorDrawable(0),null)
        view.setOnClickListener {dialog.dismiss();click()}
        buttons.addView(view,LinearLayout.LayoutParams(0,-2,1f))
    }
    button("取消",blue,destructive,cancel)
    buttons.addView(View(this).apply {setBackgroundColor(separator)},max(1,px(1)/2),-1)
    button(action,if(destructive)0xffff453a.toInt() else blue,!destructive,confirm)
    panel.addView(buttons,-1,-2)
    dialog.setContentView(panel)
    dialog.setCanceledOnTouchOutside(false)
    dialog.setOnCancelListener {cancel()}
    window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
    window.setDimAmount(if(dark).38f else .24f)
    val supported=Build.VERSION.SDK_INT>=31 && runCatching {windowManager.isCrossWindowBlurEnabled}.getOrDefault(false)
    val background=GradientDrawable().apply {
        cornerRadius=px(if(modern)28 else 16).toFloat()
        setColor(if(dark) (if(supported)0xbb212125 else 0xfb29292e).toInt() else (if(supported)0xc5f9f9fb else 0xfbf7f7fa).toInt())
        if(modern) {
            val top=if(dark)0xff38383f else 0xfffbfbff
            val low=if(dark)0xff202126 else 0xffeaeaf1
            val opacity=if(supported && tune.enabled)((124f+tune[Dial.Panels]*126f).toInt() shl 24) else 0xfc000000.toInt()
            colors=intArrayOf((top.toInt() and 0xffffff) or opacity,(low.toInt() and 0xffffff) or opacity)
        }
        setStroke(1,if(dark)0x36ffffff else 0x77ffffff)
    }
    window.setBackgroundDrawable(background)
    window.decorView.clipToOutline=true
    if(Build.VERSION.SDK_INT>=31 && supported)runCatching {
        window.setBackgroundBlurRadius(if(modern)(px(64)*tune[Dial.Frost]).roundToInt() else px(32))
        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        window.attributes=window.attributes.apply {blurBehindRadius=px(4)}
    }
    window.setGravity(Gravity.CENTER)
    dialog.show()
    window.setLayout(min(px(282),resources.displayMetrics.widthPixels-px(32)).coerceAtLeast(1),-2)
}

@Composable
internal fun LevelRow(title:String,level:Int,ink:Ink,dial:Dial?=null,save:(Int)->Unit) {
    var shown by remember(level){mutableIntStateOf(level.coerceIn(0,100))}
    val commit by rememberUpdatedState(save)
    DisposableEffect(dial){onDispose {if(dial!=null)OpticsDraft.clear(dial)}}
    Column(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=7.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text(title,color=ink.text,fontSize=16.sp,modifier=Modifier.weight(1f))
            Text("$shown%",color=ink.muted,fontSize=15.sp)
        }
        if(ink.liquid) {
            io.github.neoruaa.glasmio.ui.GlasmioSlider(
                value=shown.toFloat(),
                onValueChange={
                    shown=it.roundToInt().coerceIn(0,100)
                    if(dial!=null)OpticsDraft.update(dial,shown)
                },
                onDragStateChange={if(!it && dial!=null)OpticsDraft.clear(dial)},
                valueRange=0f..100f,
                minimumTrackTintColor=ink.blue,
                modifier=Modifier.fillMaxWidth().semantics {contentDescription=title},
                onValueChangeFinished={
                    if(shown!=level)commit(shown)
                    if(dial!=null)OpticsDraft.clear(dial)
                }
            )
        } else BoxWithConstraints(Modifier.fillMaxWidth().height(40.dp).semantics {
            contentDescription=title
            progressBarRangeInfo=ProgressBarRangeInfo(shown.toFloat(),0f..100f,99)
            setProgress {commit(it.roundToInt().coerceIn(0,100));true}
        }.pointerInput(title) {
            awaitEachGesture {
                val down=awaitFirstDown()
                val start=shown
                fun update(x:Float){shown=((x-14.dp.toPx())*100f/(size.width-28.dp.toPx()).coerceAtLeast(1f)).roundToInt().coerceIn(0,100)}
                var moving=false
                while(true){
                    val c=awaitPointerEvent().changes.firstOrNull {it.id==down.id} ?: break
                    if(c.isConsumed){shown=start;break}
                    if(!c.pressed) {update(c.position.x);commit(shown);c.consume();break}
                    if(!moving && abs(c.position.x-down.position.x)>viewConfiguration.touchSlop)moving=true
                    if(moving){c.consume();update(c.position.x)}
                }
            }
        },contentAlignment=Alignment.CenterStart) {
            val x=(maxWidth-28.dp)*shown.toFloat()/100f
            Box(Modifier.fillMaxWidth().height(4.dp).background(ink.muted.copy(alpha=.23f),CircleShape))
            Box(Modifier.width(x+14.dp).height(4.dp).background(ink.blue,CircleShape))
            Box(Modifier.offset(x=x).size(28.dp).shadow(3.dp,CircleShape).background(Color.White))
        }
    }
    Box(Modifier.padding(start=16.dp).height(.5.dp).fillMaxWidth().background(ink.shadow.copy(alpha=.28f)))
}
