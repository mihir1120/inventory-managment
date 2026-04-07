package com.ashokvatika.app.ui.screen

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.ashokvatika.app.model.InventoryRecord
import java.io.File
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DashboardBackground = Color(0xFFFFFFFF)
private val DashboardSurface = Color(0xFFF8F8F6)
private val DashboardWhite = Color(0xFFFFFFFF)
private val DashboardOrange = Color(0xFFE38A47)
private val DashboardOrangeDark = Color(0xFFD57834)
private val DashboardText = Color(0xFF1E1E1B)
private val DashboardHint = Color(0xFF9C9A93)
private val DashboardStroke = Color(0xFFEDE8E0)
private val DashboardFont = FontFamily.SansSerif

private enum class InputTarget {
    Title,
    Batch,
    Sale,
    Rent
}

data class DashboardDraft(
    val id: Int = 0,
    val productTitle: String = "Product Name",
    val batch: Int = 0,
    val sale: Int = 0,
    val rent: Int = 0,
    val vendorName: String = "Vendor",
    val vendorPhone: String = "",
    val vendorEmail: String = "",
    val selectedDateMillis: Long = System.currentTimeMillis(),
    val vendorPrice: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val photoUri: String? = null,
    val priceValueAddition: String = "",
    val priceOthers: String = "",
    val priceMarkup: String = "",
    val saveStamp: String = "save",
    val saveResultLabel: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onLogout: () -> Unit,
    onSaveInventory: (InventoryRecord) -> Unit,
    draft: DashboardDraft,
    onDraftChange: (DashboardDraft) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val adaptive = rememberAdaptiveLayoutInfo()
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val productTitle = draft.productTitle
    val batch = draft.batch
    val sale = draft.sale
    val rent = draft.rent
    val vendorName = draft.vendorName
    val vendorPhone = draft.vendorPhone
    val vendorEmail = draft.vendorEmail
    val selectedDateMillis = draft.selectedDateMillis
    val vendorPrice = draft.vendorPrice
    val sellingPrice = draft.sellingPrice
    val photoUri = draft.photoUri
    val priceValueAdditionInput = draft.priceValueAddition
    val priceOthersInput = draft.priceOthers
    val priceMarkupInput = draft.priceMarkup
    val saveStamp = draft.saveStamp
    val saveResultLabel = draft.saveResultLabel

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var inputTarget by remember { mutableStateOf<InputTarget?>(null) }
    var inputBuffer by rememberSaveable { mutableStateOf("") }
    var inputInitialValue by rememberSaveable { mutableStateOf("") }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showPriceDialog by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showBackConfirmDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var reopenDetailsAfterDatePicker by remember { mutableStateOf(false) }
    var checkoutQuantityInput by rememberSaveable { mutableStateOf("") }
    var checkoutDiscountInput by rememberSaveable { mutableStateOf("") }
    var checkoutPercentageInput by rememberSaveable { mutableStateOf("") }
    var checkoutBasePrice by rememberSaveable { mutableStateOf(sellingPrice) }
    var cameraDenied by remember { mutableStateOf(false) }
    var showImageActions by rememberSaveable(photoUri) { mutableStateOf(photoUri == null) }

    val inStock = (batch - sale - rent).coerceAtLeast(0)
    val hasData = batch != 0 || sale != 0 || rent != 0 || vendorPrice != 0.0
    val compactHeight = screenHeightDp < 760
    val stockScale by animateFloatAsState(if (hasData) 1.08f else 1f, spring(dampingRatio = 0.82f, stiffness = 430f), label = "stock-scale")
    val tileHeight by animateDpAsState(
        targetValue = when {
            adaptive.isCompact && compactHeight && hasData -> 66.dp
            adaptive.isCompact && compactHeight -> 76.dp
            adaptive.isCompact && hasData -> 76.dp
            adaptive.isCompact -> 88.dp
            hasData -> 92.dp
            else -> 108.dp
        },
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f),
        label = "tile-height"
    )

    val imageWeight = when {
        adaptive.isCompact && compactHeight -> 0.9f
        adaptive.isCompact -> 1.15f
        adaptive.isMedium -> 1.25f
        else -> 1.4f
    }
    val contentWeight = when {
        adaptive.isCompact && compactHeight -> 1.35f
        adaptive.isCompact -> 1.2f
        else -> 1.05f
    }

    val tileTitleSize = if (adaptive.isCompact) 13.sp else 16.sp
    val tileValueSize = if (adaptive.isCompact && compactHeight) 24.sp else if (adaptive.isCompact) 28.sp else 34.sp
    val titleSize = if (adaptive.isCompact && compactHeight) 26.sp else if (adaptive.isCompact) 30.sp else 40.sp
    val stockSize = if (adaptive.isCompact && compactHeight) 46.sp else if (adaptive.isCompact) 56.sp else 80.sp
    val supportingSize = if (adaptive.isCompact) 14.sp else 18.sp
    val spacing = if (adaptive.isCompact && compactHeight) 8.dp else if (adaptive.isCompact) 10.dp else 14.dp

    val displayDate = formatShortDate(selectedDateMillis)
    val detailsSummary = displayDate
    val displayPrice = sellingPrice.coerceAtLeast(0.0)
    val stockValueSummary = "$inStock/${formatCompactNumber(displayPrice)}"
    val priceSummary = currencyText(sellingPrice)
    val checkoutSummary = currencyText(sellingPrice)

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onDraftChange(draft.copy(photoUri = uri.toString()))
            showImageActions = false
            persistUriPermission(context, uri)
        }
    }
    val driveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            onDraftChange(draft.copy(photoUri = uri.toString()))
            showImageActions = false
            persistUriPermission(context, uri)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            onDraftChange(draft.copy(photoUri = pendingCameraUri?.toString()))
            showImageActions = false
        }
        pendingCameraUri = null
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val output = createPersistentImageUri(context)
            pendingCameraUri = output
            cameraLauncher.launch(output)
        } else {
            cameraDenied = true
        }
    }

    val saveCurrentProduct = {
        val trimmedTitle = formatProductTitle(productTitle).ifBlank { "Product Name" }
        onSaveInventory(
            InventoryRecord(
                id = draft.id,
                title = trimmedTitle,
                vendor = formatProductTitle(vendorName).ifBlank { "Vendor" },
                vendorPhone = vendorPhone.trim(),
                vendorEmail = vendorEmail.trim(),
                vendorAddress = "",
                vendorWebsite = "",
                date = formatStorageDate(selectedDateMillis),
                photoUri = photoUri,
                batch = batch,
                sale = sale,
                rent = rent,
                qtn = 0,
                unitPrice = vendorPrice,
                totalPrice = sellingPrice
            )
        )
    }

    val requestBackExit = {
        if (onBack != null) showBackConfirmDialog = true
    }

    BackHandler(enabled = onBack != null) { requestBackExit() }
    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(DashboardBackground, Color(0xFFF8F5F0))))) {
        Column(
            modifier = Modifier.fillMaxSize().padding(start = adaptive.horizontalPadding, end = adaptive.horizontalPadding, top = topInset + 12.dp, bottom = bottomInset + 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxSize().widthIn(max = if (adaptive.isExpanded) 760.dp else adaptive.contentMaxWidth)) {
                MinimalTopBar(onBack = { requestBackExit() }, isCompact = adaptive.isCompact)
                Spacer(modifier = Modifier.height(if (compactHeight) 8.dp else 12.dp))
                ImageSelectorCard(
                    photoUri = photoUri,
                    showActions = showImageActions,
                    modifier = Modifier.fillMaxWidth().weight(imageWeight),
                    onImageClick = { if (photoUri != null) showImageActions = !showImageActions },
                    onCameraClick = {
                        cameraDenied = false
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            val output = createPersistentImageUri(context)
                            pendingCameraUri = output
                            cameraLauncher.launch(output)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    onGalleryClick = { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onDriveClick = { driveLauncher.launch(arrayOf("image/*")) }
                )

                Spacer(modifier = Modifier.height(if (compactHeight) 8.dp else 12.dp))

                Column(modifier = Modifier.fillMaxWidth().weight(contentWeight), verticalArrangement = Arrangement.spacedBy(if (compactHeight) 12.dp else 16.dp)) {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(if (compactHeight) 4.dp else 6.dp)) {
                        Text(
                            text = productTitle,
                            modifier = Modifier.fillMaxWidth().clickable {
                                inputTarget = InputTarget.Title
                                inputInitialValue = if (productTitle == "Product Name") "" else productTitle
                                inputBuffer = inputInitialValue
                            },
                            textAlign = TextAlign.Center,
                            style = dashboardTextStyle(titleSize, DashboardText, (-1.2).sp, FontWeight.Normal)
                        )
                        Spacer(modifier = Modifier.height(if (compactHeight) 2.dp else 4.dp))
                        Text("in stock", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = dashboardTextStyle(supportingSize, DashboardHint, (-0.4).sp, FontWeight.Thin))
                        Text(stockValueSummary, modifier = Modifier.fillMaxWidth().scale(stockScale), textAlign = TextAlign.Center, style = dashboardTextStyle(stockSize, DashboardText, (-1.6).sp, FontWeight.Thin))
                    }

                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                            DashboardMetricTile("batch", batch.toString(), tileHeight, tileTitleSize, tileValueSize, Modifier.weight(1f)) {
                                inputTarget = InputTarget.Batch
                                inputInitialValue = if (batch == 0) "" else batch.toString()
                                inputBuffer = inputInitialValue
                            }
                            DashboardMetricTile("sale", sale.toString(), tileHeight, tileTitleSize, tileValueSize, Modifier.weight(1f)) {
                                inputTarget = InputTarget.Sale
                                inputInitialValue = if (sale == 0) "" else sale.toString()
                                inputBuffer = inputInitialValue
                            }
                            DashboardMetricTile("rent", rent.toString(), tileHeight, tileTitleSize, tileValueSize, Modifier.weight(1f)) {
                                inputTarget = InputTarget.Rent
                                inputInitialValue = if (rent == 0) "" else rent.toString()
                                inputBuffer = inputInitialValue
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                            DashboardMetricTile("details", detailsSummary, tileHeight, tileTitleSize, if (adaptive.isCompact && compactHeight) 16.sp else if (adaptive.isCompact) 18.sp else 22.sp, Modifier.weight(1f)) {
                                showDetailsDialog = true
                            }
                            DashboardMetricTile("price", priceSummary, tileHeight, tileTitleSize, if (adaptive.isCompact && compactHeight) 16.sp else if (adaptive.isCompact) 18.sp else 22.sp, Modifier.weight(1f)) {
                                showPriceDialog = true
                            }
                            DashboardMetricTile("checkout", checkoutSummary, tileHeight, tileTitleSize, if (adaptive.isCompact && compactHeight) 16.sp else if (adaptive.isCompact) 18.sp else 22.sp, Modifier.weight(1f)) {
                                showCheckoutDialog = true
                            }
                        }

                        SaveButton(value = saveResultLabel ?: saveStamp, isCompact = adaptive.isCompact || compactHeight) {
                            saveCurrentProduct()
                        }
                        }
                    }
                }
            }
        }

    if (inputTarget != null) {
        DashboardInputDialog(
            title = when (inputTarget) {
                InputTarget.Title -> "Product Name"
                InputTarget.Batch -> "Batch Quantity *"
                InputTarget.Sale -> "Sale Quantity"
                InputTarget.Rent -> "Rent Quantity"
                null -> ""
            },
            value = inputBuffer,
            numericOnly = inputTarget != InputTarget.Title,
            showUndo = inputTarget == InputTarget.Sale || inputTarget == InputTarget.Rent,
            onValueChange = { inputBuffer = if (inputTarget == InputTarget.Title) formatProductTitle(it) else it.filter(Char::isDigit) },
            onUndo = { inputBuffer = inputInitialValue },
            onDismiss = { inputTarget = null },
            onConfirm = {
                when (inputTarget) {
                    InputTarget.Title -> onDraftChange(draft.copy(productTitle = formatProductTitle(inputBuffer).ifBlank { productTitle }))
                    InputTarget.Batch -> onDraftChange(draft.copy(batch = inputBuffer.toIntOrNull() ?: 0))
                    InputTarget.Sale -> onDraftChange(draft.copy(sale = inputBuffer.toIntOrNull() ?: 0))
                    InputTarget.Rent -> onDraftChange(draft.copy(rent = inputBuffer.toIntOrNull() ?: 0))
                    null -> Unit
                }
                inputTarget = null
            }
        )
    }

    if (showBackConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showBackConfirmDialog = false },
            containerColor = DashboardOrange,
            title = {},
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Confirm changes",
                        textAlign = TextAlign.Center,
                        style = dashboardTextStyle(30.sp, DashboardWhite, (-1.0).sp, FontWeight.Thin)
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
                        text = "No",
                        modifier = Modifier.clickable {
                            showBackConfirmDialog = false
                            onBack?.invoke()
                        },
                        style = dashboardTextStyle(24.sp, DashboardWhite, (-0.6).sp, FontWeight.Thin)
                    )
                    Text(
                        text = "Yes",
                        modifier = Modifier.clickable {
                            showBackConfirmDialog = false
                            saveCurrentProduct()
                        },
                        style = dashboardTextStyle(24.sp, DashboardWhite, (-1.0).sp, FontWeight.Bold)
                    )
                }
            },
            dismissButton = {},
            shape = RoundedCornerShape(28.dp)
        )
    }
    if (showDetailsDialog) {
        var vendorNameInput by remember { mutableStateOf(vendorName.takeUnless { it == "Vendor" }.orEmpty()) }
        var landingPriceInput by remember { mutableStateOf(blankWhenZero(vendorPrice)) }
        var vendorPhoneInput by remember { mutableStateOf(vendorPhone) }
        var vendorEmailInput by remember { mutableStateOf(vendorEmail) }
        val saveDetails = {
            onDraftChange(draft.copy(vendorName = formatProductTitle(vendorNameInput).ifBlank { "Vendor" }, vendorPhone = vendorPhoneInput.trim(), vendorEmail = vendorEmailInput.trim(), vendorPrice = landingPriceInput.toDoubleOrNull() ?: 0.0))
            showDetailsDialog = false
        }

        AlertDialog(
            onDismissRequest = { showDetailsDialog = false },
            title = { Text("Details", style = dashboardTextStyle(24.sp, DashboardText, (-0.8).sp)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    TextButton(onClick = { onDraftChange(draft.copy(vendorName = formatProductTitle(vendorNameInput).ifBlank { "Vendor" }, vendorPhone = vendorPhoneInput.trim(), vendorEmail = vendorEmailInput.trim(), vendorPrice = landingPriceInput.toDoubleOrNull() ?: 0.0)); reopenDetailsAfterDatePicker = true; showDetailsDialog = false; showDatePicker = true }) { Text("Received: $displayDate", style = dashboardTextStyle(18.sp, DashboardOrangeDark, (-0.4).sp)) }
                    LargeInputField(vendorNameInput, { vendorNameInput = formatProductTitle(it) }, "Vendor Name", autoFocus = true, onDone = saveDetails)
                    LargeInputField(landingPriceInput, { landingPriceInput = decimalInput(it) }, "Landing Price", keyboardType = KeyboardType.Decimal, onDone = saveDetails)
                    LargeInputField(vendorPhoneInput, { vendorPhoneInput = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' } }, "Phone", keyboardType = KeyboardType.Phone, onDone = saveDetails)
                    LargeInputField(vendorEmailInput, { vendorEmailInput = it }, "Email", onDone = saveDetails)
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showDetailsDialog = false }) { Text("Cancel", style = dashboardTextStyle(18.sp, DashboardHint, (-0.5).sp)) } },
            shape = RoundedCornerShape(28.dp),
            containerColor = DashboardWhite
        )
    }
    if (showPriceDialog) {
        val valueAdditionInput = priceValueAdditionInput
        val othersInput = priceOthersInput
        val markupInput = priceMarkupInput
        val beforeMarkupPrice = vendorPrice + (valueAdditionInput.toDoubleOrNull() ?: 0.0) + (othersInput.toDoubleOrNull() ?: 0.0)
        val priceResult = beforeMarkupPrice + (markupInput.toDoubleOrNull() ?: 0.0)
        val savePrice = {
            checkoutBasePrice = priceResult
            onDraftChange(draft.copy(sellingPrice = priceResult, priceValueAddition = valueAdditionInput, priceOthers = othersInput, priceMarkup = markupInput))
            showPriceDialog = false
        }

        AlertDialog(
            onDismissRequest = { showPriceDialog = false },
            title = { Text("Price", style = dashboardTextStyle(24.sp, DashboardText, (-0.8).sp)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(currencyText(priceResult), style = dashboardTextStyle(32.sp, DashboardOrangeDark, (-1.0).sp), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Text("Landing price ${currencyText(vendorPrice)}\nBefore markup ${currencyText(beforeMarkupPrice)}", style = dashboardTextStyle(16.sp, DashboardHint, (-0.3).sp))
                    LargeInputField(valueAdditionInput, { onDraftChange(draft.copy(priceValueAddition = decimalInput(it))) }, "Value Addition *", keyboardType = KeyboardType.Decimal, autoFocus = true, onDone = savePrice)
                    LargeInputField(othersInput, { onDraftChange(draft.copy(priceOthers = decimalInput(it))) }, "Others *", keyboardType = KeyboardType.Decimal, onDone = savePrice)
                    LargeInputField(markupInput, { onDraftChange(draft.copy(priceMarkup = decimalInput(it))) }, "Markup *", keyboardType = KeyboardType.Decimal, onDone = savePrice)
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showPriceDialog = false }) { Text("Cancel", style = dashboardTextStyle(18.sp, DashboardHint, (-0.5).sp)) } },
            shape = RoundedCornerShape(28.dp),
            containerColor = DashboardWhite
        )
    }
    if (showCheckoutDialog) {
        val quantityInput = checkoutQuantityInput
        val discountInput = checkoutDiscountInput
        val percentageInput = checkoutPercentageInput
        var lastEdited by remember { mutableStateOf("discount") }
        var checkoutEditorTarget by remember { mutableStateOf<String?>(null) }
        var checkoutEditorBuffer by remember { mutableStateOf("") }
        val quantityValue = quantityInput.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val beforeMarkupPrice = vendorPrice + (priceValueAdditionInput.toDoubleOrNull() ?: 0.0) + (priceOthersInput.toDoubleOrNull() ?: 0.0)
        val afterMarkupPrice = checkoutBasePrice
        val rawDiscount = discountInput.toDoubleOrNull() ?: 0.0
        val rawPercentage = percentageInput.toDoubleOrNull() ?: 0.0
        val perUnitDiscount = when {
            lastEdited == "percentage" -> afterMarkupPrice * (rawPercentage / 100.0)
            else -> rawDiscount
        }
        val subtotal = afterMarkupPrice * quantityValue
        val effectiveDiscount = perUnitDiscount * quantityValue
        val discountedUnitPrice = (afterMarkupPrice - perUnitDiscount).coerceAtLeast(0.0)
        val finalPercentage = when {
            afterMarkupPrice <= 0.0 -> 0.0
            else -> (perUnitDiscount / afterMarkupPrice) * 100.0
        }
        val finalCheckout = discountedUnitPrice * quantityValue
        val profitLoss = finalCheckout - (beforeMarkupPrice * quantityValue)
        val isOutOfStock = quantityValue > inStock
        val openCheckoutEditor: (String) -> Unit = { target ->
            checkoutEditorTarget = target
            checkoutEditorBuffer = when (target) {
                "Q" -> quantityInput
                "D" -> discountInput
                else -> percentageInput
            }
        }
        val applyCheckoutEditor = {
            when (checkoutEditorTarget) {
                "Q" -> checkoutQuantityInput = checkoutEditorBuffer.filter(Char::isDigit)
                "D" -> {
                    lastEdited = "discount"
                    checkoutDiscountInput = decimalInput(checkoutEditorBuffer)
                    checkoutPercentageInput = if (afterMarkupPrice > 0.0) formatCompactNumber(((checkoutDiscountInput.toDoubleOrNull() ?: 0.0) / afterMarkupPrice) * 100.0) else ""
                }
                "%" -> {
                    lastEdited = "percentage"
                    checkoutPercentageInput = decimalInput(checkoutEditorBuffer)
                    checkoutDiscountInput = if (afterMarkupPrice > 0.0) formatCompactNumber(afterMarkupPrice * ((checkoutPercentageInput.toDoubleOrNull() ?: 0.0) / 100.0)) else ""
                }
            }
            checkoutEditorTarget = null
        }

        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            title = {},
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Ashokvatika",
                            modifier = Modifier.align(Alignment.Center),
                            textAlign = TextAlign.Center,
                            style = dashboardTextStyle(28.sp, DashboardOrangeDark, (-1.0).sp, FontWeight.Bold)
                        )
                        Text(
                            "Back",
                            modifier = Modifier.align(Alignment.CenterEnd).clip(RoundedCornerShape(18.dp)).clickable { showCheckoutDialog = false }.padding(horizontal = 4.dp, vertical = 8.dp),
                            style = dashboardTextStyle(16.sp, DashboardHint, (-0.5).sp)
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().background(Color(0xFFF8F6F1), RoundedCornerShape(10.dp)).padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            CheckoutSheetCell("PRICE", modifier = Modifier.weight(1f), emphasis = true, align = TextAlign.Start)
                            Box(modifier = Modifier.weight(2f).background(DashboardWhite, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.CenterEnd) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                                    Text("\u20B9", style = dashboardTextStyle(22.sp, Color(0xFFFF8A00), (-0.3).sp, FontWeight.Normal))
                                    Text(formatCompactNumber(finalCheckout), style = dashboardTextStyle(39.sp, Color(0xFFFF8A00), (-1.0).sp, FontWeight.Thin))
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            CheckoutSheetCell("${formatCompactNumber(finalPercentage)}%", modifier = Modifier.weight(1f))
                            CheckoutSheetCell(currencyText(afterMarkupPrice), modifier = Modifier.weight(1f))
                            CheckoutSheetCell(currencyText(subtotal), modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            CheckoutSheetCell("Discount", modifier = Modifier.weight(2f), emphasis = true)
                            CheckoutSheetCell(currencyText(effectiveDiscount), modifier = Modifier.weight(1f), textColor = Color(0xFFD81B60))
                        }
                        CheckoutSheetCell("MRP", modifier = Modifier.fillMaxWidth(), emphasis = true, align = TextAlign.Start)
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            CheckoutSheetCell("Q", modifier = Modifier.weight(1f), emphasis = true)
                            CheckoutSheetCell(currencyText(afterMarkupPrice), modifier = Modifier.weight(1f), emphasis = true)
                            CheckoutSheetCell("%", modifier = Modifier.weight(1f), emphasis = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            CheckoutSheetCell(quantityValue.toString(), modifier = Modifier.weight(1f))
                            CheckoutSheetCell(currencyText(discountedUnitPrice), modifier = Modifier.weight(1f))
                            CheckoutSheetCell(formatCompactNumber(finalPercentage), modifier = Modifier.weight(1f))
                        }
                        CheckoutSheetCell("COST", modifier = Modifier.fillMaxWidth(), emphasis = true, align = TextAlign.Start)
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            CheckoutSheetCell("Q", modifier = Modifier.weight(1f), emphasis = true)
                            CheckoutSheetCell(currencyText(beforeMarkupPrice), modifier = Modifier.weight(1f), emphasis = true)
                            CheckoutSheetCell("P&L", modifier = Modifier.weight(1f), emphasis = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            CheckoutSheetCell(quantityValue.toString(), modifier = Modifier.weight(1f))
                            CheckoutSheetCell(currencyText(beforeMarkupPrice), modifier = Modifier.weight(1f))
                            CheckoutSheetCell(currencyText(profitLoss), modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CheckoutInputCard(label = "Q", value = quantityInput.ifBlank { quantityValue.toString() }, modifier = Modifier.weight(1f), onClick = { openCheckoutEditor("Q") })
                            CheckoutInputCard(label = "D", value = discountInput.ifBlank { formatCompactNumber(perUnitDiscount) }, modifier = Modifier.weight(1f), onClick = { openCheckoutEditor("D") })
                            CheckoutInputCard(label = "%", value = percentageInput.ifBlank { formatCompactNumber(finalPercentage) }, modifier = Modifier.weight(1f), onClick = { openCheckoutEditor("%") })
                        }
                        if (isOutOfStock) {
                            Text(
                                text = "Out of stock ${quantityValue}/$inStock",
                                style = dashboardTextStyle(14.sp, Color.White, (-0.2).sp),
                                modifier = Modifier.fillMaxWidth().background(Color(0xFFD05A3B), RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {},
            shape = RoundedCornerShape(28.dp),
            containerColor = DashboardWhite
        )

        if (checkoutEditorTarget != null) {
            DashboardInputDialog(
                title = when (checkoutEditorTarget) {
                    "Q" -> "Quantity"
                    "D" -> "Discount"
                    else -> "Percentage"
                },
                value = checkoutEditorBuffer,
                numericOnly = true,
                onValueChange = { checkoutEditorBuffer = if (checkoutEditorTarget == "Q") it.filter(Char::isDigit) else decimalInput(it) },
                onDismiss = { checkoutEditorTarget = null },
                onConfirm = applyCheckoutEditor
            )
        }
    }
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { onDraftChange(draft.copy(selectedDateMillis = it)) }
                    showDatePicker = false
                    if (reopenDetailsAfterDatePicker) {
                        reopenDetailsAfterDatePicker = false
                        showDetailsDialog = true
                    }
                }) { Text("Confirm Date", style = dashboardTextStyle(18.sp, DashboardOrangeDark, (-0.4).sp)) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false; reopenDetailsAfterDatePicker = false }) { Text("Cancel", style = dashboardTextStyle(18.sp, DashboardHint, (-0.4).sp)) } },
            shape = RoundedCornerShape(34.dp)
        ) {
            DatePicker(state = datePickerState, modifier = Modifier.padding(horizontal = 8.dp), title = null, headline = null, showModeToggle = false)
        }
    }

    if (cameraDenied) {
        AlertDialog(
            onDismissRequest = { cameraDenied = false },
            title = { Text("Camera Permission", style = dashboardTextStyle(22.sp, DashboardText, (-0.7).sp)) },
            text = { Text("Camera access is required to capture a product image.", style = dashboardTextStyle(18.sp, DashboardHint, (-0.4).sp)) },
            confirmButton = { TextButton(onClick = { cameraDenied = false }) { Text("Okay", style = dashboardTextStyle(18.sp, DashboardOrangeDark, (-0.4).sp)) } },
            shape = RoundedCornerShape(28.dp),
            containerColor = DashboardWhite
        )
    }
}

