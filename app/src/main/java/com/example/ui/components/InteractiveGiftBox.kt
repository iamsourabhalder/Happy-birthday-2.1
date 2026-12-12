package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.GiftStage
import com.example.ui.theme.CelebrationPalette
import kotlinx.coroutines.launch

@Composable
fun InteractiveGiftBox(
    stage: GiftStage,
    onBoxTapped: () -> Unit,
    boxSize: Dp = 230.dp,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    val infiniteTransition = rememberInfiniteTransition(label = "gift_idle")
    val idleBob by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "idle_bob",
    )

    val idleWiggle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3200
                0f at 0
                0f at 2100
                -3.5f at 2250
                4f at 2420
                -3f at 2580
                2f at 2720
                0f at 2900
                0f at 3200
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "idle_wiggle",
    )

    // Bounce squash-and-stretch when opening
    val boxScaleX = remember { Animatable(1f) }
    val boxScaleY = remember { Animatable(1f) }

    val isOpen = stage != GiftStage.CLOSED

    LaunchedEffect(stage) {
        if (stage == GiftStage.OPENING) {
            launch {
                boxScaleX.snapTo(1.14f)
                boxScaleX.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            launch {
                boxScaleY.snapTo(0.84f)
                boxScaleY.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        } else if (stage == GiftStage.CLOSED) {
            boxScaleX.snapTo(1f)
            boxScaleY.snapTo(1f)
        }
    }

    val lidLiftFraction by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "lid_lift",
    )

    val innerGlowAlpha by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "inner_glow",
    )

    val closedCd = stringResource(R.string.cd_gift_box_closed)
    val openedCd = stringResource(R.string.cd_gift_box_opened)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(width = boxSize * 1.25f, height = boxSize * 1.35f)
            .minimumInteractiveComponentSize()
            .testTag("gift_box")
            .semantics {
                role = Role.Button
                contentDescription = if (isOpen) openedCd else closedCd
            }
            .clickable(
                enabled = stage == GiftStage.CLOSED,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = boxSize * 0.65f),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onBoxTapped()
                },
            ),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val bob = if (isOpen) 0f else idleBob
                    val rot = if (isOpen) 0f else idleWiggle
                    translationY = bob
                    rotationZ = rot
                    scaleX = boxScaleX.value
                    scaleY = boxScaleY.value
                },
        ) {
            val w = size.width
            val h = size.height
            val boxW = w * 0.64f
            val boxH = h * 0.36f
            val boxLeft = (w - boxW) / 2f
            val boxTop = h * 0.50f
            val corner = boxW * 0.09f

            // Soft ground shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.11f),
                topLeft = Offset(boxLeft + boxW * 0.06f, boxTop + boxH - boxH * 0.04f),
                size = Size(boxW * 0.88f, boxH * 0.22f),
            )

            // Warm golden burst light coming out of the open box
            if (innerGlowAlpha > 0.01f) {
                val glowCenter = Offset(w / 2f, boxTop + boxH * 0.05f)
                val glowRadius = boxW * 0.95f * (0.6f + 0.4f * lidLiftFraction.coerceAtLeast(0f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CelebrationPalette.BoxInnerGlow.copy(alpha = 0.85f * innerGlowAlpha),
                            CelebrationPalette.RibbonGoldLight.copy(alpha = 0.35f * innerGlowAlpha),
                            Color.Transparent,
                        ),
                        center = glowCenter,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = glowCenter,
                )
            }

            // Box inner dark cavity rim visible when lid lifts
            if (lidLiftFraction > 0.02f) {
                drawRoundRect(
                    color = CelebrationPalette.BoxInnerShadow,
                    topLeft = Offset(boxLeft + boxW * 0.04f, boxTop - boxH * 0.06f),
                    size = Size(boxW * 0.92f, boxH * 0.20f),
                    cornerRadius = CornerRadius(corner * 0.8f, corner * 0.8f),
                )
            }

            // Gift box base body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        CelebrationPalette.BoxCoralLight,
                        CelebrationPalette.BoxCoralMid,
                        CelebrationPalette.BoxCoralDark,
                    ),
                    startY = boxTop,
                    endY = boxTop + boxH,
                ),
                topLeft = Offset(boxLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(corner, corner),
            )

            // Subtle shadow right below the closed lid
            val rimAlpha = (1f - lidLiftFraction).coerceIn(0f, 1f)
            if (rimAlpha > 0.01f) {
                drawRect(
                    color = Color.Black.copy(alpha = 0.14f * rimAlpha),
                    topLeft = Offset(boxLeft, boxTop),
                    size = Size(boxW, boxH * 0.10f),
                )
            }

            // Vertical gold satin ribbon on base
            val ribbonW = boxW * 0.18f
            val ribbonLeft = (w - ribbonW) / 2f
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        CelebrationPalette.RibbonGoldDark,
                        CelebrationPalette.RibbonGoldLight,
                        CelebrationPalette.RibbonGoldMid,
                        CelebrationPalette.RibbonGoldDark,
                    ),
                    startX = ribbonLeft,
                    endX = ribbonLeft + ribbonW,
                ),
                topLeft = Offset(ribbonLeft, boxTop),
                size = Size(ribbonW, boxH),
            )

            // Animated Lid + Bow assembly
            val lidOffsetY = -h * 0.25f * lidLiftFraction
            val lidOffsetX = w * 0.09f * lidLiftFraction
            val lidRot = -22f * lidLiftFraction
            val lidW = boxW * 1.09f
            val lidH = boxH * 0.29f
            val lidLeft = (w - lidW) / 2f + lidOffsetX
            val lidTop = boxTop - lidH * 0.58f + lidOffsetY
            val lidPivot = Offset(lidLeft + lidW * 0.72f, lidTop + lidH * 0.5f)

            rotate(degrees = lidRot, pivot = lidPivot) {
                drawGiftLidAndBow(
                    lidLeft = lidLeft,
                    lidTop = lidTop,
                    lidW = lidW,
                    lidH = lidH,
                    ribbonW = ribbonW,
                    corner = corner,
                )
            }
        }
    }
}

