package by.sss.shouhunxiaogui

import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import io.github.neoruaa.glasmio.glass.regularGlassDiffusionFaceFill
import io.github.neoruaa.glasmio.glass.regularGlassDiffusionFillWeights
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.glass.NavigationGlassMaterial

internal enum class Finish(val title:String,val recipe:NavigationGlassMaterial?,val fog:Int,val surfaces:Int,val spread:Int,val base:Int,val keyFill:Int) {
    Auto("自动 · 跟随控件尺寸",null,50,22,24,80,93),
    Clear("清透 · Clear",NavigationGlassMaterial.Clear,10,12,12,44,85),
    Small("轻盈 · Regular Small",NavigationGlassMaterial.RegularSmall,35,18,18,64,89),
    Medium("标准 · Regular Medium",NavigationGlassMaterial.RegularMedium,57,24,25,84,95),
    Large("浓郁 · Regular Large",NavigationGlassMaterial.RegularLarge,78,41,36,94,98)
}

internal enum class Dial(val key:String,val title:String,val initial:Int,val independent:Boolean=false) {
    Fog("lgFog","材质扩散",50),
    Panels("lgPanels","设置卡片染色",22),
    Base("lgPlateTint","底板不透明度",80),
    Clipboard("lgClipboardTransparency","剪贴板透明度",6,true),
    Globe("lgGlobeTransparency","地球菜单透明度",12,true),
    Material("lgMaterial","材质强度",100),
    Frost("lgFrost","玻璃柔化",50),
    Bend("lgBend","折射位移",50),
    Depth("lgDepth","透镜厚度",50),
    Highlight("lgHighlight","高光强度",95),
    Direction("lgDirection","光源角度",50),
    Rim("lgRim","边缘反光",90),
    Shadow("lgShadow","投影浓度",50),
    Spring("lgSpring","按压回弹",50,true),
    Keys("lgKeyOpacity","键帽不透明度",93,true),
    Round("lgRound","键帽圆角",40,true),
    Corners("lgCorners","键盘顶部圆角",76,true);
    fun defaultFor(style:Finish)=when(this){Base->style.base;Keys->style.keyFill;Fog->style.fog;Panels->style.surfaces;else->initial}
}

@Immutable
internal data class Optics(val style:Finish=Finish.Auto,val values:Map<Dial,Int> = emptyMap(),val enabled:Boolean=true) {
    fun level(d:Dial)=(values[d] ?: d.defaultFor(style)).coerceIn(0,100)
    operator fun get(d:Dial)=level(d)/100f
    val corners get()=this[Dial.Corners]*36f
    val keyRadius get()=2.2f+this[Dial.Round]*15f
    val appearance get()=GlassAppearance(liquidGlassEnabled=enabled,reduceTransparency=!enabled,glassDiffusion=this[Dial.Fog])
    val surfaceSoftness get()=if(enabled)style.spread*this[Dial.Frost]/6f else 0f
    val plateAlpha get()=if(enabled)this[Dial.Base] else 1f
    fun boardColor(dark:Boolean):Color {
        if(!enabled)return if(dark)Color(0xff2a2a2e) else Color(0xffd1d2d6)
        val fog=this[Dial.Fog]
        val weight=regularGlassDiffusionFillWeights(if(dark)1f else 0f,this[Dial.Material],fog)
        val tint=regularGlassDiffusionFaceFill(dark,fog)
        val neutral=if(dark)Color(0xff35363b) else androidx.compose.ui.graphics.lerp(
            Color(0xffe8e9ee),Color(0xffd7d8de),((plateAlpha-.8f)/.16f).coerceIn(0f,1f)
        )
        val amount=tint.alpha*(.48f+.52f*weight.normal)*this[Dial.Material]
        return tint.copy(alpha=amount).compositeOver(neutral).copy(alpha=plateAlpha)
    }
    val edgeReach get()=6f+10f*this[Dial.Depth]+4f*this[Dial.Bend]
    val edgeMaterial get()=(.28f+.45f*this[Dial.Fog]+.18f*this[Dial.Rim]).coerceIn(0f,1f)
    val responseAlpha get()=if(enabled)(.46f+.38f*this[Dial.Bend])*this[Dial.Material] else 0f
    fun capAlpha(dark:Boolean,emphasis:Boolean):Float {
        if(!enabled || emphasis)return 1f
        val opacity=this[Dial.Keys]
        return if(dark)opacity*(1f+.26f*(1f-opacity)) else opacity
    }
    fun plateOpacity(d:Dial)=if(enabled)1f-this[d] else 1f
    fun recipe(small:Boolean,large:Boolean)=style.recipe ?: when {small->NavigationGlassMaterial.RegularSmall;large->NavigationGlassMaterial.RegularLarge;else->NavigationGlassMaterial.RegularMedium}
    companion object {
        const val preset="lgFinish"
        const val enable="lgEnabled"
        fun read(data:Map<String,*>,style:Finish=Finish.entries.getOrNull(data[preset] as? Int ?: 0) ?: Finish.Auto)=Optics(style,Dial.entries.associateWith {data[it.key] as? Int ?: it.defaultFor(style)},data[enable]!=false)
        fun resetDials(reset:Boolean)=Dial.entries.filter {reset || !it.independent}
        fun matchReference(prefs:SharedPreferences) {
            val edit=prefs.edit().putBoolean(enable,true).putInt(preset,Finish.Auto.ordinal)
            for(d in listOf(Dial.Fog,Dial.Material,Dial.Frost,Dial.Bend,Dial.Depth,Dial.Highlight,Dial.Direction,Dial.Rim,Dial.Shadow,Dial.Corners))edit.remove(d.key)
            edit.putInt(Dial.Base.key,96).putInt(Dial.Keys.key,100).apply()
        }
        fun pick(prefs:SharedPreferences,style:Finish,reset:Boolean=false) {
            val edit=prefs.edit().putInt(preset,style.ordinal).putBoolean(enable,true)
            resetDials(reset).forEach {edit.remove(it.key)}
            edit.apply()
        }
    }
}

internal object OpticsDraft {
    private val pending=mutableStateOf<Pair<Dial,Int>?>(null)
    fun update(dial:Dial,value:Int) {
        pending.value=dial to value.coerceIn(0,100)
    }
    fun clear(dial:Dial) {
        if(pending.value?.first==dial)pending.value=null
    }
    fun resolve(saved:Optics):Optics {
        val (dial,value)=pending.value ?: return saved
        return if(saved.level(dial)==value)saved else saved.copy(values=saved.values+(dial to value))
    }
}
