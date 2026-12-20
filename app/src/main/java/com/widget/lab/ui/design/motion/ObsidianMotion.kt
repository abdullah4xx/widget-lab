package com.widget.lab.ui.design.motion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.IntOffset

/**
 * Unified Obsidian Creative Studio motion timing and easing tokens.
 * Tactile, crisp, zero excessive bounce or idle distraction.
 */
@Immutable
object ObsidianMotion {
    const val BUTTON_PRESS_MS = 120
    const val SMALL_STATE_MS = 175
    const val EXPAND_COLLAPSE_MS = 240
    const val SCREEN_TRANSITION_MS = 280
    const val DIALOG_MS = 220
    const val SUCCESS_FEEDBACK_MS = 320

    const val PRESSED_SCALE = 0.97f

    val StandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

    fun <T> pressSpec(): FiniteAnimationSpec<T> = tween(
        durationMillis = BUTTON_PRESS_MS,
        easing = StandardEasing,
    )

    fun <T> stateSpec(): FiniteAnimationSpec<T> = tween(
        durationMillis = SMALL_STATE_MS,
        easing = StandardEasing,
    )

    fun <T> expandSpec(): FiniteAnimationSpec<T> = tween(
        durationMillis = EXPAND_COLLAPSE_MS,
        easing = EmphasizedDecelerate,
    )

    fun screenTransition(): ContentTransform =
        (fadeIn(tween(SCREEN_TRANSITION_MS, easing = EmphasizedDecelerate)) +
            slideInVertically(tween<IntOffset>(SCREEN_TRANSITION_MS, easing = EmphasizedDecelerate)) { it / 28 })
            .togetherWith(fadeOut(tween(SMALL_STATE_MS, easing = StandardEasing)))
}
