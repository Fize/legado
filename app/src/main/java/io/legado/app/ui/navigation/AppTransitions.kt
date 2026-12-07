package io.legado.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene

/*
 * Page transitions without alpha. Navigation3's default is a 700ms cross-fade; while both pages are
 * half transparent the window background shows through and the two layouts overlap, which reads as
 * a flash on every back navigation. Pages here stay opaque: a new page slides over the old one, and
 * popping slides the top page away to reveal the previous page underneath.
 */

/** NavEntry metadata flag for bottom-tab roots; switching between them is instant, not a slide. */
internal const val TOP_LEVEL_ENTRY = "legado.topLevelEntry"

private const val DURATION_MS = 300

private typealias AppTransitionScope = AnimatedContentTransitionScope<Scene<NavKey>>

private val Scene<NavKey>.isTopLevel get() = entries.lastOrNull()?.metadata?.get(TOP_LEVEL_ENTRY) == true
private fun AppTransitionScope.isTabSwitch() = initialState.isTopLevel && targetState.isTopLevel
private val tabSwitch = ContentTransform(EnterTransition.None, ExitTransition.None)

internal fun AppTransitionScope.pushTransition(): ContentTransform {
    if (isTabSwitch()) return tabSwitch
    val spec = tween<IntOffset>(DURATION_MS, easing = FastOutSlowInEasing)
    return slideInHorizontally(spec) { it } togetherWith slideOutHorizontally(spec) { -it / 4 }
}

internal fun AppTransitionScope.popTransition(predictive: Boolean = false): ContentTransform {
    if (isTabSwitch()) return tabSwitch
    // A predictive back gesture seeks this transition with the finger, so keep it linear.
    val spec = tween<IntOffset>(DURATION_MS, easing = if (predictive) LinearEasing else FastOutSlowInEasing)
    return ContentTransform(
        targetContentEnter = slideInHorizontally(spec) { -it / 4 },
        initialContentExit = slideOutHorizontally(spec) { it },
        // The page being popped stays above the page it reveals.
        targetContentZIndex = -1f,
    )
}
