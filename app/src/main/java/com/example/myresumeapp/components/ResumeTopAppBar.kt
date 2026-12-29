package com.example.myresumeapp.components

import android.annotation.SuppressLint
import android.view.RoundedCorner
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import com.example.myresumeapp.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ControlPointDuplicate
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.layout.ContentScale
import com.example.myresumeapp.core.theme.MyResumeAppTheme
import com.example.myresumeapp.feature.viewmodel.ResumeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalFocusManager
import com.example.myresumeapp.data.model.formatRelativeTime

// any screen can access the drawer state automatically
val LocalDrawerState = compositionLocalOf<DrawerState?> { null }
val LocalCoroutineScope = compositionLocalOf<CoroutineScope?> { null }

val LocalAtsScore = compositionLocalOf<Int?> { null }
val LocalOnAtsClick = compositionLocalOf<(() -> Unit)?> { null }
val LocalStepProgress = compositionLocalOf<Float?> { null }

val LocalOnStepSelected = compositionLocalOf<((Int) -> Unit)?> { null }
val LocalCurrentStepIndex = compositionLocalOf<Int?> { null }

val LocalIsSynced = compositionLocalOf<Boolean> { true }

val LocalUse3DCarousel = compositionLocalOf<Boolean> { true }

val LocalProfiles = compositionLocalOf<List<Triple<String, String, Long>>> { emptyList() }
val LocalCurrentProfileId = compositionLocalOf<String?> { null }
val LocalOnSwitchProfile = compositionLocalOf<((String) -> Unit)?> { null }
val LocalOnCreateProfile = compositionLocalOf<((String) -> Unit)?> { null }
val LocalOnDeleteProfile = compositionLocalOf<((String) -> Unit)?> { null }
val LocalOnSettingsClick = compositionLocalOf<(() -> Unit)?> { null }
val LocalOnSignOutClick = compositionLocalOf<(() -> Unit)?> { null }

val LocalResumeViewModel = compositionLocalOf<ResumeViewModel?> { null }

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
        //vertical stopper thumb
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

val profileAvatars = listOf(
    R.drawable.defaultprofile,
    R.drawable.panda,
    R.drawable.cat,
    R.drawable.bear,
    R.drawable.ape,
    R.drawable.elephant,
    R.drawable.owl,
    R.drawable.deer,
    R.drawable.lion,
    R.drawable.penguin,
    R.drawable.fox,
    R.drawable.snake,
    R.drawable.frog,
    R.drawable.beaver,

    )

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


    var showTemplatePickerSheet by remember { mutableStateOf(false) }
    val LocalOnPreviewClick = compositionLocalOf<(() -> Unit)?> { null }
    val LocalOnClearClick = compositionLocalOf<(() -> Unit)?> { null }

    val currentOnPreviewClick = onPreviewClick ?: LocalOnPreviewClick.current
    val currentOnClearClick = onClearClick ?: LocalOnClearClick.current

    val currentAtsScore = atsScore ?: LocalAtsScore.current
    val currentOnAtsClick = onAtsClick ?: LocalOnAtsClick.current
    val currentProgress = LocalStepProgress.current
    val currentStepIndex = LocalCurrentStepIndex.current
    val onStepsSelected = LocalOnStepSelected.current
    val use3DCarousel = LocalUse3DCarousel.current

    val focusManager = LocalFocusManager.current
    val resumeViewModel = LocalResumeViewModel.current


