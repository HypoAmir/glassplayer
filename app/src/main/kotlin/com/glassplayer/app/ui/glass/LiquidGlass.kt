package com.glassplayer.app.ui.glass

import android.graphics.BitmapShader
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.os.SystemClock
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.glassplayer.app.data.GlassOptics
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private val LiquidGlassAGSL = """
uniform shader bg;
uniform float2 resolution;
uniform float2 screenSize;
uniform float4 r;
uniform float ior;
uniform float thk;
uniform float bev;
uniform float dsp;
uniform float frs;
uniform float cst;
uniform float zoom;
uniform float td;
uniform float spc;
uniform float fres;
uniform float lm;
uniform float lightM;
uniform float eb;
uniform float mr;
uniform float va;
uniform float cv;
uniform float rpx;
uniform float tp;
uniform float3 tint;
uniform float3 ld;
uniform float2 tilt;
uniform float hover;
uniform float time;
uniform float press;
uniform float liquidMotion;
uniform float radiusMode;
uniform float quality;
uniform float4 ripple;
uniform float2 pointer;

float smax(float a, float b, float k) {
    float h = max(k - abs(a - b), 0.0) / max(k, 0.0005);
    return max(a, b) + h * h * k * 0.25;
}
float sd(float2 p, float2 b, float rd) {
    float2 q = abs(p) - b + rd;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - rd;
}
float sdS(float2 p, float2 b, float rd, float k) {
    float2 q = abs(p) - b + rd;
    return min(smax(q.x, q.y, k), 0.0) + length(max(q, 0.0)) - rd;
}
half3 samp(float2 uv, float b) {
    float2 u = clamp(uv, 0.002, 0.998);
    float2 px = u * screenSize;
    if (b < 0.0005) return bg.eval(px).rgb;
    float o = b * 0.78 * min(screenSize.x, screenSize.y);
    if (quality > 0.5) {
        half3 c = bg.eval(px).rgb * 0.28;
        c += bg.eval(clamp(px + float2(o, 0.0), float2(0.0), screenSize)).rgb * 0.12;
        c += bg.eval(clamp(px + float2(-o, 0.0), float2(0.0), screenSize)).rgb * 0.12;
        c += bg.eval(clamp(px + float2(0.0, o), float2(0.0), screenSize)).rgb * 0.12;
        c += bg.eval(clamp(px + float2(0.0, -o), float2(0.0), screenSize)).rgb * 0.12;
        c += bg.eval(clamp(px + float2(o * 0.7, o * 0.7), float2(0.0), screenSize)).rgb * 0.06;
        c += bg.eval(clamp(px + float2(-o * 0.7, o * 0.7), float2(0.0), screenSize)).rgb * 0.06;
        c += bg.eval(clamp(px + float2(o * 0.7, -o * 0.7), float2(0.0), screenSize)).rgb * 0.06;
        c += bg.eval(clamp(px + float2(-o * 0.7, -o * 0.7), float2(0.0), screenSize)).rgb * 0.06;
        return c;
    }
    half3 c = bg.eval(clamp(px + float2(o, o), float2(0.0), screenSize)).rgb * 0.25;
    c += bg.eval(clamp(px + float2(-o, o), float2(0.0), screenSize)).rgb * 0.25;
    c += bg.eval(clamp(px + float2(o, -o), float2(0.0), screenSize)).rgb * 0.25;
    c += bg.eval(clamp(px + float2(-o, -o), float2(0.0), screenSize)).rgb * 0.25;
    return c;
}
half3 sampD(float2 uv, float b) {
    float2 u = clamp(uv, 0.002, 0.998);
    float2 px = u * screenSize;
    if (b < 0.0005) return bg.eval(px).rgb;
    if (quality > 0.5) return samp(uv, b);
    float o = b * 0.85 * min(screenSize.x, screenSize.y);
    half3 c = bg.eval(clamp(px + float2(0.0, o), float2(0.0), screenSize)).rgb;
    c += bg.eval(clamp(px + float2(o * 0.866, -o * 0.5), float2(0.0), screenSize)).rgb;
    c += bg.eval(clamp(px + float2(-o * 0.866, -o * 0.5), float2(0.0), screenSize)).rgb;
    return c * 0.3333333;
}

half4 main(float2 fragCoord) {
    float2 sz = resolution;
    float a = sz.x / max(sz.y, 1.0);
    float2 v = fragCoord / sz;
    float2 p = (v - 0.5) * float2(a, 1.0);
    float2 h = float2(a * 0.5, 0.5);
    float2 ptrP = (pointer - 0.5) * float2(a, 1.0);
    float rd = min(0.46, a * 0.46);
    if (rpx > 0.5) rd = min(rd, rpx / max(sz.y, 1.0));

    float isD = (tp > 0.5 && tp < 1.5) ? 1.0 : 0.0;
    float ins = 0.01;
    float wobble = 0.0;
    float effRd = rd;
    if (isD > 0.5) {
        effRd = min(rd, 0.45);
        ins = mix(0.010, 0.030, clamp(liquidMotion * (0.45 + 0.55 * hover), 0.0, 1.0));
        if (liquidMotion > 0.002) {
            float ang = atan(p.y, p.x);
            float wave = (0.010 * sin(ang * 3.0 + time * 2.1) + 0.006 * cos(ang * 5.0 - time * 2.6)) * liquidMotion;
            float pressWobble = 0.013 * press * sin(ang * 4.0 + time * 9.0) * liquidMotion;
            float pull = hover > 0.002 ? (hover * 0.028 * liquidMotion * exp(-length(p - ptrP) * 2.6)) : 0.0;
            wobble = wave + pressWobble + pull;
        }
    }
    float2 hb = h - ins;
    float d = sd(p, hb, effRd) - wobble;
    float aa = max(1.35 / max(sz.y, 24.0), 0.007);
    float al = 1.0 - smoothstep(-aa, aa, d);
    if (al <= 0.001) return half4(0.0);

    float minD = min(sz.x, sz.y);
    float bw = mix(5.0, min(26.0, minD * 0.44), bev) / max(sz.y, 1.0);
    float ed = clamp(-d / max(bw, 0.02), 0.0, 1.0);

    float2 bu = r.xy + v * r.zw;
    float br = frs * 0.013;
    float thS = thk / 16.0;

    if (ed >= 0.995 && isD < 0.5) {
        half3 col = samp(bu, br);
        float op = 0.18 * td;
        if (op > 0.001) col = col * half3(exp(-(1.0 - tint) * op * 2.8)) + half3(tint) * (op * 0.22);
        if (va > 0.001) {
            half3 veil = lightM > 0.5 ? mix(half3(0.96), half3(tint), 0.14)
                                      : mix(half3(0.04, 0.04, 0.06), half3(tint), 0.12);
            col = mix(col, veil, va);
        }
        col += half3(lightM > 0.5 ? -0.04 : 0.055);
    return half4(clamp(col, 0.0, 1.0) * al, al);
    }

    float sk = max(effRd * (0.30 + 1.20 * radiusMode), bw * 0.9);
    float e = 0.004;
    float d0 = sdS(p, hb, effRd, sk) - wobble;
    float2 g = float2(
        sdS(p + float2(e, 0.0), hb, effRd, sk) - wobble - d0,
        sdS(p + float2(0.0, e), hb, effRd, sk) - wobble - d0
    );
    float gl2 = length(g);
    g = gl2 > 0.0001 ? (g / gl2) : float2(0.0);
    g *= cv;

    float interiorFade = 1.0 - smoothstep(0.65, 1.0, ed);
    float sl = isD > 0.5
        ? pow(1.0 - ed, 1.12) * interiorFade * 0.94
        : pow(1.0 - ed, 1.35) * interiorFade * 0.90;
    float3 N = normalize(float3(g * sl, sqrt(max(0.08, 1.0 - sl * sl))));
    if (isD > 0.5 && liquidMotion > 0.005) {
        float capX = cos(p.x * 7.5 + time * 2.1) * sin(p.y * 6.5 - time * 1.7);
        float capY = sin(p.x * 6.5 - time * 1.9) * cos(p.y * 7.5 + time * 2.0);
        N = normalize(N + float3(capX, capY, 0.0) * 0.06 * liquidMotion);
    }
    if (ripple.w > 0.001) {
        float2 rp = (v - ripple.xy) * float2(a, 1.0);
        float rDist = length(rp);
        float wave = sin((rDist - ripple.z) * 26.0) * exp(-abs(rDist - ripple.z) * 6.0) * ripple.w * liquidMotion;
        float2 rDir = normalize(rp + float2(0.00001, 0.00001));
        N = normalize(N + float3(rDir * wave * 0.5, 0.0));
    }
    float3 V = normalize(float3(tilt * 0.34, 1.0));

    bu -= (v - 0.5) * r.zw * (clamp((zoom - 1.0) * 0.24, 0.0, 0.16) * (1.0 - ed * 0.35));

    half3 col;
    float dp = dsp * 0.055;
    float rs = 0.068 * thS;
    float eta = 1.0 / max(1.01, ior);
    float3 Rdir = refract(-V, N, eta);
    float2 refrXY = Rdir.xy * rs;

    if (dp < 0.001 || (ed > 0.82 && isD < 0.5)) {
        col = samp(bu + refrXY, br);
    } else {
        float etaR = 1.0 / max(1.01, ior - dp);
        float etaB = 1.0 / max(1.01, ior + dp);
        float3 RR = refract(-V, N, etaR);
        float3 RB = refract(-V, N, etaB);
        col.r = sampD(bu + RR.xy * rs, br).r;
        col.g = sampD(bu + refrXY, br).g;
        col.b = sampD(bu + RB.xy * rs, br).b;
    }

    float op = mix(0.18, 1.0, pow(1.0 - ed, 1.45)) * td;
    if (op > 0.001) col = col * half3(exp(-(1.0 - tint) * op * 2.8)) + half3(tint) * (op * 0.22);
    if (va > 0.001) col = mix(col, mix(half3(0.04, 0.04, 0.06), half3(tint), 0.12), va);

    // Dual-light specular model ported from the WebGL reference shader.
    float3 L1 = normalize(ld);
    float3 H1 = normalize(L1 + V);
    float3 L2 = normalize(float3(-ld.x, -ld.y, ld.z * 0.75));
    float3 H2 = normalize(L2 + V);
    float es = max(spc, mr * 0.55);
    float ef = max(fres, mr);
    float specPow = isD > 0.5 ? 64.0 : 84.0;
    float spec1 = pow(max(dot(N, H1), 0.0), specPow) * 1.05 * es;
    float spec2 = pow(max(dot(N, H2), 0.0), 34.0) * 0.30 * es;
    float ndv = max(dot(N, V), 0.0);
    float fresnel = pow(1.0 - ndv, 3.0) * ef;
    float rm = smoothstep(0.09, 0.0, abs(ed - 0.045));
    float lightBias = clamp(dot(N.xy, normalize(L1.xy)) * 0.5 + 0.55, 0.22, 1.15);
    float borderGlow = max(eb, mr);

    if (isD > 0.5) {
        float outerMeniscus = smoothstep(0.08, 0.0, abs(ed - 0.06));
        float innerMeniscus = smoothstep(0.11, 0.0, abs(ed - 0.26));
        col += half3((outerMeniscus * 0.44 + innerMeniscus * 0.24) * ef);
        col += half3(fresnel * 0.50);
        col += half3(spec1 * 1.20 + spec2 * 0.50);
        col += half3(rm * lightBias * borderGlow * 0.55);
        float causticArc = pow(max(dot(N, normalize(float3(-L1.xy, 0.45))), 0.0), 6.0) * (1.0 - ed);
        col += half3(mix(float3(1.0), tint, 0.25) * causticArc * 0.28 * cst);
    } else {
        float chamferRidge = smoothstep(0.09, 0.0, abs(ed - 0.78));
        float outerBevel = smoothstep(0.08, 0.0, abs(ed - 0.06));
        float glintSweep = exp(-pow((p.x * 0.75 + p.y * 0.55 - tilt.x * 0.6 - tilt.y * 0.35) * 5.0, 2.0));
        col += half3(mix(float3(1.0), tint, 0.35) * glintSweep * (0.24 + 0.18 * hover) * es);
        col += half3(mix(tint, float3(1.0), 0.55) * fresnel * 0.60);
        col += half3((chamferRidge * 0.28 + outerBevel * 0.34) * borderGlow);
        col += half3(spec1 + spec2);
        col += half3(rm * lightBias * borderGlow * 0.48);
    }
    col += half3(rm * max(eb, mr) * 0.5);
    col += half3(lightM > 0.5 ? -0.04 : 0.055);
    return half4(clamp(col, 0.0, 1.0) * al, al);
}
""".trimIndent()

