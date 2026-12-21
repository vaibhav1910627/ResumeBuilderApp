package com.example.myresumeapp.components

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.example.myresumeapp.core.theme.MyResumeAppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Global CompositionLocals so any screen can access the drawer state automatically
val LocalDrawerState = compositionLocalOf<DrawerState?> { null }
val LocalCoroutineScope = compositionLocalOf<CoroutineScope?> { null }

val LocalAtsScore = compositionLocalOf<Int?> { null }
val LocalOnAtsClick = compositionLocalOf<(() -> Unit)?> { null }
val LocalStepProgress = compositionLocalOf<Float?> { null }

val LocalOnStepSelected = compositionLocalOf<((Int) -> Unit)?> { null }
val LocalCurrentStepIndex = compositionLocalOf<Int?> { null }

val LocalIsSynced = compositionLocalOf<Boolean> { true }

val LocalUse3DCarousel = compositionLocalOf<Boolean> { true }

@Composable
fun StepProgressLine(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "stepProgress"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val totalWith = this.maxWidth
        val stopperX = (totalWith * animatedProgress)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
        )
        Box(
            modifier = Modifier
                .width(stopperX)
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )

        // 3. Vertical Stopper Pin
        Box(
            modifier = Modifier
                .offset(x = (stopperX - 3.dp).coerceAtLeast(0.dp))
                .width(6.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
fun SpringStepVolumeBar(
    currentStep: Int,
    totalSteps: Int = 12,
    onStepsSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val targetFraction = currentStep.toFloat() / (totalSteps - 1).coerceAtLeast(1)
    val animatableFraction = remember { Animatable(targetFraction) }
    var isDragging by remember { mutableStateOf((false)) }

    LaunchedEffect(currentStep) {
        if (!isDragging)
            animatableFraction.animateTo(
                targetValue = targetFraction,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val totalWidthPx = with(density) { this@BoxWithConstraints.maxWidth.toPx() }
        val stepWidthPx = totalWidthPx / (totalSteps - 1).coerceAtLeast(1)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(CircleShape)
                .background(Color.DarkGray.copy(alpha = 0.35f))
        )
        //active volume fill
        val fillWidth = this@BoxWithConstraints.maxWidth
        Box(
            modifier = Modifier
                .width(fillWidth)
                .height(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        //step dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until totalSteps) {
                val isReached = i <= currentStep
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (isReached) Color.Black.copy(alpha = 0.6f) else Color.White.copy(
                                alpha = 0.8f
                            )
                        )
                )
            }
        }
        //vetical stopper thumb
//        val thumbX = (this@BoxWithConstraints.maxWidth * animatableFraction.value) - 6.dp
        val thumbWidth = 40.dp
        val dotSize = 7.dp
        val thumbX =
            (this@BoxWithConstraints.maxWidth * animatableFraction.value) - (thumbWidth / 2) + (dotSize / 2)

        Box(
            modifier = Modifier
                .offset(x = thumbX.coerceAtLeast(0.dp))
                .graphicsLayer {
                    scaleX = if (isDragging) 1.06f else 1f
                    scaleY = if (isDragging) 1.06f else 1f

                }
                .width(thumbWidth)
                .height(80.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White)
                .border(1.dp, Color.Black.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                .shadow(if (isDragging) 6.dp else 2.dp)
                .pointerInput(totalSteps, currentStep) {
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = {
                            isDragging = false
                            val currentPx = animatableFraction.value * totalWidthPx

                            val nearestStep =
                                (currentPx / stepWidthPx).roundToInt().coerceIn(0, totalSteps - 1)

                            scope.launch {
                                val snapFraction = nearestStep.toFloat() / (totalSteps - 1)
                                animatableFraction.animateTo(
                                    targetValue = snapFraction,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                                if (nearestStep != currentStep) {
                                    onStepsSelected(nearestStep)
                                }
                            }
                        },
                        onDragCancel = { isDragging = false },
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val deltaFraction = dragAmount / totalWidthPx
                                val newFraction =
                                    (animatableFraction.value + deltaFraction).coerceIn(0f, 1f)
                                animatableFraction.snapTo(newFraction)
                            }
                        }
                    )
                }
        )

    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeTopAppBar(
    title: String,
    onBack: (() -> Unit)? = null,
    onPreviewClick: (() -> Unit)? = null,
    onClearClick: (() -> Unit)? = null,
    atsScore: Int? = null,
    onAtsClick: (() -> Unit)? = null
) {
    val drawerState = LocalDrawerState.current
    val scope = LocalCoroutineScope.current


    val LocalOnPreviewClick = compositionLocalOf<(() -> Unit)?> {null}
    val LocalOnClearClick = compositionLocalOf<(() -> Unit)?> {null}

    val currentOnPreviewClick = onPreviewClick ?: LocalOnPreviewClick.current
    val currentOnClearClick = onClearClick ?: LocalOnClearClick.current

    val currentAtsScore = atsScore ?: LocalAtsScore.current
    val currentOnAtsClick = onAtsClick ?: LocalOnAtsClick.current
    val currentProgress = LocalStepProgress.current
    val currentStepIndex = LocalCurrentStepIndex.current
    val onStepsSelected = LocalOnStepSelected.current
    val use3DCarousel = LocalUse3DCarousel.current

//    val LocalUse3DCarousel = compositionLocalOf<Boolean> { true }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    ) {
        CenterAlignedTopAppBar(title = {
            if(currentStepIndex != null && onStepsSelected != null && use3DCarousel) {
            CylindricalNavCarousel(
                currentIndex = currentStepIndex,
                onSectionSelected = onStepsSelected,
                onMenuClick = {
                    if (drawerState != null && scope != null) {
                        scope.launch { drawerState.open() }
                    }
                },
                onPreviewClick = {
                    currentOnPreviewClick?.invoke()
                },
                onClearClick = {
                    currentOnClearClick?.invoke()
                }
            )
    } else {

                    Text(title)
                }
    },

            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            navigationIcon = {

                if (!use3DCarousel || currentStepIndex == null) {
                    if (drawerState != null && scope != null) {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Navigation Drawer"
                            )
                        }
                    }
                }
            },
            actions = {

                val isSynced = LocalIsSynced.current
                val syncColor = if (isSynced) Color(0xFF10B981) else Color(0xFFF59E0B)
                val syncText = if (isSynced) "Synced" else "Pending"

                Surface(
//                    color = syncColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(end = 8.dp)

                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(syncColor)
                        )
//                        Text(
//                            syncText,
//                            style = MaterialTheme.typography.labelSmall,
////                            color = syncColor,
//                            fontWeight = FontWeight.Bold
//                        )
                    }
                }

                if (currentAtsScore != null && currentOnAtsClick != null) {
                    AssistChip(
                        onClick = currentOnAtsClick,
                        label = {
                            Text("ATS ${currentAtsScore}%", fontWeight = FontWeight.Bold)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = "ATS Score",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                if (!use3DCarousel || currentStepIndex == null) {
                    if (onClearClick != null) {
                        IconButton(onClick = onClearClick) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = "Clear Section Data",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (onPreviewClick != null) {
                        IconButton(onClick = onPreviewClick) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Live Preview"
                            )
                        }
                    }
                }
            }
        )
        if (!use3DCarousel && currentStepIndex != null && onStepsSelected != null) {
//
            if (use3DCarousel) {

                    SpringStepVolumeBar(
                        currentStep = currentStepIndex,
                        totalSteps = 12,
                        onStepsSelected = onStepsSelected
                    )
                }
            }
        }

        }

//            Spacer(modifier = Modifier.height(2.dp))
//            StepProgressLine(progress = currentProgress)

@Preview(showBackground = true)
@Composable
fun ResumeTopAppBarPreview() {
    MyResumeAppTheme {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        // 👈 Provide composition locals so drawer icon, ATS score, and steps render in preview
        CompositionLocalProvider(
            LocalDrawerState provides drawerState,
            LocalCoroutineScope provides scope,
            LocalAtsScore provides 90,
            LocalCurrentStepIndex provides 0,
            LocalStepProgress provides 0.25f
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                ResumeTopAppBar(
                    "Personal Details",
                    onBack = {},
                    onPreviewClick = {},
                    atsScore = 90
                )
            }
        }
    }
}