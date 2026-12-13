package com.example.myresumeapp.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = currentIndex.coerceIn(0, editorSections.size - 1),
        pageCount = {editorSections.size}
    )


    LaunchedEffect(currentIndex) {
        if (pagerState.currentPage != currentIndex && currentIndex in editorSections.indices) {
            pagerState.animateScrollToPage(currentIndex, animationSpec = tween(400))

        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != currentIndex) {
            onSectionSelected(pagerState.currentPage)
        }
    }

    Box(modifier = modifier
        .fillMaxWidth()
        .height(50.dp),
        contentAlignment = Alignment.Center) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 130.dp),
            modifier = Modifier.fillMaxWidth() ) {
            page ->
            val pageOffset = (pagerState.currentPage - page + pagerState.currentPageOffsetFraction)
            val isSelected = pagerState.currentPage == page

            val rotationY = (pageOffset * 30f).coerceIn(-60f, 60f)
            val scale = (1f - (abs(pageOffset) * 0.18f)).coerceIn(0.75f, 1f)
            val alpha = (1f - (abs(pageOffset) * 0.45f)).coerceIn(0.35f, 1f)

            Box(modifier = Modifier
                .wrapContentWidth()
                .graphicsLayer {
                    this.rotationY = rotationY
                    this.scaleX = scale
                    this.scaleY = scale
                    this.alpha = alpha
                    cameraDistance = 12*density
                }
                .clickable {
                    scope.launch {
                        pagerState.animateScrollToPage(page)
                    }
                },
                contentAlignment = Alignment.Center
            ) {
                Surface(shape = RoundedCornerShape(20.dp),
                    color  = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
            },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    shadowElevation = if (isSelected) 4.dp else 0.dp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = editorSections[page],
                        fontSize = if (isSelected) 14.sp else 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
        }
            }

    }
}