@Composable
private fun MinimalTopBar(onBack: (() -> Unit)?, isCompact: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(
            "Ashokvatika",
            style = dashboardTextStyle(if (isCompact) 32.sp else 36.sp, DashboardOrangeDark, (-1.2).sp, FontWeight.Bold)
        )
        Text(
            if (onBack != null) "Back" else "",
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable(enabled = onBack != null) { onBack?.invoke() }
                .padding(horizontal = 4.dp, vertical = 8.dp),
            style = dashboardTextStyle(if (isCompact) 16.sp else 18.sp, DashboardHint, (-0.5).sp)
        )
    }
}

@Composable
private fun ImageSelectorCard(photoUri: String?, showActions: Boolean, modifier: Modifier = Modifier, onImageClick: () -> Unit, onCameraClick: () -> Unit, onGalleryClick: () -> Unit, onDriveClick: () -> Unit) {
    Column(modifier = modifier.shadow(12.dp, RoundedCornerShape(34.dp), ambientColor = Color(0x10C66B2D), spotColor = Color(0x10C66B2D)).clip(RoundedCornerShape(34.dp)).background(DashboardSurface)) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f).clickable(enabled = photoUri != null) { onImageClick() }.background(Brush.verticalGradient(colors = listOf(Color(0xFFF7F5F0), Color(0xFFEFE7DB))))) {
            if (photoUri != null) {
                AsyncImage(model = photoUri, contentDescription = "Product image", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Column(modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Product Image", textAlign = TextAlign.Center, style = dashboardTextStyle(24.sp, DashboardText, (-1.0).sp, FontWeight.Normal))
                    Text("Open camera, gallery or Google Drive directly below", textAlign = TextAlign.Center, style = dashboardTextStyle(14.sp, DashboardHint, (-0.2).sp))
                }
            }
        }
        if (showActions) {
            Row(modifier = Modifier.fillMaxWidth().background(DashboardWhite).padding(horizontal = 8.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ImageActionButton("camera", Modifier.weight(1f), onCameraClick)
                ImageActionButton("gallery", Modifier.weight(1f), onGalleryClick)
                ImageActionButton("google drive", Modifier.weight(1f), onDriveClick)
            }
        }
    }
}

