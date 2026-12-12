package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AudioControlButton
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.InteractiveGiftBox
import com.example.ui.theme.CelebrationPalette

@Composable
fun BirthdayScreen(
    uiState: BirthdayUiState,
    onBoxTapped: () -> Unit,
    onMoreConfetti: () -> Unit,
    onReplay: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgTop = MaterialTheme.colorScheme.background
    val bgGlowWarm = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    val bgGlowRose = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgTop)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(bgTop, bgGlowWarm.copy(alpha = 0.35f), bgTop),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(bgGlowRose, bgTop.copy(alpha = 0f)),
                        center = Offset(size.width * 0.18f, size.height * 0.22f),
                        radius = size.minDimension * 0.65f,
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.18f, size.height * 0.22f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(bgGlowWarm, bgTop.copy(alpha = 0f)),
                        center = Offset(size.width * 0.85f, size.height * 0.72f),
                        radius = size.minDimension * 0.7f,
                    ),
                    radius = size.minDimension * 0.7f,
                    center = Offset(size.width * 0.85f, size.height * 0.72f),
                )
            },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            // Top bar with cute audio control pill
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                AudioControlButton(
                    isPlaying = uiState.isMusicPlaying,
                    onToggle = onToggleMusic,
                )
            }

            // Main interactive stage
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                val compactHeight = maxHeight < 520.dp
                val boxSize = when {
                    uiState.stage == GiftStage.REVEALED && compactHeight -> 124.dp
                    uiState.stage == GiftStage.REVEALED -> 156.dp
                    compactHeight -> 185.dp
                    else -> 230.dp
                }
                val animatedBoxSize by animateDpAsState(
                    targetValue = boxSize,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "stage_box_size",
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    // Closed / Opening prompt header
                    AnimatedVisibility(
                        visible = uiState.stage != GiftStage.REVEALED,
                        enter = fadeIn(tween(240)),
                        exit = fadeOut(tween(200)),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.tap_to_open_title),
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            TapHintPill(isOpening = uiState.stage == GiftStage.OPENING)
                        }
                    }

                    // Revealed Happy Birthday celebration card
                    AnimatedVisibility(
                        visible = uiState.stage == GiftStage.REVEALED,
                        enter = scaleIn(
                            initialScale = 0.72f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow,
                            ),
                        ) + slideInVertically(
                            initialOffsetY = { it / 3 },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow,
                            ),
                        ) + fadeIn(tween(300)),
                        exit = fadeOut(tween(180)),
                    ) {
                        BirthdayRevealCard(
                            onMoreConfetti = onMoreConfetti,
                            onReplay = onReplay,
                            compact = compactHeight,
                        )
                    }

                    Spacer(modifier = Modifier.height(if (uiState.stage == GiftStage.REVEALED) 8.dp else 4.dp))

                    InteractiveGiftBox(
                        stage = uiState.stage,
                        onBoxTapped = onBoxTapped,
                        boxSize = animatedBoxSize,
                    )
                }
            }
        }

        // Upward-floating confetti layer across full screen
        ConfettiOverlay(
            burstId = uiState.confettiBurstId,
            originYFraction = if (uiState.stage == GiftStage.REVEALED) 0.72f else 0.56f,
        )
    }
}

@Composable
private fun TapHintPill(isOpening: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "tap_hint_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hint_scale",
    )

    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f),
        ),
        modifier = Modifier.scale(if (isOpening) 1f else pulse),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = if (isOpening) Icons.Rounded.AutoAwesome else Icons.Rounded.TouchApp,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = if (isOpening) {
                    stringResource(R.string.opening_surprise)
                } else {
                    stringResource(R.string.tap_to_open_hint)
                },
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun BirthdayRevealCard(
    onMoreConfetti: () -> Unit,
    onReplay: () -> Unit,
    compact: Boolean,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 4.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(
                horizontal = 24.dp,
                vertical = if (compact) 16.dp else 24.dp,
            ),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (compact) 92.dp else 124.dp)
                    .clip(CircleShape)
                    .background(CelebrationPalette.BoxInnerGlow.copy(alpha = 0.35f))
                    .padding(6.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_birthday_cake_1797115514381),
                    contentDescription = stringResource(R.string.cd_birthday_cake),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }

            Spacer(modifier = Modifier.height(if (compact) 10.dp else 16.dp))

            Text(
                text = stringResource(R.string.happy_birthday_headline),
                style = if (compact) {
                    MaterialTheme.typography.displayMedium
                } else {
                    MaterialTheme.typography.displayLarge
                },
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("happy_birthday_text"),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.happy_birthday_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(0.92f),
            )

            Spacer(modifier = Modifier.height(if (compact) 14.dp else 20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                FilledTonalButton(
                    onClick = onMoreConfetti,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("more_confetti_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Celebration,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text(
                        text = stringResource(R.string.action_more_confetti),
                        maxLines = 1,
                    )
                }

                OutlinedButton(
                    onClick = onReplay,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("replay_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text(
                        text = stringResource(R.string.action_open_again),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