//    val LocalUse3DCarousel = compositionLocalOf<Boolean> { true }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    ) {
        CenterAlignedTopAppBar(
            title = {
                if (currentStepIndex != null && onStepsSelected != null && use3DCarousel) {
                    CylindricalNavCarousel(
                        currentIndex = currentStepIndex,
                        onSectionSelected = { targetIndex ->
                            focusManager.clearFocus()
                            onStepsSelected(targetIndex)
                        },
                        onAutofillClick = { resumeViewModel?.autofillSampleData() },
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

                IconButton(onClick = { showTemplatePickerSheet = true }) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Resume Template Engine",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Surface(
//                    color = syncColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(end = 8.dp)

                ) {
//                    Row(
//                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
//                        verticalAlignment = Alignment.CenterVertically,
//                        horizontalArrangement = Arrangement.spacedBy(4.dp)
//                    ) {
//                        Box(
//                            modifier = Modifier
//                                .size(6.dp)
//                                .clip(CircleShape)
//                                .background(syncColor)
//                        )
//                        Text(
//                            syncText,
//                            style = MaterialTheme.typography.labelSmall,
////                            color = syncColor,
//                            fontWeight = FontWeight.Bold
//                        )
//                    }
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

                var showProfilePopup by remember { mutableStateOf(false) }
                val resumeViewModel = LocalResumeViewModel.current

                val profiles = resumeViewModel?.profilesList?.value ?: emptyList()
                val currentProfileId = LocalCurrentProfileId.current
                val onSwitchProfile = LocalOnSwitchProfile.current
                val onCreateProfile = LocalOnCreateProfile.current
                val onDeleteProfile = LocalOnDeleteProfile.current
                val onSettingsClick = LocalOnSettingsClick.current
                val onSignOutClick = LocalOnSignOutClick.current

                val activeProfileId = resumeViewModel?.uiState?.resume?.id
                val profileScale = remember { Animatable(1f) }
                var accumulatedDrag by remember { mutableStateOf(0f) }
                val dragOffsetY = remember { Animatable(0f) }
                val coroutineScope = rememberCoroutineScope()
                var hasDragged by remember { mutableStateOf(false) }

                val activeIndex =
                    profiles.indexOfFirst { it.first == activeProfileId }.coerceAtLeast(0)
                val activeAvatarRes = profileAvatars.getOrNull(activeIndex % profileAvatars.size)
                    ?: R.drawable.defaultprofile


                LaunchedEffect(activeProfileId) {
                    profileScale.animateTo(
                        1.25f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                    profileScale.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }

                Box {
                    IconButton(
                        onClick = { showProfilePopup = true },
                        modifier = Modifier
                            .size(80.dp)
                            .graphicsLayer {
                                scaleX = profileScale.value
                                scaleY = profileScale.value
                                translationY = dragOffsetY.value
                            }
                            .pointerInput(profiles, resumeViewModel?.uiState?.resume?.id) {
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        accumulatedDrag = 0f
                                        hasDragged = false
                                    },
                                    onDragEnd = {
                                        coroutineScope?.launch {
                                            if (profiles.size > 1 && hasDragged) {
                                                if (accumulatedDrag > 0) {
                                                    resumeViewModel?.cyclePrevProfile()
                                                } else {
                                                    resumeViewModel?.cycleNextProfile()
                                                }
                                            } else {
                                                showProfilePopup = true
                                            }
                                            dragOffsetY.animateTo(
                                                0f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessLow
                                                )
                                            )
                                        }
                                        accumulatedDrag = 0f
                                    },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        if (abs(dragAmount) > 0.5f) {
                                            hasDragged = true
                                        }
                                        accumulatedDrag += dragAmount
                                        coroutineScope.launch {
                                            dragOffsetY.snapTo(
                                                (dragOffsetY.value + dragAmount * 0.5f).coerceIn(
                                                    -60f,
                                                    60f
                                                )
                                            )
                                        }
                                    }
                                )
                            },
//                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
//                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(36.dp)
                        ) {
//                            Box(contentAlignment = Alignment.Center) {
//                                Icon(
//                                    imageVector = Icons.Default.AccountCircle,
//                                    contentDescription = "Profile & Account",
//                                    tint = MaterialTheme.colorScheme.primary,
//                                    modifier = Modifier.size(40.dp)
//                                )
//                            }
                            Image(
                                painter = painterResource(id = activeAvatarRes),
                                contentDescription = "Profile Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    if (showProfilePopup) {
                        ProfilePopupCard(
                            onDismiss = { showProfilePopup = false },
                            profiles = profiles,
                            onSwitchProfile = { id ->
                                onSwitchProfile?.invoke(id)
                                showProfilePopup = false
                            },
                            onCreateProfile = { title ->
                                onCreateProfile?.invoke(title)
                            },
                            onDeleteProfile = { id ->
                                onDeleteProfile?.invoke(id)
                            },
                            onSettingsClick = {
                                showProfilePopup = false
                                onSettingsClick?.invoke()
                            },
                            onSignOutClick = {
                                showProfilePopup = false
                                onSignOutClick?.invoke()
                            }
                        )
                    }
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
//            if (!use3DCarousel) {

                SpringStepVolumeBar(
                    currentStep = currentStepIndex,
                    totalSteps = 12,
                    onStepsSelected = onStepsSelected
                )
            }

            if (showTemplatePickerSheet && resumeViewModel != null) {
                TemplatePickerBottomSheet(
                    resumeViewModel = resumeViewModel,
                    onDismiss = { showTemplatePickerSheet = false }
                )
            }
        }
    }