@Composable
private fun CheckoutSheetCell(text: String, modifier: Modifier = Modifier, large: Boolean = false, emphasis: Boolean = false, align: TextAlign = TextAlign.Center, textColor: Color = DashboardText) {
    Box(
        modifier = modifier.background(DashboardWhite, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = if (large) 10.dp else 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            textAlign = align,
            style = dashboardTextStyle(if (large) 28.sp else 18.sp, textColor, if (large) (-1.0).sp else (-0.3).sp, if (emphasis) FontWeight.Medium else FontWeight.Thin)
        )
    }
}

@Composable
private fun CheckoutInputCard(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(DashboardOrange).clickable { onClick() }.padding(horizontal = 8.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, style = dashboardTextStyle(22.sp, DashboardWhite, (-0.3).sp, FontWeight.Medium))
        Text(if (value.isBlank()) "0" else value, textAlign = TextAlign.Center, style = dashboardTextStyle(31.sp, DashboardWhite, (-1.0).sp, FontWeight.Thin))
    }
}

@Composable
private fun ImageActionButton(title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier = modifier.clip(RoundedCornerShape(22.dp)).background(DashboardWhite).clickable { onClick() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
        Text(text = title, textAlign = TextAlign.Center, style = dashboardTextStyle(14.sp, DashboardText, (-0.4).sp))
    }
}

