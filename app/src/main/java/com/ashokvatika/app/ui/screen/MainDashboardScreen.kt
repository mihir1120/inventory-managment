package com.ashokvatika.app.ui.screen

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashokvatika.app.R
import kotlinx.coroutines.delay

private val MainDashboardBackground = Color(0xFFF7F4F7)
private val MainDashboardTitle = Color(0xFFFF8A18)
private val MainDashboardText = Color(0xFF2F3443)
private val MainDashboardHint = Color(0xB86E7488)
private val MainDashboardBrightGreen = Color(0xFF57C26A)
private val MainDashboardCardStart = Color(0xEFFFBE78)
private val MainDashboardCardEnd = Color(0xD9F08E42)
private val MainDashboardGlass = Color(0x99FFFFFF)
private val MainDashboardStroke = Color(0xBFFFFFFF)
private val MainDashboardFont = FontFamily.SansSerif
private val PressSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 700f)
private val HeaderFadeTween = tween<Float>(durationMillis = 1200, easing = LinearOutSlowInEasing)
private val HeaderSlideTween = tween<Float>(durationMillis = 1200, easing = LinearOutSlowInEasing)
private val TileLandingTween = tween<Float>(durationMillis = 1900, easing = LinearOutSlowInEasing)
private val TileOffsetTween = tween<Dp>(durationMillis = 1900, easing = LinearOutSlowInEasing)
private val PoweredByFadeTween = tween<Float>(durationMillis = 500, easing = LinearOutSlowInEasing)
private val BrandLogoFadeTween = tween<Float>(durationMillis = 500, easing = LinearOutSlowInEasing)

data class MainDashboardModule(
    val title: String,
    val subtitle: String,
    val delayMillis: Long,
    val fromLeft: Boolean,
    val onClick: () -> Unit
)

@Composable
fun MainDashboardScreen(
    onLogout: () -> Unit,
    onPlantsClick: () -> Unit,
    onSuppliesClick: () -> Unit,
    onToolsClick: () -> Unit,
    onPotsClick: () -> Unit
) {
    val adaptive = rememberAdaptiveLayoutInfo()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val modules = remember(onPlantsClick, onPotsClick, onToolsClick, onSuppliesClick) {
        listOf(
            MainDashboardModule("Plants", "Live inventory", 300L, true, onPlantsClick),
            MainDashboardModule("Pots", "Containers", 450L, false, onPotsClick),
            MainDashboardModule("Tools", "Plant care gear", 600L, true, onToolsClick),
            MainDashboardModule("Supplies", "Horticultural supplies", 750L, false, onSuppliesClick)
        )
    }

    val headerStartOffsetPx = with(density) { 64.dp.toPx() }
    var titleVisible by remember { mutableStateOf(false) }
    var subtitleVisible by remember { mutableStateOf(false) }
    var accessVisible by remember { mutableStateOf(false) }
    var poweredByVisible by remember { mutableStateOf(false) }
    var brandLogoVisible by remember { mutableStateOf(false) }
    var logoutVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        titleVisible = true
        delay(200)
        subtitleVisible = true
        delay(450)
        accessVisible = true
    }

    LaunchedEffect(Unit) {
        delay(750)
        poweredByVisible = true
        delay(250)
        brandLogoVisible = true
        delay(200)
        logoutVisible = true
    }

    val titleAlpha by animateFloatAsState(
        targetValue = if (titleVisible) 1f else 0f,
        animationSpec = HeaderFadeTween,
        label = "dashboardTitleAlpha"
    )
    val titleOffsetX by animateFloatAsState(
        targetValue = if (titleVisible) 0f else -headerStartOffsetPx,
        animationSpec = HeaderSlideTween,
        label = "dashboardTitleOffset"
    )
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (subtitleVisible) 1f else 0f,
        animationSpec = HeaderFadeTween,
        label = "dashboardSubtitleAlpha"
    )
    val subtitleOffsetX by animateFloatAsState(
        targetValue = if (subtitleVisible) 0f else -headerStartOffsetPx,
        animationSpec = HeaderSlideTween,
        label = "dashboardSubtitleOffset"
    )
    val accessAlpha by animateFloatAsState(
        targetValue = if (accessVisible) 1f else 0f,
        animationSpec = HeaderFadeTween,
        label = "dashboardAccessAlpha"
    )
    val accessOffsetX by animateFloatAsState(
        targetValue = if (accessVisible) 0f else -headerStartOffsetPx,
        animationSpec = HeaderSlideTween,
        label = "dashboardAccessOffset"
    )
    val poweredByAlpha by animateFloatAsState(
        targetValue = if (poweredByVisible) 1f else 0f,
        animationSpec = PoweredByFadeTween,
        label = "dashboardPoweredByAlpha"
    )
    val brandLogoAlpha by animateFloatAsState(
        targetValue = if (brandLogoVisible) 1f else 0f,
        animationSpec = BrandLogoFadeTween,
        label = "dashboardBrandLogoAlpha"
    )
    val logoutAlpha by animateFloatAsState(
        targetValue = if (logoutVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = LinearOutSlowInEasing),
        label = "dashboardLogoutAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFBF8FB), MainDashboardBackground, Color(0xFFF2EEF4))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        MainDashboardBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (adaptive.isExpanded) 1100.dp else adaptive.contentMaxWidth)
                .padding(
                    start = adaptive.horizontalPadding,
                    end = adaptive.horizontalPadding,
                    top = topInset + 12.dp,
                    bottom = bottomInset + 12.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    text = "Ashokvatika",
                    color = MainDashboardTitle,
                    fontSize = if (adaptive.isCompact) 41.sp else 53.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1.45).sp,
                    fontFamily = MainDashboardFont,
                    lineHeight = if (adaptive.isCompact) 40.sp else 52.sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha
                        translationX = titleOffsetX
                    }
                )
                Text(
                    text = "Nursery Inventory Management",
                    color = MainDashboardBrightGreen,
                    fontSize = if (adaptive.isCompact) 19.sp else 29.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.45).sp,
                    fontFamily = MainDashboardFont,
                    lineHeight = if (adaptive.isCompact) 18.sp else 28.sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = subtitleAlpha
                        translationX = subtitleOffsetX
                    }
                )
                Text(
                    text = "Exclusively for authorised access",
                    color = MainDashboardHint,
                    fontSize = if (adaptive.isCompact) 15.sp else 18.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.15).sp,
                    fontFamily = MainDashboardFont,
                    lineHeight = if (adaptive.isCompact) 20.sp else 24.sp,
                    modifier = Modifier.graphicsLayer {
                        alpha = accessAlpha
                        translationX = accessOffsetX
                    }
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (adaptive.isCompact) 148.dp else 210.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (adaptive.isCompact) 14.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(if (adaptive.isCompact) 14.dp else 18.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                itemsIndexed(modules) { _, module ->
                    MainDashboardTile(
                        title = module.title,
                        subtitle = module.subtitle,
                        isCompact = adaptive.isCompact,
                        delayMillis = module.delayMillis,
                        fromLeft = module.fromLeft,
                        titleColor = Color.White,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            module.onClick()
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 25.dp, bottom = 1.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "powered by",
                    color = MainDashboardHint,
                    fontSize = if (adaptive.isCompact) 13.sp else 15.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = MainDashboardFont,
                    modifier = Modifier.graphicsLayer { alpha = poweredByAlpha }
                )
                Image(
                    painter = painterResource(id = R.drawable.brandstock),
                    contentDescription = "BrandStock logo",
                    modifier = Modifier
                        .graphicsLayer { alpha = brandLogoAlpha }
                        .width(if (adaptive.isCompact) 144.dp else 180.dp)
                        .height(if (adaptive.isCompact) 66.dp else 82.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .graphicsLayer { alpha = logoutAlpha },
                horizontalArrangement = Arrangement.End
            ) {
                GlassPillButton(
                    text = "Logout",
                    compact = adaptive.isCompact,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLogout()
                    }
                )
            }
        }
    }
}

