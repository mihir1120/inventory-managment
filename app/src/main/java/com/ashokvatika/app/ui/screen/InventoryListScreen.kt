package com.ashokvatika.app.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ashokvatika.app.model.InventoryRecord
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.delay

private val ListBackground = Color(0xFFF7F7F8)
private val ListSurface = Color(0xFFFFFFFF)
private val ListTitle = Color(0xFFFF8A18)
private val ListText = Color(0xFF374055)
private val ListHint = Color(0xFFA1A7B6)
private val ListGreen = Color(0xFF57C26A)
private val ListDanger = Color(0xFFE05555)
private val ListCardTop = Color(0xFFF7BF77)
private val ListCardBottom = Color(0xFFEA964D)
private val ListFont = FontFamily.SansSerif
private val ListHeaderTween = tween<Float>(durationMillis = 900, easing = LinearOutSlowInEasing)
private val ListHeaderOffsetTween = tween<Float>(durationMillis = 900, easing = LinearOutSlowInEasing)
private val ListControlFadeTween = tween<Float>(durationMillis = 1700, easing = LinearOutSlowInEasing)
private val ActionStripTween = tween<Float>(durationMillis = 900, easing = LinearOutSlowInEasing)
private val CascadeTween = tween<Float>(durationMillis = 350, easing = LinearOutSlowInEasing)

