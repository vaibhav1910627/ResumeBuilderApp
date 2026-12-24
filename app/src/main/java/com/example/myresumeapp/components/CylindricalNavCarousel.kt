package com.example.myresumeapp.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs

val editorSections = listOf(
    "Personal",
    "Objective",
    "Skills",
    "Education10",
    "Education12",
    "Graduation",
    "Experience",
    "Projects",
    "Achievements",
    "Certificates",
    "Languages",
    "Custom Section",
    "Preview and Export"
)

@Composable
fun CylindricalNavCarousel(
    currentIndex: Int,
    onSectionSelected: (Int) -> Unit,
    onMenuClick: () -> Unit = {},
    onPreviewClick: () -> Unit = {},
    onClearClick: () -> Unit = {},
    onAutofillClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {


    val safeIndex = currentIndex.coerceIn(0, editorSections.size - 1)
    var displayedIndex by remember { mutableIntStateOf(safeIndex) }
    val transition = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val titleStyle = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold
    )

    val chromeWidth = (3 * 36).dp + 176.dp

    val sectionWidths = remember(editorSections) {
        editorSections.map { title ->
            val textWidthPx = textMeasurer.measure(title, titleStyle).size.width
            with(density) { textWidthPx.toDp() } + chromeWidth
        }
    }

    val settleSpring = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = Spring.StiffnessLow
    )

    LaunchedEffect(safeIndex) {
        if (safeIndex != displayedIndex) {
            val direction = if (safeIndex > displayedIndex) 1f else -1f
            transition.snapTo(0f)
            transition.animateTo(direction, settleSpring)
            displayedIndex = safeIndex
            transition.snapTo(0f)
        }
    }

    val progress = transition.value
    val targetIndex = when {
        progress > 0f -> (displayedIndex + 1).coerceAtMost(editorSections.lastIndex)
        progress < 0f -> (displayedIndex - 1).coerceAtLeast(0)
        else -> displayedIndex
    }

    val interpolatedPillWidth = lerp(
        start = sectionWidths[displayedIndex],
        stop = sectionWidths[targetIndex],
        fraction = abs(progress).coerceIn(0f, 1f)
    )

    val reelHeightPx = with(density) { 40.dp.toPx() }
    val dragThresholdPx = with(density) { 36.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp),
        contentAlignment = Alignment.Center
    ) {
//        val maxAllowedWidth = (maxWidth - 24.dp).coerceAtLeast(180.dp)
//        val clampedPillWidth = interpolatedPillWidth.coerceAtMost(maxAllowedWidth)

        Surface(
            shape = RoundedCornerShape(56.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
//            border = BorderStroke(
//                width = 1.dp,
//                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
//            ),
            shadowElevation = 8.dp,
            tonalElevation = 3.dp,
            modifier = Modifier
                .padding(vertical = 4.dp)
                .width(interpolatedPillWidth)
                .clip(RoundedCornerShape(56.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick =  onAutofillClick ,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Autofill Sample Data",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open Navigation Drawer",
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .pointerInput(displayedIndex) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    scope.launch {
                                        val p = transition.value
                                        when {
                                            p > 0.28f && displayedIndex < editorSections.lastIndex -> {
                                                val next = displayedIndex + 1
                                                transition.animateTo(1f, settleSpring)
                                                displayedIndex = next
                                                transition.snapTo(0f)
                                                onSectionSelected(next)
                                            }

                                            p < -0.28f && displayedIndex > 0 -> {
                                                val prev = displayedIndex - 1
                                                transition.animateTo(-1f, settleSpring)
                                                displayedIndex = prev
                                                transition.snapTo(0f)
                                                onSectionSelected(prev)
                                            }

                                            else -> {
                                                transition.animateTo(0f, settleSpring)
                                            }
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        transition.animateTo(0f, settleSpring)
                                    }
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        val delta = -dragAmount / (dragThresholdPx * 2.2f)
                                        val minBound = if (displayedIndex > 0) -1f else -0.2f
                                        val maxBound =
                                            if (displayedIndex < editorSections.lastIndex) 1f else 0.2f
                                        transition.snapTo(
                                            (transition.value + delta).coerceIn(
                                                minBound,
                                                maxBound
                                            )
                                        )
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val absP = abs(progress).coerceIn(0f, 1f)

                    Text(
                        text = editorSections[displayedIndex],
                        style = titleStyle,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer {
                            translationY = -progress * (reelHeightPx * 0.65f)
                            alpha = 1f - (absP * 0.85f)
                            val s = 1f - (absP * 0.16f)
                            scaleX = s
                            scaleY = s
                        }
                    )

                    if (targetIndex != displayedIndex && absP > 0.001f) {
                        val incomingSign = if (progress > 0f) 1f else -1f
                        Text(
                            text = editorSections[targetIndex],
                            style = titleStyle,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer {
                                translationY = (incomingSign - progress) * (reelHeightPx * 0.65f)
                                alpha = (absP * 1.15f).coerceIn(0f, 1f)
                                val s = 0.84f + (absP * 0.16f)
                                scaleX = s
                                scaleY = s
                            }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onClearClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = "Clear Section Data",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onPreviewClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = "Live Preview",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}