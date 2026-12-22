package ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

data class LiquidGlassSpec(
    val tint: Color = Color(0xCC0E0F16),
    val refraction: Float = 1.35f,
    val aberration: Float = 0.08f,
    val blurRadius: Float = 18f,
    val saturation: Float = 1.25f,
)

private val liquidSkSl = """
    uniform float2 resolution;
    uniform float refraction;
    uniform float aberration;
    uniform float4 tint;

    float lensEdge(float2 uv) {
        float2 centered = uv - 0.5;
        float elliptical = length(centered * float2(1.0, 1.18));
        return smoothstep(0.30, 0.50, elliptical);
    }

    float topLeftRim(float2 uv) {
        float2 toTopLeft = uv - float2(0.07, 0.08);
        float line = 1.0 - smoothstep(0.0, 0.48, length(toTopLeft));
        return clamp(line * (1.0 - uv.y * 0.55) + (1.0 - smoothstep(0.0, 0.22, uv.x)) * 0.18, 0.0, 1.0);
    }

    half4 main(float2 coord) {
        float2 uv = coord / resolution;
        float2 centered = uv - 0.5;
        float elliptical = length(centered * float2(1.0, 1.18));
        float edge = smoothstep(0.30, 0.50, elliptical);
        float lens = sin(edge * 11.0) * refraction * 0.007;
        float2 refractedUv = uv + normalize(centered + 0.0001) * lens;
        float fresnel = lensEdge(refractedUv);
        float topLeft = topLeftRim(refractedUv);

        float2 cornerUv = abs(refractedUv - 0.5);
        float cornerDistance = length(max(cornerUv - float2(0.30, 0.30), 0.0));
        float cornerDispersion = smoothstep(0.02, 0.18, cornerDistance) * aberration;

        half3 rgb = half3(0.040, 0.043, 0.060);
        rgb.r += fresnel * 0.018 + cornerDispersion * 0.10;
        rgb.b += fresnel * 0.012 + cornerDispersion * 0.13;
        rgb += topLeft * 0.075;
        rgb += fresnel * 0.025;

        half3 smoked = mix(rgb, tint.rgb, tint.a);
        half rimAlpha = 0.18 + fresnel * 0.22;
        smoked += topLeft * 0.08;
        return half4(smoked, clamp(rimAlpha + tint.a * 0.62, 0.0, 0.94));
    }
""".trimIndent()

@Composable
fun rememberLiquidEffect(): RuntimeEffect? =
    remember {
        runCatching { RuntimeEffect.makeForShader(liquidSkSl) }.getOrNull()
    }

fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    spec: LiquidGlassSpec = LiquidGlassSpec()
): Modifier = this
    .clip(shape)
    .background(spec.tint)
    .drawWithCache {
        val effect = runCatching { RuntimeEffect.makeForShader(liquidSkSl) }.getOrNull()
        onDrawWithContent {
            drawContent()
            if (effect != null) {
                runCatching {
                    val canvasOwner = drawContext.canvas
                    val native = (
                        canvasOwner.javaClass.methods
                            .firstOrNull { it.name.contains("skia", ignoreCase = true) && it.parameterCount == 0 }
                            ?.invoke(canvasOwner)
                            ?: canvasOwner.javaClass.methods
                                .firstOrNull { it.name.contains("native", ignoreCase = true) && it.parameterCount == 0 }
                                ?.invoke(canvasOwner)
                            ?: canvasOwner.javaClass.methods
                                .firstOrNull { it.name.contains("nativeCanvas", ignoreCase = true) }
                                ?.invoke(canvasOwner)
                    ) as? org.jetbrains.skia.Canvas
                    if (native == null) throw IllegalStateException("No Skia canvas bridge")
                    val builder = RuntimeShaderBuilder(effect)
                    builder.uniform("resolution", size.width, size.height)
                    builder.uniform("refraction", spec.refraction)
                    builder.uniform("aberration", spec.aberration)
                    builder.uniform("tint", spec.tint.red, spec.tint.green, spec.tint.blue, spec.tint.alpha)
                    val skiaShader = builder.makeShader(null)
                    val paint = org.jetbrains.skia.Paint().apply { shader = skiaShader }
                    native.drawRect(org.jetbrains.skia.Rect.makeXYWH(0f, 0f, size.width, size.height), paint)
                }.onFailure {
                    drawRect(Color.White.copy(alpha = 0.035f))
                }
            } else {
                drawRect(Color.White.copy(alpha = 0.035f))
            }
        }
    }
    .border(1.dp, Color.White.copy(alpha = 0.25f), shape)
