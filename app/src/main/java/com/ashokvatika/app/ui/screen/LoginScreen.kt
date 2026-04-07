package com.ashokvatika.app.ui.screen

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashokvatika.app.R
import com.ashokvatika.app.ui.theme.AshokvatikaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val ValidUsername = "admin"
private const val ValidPassword = "123"

private val PrivacyPolicyText = """
Ashokvatika Privacy Policy

Ashokvatika is an inventory management app for recording products, stock counts, vendor details, dates, and optional product photos.

Data you enter in the app, including product names, quantities, vendor details, and selected images, is stored locally on your device in the app's private database.

This app does not send your inventory data, vendor data, login entries, or photos to the developer's servers. The app does not use analytics SDKs, advertising SDKs, or third-party tracking tools.

Camera access is used only when you choose to capture a product image. Photo and document access is used only when you choose an image from your device or a document provider such as Google Drive.

If you use the share feature, the app shares only the information you choose through Android's system share sheet to the app or contact you select.

Data is kept on your device until you edit it, delete it, clear the app's storage, or uninstall the app. Images selected from other apps or cloud providers remain subject to those providers' own storage and retention practices.

Ashokvatika does not sell personal data and does not share personal data with third parties except when you explicitly initiate sharing from the app.

If you have privacy questions or requests, contact: info.crbons@mail.com

This policy may be updated when app features or legal requirements change.
""".trimIndent()

