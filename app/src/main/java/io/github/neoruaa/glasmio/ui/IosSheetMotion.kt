package io.github.neoruaa.glasmio.ui
import kotlin.math.*
internal object IosSheetMotion {
    const val RubberBandCoefficient = 0.55f
    fun rubberBand(excess: Float, extent: Float): Float = when {
        excess == 0f || extent <= 0f -> 0f
        else -> sign(excess) * extent *
            (1f - 1f / (abs(excess) / extent * RubberBandCoefficient + 1f))
    }
}