//            Spacer(modifier = Modifier.height(2.dp))
//            StepProgressLine(progress = currentProgress)


@Composable
fun ProfilePopupCard(
    onDismiss: () -> Unit,
    profiles: List<Triple<String, String, Long>>,
    onSwitchProfile: (String) -> Unit,
    onCreateProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onSignOutClick: () -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newProfileTitle by remember { mutableStateOf("") }
    var showManageMail by remember { mutableStateOf(false) }
    val resumeViewModel = LocalResumeViewModel.current
    val activeProfileId = resumeViewModel?.uiState?.resume?.id

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Profiles & Account",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider()

                Text(
                    text = "Switch profiles or swipe vertically on the profile icon to cycle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(
                    modifier = Modifier.heightIn(max = 200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(profiles) { index, profile ->
                        val id = profile.first
                        val name = profile.second
                        val updatedAt = profile.third
                        val isSelected = id == activeProfileId
                        val avatarRes = profileAvatars[index % profileAvatars.size]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { onSwitchProfile(id) }
                                .padding(horizontal = 12.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = avatarRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
//                                Icon(
//                                    imageVector = Icons.Default.Person,
//                                    contentDescription = null,
//                                    modifier = Modifier.size(20.dp),
//                                    tint = MaterialTheme.colorScheme.primary
//                                )

                                Column {
                                    Text(text = name, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = formatRelativeTime(updatedAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                            alpha = 0.7f
                                        )
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                @OptIn(ExperimentalMaterial3Api::class)
                                TooltipBox(
                                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                    tooltip = { PlainTooltip { Text("Duplicate Profile") } },
                                    state = rememberTooltipState()
                                ) {
                                    IconButton(
                                        onClick = {
                                            resumeViewModel?.duplicateProfile(id)
                                            onDismiss()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ControlPointDuplicate,
                                            contentDescription = "Duplicate Profile",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                if (profiles.size > 1) {
                                    IconButton(
                                        onClick = { onDeleteProfile(id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = "Delete Profile",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )

                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add, contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add New Profile")
                }
                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showManageMail = true
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null, tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Manage Mail Account", fontWeight = FontWeight.SemiBold)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSettingsClick() }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Settings", fontWeight = FontWeight.SemiBold)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSignOutClick()
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ExitToApp,
                        contentDescription = null, tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        "Sign Out",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Create New Profile") },
            text = {
                OutlinedTextField(
                    value = newProfileTitle,
                    onValueChange = { newProfileTitle = it },
                    label = { Text("Profile Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val finalTitle = newProfileTitle.trim().ifEmpty {
                            "Resume Profile #${profiles.size + 1}"
                        }
                            onCreateProfile(newProfileTitle)
                            newProfileTitle = ""
                            showAddDialog = false
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showManageMail) {
        AlertDialog(
            onDismissRequest = { showManageMail = false },
            title = { Text("Manage Mail Account") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Securely linked to email account.")
                    TextButton(
                        onClick = {
                            showManageMail = false
                            onSignOutClick()
                        }
                    ) {
                        Text("Sign Out from Mail Account", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(
                        onClick = {
                            showManageMail = false
                            onSignOutClick()
                        }
                    ) {
                        Text("Delete Account", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showManageMail = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ResumeTopAppBarPreview() {
    MyResumeAppTheme {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()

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