@Composable
fun InventoryListScreen(
    title: String,
    items: List<InventoryRecord>,
    incompleteDraft: DashboardDraft? = null,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    onAddItem: () -> Unit,
    onItemClick: (InventoryRecord) -> Unit,
    onDeleteItem: (InventoryRecord) -> Unit,
    onDeleteIncompleteDraft: () -> Unit = {},
    onIncompleteDraftClick: () -> Unit = {}
) {
    val adaptive = rememberAdaptiveLayoutInfo()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val itemSummary = if (items.isEmpty()) {
        "No items yet. Tap add items to create the first one."
    } else {
        "${items.size} ${if (items.size == 1) "item" else "items"} saved in $title."
    }

    var titleVisible by remember { mutableStateOf(false) }
    var subtitleVisible by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(false) }
    var searchVisible by remember { mutableStateOf(false) }
    var addVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val animatedItemKeys = remember { mutableStateListOf<Any>() }

    LaunchedEffect(Unit) {
        titleVisible = true
        delay(200)
        subtitleVisible = true
        delay(100)
        searchVisible = true
        delay(200)
        addVisible = true
        delay(920)
        controlsVisible = true
    }

    val titleAlpha by animateFloatAsState(if (titleVisible) 1f else 0f, ListHeaderTween, label = "inventoryTitleAlpha")
    val titleOffsetX by animateFloatAsState(if (titleVisible) 0f else -64f, ListHeaderOffsetTween, label = "inventoryTitleOffset")
    val subtitleAlpha by animateFloatAsState(if (subtitleVisible) 1f else 0f, ListHeaderTween, label = "inventorySubtitleAlpha")
    val subtitleOffsetX by animateFloatAsState(if (subtitleVisible) 0f else -64f, ListHeaderOffsetTween, label = "inventorySubtitleOffset")
    val controlsAlpha by animateFloatAsState(if (controlsVisible) 1f else 0f, ListControlFadeTween, label = "inventoryControlsAlpha")
    val searchAlpha by animateFloatAsState(if (searchVisible) 1f else 0f, ActionStripTween, label = "inventorySearchAlpha")
    val searchOffsetX by animateFloatAsState(if (searchVisible) 0f else -64f, ActionStripTween, label = "inventorySearchOffset")
    val addAlpha by animateFloatAsState(if (addVisible) 1f else 0f, ActionStripTween, label = "inventoryAddAlpha")
    val addOffsetX by animateFloatAsState(if (addVisible) 0f else -64f, ActionStripTween, label = "inventoryAddOffset")
    BackHandler { onBack() }

    val filteredItems = remember(items, searchQuery) {
        if (searchQuery.isBlank()) items
        else items.filter { it.title.contains(searchQuery.trim(), ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ListBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (adaptive.isExpanded) 960.dp else adaptive.contentMaxWidth)
                .padding(
                    start = adaptive.horizontalPadding,
                    end = adaptive.horizontalPadding,
                    top = topInset + 16.dp,
                    bottom = bottomInset + 12.dp
                )
        ) {
            InventoryListTopBar(onBack, onLogout, adaptive.isCompact, controlsAlpha)

            Spacer(modifier = Modifier.height(if (adaptive.isCompact) 18.dp else 24.dp))

            Text(
                text = "Ashokvatika",
                color = ListTitle,
                fontSize = if (adaptive.isCompact) 35.sp else 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp,
                fontFamily = ListFont,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha
                    translationX = titleOffsetX
                }
            )
            Text(
                text = "$title inventory list",
                color = ListGreen,
                fontSize = if (adaptive.isCompact) 24.sp else 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.8).sp,
                fontFamily = ListFont,
                modifier = Modifier.graphicsLayer {
                    alpha = subtitleAlpha
                    translationX = subtitleOffsetX
                }
            )
            Text(
                text = itemSummary,
                color = ListHint,
                fontSize = if (adaptive.isCompact) 15.sp else 17.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = ListFont,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .graphicsLayer { alpha = controlsAlpha }
            )

            Spacer(modifier = Modifier.height(if (adaptive.isCompact) 18.dp else 24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            alpha = searchAlpha
                            translationX = searchOffsetX
                        }
                ) {
                    SearchItemStrip(
                        isCompact = adaptive.isCompact,
                        query = searchQuery,
                        onQueryChange = { searchQuery = it }
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            alpha = addAlpha
                            translationX = addOffsetX
                        }
                ) {
                    AddItemButton(isCompact = adaptive.isCompact, onClick = onAddItem)
                }
            }

            Spacer(modifier = Modifier.height(if (adaptive.isCompact) 16.dp else 20.dp))

            if (filteredItems.isEmpty() && incompleteDraft == null) {
                EmptyInventoryState(title = title, isCompact = adaptive.isCompact)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(if (adaptive.isCompact) 12.dp else 16.dp)
                ) {
                    if (incompleteDraft != null && searchQuery.isBlank()) {
                        item(key = "incomplete") {
                            AnimatedInventoryListItem(itemKey = "incomplete", index = 0, animatedKeys = animatedItemKeys) {
                                InventoryListCard(
                                    item = InventoryRecord(
                                        id = 0,
                                        title = incompleteDraft.productTitle.takeUnless { it == "Product Name" } ?: "Incomplete item",
                                        vendor = incompleteDraft.vendorName.takeUnless { it == "Vendor" } ?: "",
                                        date = "",
                                        photoUri = incompleteDraft.photoUri,
                                        batch = incompleteDraft.batch,
                                        sale = incompleteDraft.sale,
                                        rent = incompleteDraft.rent,
                                        qtn = 0,
                                        unitPrice = incompleteDraft.vendorPrice,
                                        totalPrice = incompleteDraft.sellingPrice
                                    ),
                                    isCompact = adaptive.isCompact,
                                    badgeText = "Incomplete",
                                    swipeEnabled = true,
                                    onClick = onIncompleteDraftClick,
                                    onDeleteConfirmed = onDeleteIncompleteDraft
                                )
                            }
                        }
                    }
                    itemsIndexed(filteredItems.sortedByDescending { it.id }, key = { _, item -> item.id }) { index, item ->
                        AnimatedInventoryListItem(
                            itemKey = item.id,
                            index = index + if (incompleteDraft != null && searchQuery.isBlank()) 1 else 0,
                            animatedKeys = animatedItemKeys
                        ) {
                            InventoryListCard(
                                item = item,
                                isCompact = adaptive.isCompact,
                                onClick = { onItemClick(item) },
                                onDeleteConfirmed = { onDeleteItem(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryListTopBar(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    isCompact: Boolean,
    alpha: Float
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Logout",
            color = ListHint,
            fontSize = if (isCompact) 16.sp else 18.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = ListFont,
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable { onLogout() }
                .padding(horizontal = 4.dp, vertical = 8.dp)
        )
        Text(
            text = "Back",
            color = ListHint,
            fontSize = if (isCompact) 16.sp else 18.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = ListFont,
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable { onBack() }
                .padding(horizontal = 4.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun SearchItemStrip(
    isCompact: Boolean,
    query: String,
    onQueryChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(180),
        label = "searchStripScale"
    )

    LaunchedEffect(expanded) {
        if (expanded) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(10.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x22E29149), spotColor = Color(0x22E29149))
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(listOf(ListCardTop, ListCardBottom)))
            .clickable(interactionSource = interactionSource, indication = null) {
                expanded = true
            }
            .padding(horizontal = 16.dp, vertical = if (isCompact) 8.dp else 10.dp)
    ) {
        if (expanded) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color.White,
                    fontFamily = ListFont,
                    fontSize = if (isCompact) 18.sp else 20.sp,
                    fontWeight = FontWeight.Light
                ),
                placeholder = {
                    Text(
                        text = "Search",
                        color = Color.White.copy(alpha = 0.88f),
                        fontFamily = ListFont,
                        fontSize = if (isCompact) 18.sp else 20.sp,
                        fontWeight = FontWeight.Light
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White.copy(alpha = 0.92f))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    cursorColor = Color.White,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    keyboardType = KeyboardType.Text
                )
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = if (isCompact) 12.dp else 14.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White.copy(alpha = 0.92f))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Search",
                    color = Color.White,
                    fontSize = if (isCompact) 20.sp else 24.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = ListFont
                )
            }
        }
    }
}