private data class GlassPointer(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val hover: Float = 0f,
    val press: Float = 0f,
    val pressed: Boolean = false,
    val rippleStartedAt: Long = 0L
)

/**
 * Liquid glass that samples the real backdrop (CompositionLocal).
 * Tracks on-screen position for correct UV mapping. Optical edge, meniscus,
 * dual-light specular and moving-glint terms are adapted from the WebGL reference:
 * https://github.com/HM-dev3/liquid-glass/blob/main/index.html
 */
fun Modifier.liquidGlass(
    optics: GlassOptics = GlassOptics(),
    cornerRadius: Dp = 22.dp,
    isDark: Boolean = true,
    enabled: Boolean = true,
    selected: Boolean = false,
    zoom: Float = 1.08f,
    type: Float = 0f,
    veil: Float = 0.3f,
    hue1: Float = 265f,
    hue2: Float = 330f,
): Modifier = composed {
    val backdrop = LocalBackdrop.current
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || backdrop == null) {
        return@composed this
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                if (isDark) Color.White.copy(alpha = 0.12f)
                else Color.White.copy(alpha = 0.55f)
            )
            .border(
                width = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.28f)
                else Color.White.copy(alpha = 0.75f),
                shape = RoundedCornerShape(cornerRadius)
            )
    }

    val pointerState = remember { mutableStateOf(GlassPointer()) }
    val pointer = pointerState.value
    val tiltX by animateFloatAsState(pointer.tiltX, tween(120), label = "glassTiltX")
    val tiltY by animateFloatAsState(pointer.tiltY, tween(120), label = "glassTiltY")
    val hoverValue by animateFloatAsState(pointer.hover, tween(180), label = "glassHover")
    val pressValue by animateFloatAsState(pointer.press, tween(90), label = "glassPress")
    val rippleRadius = remember { Animatable(0f) }
    val rippleStrength = remember { Animatable(0f) }
    LaunchedEffect(pointer.rippleStartedAt) {
        if (pointer.rippleStartedAt > 0L) {
            rippleRadius.snapTo(0f)
            rippleStrength.snapTo(1f)
            launch { rippleRadius.animateTo(0.72f, tween(850)) }
            rippleStrength.animateTo(0f, tween(850))
        }
    }
    val shader = remember { RuntimeShader(LiquidGlassAGSL) }
    val az = optics.lightAzimuth * Math.PI.toFloat() / 180f
    val el = optics.lightElevation * Math.PI.toFloat() / 180f
    val posState = remember { floatArrayOf(0f, 0f) }
    val version = backdrop.version
    val bmp = backdrop.bitmap
    val sw = backdrop.screenWidthPx
    val sh = backdrop.screenHeightPx

    this
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull() ?: continue
                    val x = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val y = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val active = change.pressed
                    val mouse = change.type == PointerType.Mouse
                    val previous = pointerState.value
                    pointerState.value = previous.copy(
                        x = x,
                        y = y,
                        tiltX = if (active || mouse) ((x - 0.5f) * 2f).coerceIn(-1f, 1f) else 0f,
                        tiltY = if (active || mouse) ((0.5f - y) * 2f).coerceIn(-1f, 1f) else 0f,
                        hover = if (active || mouse) 1f else 0f,
                        press = if (active) 1f else 0f,
                        pressed = active,
                        rippleStartedAt = if (active && !previous.pressed) SystemClock.uptimeMillis() else previous.rippleStartedAt
                    )
                }
            }
        }
        .onGloballyPositioned { coords ->
            val p = coords.positionInRoot()
            posState[0] = p.x
            posState[1] = p.y
        }
        .clip(RoundedCornerShape(cornerRadius))
        .drawWithCache {
            val brush = ShaderBrush(shader)
            onDrawBehind {
                if (bmp != null && !bmp.isRecycled && sw > 1f && sh > 1f) {
                    val bs = BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                    val matrix = android.graphics.Matrix()
                    matrix.setScale(sw / bmp.width, sh / bmp.height)
                    bs.setLocalMatrix(matrix)
                    shader.setInputShader("bg", bs)
                }
                val left = posState[0]
                val top = posState[1]
                shader.setFloatUniform("resolution", size.width, size.height)
                shader.setFloatUniform("screenSize", sw, sh)
                shader.setFloatUniform(
                    "r",
                    left / sw,
                    top / sh,
                    size.width / sw,
                    size.height / sh
                )
                shader.setFloatUniform("ior", optics.ior)
                shader.setFloatUniform("thk", optics.thickness)
                shader.setFloatUniform("bev", optics.bevel)
                shader.setFloatUniform("dsp", optics.dispersion)
                shader.setFloatUniform("frs", optics.frost)
                shader.setFloatUniform("cst", optics.caustic)
                shader.setFloatUniform("zoom", if (selected) 1f else optics.lensZoom * zoom)
                shader.setFloatUniform("td", optics.tintDensity)
                shader.setFloatUniform("spc", optics.specular)
                shader.setFloatUniform("fres", optics.fresnel)
                shader.setFloatUniform("lm", optics.liquidMotion)
                shader.setFloatUniform("lightM", if (isDark) 0f else 1f)
                shader.setFloatUniform("eb", optics.edgeBorder)
                shader.setFloatUniform("mr", if (selected) 0.5f else 0f)
                shader.setFloatUniform("va", veil * 0.5f)
                shader.setFloatUniform("cv", if (selected) -1f else 1f)
                shader.setFloatUniform("rpx", cornerRadius.toPx())
                shader.setFloatUniform("tp", type)
                shader.setFloatUniform("tint", 1f, 1f, 1f)
                shader.setFloatUniform("tilt", tiltX, tiltY)
                shader.setFloatUniform("hover", maxOf(hoverValue, if (selected) 0.45f else 0f))
                shader.setFloatUniform("time", SystemClock.uptimeMillis() / 1000f)
                shader.setFloatUniform("press", pressValue)
                shader.setFloatUniform("liquidMotion", optics.liquidMotion)
                shader.setFloatUniform("radiusMode", optics.radiusMode)
                shader.setFloatUniform("quality", if (size.width * size.height < 70000f) 1f else 0f)
                shader.setFloatUniform("pointer", pointer.x, pointer.y)
                shader.setFloatUniform("ripple", pointer.x, pointer.y, rippleRadius.value, rippleStrength.value)
                shader.setFloatUniform(
                    "ld",
                    kotlin.math.cos(az) * kotlin.math.cos(el),
                    kotlin.math.sin(az) * kotlin.math.cos(el),
                    kotlin.math.sin(el)
                )
                @Suppress("UNUSED_EXPRESSION")
                version
                drawRect(brush = brush)
            }
        }
}

fun Modifier.simpleGlass(
    isDark: Boolean = true,
    cornerRadius: Dp = 22.dp,
    alpha: Float = 0.18f
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(
        if (isDark) Color.White.copy(alpha = alpha)
        else Color.White.copy(alpha = 0.5f)
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.35f else 0.7f),
                Color.White.copy(alpha = if (isDark) 0.08f else 0.25f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

fun coverBrush(hue1: Float, hue2: Float): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color.hsl(hue1 % 360f, 0.85f, 0.55f),
            Color.hsl(hue2 % 360f, 0.80f, 0.38f)
        )
    )
}

fun vinylBrush(hue1: Float, hue2: Float): Brush {
    return Brush.radialGradient(
        colors = listOf(
            Color(0xFF080A1C).copy(alpha = 0.92f),
            Color.White.copy(alpha = 0.4f),
            Color.Transparent,
            Color.hsl(hue1 % 360f, 0.85f, 0.55f),
            Color.hsl(hue2 % 360f, 0.80f, 0.38f)
        )
    )
}
