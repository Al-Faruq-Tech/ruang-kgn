package com.ujereading.app.ui.screens

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.*
import androidx.compose.ui.res.stringResource
import com.ujereading.app.R
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun RegisterScreen(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLightRegister) // Use new register background
    ) {
        // Background Blobs
        RegisterBackgroundBlobs()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding()
        ) {
            // Header (Back Button)
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                // Title
                Text(
                    text = "Buat Akun Baru",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Text(
                    text = "Bergabunglah dengan ekosistem literasi modern.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMutedRegister,
                    modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
                )

                // Form
                RegisterForm(navController)

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Sudah punya akun? ",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Text(
                        "Masuk",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = AccentRegister,
                        modifier = Modifier.clickable { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
fun RegisterBackgroundBlobs() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Top Right pulse blob
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-80).dp)
                .alpha(pulseAlpha)
                .blur(80.dp)
                .background(AccentRegister.copy(alpha = 0.3f), CircleShape)
        )

        // Bottom Left static blob
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-80).dp, y = 80.dp)
                .blur(60.dp)
                .background(PrimaryRegister.copy(alpha = 0.2f), CircleShape)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterForm(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }


    val viewModel: com.ujereading.app.ui.viewmodel.AuthViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is com.ujereading.app.ui.viewmodel.AuthUiState.Success) {
            navController.navigate("home") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // Name
        RegisterInput(
            label = stringResource(R.string.name_label),
            value = name,
            onValueChange = { name = it },
            placeholder = stringResource(R.string.name_placeholder),
            icon = Icons.Outlined.Person
        )

        // Email
        RegisterInput(
            label = stringResource(R.string.email_label),
            value = email,
            onValueChange = { email = it },
            placeholder = stringResource(R.string.email_placeholder),
            icon = Icons.Outlined.Mail
        )

        // Password
        RegisterInput(
            label = stringResource(R.string.password_label),
            value = password,
            onValueChange = { password = it },
            placeholder = stringResource(R.string.password_placeholder),
            icon = Icons.Outlined.Lock,
            isPassword = true,
            isVisible = passwordVisible,
            onVisibilityChange = { passwordVisible = !passwordVisible }
        )
        
        // Password Strength Indicator
        if (password.isNotEmpty()) {
            val strength = calculatePasswordStrength(password)
            val color = when (strength) {
                0, 1 -> Color.Red
                2 -> Color(0xFFFFC107) // Amber
                3 -> Color.Blue
                4 -> Color(0xFF4CAF50) // Green
                else -> Color.Gray
            }
            val label = when (strength) {
                0, 1 -> "Lemah"
                2 -> "Sedang"
                3 -> "Kuat"
                4 -> "Sangat Kuat"
                else -> ""
            }
            
            Column(modifier = Modifier.padding(start = 12.dp, top = 2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.weight(1f).height(4.dp).background(color.copy(alpha = if(strength >= 1) 1f else 0.2f), RoundedCornerShape(2.dp)))
                    Box(modifier = Modifier.weight(1f).height(4.dp).background(color.copy(alpha = if(strength >= 2) 1f else 0.2f), RoundedCornerShape(2.dp)))
                    Box(modifier = Modifier.weight(1f).height(4.dp).background(color.copy(alpha = if(strength >= 3) 1f else 0.2f), RoundedCornerShape(2.dp)))
                    Box(modifier = Modifier.weight(1f).height(4.dp).background(color.copy(alpha = if(strength >= 4) 1f else 0.2f), RoundedCornerShape(2.dp)))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        
        // Confirm Password
        RegisterInput(
            label = stringResource(R.string.confirm_password_label),
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = stringResource(R.string.confirm_password_placeholder),
            icon = Icons.Outlined.Lock,
            isPassword = true,
            isVisible = confirmPasswordVisible,
            onVisibilityChange = { confirmPasswordVisible = !confirmPasswordVisible }
        )

        // Terms
        Row(
            modifier = Modifier.padding(top = 4.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(
                checked = termsAccepted,
                onCheckedChange = { termsAccepted = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = AccentRegister,
                    uncheckedColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    checkmarkColor = Color.White
                )
            )
            Text(
                text = "Saya setuju dengan Syarat dan Ketentuan yang berlaku.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 12.dp) // Adjust alignment with checkbox
            )
        }

        // Error Message
        if (uiState is com.ujereading.app.ui.viewmodel.AuthUiState.Error) {
             Text(
                text = (uiState as com.ujereading.app.ui.viewmodel.AuthUiState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        // Register Button with Gradient and Press Animation
        var isPressed by remember { mutableStateOf(false) }
        val buttonScale by animateFloatAsState(
            targetValue = if (isPressed) 0.97f else 1f,
            animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
            label = "buttonScale"
        )
        
        val isFormValid = name.isNotBlank() && email.isNotBlank() && 
                          password.isNotBlank() && confirmPassword.isNotBlank() &&
                          password == confirmPassword && termsAccepted
        val isLoading = uiState is com.ujereading.app.ui.viewmodel.AuthUiState.Loading
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(60.dp)
                .graphicsLayer { scaleX = buttonScale; scaleY = buttonScale }
                .shadow(
                    elevation = if (isPressed) 4.dp else 12.dp,
                    shape = RoundedCornerShape(30.dp),
                    spotColor = PrimaryRegister.copy(alpha = 0.4f)
                )
                .clip(RoundedCornerShape(30.dp))
                .background(
                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(PrimaryRegister, AccentRegister)
                    ),
                    alpha = if (isFormValid && !isLoading) 1f else 0.5f
                )
                .clickable(
                    enabled = isFormValid && !isLoading,
                    onClick = {
                        isPressed = true
                        viewModel.register(name, email, password)
                    },
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    "DAFTAR",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    ),
                    color = Color.White
                )
            }
        }
        
        // Reset press state
        LaunchedEffect(uiState) {
            if (uiState !is com.ujereading.app.ui.viewmodel.AuthUiState.Loading) {
                isPressed = false
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false,
    isVisible: Boolean = false,
    onVisibilityChange: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp)
        )
        
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)) },
            leadingIcon = { 
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)) 
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = onVisibilityChange) {
                        Icon(
                            if (isVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !isVisible) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(1.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.05f)),
            shape = CircleShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = AccentRegister,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            ),
            singleLine = true
        )
    }
}

private fun calculatePasswordStrength(password: String): Int {
    var strength = 0
    if (password.length >= 8) strength++
    if (password.any { it.isUpperCase() }) strength++
    if (password.any { it.isDigit() }) strength++
    if (password.any { !it.isLetterOrDigit() }) strength++
    return strength
}