@Composable
private fun DashboardMetricTile(title: String, value: String, tileHeight: Dp, titleSize: TextUnit, valueSize: TextUnit, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val glowElevation by animateDpAsState(10.dp, spring(dampingRatio = 0.88f, stiffness = 460f), label = "tile-glow")
    val tileScale by animateFloatAsState(1f, spring(dampingRatio = 0.9f, stiffness = 520f), label = "tile-scale")

    Column(
        modifier = modifier.scale(tileScale).height(tileHeight).shadow(glowElevation, RoundedCornerShape(28.dp), ambientColor = DashboardOrange.copy(alpha = 0.18f), spotColor = DashboardOrange.copy(alpha = 0.18f)).clip(RoundedCornerShape(28.dp)).background(Brush.verticalGradient(colors = listOf(DashboardOrange, DashboardOrangeDark))).clickable(interactionSource = interactionSource, indication = null) { onClick() }.padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start, style = dashboardTextStyle(titleSize, DashboardWhite, (-0.5).sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value.ifBlank { "0" }, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start, style = dashboardTextStyle(valueSize, DashboardWhite, (-1.2).sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SaveButton(value: String, isCompact: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val glowElevation by animateDpAsState(10.dp, spring(dampingRatio = 0.88f, stiffness = 460f), label = "save-glow")

    Row(modifier = Modifier.fillMaxWidth().shadow(glowElevation, RoundedCornerShape(28.dp), ambientColor = DashboardOrange.copy(alpha = 0.2f), spotColor = DashboardOrange.copy(alpha = 0.2f)).clip(RoundedCornerShape(28.dp)).background(Brush.horizontalGradient(listOf(DashboardOrange, DashboardOrangeDark))).clickable(interactionSource = interactionSource, indication = null) { onClick() }.padding(horizontal = 22.dp, vertical = if (isCompact) 16.dp else 20.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("save", style = dashboardTextStyle(if (isCompact) 15.sp else 18.sp, DashboardWhite, (-0.5).sp))
        Text(value, style = dashboardTextStyle(if (isCompact) 22.sp else 28.sp, DashboardWhite, (-1.1).sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CheckoutModeButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) DashboardOrangeDark else DashboardSurface)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = dashboardTextStyle(20.sp, if (selected) DashboardWhite else DashboardText, (-0.4).sp, FontWeight.Normal))
    }
}
@Composable
private fun DashboardInputDialog(title: String, value: String, numericOnly: Boolean, showUndo: Boolean = false, onValueChange: (String) -> Unit, onUndo: (() -> Unit)? = null, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val keyboardController = LocalSoftwareKeyboardController.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = dashboardTextStyle(24.sp, DashboardText, (-0.8).sp)) },
        text = {
            LargeInputField(value = value, onValueChange = onValueChange, label = title, keyboardType = if (numericOnly) KeyboardType.Number else KeyboardType.Text, showUndo = showUndo, onUndo = onUndo, autoFocus = true, onDone = { onConfirm(); keyboardController?.hide() })
        },
        confirmButton = if (numericOnly) ({}) else ({ TextButton(onClick = onConfirm) { Text("Apply", style = dashboardTextStyle(18.sp, DashboardOrangeDark, (-0.5).sp)) } }),
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", style = dashboardTextStyle(18.sp, DashboardHint, (-0.5).sp)) } },
        shape = RoundedCornerShape(28.dp),
        containerColor = DashboardWhite
    )
}

@Composable
private fun LargeInputField(value: String, onValueChange: (String) -> Unit, label: String, keyboardType: KeyboardType = KeyboardType.Text, showUndo: Boolean = false, onUndo: (() -> Unit)? = null, autoFocus: Boolean = false, onDone: (() -> Unit)? = null) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(autoFocus, label) { if (autoFocus) { delay(120); focusRequester.requestFocus(); keyboardController?.show() } }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
        label = { Text(text = label, style = dashboardTextStyle(17.sp, DashboardHint, (-0.2).sp)) },
        trailingIcon = if (showUndo && onUndo != null) ({ IconButton(onClick = onUndo) { Icon(imageVector = Icons.Outlined.Undo, contentDescription = "Undo", tint = DashboardHint) } }) else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        textStyle = dashboardTextStyle(28.sp, DashboardText, (-1.0).sp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DashboardOrangeDark, unfocusedBorderColor = DashboardStroke, focusedContainerColor = DashboardWhite, unfocusedContainerColor = DashboardWhite),
        shape = RoundedCornerShape(22.dp)
    )
}

