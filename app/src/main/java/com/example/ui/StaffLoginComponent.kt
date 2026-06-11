package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StaffProfileEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffLoginComponent(
    viewModel: BiometricViewModel,
    modifier: Modifier = Modifier
) {
    val staffProfiles by viewModel.staffProfiles.collectAsState()
    val scanState by viewModel.scanUiState.collectAsState()

    var selectedUsername by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPinMode by remember { mutableStateOf(false) }

    // On start, auto-choose first staff user
    LaunchedEffect(staffProfiles) {
        if (staffProfiles.isNotEmpty() && selectedUsername.isEmpty()) {
            selectedUsername = staffProfiles.first().username
        }
    }

    val currentStaff = staffProfiles.find { it.username == selectedUsername }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BioGateBg)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Logo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(BioGatePrimary)
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Shield",
                        tint = Color.White,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "BioGate",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = BioGateHeader,
                        letterSpacing = (-0.5).sp
                    )
                )
                Text(
                    text = "Secure Hospital Access Portal",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = BioGateSubtext,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            // Central card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(vertical = 24.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Clinical Staff Identity Sign-In",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = BioGateHeader
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Staff user dropdown selector
                    Text(
                        text = "SELECT ON-DUTY OPERATOR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BioGateSubtext,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(bottom = 6.dp)
                    )

                    var dropdownExpanded by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BioGateSoftPill)
                            .clickable { dropdownExpanded = true }
                            .border(1.dp, BioGateDivider, RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = currentStaff?.fullName ?: "Select Staff Member",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = BioGateText
                                )
                                Text(
                                    text = currentStaff?.role ?: "No Profile Available",
                                    fontSize = 10.sp,
                                    color = BioGateSubtext
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown icon",
                                tint = BioGateSubtext
                            )
                        }

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f).background(Color.White)
                        ) {
                            staffProfiles.forEach { staff ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(staff.fullName, fontWeight = FontWeight.Bold)
                                            Text(staff.role, fontSize = 11.sp, color = BioGateSubtext)
                                        }
                                    },
                                    onClick = {
                                        selectedUsername = staff.username
                                        dropdownExpanded = false
                                        errorMessage = null
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    if (!isPinMode) {
                        // Biometric Trigger Row
                        Text(
                            text = "AUTHENTICATE VIA BIO-SCANNER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BioGateSubtext,
                            modifier = Modifier
                                .align(Alignment.Start)
                                .padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BiometricAuthOptionButton(
                                icon = Icons.Filled.Face,
                                label = "Face Scan",
                                isRegistered = currentStaff?.hasFaceRegistered ?: false,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("staff_face_login"),
                                onClick = {
                                    viewModel.runStaffBiometricScan(selectedUsername, "FACE") { success ->
                                        if (!success) {
                                            errorMessage = "Face verification failed! Ensure biometric coordinates align."
                                        }
                                    }
                                }
                            )

                            BiometricAuthOptionButton(
                                icon = Icons.Filled.Fingerprint,
                                label = "Fingerprint",
                                isRegistered = currentStaff?.hasFingerprintRegistered ?: false,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("staff_finger_login"),
                                onClick = {
                                    viewModel.runStaffBiometricScan(selectedUsername, "FINGERPRINT") { success ->
                                        if (!success) {
                                            errorMessage = "Fingerprint credential not found! Try other biometric layer."
                                        }
                                    }
                                }
                            )

                            BiometricAuthOptionButton(
                                icon = Icons.Filled.BackHand,
                                label = "Palm Scan",
                                isRegistered = currentStaff?.hasPalmRegistered ?: false,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("staff_palm_login"),
                                onClick = {
                                    viewModel.runStaffBiometricScan(selectedUsername, "PALM") { success ->
                                        if (!success) {
                                            errorMessage = "Palm lines mismatch or not registered!"
                                        }
                                    }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Switch to PIN mode
                        Button(
                            onClick = { isPinMode = true; errorMessage = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = BioGatePrimary),
                            modifier = Modifier.testTag("staff_pin_switch")
                        ) {
                            Icon(Icons.Filled.KeyboardAlt, contentDescription = "PIN", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Staff Backup PIN Access", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        // Enter PIN Bypass
                        Text(
                            text = "ENTER 4-DIGIT SECURITY PIN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BioGateSubtext,
                            modifier = Modifier
                                .align(Alignment.Start)
                                .padding(bottom = 6.dp)
                        )

                        OutlinedTextField(
                            value = pinCode,
                            onValueChange = {
                                if (it.all { char -> char.isDigit() } && it.length <= 4) {
                                    pinCode = it
                                }
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("••••") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("staff_pin_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BioGatePrimary,
                                unfocusedBorderColor = BioGateDivider
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.checkStaffPasswordOrPin(
                                    username = selectedUsername,
                                    pin = pinCode,
                                    onSuccess = {
                                        errorMessage = null
                                    },
                                    onError = { err ->
                                        errorMessage = err
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BioGatePrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("staff_pin_login_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Authenticate Secure Access Key", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(
                            onClick = { isPinMode = false; pinCode = ""; errorMessage = null }
                        ) {
                            Text("Return to Biometric Scan Options", color = BioGateSubtext)
                        }
                    }
                }
            }

            // Footer Notice
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Encrypted",
                    tint = BioGateSubtext,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "AES-256 Encrypted Offline Session",
                    fontSize = 11.sp,
                    color = BioGateSubtext,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // BIOMETRIC SCANNING OVERLAY MODAL
        AnimatedVisibility(
            visible = (scanState is ScanUiState.Scanning),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val state = scanState as? ScanUiState.Scanning
            val progress = state?.progress ?: 0f
            val label = state?.statusMessage ?: "Loading Bio Systems..."

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .clickable(enabled = false) {}, // Consume events
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(32.dp)
                ) {
                    StaffScannerRing(progress = progress)

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "BIOMETRIC INITIALIZATION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BioGateActiveLight,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(4.dp)
                            .clip(CircleShape),
                        color = BioGateActiveLight,
                        trackColor = Color.White.copy(alpha = 0.2f),
                    )
                }
            }
        }
    }
}

@Composable
fun BiometricAuthOptionButton(
    icon: ImageVector,
    label: String,
    isRegistered: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .aspectRatio(0.9f)
            .clickable(enabled = isRegistered) { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isRegistered) BioGateSoftPill else BioGateDivider.copy(alpha = 0.4f)
        ),
        border = BorderStroke(1.dp, if (isRegistered) BioGateDivider else Color.Transparent),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isRegistered) BioGatePrimary else BioGateSubtext.copy(alpha = 0.5f),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isRegistered) BioGateHeader else BioGateSubtext.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isRegistered) "READY" else "NOT SET",
                fontSize = 8.sp,
                fontWeight = FontWeight.Black,
                color = if (isRegistered) Color(0xFF00875A) else BioGateSubtext.copy(alpha = 0.4f),
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun StaffScannerRing(progress: Float) {
    val infiniteTransition = rememberInfiniteTransition(label = "ringAnimation")
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .size(170.dp)
            .border(2.dp, Color.White.copy(alpha = 0.1f), CircleShape)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Rotating tech segment rings
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(2.dp, Brush.sweepGradient(
                    colors = listOf(
                        BioGateActiveLight, 
                        Color.Transparent, 
                        BioGatePrimary, 
                        Color.Transparent
                    )
                ), CircleShape)
        )

        // Horizontal laser lines
        val pulseY = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            pulseY.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize(0.85f)
                .clip(CircleShape)
                .background(BioGatePrimary.copy(alpha = 0.15f))
        ) {
            Icon(
                imageVector = Icons.Filled.FilterCenterFocus,
                contentDescription = "Center Focus",
                tint = BioGateActiveLight.copy(alpha = 0.4f),
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.Center)
            )

            // Scanning horizontal laser bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = (140.dp * pulseY.value))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                BioGateActiveLight,
                                Color.White,
                                BioGateActiveLight,
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}