@Composable
private fun MainDashboardBackdrop() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0x26FFB686), Color.Transparent),
                    radius = 900f
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 88.dp, end = 10.dp)
                .size(180.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x22FFFFFF), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(150.dp)
                .height(280.dp)
                .clip(RoundedCornerShape(topEnd = 120.dp, bottomEnd = 120.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0x14FFAA7A), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
private fun GlassPillButton(
    text: String,
    compact: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = PressSpring,
        label = "glassPillScale"
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x12FFFFFF), spotColor = Color(0x14000000))
            .clip(RoundedCornerShape(24.dp))
            .background(MainDashboardGlass)
            .border(BorderStroke(1.dp, MainDashboardStroke), RoundedCornerShape(24.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = if (compact) 18.dp else 22.dp, vertical = if (compact) 12.dp else 14.dp)
    ) {
        Text(
            text = text,
            color = MainDashboardText,
            fontSize = if (compact) 15.sp else 17.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp,
            fontFamily = MainDashboardFont
        )
    }
}

@Composable
private fun MainDashboardTile(
    title: String,
    subtitle: String,
    isCompact: Boolean,
    delayMillis: Long,
    fromLeft: Boolean,
    titleColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(delayMillis) {
        delay(delayMillis)
        visible = true
    }

    val titleSize = if (isCompact) 24.sp else 40.sp

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.982f else 1f,
        animationSpec = PressSpring,
        label = "dashboardTileScale"
    )
    val tileAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = TileLandingTween,
        label = "dashboardTileAlpha"
    )
    val offsetX by animateDpAsState(
        targetValue = if (visible) 0.dp else if (fromLeft) (-44).dp else 44.dp,
        animationSpec = TileOffsetTween,
        label = "dashboardTileOffsetX"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isCompact) 178.dp else 248.dp)
            .graphicsLayer {
                alpha = tileAlpha
                translationX = offsetX.toPx()
                scaleX = scale
                scaleY = scale
            }
            .shadow(6.dp, RoundedCornerShape(30.dp), ambientColor = Color(0x12FFB16D), spotColor = Color(0x18F09A53))
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(MainDashboardCardStart, MainDashboardCardEnd)
                )
            )
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)), RoundedCornerShape(30.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(if (isCompact) 18.dp else 22.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(if (isCompact) 68.dp else 82.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(end = if (isCompact) 20.dp else 28.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 8.dp)
            ) {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = titleSize,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1.05).sp,
                    fontFamily = MainDashboardFont,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = titleSize
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = if (isCompact) 14.sp else 16.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.15).sp,
                    fontFamily = MainDashboardFont,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = if (isCompact) 18.sp else 21.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .width(if (isCompact) 64.dp else 76.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.28f))
        )
    }
}