@Composable
private fun AddItemButton(
    isCompact: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x22E29149), spotColor = Color(0x22E29149))
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(listOf(ListCardTop, ListCardBottom)))
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = if (isCompact) 16.dp else 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Add items",
            color = Color.White,
            fontSize = if (isCompact) 20.sp else 24.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = (-0.4).sp,
            fontFamily = ListFont
        )
        Text(
            text = "+",
            color = Color.White,
            fontSize = if (isCompact) 28.sp else 34.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = ListFont
        )
    }
}
@Composable
private fun EmptyInventoryState(
    title: String,
    isCompact: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(30.dp), ambientColor = Color(0x14000000), spotColor = Color(0x14000000))
            .clip(RoundedCornerShape(30.dp))
            .background(ListSurface)
            .padding(horizontal = 22.dp, vertical = if (isCompact) 28.dp else 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "No $title items yet",
            color = ListText,
            fontSize = if (isCompact) 24.sp else 30.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.8).sp,
            fontFamily = ListFont
        )
        Text(
            text = "Add your first product from this panel and it will appear here automatically.",
            color = ListHint,
            fontSize = if (isCompact) 15.sp else 17.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = ListFont
        )
    }
}

@Composable
private fun AnimatedInventoryListItem(
    itemKey: Any,
    index: Int,
    animatedKeys: MutableList<Any>,
    content: @Composable () -> Unit
) {
    var visible by remember(itemKey) { mutableStateOf(itemKey in animatedKeys) }

    LaunchedEffect(itemKey, index) {
        if (itemKey in animatedKeys) {
            visible = true
        } else {
            delay(1000L + (index * 200L))
            visible = true
            animatedKeys.add(itemKey)
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = CascadeTween,
        label = "inventoryItemAlpha"
    )
    val offsetX by animateFloatAsState(
        targetValue = if (visible) 0f else 96f,
        animationSpec = CascadeTween,
        label = "inventoryItemOffset"
    )

    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            translationX = offsetX
        }
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventoryListCard(
    item: InventoryRecord,
    isCompact: Boolean,
    badgeText: String? = null,
    swipeEnabled: Boolean = true,
    onClick: () -> Unit,
    onDeleteConfirmed: () -> Unit
) {
    var showDeleteDialog by remember(item.id) { mutableStateOf(false) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (swipeEnabled && value == SwipeToDismissBoxValue.StartToEnd) {
                showDeleteDialog = true
            }
            false
        },
        positionalThreshold = { it * 0.25f }
    )

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = ListTitle,
            title = {},
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Confirm to delete item :",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = (-1.2).sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp,
                        fontFamily = ListFont
                    )
                    Text(
                        text = item.title,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp,
                        fontFamily = ListFont
                    )
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Yes",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.2).sp,
                        textAlign = TextAlign.Center,
                        fontFamily = ListFont,
                        modifier = Modifier.clickable {
                            showDeleteDialog = false
                            onDeleteConfirmed()
                        }
                    )
                    Text(
                        text = "No",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center,
                        fontFamily = ListFont,
                        modifier = Modifier.clickable { showDeleteDialog = false }
                    )
                }
            },
            dismissButton = {}
        )
    }
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromEndToStart = false,
        enableDismissFromStartToEnd = swipeEnabled,
        backgroundContent = {
            AnimatedVisibility(visible = swipeEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFFC18A), Color(0xFFFF8A18))))
                        .padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Delete",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontFamily = ListFont
                    )
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x14000000), spotColor = Color(0x14000000))
                .clip(RoundedCornerShape(28.dp))
                .background(ListSurface)
                .clickable { onClick() }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imageWidth = if (isCompact) 84.dp else 100.dp
            val imageHeight = if (isCompact) 126.dp else 150.dp
            val stockLabel = if (item.stock > 0) "In-stock" else "Out of stock"
            val stockColor = if (item.stock > 0) ListGreen else ListDanger

            if (item.photoUri != null) {
                AsyncImage(
                    model = item.photoUri,
                    contentDescription = item.title,
                    modifier = Modifier
                        .width(imageWidth)
                        .height(imageHeight)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF6EEE4)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(imageWidth)
                        .height(imageHeight)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF9F2E8)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.title.take(1).uppercase(),
                        color = ListTitle,
                        fontSize = if (isCompact) 32.sp else 38.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = ListFont
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.title,
                    color = ListText,
                    fontSize = if (isCompact) 20.sp else 24.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.4).sp,
                    fontFamily = ListFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        color = ListTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = ListFont,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFFF2E2))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = stockLabel,
                        color = stockColor,
                        fontSize = if (isCompact) 18.sp else 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.4).sp,
                        fontFamily = ListFont,
                        lineHeight = if (isCompact) 18.sp else 20.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = formatCount(item.stock),
                        color = ListText,
                        fontSize = if (isCompact) 36.sp else 44.sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = (-0.4).sp,
                        fontFamily = ListFont,
                        lineHeight = if (isCompact) 36.sp else 42.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InventoryStatPill(label = "Batch", value = formatCount(item.batch))
                    InventoryStatPill(label = "Sale", value = formatCount(item.sale))
                    InventoryStatPill(label = "Rent", value = formatCount(item.rent))
                }
            }
        }
    }
}

@Composable
private fun InventoryStatPill(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(ListCardTop, ListCardBottom)))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = ListFont
        )
        Text(
            text = value,
            color = ListText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = ListFont
        )
    }
}

private fun formatCount(value: Int): String = NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)