private val LoginBackground = Color(0xFFFBF8F4)
private val LoginTitle = Color(0xFFFF8A18)
private val LoginGreen = Color(0xFF57C26A)
private val LoginText = Color(0xFF2F3443)
private val LoginHint = Color(0xFFA1A7B6)
private val LoginGlass = Color(0xFFFFFFFF)
private val LoginButtonStart = Color(0xFFFFB254)
private val LoginButtonEnd = Color(0xFFFF8811)
private val LoginShadow = Color(0x22000000)
private val LoginFont = FontFamily.SansSerif
private val LoginHeaderTween = tween<Float>(durationMillis = 900, easing = LinearOutSlowInEasing)
private val LoginSlideTween = tween<Float>(durationMillis = 900, easing = LinearOutSlowInEasing)
private val LoginFieldTween = tween<Float>(durationMillis = 900, easing = LinearOutSlowInEasing)
private val LoginFooterTween = tween<Float>(durationMillis = 200, easing = LinearOutSlowInEasing)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    val adaptive = rememberAdaptiveLayoutInfo()
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val passwordFocusRequester = remember { FocusRequester() }
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var usernameVisible by rememberSaveable { mutableStateOf(true) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isSubmitting by rememberSaveable { mutableStateOf(false) }
    var showForgotDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    var showInvalidCredentialsDialog by rememberSaveable { mutableStateOf(false) }
    var helperMessage by rememberSaveable { mutableStateOf<String?>(null) }

    var logoVisible by remember { mutableStateOf(false) }
    var titleVisible by remember { mutableStateOf(false) }
    var userVisible by remember { mutableStateOf(false) }
    var passwordVisibleBlock by remember { mutableStateOf(false) }
    var footerVisible by remember { mutableStateOf(false) }
    var brandVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        logoVisible = true
        titleVisible = true
        delay(300)
        userVisible = true
        delay(180)
        passwordVisibleBlock = true
        delay(120)
        delay(220)
        footerVisible = true
        delay(250)
        brandVisible = true
    }

    val logoAlpha by animateFloatAsState(if (logoVisible) 1f else 0f, LoginFooterTween, label = "loginLogoAlpha")
    val logoSettleScale by animateFloatAsState(if (logoVisible) 1f else 0.88f, LoginHeaderTween, label = "loginLogoSettleScale")
    val logoMotion = rememberInfiniteTransition(label = "loginLogoMotion")
    val logoRotation by logoMotion.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loginLogoRotation"
    )
    val logoScale by logoMotion.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loginLogoScale"
    )
    val titleAlpha by animateFloatAsState(if (titleVisible) 1f else 0f, LoginHeaderTween, label = "loginTitleAlpha")
    val titleOffsetX by animateFloatAsState(if (titleVisible) 0f else -64f, LoginSlideTween, label = "loginTitleOffset")
    val userAlpha by animateFloatAsState(if (userVisible) 1f else 0f, LoginFieldTween, label = "loginUserAlpha")
    val userOffsetX by animateFloatAsState(if (userVisible) 0f else -64f, LoginFieldTween, label = "loginUserOffset")
    val passwordAlpha by animateFloatAsState(if (passwordVisibleBlock) 1f else 0f, LoginFieldTween, label = "loginPasswordAlpha")
    val passwordOffsetX by animateFloatAsState(if (passwordVisibleBlock) 0f else -64f, LoginFieldTween, label = "loginPasswordOffset")
    val footerAlpha by animateFloatAsState(if (footerVisible) 1f else 0f, LoginFooterTween, label = "loginFooterAlpha")
    val brandAlpha by animateFloatAsState(if (brandVisible) 1f else 0f, LoginFooterTween, label = "loginBrandAlpha")

    val submitLogin: () -> Unit = {
        when {
            username.isBlank() && password.isBlank() -> helperMessage = "Enter username and password."
            username.isBlank() -> helperMessage = "Username is required."
            password.isBlank() -> helperMessage = "Password is required."
            username != ValidUsername || password != ValidPassword -> {
                helperMessage = null
                showInvalidCredentialsDialog = true
                keyboardController?.hide()
            }
            else -> {
                helperMessage = null
                isSubmitting = true
                keyboardController?.hide()
                scope.launch {
                    delay(500)
                    isSubmitting = false
                    onLoginSuccess()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginBackground)
            .padding(horizontal = adaptive.horizontalPadding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(top = topInset + 10.dp, bottom = bottomInset + 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(if (adaptive.isCompact) 98.dp else 118.dp)
                    .graphicsLayer { alpha = logoAlpha; rotationZ = logoRotation; scaleX = logoScale * logoSettleScale; scaleY = logoScale * logoSettleScale },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Ashokvatika logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(10.dp, CircleShape, ambientColor = LoginShadow, spotColor = LoginShadow),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Ashokvatika",
                color = LoginTitle,
                fontSize = if (adaptive.isCompact) 40.sp else 48.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.2).sp,
                fontFamily = LoginFont,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha
                    translationX = titleOffsetX
                }
            )

            Spacer(modifier = Modifier.height(34.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = userAlpha
                        translationX = userOffsetX
                    }
            ) {
                FieldLabel("User name")
                Spacer(modifier = Modifier.height(10.dp))
                DesignTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        helperMessage = null
                    },
                    visible = usernameVisible,
                    onToggleVisibility = { usernameVisible = !usernameVisible },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onNext = { passwordFocusRequester.requestFocus() })
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = passwordAlpha
                        translationX = passwordOffsetX
                    }
            ) {
                FieldLabel("Password")
                Spacer(modifier = Modifier.height(10.dp))
                DesignTextField(
                    value = password,
                    onValueChange = {
                        password = it.filter(Char::isDigit)
                        helperMessage = null
                    },
                    visible = passwordVisible,
                    onToggleVisibility = { passwordVisible = !passwordVisible },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitLogin() }),
                    focusRequester = passwordFocusRequester
                )
            }

            if (helperMessage != null) {
                Text(
                    text = helperMessage.orEmpty(),
                    color = LoginText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.graphicsLayer { alpha = footerAlpha },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "powered by",
                    color = LoginHint,
                    fontSize = if (adaptive.isCompact) 13.sp else 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = LoginFont,
                    lineHeight = if (adaptive.isCompact) 13.sp else 15.sp
                )
                Image(
                    painter = painterResource(id = R.drawable.brandstock),
                    contentDescription = "BrandStock logo",
                    modifier = Modifier
                        .graphicsLayer { alpha = brandAlpha }
                        .width(if (adaptive.isCompact) 140.dp else 180.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Forgot password ?",
                color = LoginTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Thin,
                    fontFamily = LoginFont
                ),
                modifier = Modifier
                    .graphicsLayer { alpha = footerAlpha }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        helperMessage = null
                        showForgotDialog = true
                    }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "privacy policy",
                color = LoginTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Thin,
                    fontFamily = LoginFont
                ),
                modifier = Modifier
                    .graphicsLayer { alpha = footerAlpha }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showPrivacyDialog = true }
            )
        }
    }
    if (showInvalidCredentialsDialog) {
        AlertDialog(
            onDismissRequest = { showInvalidCredentialsDialog = false },
            containerColor = LoginButtonEnd,
            confirmButton = {},
            dismissButton = {},
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Oops!",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Thin,
                            fontFamily = LoginFont,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Retry",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Thin,
                            fontFamily = LoginFont,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(34.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "No",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Thin,
                                fontFamily = LoginFont
                            ),
                            modifier = Modifier.clickable {
                                showInvalidCredentialsDialog = false
                                password = ""
                            }
                        )
                        Text(
                            text = "Yes",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = LoginFont
                            ),
                            modifier = Modifier.clickable {
                                showInvalidCredentialsDialog = false
                                password = ""
                                passwordFocusRequester.requestFocus()
                            }
                        )
                    }
                }
            }
        )
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("OK")
                }
            },
            title = { Text("Forgot password") },
            text = {
                Text("Please contact the administrator to reset your password.")
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Close")
                }
            },
            title = { Text("Privacy Policy") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(PrivacyPolicyText)
                }
            }
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        color = LoginGreen,
        fontSize = 20.sp,
        fontWeight = FontWeight.Thin,
        fontFamily = LoginFont,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DesignTextField(
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions(),
    focusRequester: FocusRequester? = null
) {
    val transformation = if (visible) VisualTransformation.None else PasswordVisualTransformation()

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = LoginShadow, spotColor = LoginShadow),
        placeholder = {
            Text(text = "", color = Color.Transparent)
        },
        shape = RoundedCornerShape(22.dp),
        singleLine = true,
        visualTransformation = transformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = LoginTitle,
            fontWeight = FontWeight.Thin,
            fontFamily = LoginFont
        ),
        trailingIcon = {
            Icon(
                imageVector = if (visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                contentDescription = "Toggle visibility",
                tint = LoginGreen,
                modifier = Modifier.clickable { onToggleVisibility() }
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,
            focusedContainerColor = LoginGlass,
            unfocusedContainerColor = LoginGlass,
            cursorColor = LoginTitle,
            focusedTextColor = LoginTitle,
            unfocusedTextColor = LoginTitle
        )
    )
}

@Composable
private fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    isCompact: Boolean
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.White
        ),
        contentPadding = PaddingValues(),
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isCompact) 64.dp else 78.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp), ambientColor = LoginShadow, spotColor = LoginShadow)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(listOf(LoginButtonStart, LoginButtonEnd)),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Thin,
                    fontFamily = LoginFont
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginScreenPreview() {
    AshokvatikaTheme {
        LoginScreen(onLoginSuccess = {})
    }
}