private fun dashboardTextStyle(size: TextUnit, color: Color, letterSpacing: TextUnit, fontWeight: FontWeight = FontWeight.Thin) = TextStyle(fontFamily = DashboardFont, fontWeight = fontWeight, fontSize = size, letterSpacing = letterSpacing, color = color)
private fun formatShortDate(timeMillis: Long): String = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timeMillis))
private fun formatProductTitle(value: String): String { val trimmed = value.trimStart(); if (trimmed.isBlank()) return ""; return trimmed.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() } }
private fun formatCompactNumber(value: Double): String {
    val locale = Locale("en", "IN")
    val formatter = java.text.NumberFormat.getNumberInstance(locale)
    formatter.maximumFractionDigits = if (value % 1.0 == 0.0) 0 else 2
    formatter.minimumFractionDigits = 0
    return formatter.format(value)
}
private fun currencyText(value: Double): String = "\u20B9 ${formatCompactNumber(value)}"
private fun blankWhenZero(value: Double): String = if (value == 0.0) "" else formatCompactNumber(value)
private fun decimalInput(value: String): String { val filtered = value.filter { it.isDigit() || it == '.' }; return if (filtered.count { it == '.' } <= 1) filtered else filtered.dropLast(1) }
private fun formatStorageDate(timeMillis: Long): String = SimpleDateFormat("dd-MM-yy", Locale.getDefault()).format(Date(timeMillis))
private fun persistUriPermission(context: Context, uri: Uri) { runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
private fun createPersistentImageUri(context: Context): Uri { val imageDirectory = File(context.filesDir, "plant_images").apply { if (!exists()) mkdirs() }; val imageFile = File.createTempFile("dashboard_", ".jpg", imageDirectory); return androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile) }






































