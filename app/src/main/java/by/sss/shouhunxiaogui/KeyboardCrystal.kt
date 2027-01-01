package by.sss.shouhunxiaogui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.glass.nativeFusedControlGlass
import io.github.neoruaa.glasmio.glass.pressHighlightSpring
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberCanvasBackdrop
import io.github.neoruaa.glasmio.glass.render.drawPlainBackdrop
import io.github.neoruaa.glasmio.glass.render.highlight.*

internal val LocalKeyEdges=staticCompositionLocalOf<GlassHighlightCache?> {null}

@Composable internal fun BoxScope.GlassKeyFace(ink:Ink,bg:Color,pressed:Boolean,emphasis:Boolean) {
    val t=ink.tune
    val shape=remember(t.keyRadius){ContinuousRoundedRectangle(t.keyRadius.dp)}
    if(!ink.liquid || !t.enabled || emphasis) {
        Box(Modifier.matchParentSize().background(bg,shape))
        return
    }
    val opacity=t.capAlpha(ink.dark,emphasis)
    if(opacity==0f)return
    val down=animateFloatAsState(if(pressed)1f else 0f,if(pressed)tween(58) else pressHighlightSpring(),label="key optics")
    val material=t.recipe(true,false)
    val face=if(ink.dark)bg else Color.White
    val source=rememberCanvasBackdrop(face)
    val edgeStrength=t[Dial.Rim]*t[Dial.Highlight]
    val angle=(t[Dial.Direction]-.5f)*360f
    val highlight=remember(angle,material,edgeStrength){Highlight.Default.copy(alpha=.32f*edgeStrength,style=HighlightStyle.Default(angle=angle,clear=material==io.github.neoruaa.glasmio.glass.NavigationGlassMaterial.Clear))}
    val outer=Modifier.matchParentSize().graphicsLayer {
        alpha=opacity
        this.shape=shape
        shadowElevation=(1.8f*t[Dial.Shadow]).dp.toPx()*(1f-.45f*down.value.coerceIn(0f,1f))
        ambientShadowColor=Color.Black.copy(.28f*t[Dial.Shadow])
        spotShadowColor=Color.Black.copy(.35f*t[Dial.Shadow])
        clip=true
    }
    val rim=outer.border(.4.dp,Color.Black.copy(if(ink.dark).045f else .12f*t[Dial.Shadow]),shape)
    if(!t.appearance.usesRefraction) {
        Box(rim.background(if(pressed)bg else face))
        return
    }
    Box(rim.drawGlassHighlight(shape,highlight,LocalKeyEdges.current).drawPlainBackdrop(
        backdrop=source,shape={shape},samplingScale={_,d->if(d.density>=2.5f).75f else 1f},effects={
            val p=down.value.coerceIn(0f,1f)
            val extent=size.minDimension
            nativeFusedControlGlass(
                isDark=ink.dark,material=material,materialAlpha=t[Dial.Material]*(.16f+.24f*t[Dial.Fog]+.35f*p),
                blurRadius=(material.frostRadius.toPx()*t[Dial.Frost]*.32f).coerceIn(0f,1.6f),
                lensHeight=extent*(.55f+.24f*p)*t[Dial.Depth],
                lensAmount=extent*(.42f+.36f*p)*t[Dial.Bend],
                overlayColor=face.copy(alpha=if(ink.dark).22f else .38f)
            )
        },onDrawSurface={
            val p=down.value.coerceIn(0f,1f)
            if(p>0f)drawRect(if(ink.dark)Color.White else Color.Black,alpha=p*(if(ink.dark).19f else .17f))
        }
    ))
}