private fun DrawScope.drawGiftLidAndBow(
    lidLeft: Float,
    lidTop: Float,
    lidW: Float,
    lidH: Float,
    ribbonW: Float,
    corner: Float,
) {
    // Lid shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.12f),
        topLeft = Offset(lidLeft, lidTop + lidH * 0.12f),
        size = Size(lidW, lidH),
        cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f),
    )

    // Lid body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                CelebrationPalette.BoxLidHighlight,
                CelebrationPalette.BoxCoralLight,
                CelebrationPalette.BoxCoralMid,
            ),
            startY = lidTop,
            endY = lidTop + lidH,
        ),
        topLeft = Offset(lidLeft, lidTop),
        size = Size(lidW, lidH),
        cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f),
    )

    // Center ribbon band across the lid
    val lidRibbonLeft = lidLeft + (lidW - ribbonW) / 2f
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                CelebrationPalette.RibbonGoldDark,
                CelebrationPalette.RibbonGoldLight,
                CelebrationPalette.RibbonGoldMid,
                CelebrationPalette.RibbonGoldDark,
            ),
            startX = lidRibbonLeft,
            endX = lidRibbonLeft + ribbonW,
        ),
        topLeft = Offset(lidRibbonLeft, lidTop),
        size = Size(ribbonW, lidH),
    )

    // Sculpted bow on top of the lid
    val bowCenterX = lidLeft + lidW / 2f
    val bowBaseY = lidTop
    val loopW = lidW * 0.25f
    val loopH = lidH * 1.45f

    // Left ribbon loop
    val leftLoop = Path().apply {
        moveTo(bowCenterX, bowBaseY)
        cubicTo(
            bowCenterX - loopW * 0.55f,
            bowBaseY - loopH * 1.15f,
            bowCenterX - loopW * 1.35f,
            bowBaseY - loopH * 0.45f,
            bowCenterX - loopW * 0.18f,
            bowBaseY,
        )
        close()
    }
    drawPath(
        path = leftLoop,
        brush = Brush.linearGradient(
            colors = listOf(
                CelebrationPalette.RibbonGoldLight,
                CelebrationPalette.RibbonGoldMid,
            ),
        ),
    )
    drawPath(
        path = leftLoop,
        color = CelebrationPalette.RibbonGoldDark.copy(alpha = 0.45f),
        style = Stroke(width = 2.5f, cap = StrokeCap.Round),
    )

    // Right ribbon loop
    val rightLoop = Path().apply {
        moveTo(bowCenterX, bowBaseY)
        cubicTo(
            bowCenterX + loopW * 0.55f,
            bowBaseY - loopH * 1.15f,
            bowCenterX + loopW * 1.35f,
            bowBaseY - loopH * 0.45f,
            bowCenterX + loopW * 0.18f,
            bowBaseY,
        )
        close()
    }
    drawPath(
        path = rightLoop,
        brush = Brush.linearGradient(
            colors = listOf(
                CelebrationPalette.RibbonGoldLight,
                CelebrationPalette.RibbonGoldMid,
            ),
        ),
    )
    drawPath(
        path = rightLoop,
        color = CelebrationPalette.RibbonGoldDark.copy(alpha = 0.45f),
        style = Stroke(width = 2.5f, cap = StrokeCap.Round),
    )

    // Center knot
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                CelebrationPalette.RibbonGoldLight,
                CelebrationPalette.RibbonGoldDark,
            ),
            startY = bowBaseY - loopH * 0.34f,
            endY = bowBaseY + loopH * 0.1f,
        ),
        topLeft = Offset(bowCenterX - ribbonW * 0.45f, bowBaseY - loopH * 0.34f),
        size = Size(ribbonW * 0.9f, loopH * 0.44f),
        cornerRadius = CornerRadius(ribbonW * 0.35f, ribbonW * 0.35f),
    )
}
