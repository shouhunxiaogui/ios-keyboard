package by.sss.shouhunxiaogui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.glass.render.RuntimeShader
import io.github.neoruaa.glasmio.glass.render.asAndroidRuntimeShader
import io.github.neoruaa.glasmio.glass.render.highlight.NativeCasdfHighlightMaskFunctions
import io.github.neoruaa.glasmio.glass.render.highlight.NativeGlassEdgeFunctions
import io.github.neoruaa.glasmio.glass.render.optics.GlassSdfShader
import io.github.neoruaa.glasmio.glass.render.optics.NativeGlassRefractionFunctions
import io.github.neoruaa.glasmio.glass.render.optics.glassCornerRadii

internal fun keyboardOutline(radius:Dp,foot:Dp=0.dp):Shape=ContinuousRoundedRectangle(radius,radius,foot,foot)

@Composable internal fun plateOutline(t:Optics):Shape {
    val foot=LocalPlateFoot.current
    return remember(t.corners,foot){keyboardOutline(t.corners.dp,foot)}
}

internal fun Modifier.plateLip(ink:Ink,shape:Shape):Modifier {
    val tune=ink.tune
    if(!tune.enabled)return this
    return drawWithCache {
        val line=shape.createOutline(size,layoutDirection,this)
        val lip=Stroke(width=1.12.dp.toPx())
        val color=Color(0xff3f4251).copy(alpha=.48f*tune[Dial.Shadow]*tune[Dial.Material])
        val extent=(tune.corners*1.54f+1f).dp.toPx()
        onDrawBehind {
            clipRect(top=-1.dp.toPx(),bottom=extent) {drawOutline(line,color,style=lip)}
        }
    }
}

internal const val BoardEdgeProgram=GlassSdfShader+NativeGlassEdgeFunctions+NativeCasdfHighlightMaskFunctions+NativeGlassRefractionFunctions+"""
uniform shader plate;
uniform float4 lightParams;
uniform float4 optics;
uniform float3 lensParams;
half4 main(float2 p) {
    half4 original = plate.eval(p);
    float px = max(lightParams.x,0.001);
    float reach = optics.x*px;
    float2 sides = min(p,size-p);
    float r = radiusAt(p);
    float curve = r*1.54;
    bool corner = max(sides.x,sides.y)<curve;
    if (optics.z<=0.0 || (!corner && p.y>reach)) return original;
    float3 field = glassField(p,0.0);
    float depth = -field.x;
    if (depth < -1.0 || depth >= reach) return original;
    float2 normal = field.yz;
    if (corner) {
        float2 dx = float2(1.0,0.0);
        float2 dy = float2(0.0,1.0);
        normal = nativeGlassSafeNormal(float2(glassDistance(p+dx)-glassDistance(p-dx),glassDistance(p+dy)-glassDistance(p-dy)));
    }
    float up = max(0.0,-normal.y);
    float arc = clamp(2.0*abs(normal.x*normal.y),0.0,1.0);
    float d = max(0.0,depth/px);
    float profile = nativeGlassDisplacement(field.x,1.0/reach,1.0);
    float ray = lensParams.x*(0.54+0.46*optics.y);
    float tilt = ray*profile*(0.66+0.34*arc);
    float2 tangent = float2(-normal.y,normal.x);
    float2 q = p-normal*min(2.35*px,tilt*reach*0.48);
    float2 blur = tangent*min(px,lensParams.y*profile*0.26*px);
    float2 dispersion = normal*tilt*px*0.09;
    float4 center = plate.eval(q);
    float4 warm = plate.eval(q+blur+dispersion);
    float4 cool = plate.eval(q-blur-dispersion);
    float4 light = (center*2.0+warm+cool)*0.25;
    float3 tint = clamp(light.rgb+float3(warm.r-light.r,0.0,cool.b-light.b)*0.25,float3(0.0),float3(light.a));
    float gain = nativeCasdfHighlightCoverage(field.x,field.yz,px*0.99,lightParams.y,0.69);
    float key = 1.0-smoothstep(0.87,1.13,d);
    float slope = up*up;
    float incidence = min(1.0,slope*(0.44+0.56*up)+0.11*arc*up);
    float glint = (0.76-0.45*min(1.0,d))*key+0.135*gain;
    float spread = 0.12*profile+0.09*(1.0-smoothstep(0.8,7.6,d))*ray;
    float reflection = incidence*(glint*lightParams.z+spread*lightParams.w);
    reflection += arc*(0.09*gain*lightParams.z+0.1*key*lightParams.w);
    float rim = smoothstep(0.14,0.96,arc);
    float lens = 1.0-smoothstep(0.0,0.82+0.36*optics.w,d);
    float transmit = 1.0-rim*lens*ray*0.78;
    float3 white = mix(float3(1.0),float3(0.88,0.94,1.0),lensParams.z);
    float4 glass = mix(float4(tint,light.a)*transmit,float4(white,1.0),clamp(reflection,0.0,0.965));
    return half4(mix(float4(original),glass,optics.z*nativeGlassShapeCoverage(field,1.0)));
}
"""

@Composable internal fun Modifier.keyboardRim(ink:Ink,outline:Shape):Modifier {
    val t=ink.tune
    val fallback=Modifier.drawWithCache {
        val edge=outline.createOutline(size,layoutDirection,this)
        val line=Stroke(width=1.7.dp.toPx())
        val limit=(t.corners*1.5f+1f).dp.toPx()
        onDrawWithContent {
            drawContent()
            clipRect(bottom=limit){drawOutline(edge,Color.White.copy(.78f*t[Dial.Highlight]*t[Dial.Material]),style=line)}
        }
    }
    if(Build.VERSION.SDK_INT<33)return then(fallback)
    return opticalRim(ink,outline,fallback)
}

@RequiresApi(33)
@Composable private fun Modifier.opticalRim(ink:Ink,outline:Shape,fallback:Modifier):Modifier {
    val t=ink.tune
    val shader=remember {runCatching {RuntimeShader(BoardEdgeProgram)}.getOrNull()} ?: return then(fallback)
    return graphicsLayer {
        this.shape=outline
        clip=true
        if(size.minDimension>0f) {
            shader.setFloatUniform("size",size.width,size.height)
            shader.setFloatUniform("cornerRadii",glassCornerRadii(outline,size,androidx.compose.ui.unit.LayoutDirection.Ltr,this))
            shader.setFloatUniform("lightParams",density,(t[Dial.Direction]-.5f)*6.283185f,t[Dial.Highlight],t[Dial.Rim])
            shader.setFloatUniform("optics",t.edgeReach,t.edgeMaterial,t[Dial.Material],if(t.style==Finish.Clear)1f else 0f)
            shader.setFloatUniform("lensParams",t[Dial.Bend],t.surfaceSoftness,if(ink.dark)1f else 0f)
            renderEffect=android.graphics.RenderEffect.createRuntimeShaderEffect(shader.asAndroidRuntimeShader(),"plate").asComposeRenderEffect()
        }
    }
}
