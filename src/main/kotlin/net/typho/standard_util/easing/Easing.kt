package net.typho.standard_util.easing

import kotlin.math.*

/**
 * [Source](https://easings.net)
 */
enum class Easing(
    @JvmField
    val func: (time: Float) -> Float
) {
    LINEAR({ it }),

    IN_SINE({ 1 - cos((it * PI.toFloat()) / 2) }),
    OUT_SINE({ sin((it * PI.toFloat()) / 2) }),
    IN_OUT_SINE({ -(cos(it * PI.toFloat()) - 1) / 2 }),

    IN_QUAD({ it * it }),
    OUT_QUAD({
        val v = 1 - it
        1 - v * v
    }),
    IN_OUT_QUAD({
        if (it < 0.5) {
            2 * it * it
        } else {
            val v = -it * 2 + 2
            1 - v * v / 2
        }
    }),

    IN_CUBIC({ it * it * it }),
    OUT_CUBIC({
        val v = 1 - it
        1 - v * v * v
    }),
    IN_OUT_CUBIC({
        if (it < 0.5) {
            4 * it * it * it
        } else {
            val v = -it * 2 + 2
            1 - v * v * v / 2
        }
    }),

    IN_QUART({ it * it * it * it }),
    OUT_QUART({
        val v = 1 - it
        1 - v * v * v * v
    }),
    IN_OUT_QUART({
        if (it < 0.5) {
            8 * it * it * it * it
        } else {
            val v = -it * 2 + 2
            1 - v * v * v * v / 2
        }
    }),

    IN_QUINT({ it * it * it * it * it }),
    OUT_QUINT({
        val v = 1 - it
        1 - v * v * v * v * v
    }),
    IN_OUT_QUINT({
        if (it < 0.5) {
            16 * it * it * it * it * it
        } else {
            val v = -it * 2 + 2
            1 - v * v * v * v * v / 2
        }
    }),

    IN_EXPO({
        if (it == 0f) {
            0f
        } else {
            2f.pow(10 * it - 10)
        }
    }),
    OUT_EXPO({
        if (it == 1f) {
            1f
        } else {
            1 - 2f.pow(-10 * it)
        }
    }),
    IN_OUT_EXPO({
        when (it) {
            0f -> 0f
            1f -> 1f
            else -> if (it < 0.5) {
                2f.pow(20 * it - 10) / 2
            } else {
                (2 - 2f.pow(-20 * it + 10)) / 2
            }
        }
    }),

    IN_CIRC({ 1 - sqrt(1 - it * it) }),
    OUT_CIRC({
        val v = it - 1
        sqrt(1 - v * v)
    }),
    IN_OUT_CIRC({
        if (it < 0.5) {
            val v = it * 2
            (1 - sqrt(1 - v * v)) / 2
        } else {
            val v = -it * 2 + 2
            (sqrt(1 - v * v) + 1) / 2
        }
    }),

    IN_BACK({ 2.70158f * it * it * it - 1.70158f * it * it }),
    OUT_BACK({
        val v = 1 - it
        1 - 2.70158f * v * v * v + 1.70158f * v * v
    }),
    IN_OUT_BACK({
        if (it < 0.5) {
            4 * it * it * (3.5949094f * 2 * it - 2.5949094f) / 2
        } else {
            ((4 * it * it - 8 * it + 4) * (3.5949094f * (it * 2 - 2) + 2.5949094f) + 2) / 2
        }
    }),

    IN_ELASTIC({
        when (it) {
            0f -> 0f
            1f -> 1f
            else -> -(2f.pow(10 * it - 10)) * sin((it * 10 - 10.75f) * (2 * PI.toFloat()) / 3)
        }
    }),
    OUT_ELASTIC({
        when (it) {
            0f -> 0f
            1f -> 1f
            else -> -(2f.pow(-10 * it)) * sin((it * 10 - 10.75f) * (2 * PI.toFloat()) / 3) + 1
        }
    }),
    IN_OUT_ELASTIC({
        when (it) {
            0f -> 0f
            1f -> 1f
            else -> if (it < 0.5) {
                -(2f.pow(20 * it - 10) * sin((20 * it - 11.125f) * (2 * PI.toFloat()) / 4.5f)) / 2
            } else {
                (2f.pow(-20 * it + 10) * sin((20 * it - 11.125f) * (2 * PI.toFloat()) / 4.5f)) / 2 + 1
            }
        }
    }),

    IN_BOUNCE({
        val n1 = 7.5625f
        val d1 = 2.75f

        val it = 1 - it
        1 - when {
            it < 1 / d1 -> n1 * it * it
            it < 2 / d1 -> {
                val v = it - 1.5f / d1
                n1 * v * v + 0.75f
            }
            it < 2.5f / d1 -> {
                val v = it - 2.25f / d1
                n1 * v * v + 0.9375f
            }
            else -> {
                val v = it - 2.625f / d1
                n1 * v * v + 0.984375f
            }
        }
    }),
    OUT_BOUNCE({
        val n1 = 7.5625f
        val d1 = 2.75f

        when {
            it < 1 / d1 -> n1 * it * it
            it < 2 / d1 -> {
                val v = it - 1.5f / d1
                n1 * v * v + 0.75f
            }
            it < 2.5f / d1 -> {
                val v = it - 2.25f / d1
                n1 * v * v + 0.9375f
            }
            else -> {
                val v = it - 2.625f / d1
                n1 * v * v + 0.984375f
            }
        }
    }),
    IN_OUT_BOUNCE({
        val n1 = 7.5625f
        val d1 = 2.75f

        if (it < 0.5) {
            val it = 1 - 2 * it
            (1 - when {
                it < 1 / d1 -> n1 * it * it
                it < 2 / d1 -> {
                    val v = it - 1.5f / d1
                    n1 * v * v + 0.75f
                }
                it < 2.5f / d1 -> {
                    val v = it - 2.25f / d1
                    n1 * v * v + 0.9375f
                }
                else -> {
                    val v = it - 2.625f / d1
                    n1 * v * v + 0.984375f
                }
            }) / 2
        } else {
            val it = 2 * it - 1
            (1 + when {
                it < 1 / d1 -> n1 * it * it
                it < 2 / d1 -> {
                    val v = it - 1.5f / d1
                    n1 * v * v + 0.75f
                }
                it < 2.5f / d1 -> {
                    val v = it - 2.25f / d1
                    n1 * v * v + 0.9375f
                }
                else -> {
                    val v = it - 2.625f / d1
                    n1 * v * v + 0.984375f
                }
            }) / 2
        }
    }),
}