package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import java.io.File
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PatientVaultComponent(
    viewModel: BiometricViewModel,
    modifier: Modifier = Modifier
) {
    val loggedInStaff by viewModel.loggedInStaff.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(BioGateBg),
        bottomBar = {
            BioGateBottomNavigation(
                activeTab = activeTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BioGateBg)
        ) {
            // BioGate Header
            BioGateHeaderBar(
                staff = loggedInStaff,
                onLogout = { viewModel.logout() }
            )

            // Dynamic view loading depending on tab
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (activeTab) {
                    "SCAN" -> PatientScanTab(viewModel)
                    "VAULT" -> PatientRegistryTab(viewModel)
                    "LOGS" -> SecurityLogsTab(viewModel)
                    "INTEGRATIONS" -> ERPIntegrationTab(viewModel)
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: TOP HEADER BAR
// ==========================================
@Composable
fun BioGateHeaderBar(
    staff: StaffProfileEntity?,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(1.dp, BioGateDivider, RectangleShape)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "BioGate",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = BioGateHeader,
                    letterSpacing = (-0.5).sp
                )
            )
            staff?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00875A))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${it.fullName} • ${it.role}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BioGateSubtext
                    )
                }
            }
        }

        // Logout Session Button
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .height(36.dp)
                .testTag("staff_logout_button"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
            border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.3f))
        ) {
            Icon(Icons.Filled.Logout, contentDescription = "Exit", modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Logout", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// COMPOSABLE: BOTTOM NAVIGATION TAB
// ==========================================
@Composable
fun BioGateBottomNavigation(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(1.dp, BioGateDivider, RectangleShape)
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Filled.FilterCenterFocus,
                label = "Scan",
                isActive = activeTab == "SCAN",
                testTag = "scan_nav_tab",
                onClick = { onTabSelected("SCAN") }
            )
            BottomNavItem(
                icon = Icons.Filled.FolderShared,
                label = "Vault",
                isActive = activeTab == "VAULT",
                testTag = "vault_nav_tab",
                onClick = { onTabSelected("VAULT") }
            )
            BottomNavItem(
                icon = Icons.Filled.History,
                label = "Logs",
                isActive = activeTab == "LOGS",
                testTag = "logs_nav_tab",
                onClick = { onTabSelected("LOGS") }
            )
            BottomNavItem(
                icon = Icons.Filled.Dns,
                label = "ERP Link",
                isActive = activeTab == "INTEGRATIONS",
                testTag = "erp_nav_tab",
                onClick = { onTabSelected("INTEGRATIONS") }
            )
        }
    }
}

@Composable
fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isActive) BioGateActiveLight else Color.Transparent)
                    .padding(horizontal = 18.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) BioGateHeader else BioGateSubtext,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) BioGateHeader else BioGateSubtext
            )
        }
    }
}

// ==========================================
// TAB CONTENT: PATIENT SCAN TAB
// ==========================================
@Composable
fun PatientScanTab(viewModel: BiometricViewModel) {
    val scanType by viewModel.selectedBiometricType.collectAsState()
    val scanUiState by viewModel.scanUiState.collectAsState()
    val preset by viewModel.simulationPreset.collectAsState()

    var enrollmentMessage by remember { mutableStateOf<String?>(null) }
    var enrollmentError by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Biometric Switcher Bar (Directly representing the beautiful selection zone)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BioGateSoftPill),
            border = BorderStroke(1.dp, BioGateDivider)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    Pair("PALM", Icons.Filled.BackHand),
                    Pair("FACE", Icons.Filled.Face),
                    Pair("RETINA", Icons.Filled.Visibility),
                    Pair("FINGERPRINT", Icons.Filled.Fingerprint)
                ).forEach { (type, icon) ->
                    val isActive = scanType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isActive) BioGateActiveLight else Color.Transparent)
                            .clickable {
                                viewModel.selectBiometricType(type)
                                enrollmentMessage = null
                                enrollmentError = null
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = icon,
                                contentDescription = type,
                                tint = if (isActive) BioGateHeader else BioGateSubtext,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = type.lowercase().replaceFirstChar { it.uppercase() },
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isActive) BioGateHeader else BioGateSubtext
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Targets simulator selector (Critical for clean simulated matching)
        Text(
            text = "BIOMETRIC SOURCE TARGET SIMULATOR",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = BioGateSubtext,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
        )

        var expandedPresets by remember { mutableStateOf(false) }
        val presetsMap = remember {
            mapOf(
                "eleanor_retina" to "Eleanor Vance (Retina Signatures)",
                "eleanor_finger" to "Eleanor Vance (Fingerprint Signatures)",
                "arthur_palm" to "Arthur Pendelton (Palm Major Lines)",
                "arthur_face" to "Arthur Pendelton (3D Face Mesh)",
                "zahra_retina" to "Zahra Al-Jamil (Optic Nerve Disc Map)",
                "UNKNOWN" to "Unregistered Layout (Trigger New Patient Enroll Flow)"
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, BioGateDivider, RoundedCornerShape(12.dp))
                .background(Color.White)
                .clickable { expandedPresets = true }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = presetsMap[preset] ?: "Select Simulation Source",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = BioGateText
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = BioGateSubtext)
            }

            DropdownMenu(
                expanded = expandedPresets,
                onDismissRequest = { expandedPresets = false },
                modifier = Modifier.fillMaxWidth(0.9f).background(Color.White)
            ) {
                presetsMap.forEach { (key, display) ->
                    DropdownMenuItem(
                        text = { Text(display, fontSize = 13.sp) },
                        onClick = {
                            viewModel.setSimulationPreset(key)
                            expandedPresets = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // MAIN SCANING RING FRAME (Matches HTML look and feel)
        Box(
            modifier = Modifier
                .size(240.dp)
                .border(1.dp, BioGatePrimary.copy(alpha = 0.2f), RoundedCornerShape(48.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(40.dp))
                    .background(BioGateSoftPill.copy(alpha = 0.5f))
                    .border(1.dp, BioGatePrimary.copy(alpha = 0.1f), RoundedCornerShape(40.dp)),
                contentAlignment = Alignment.Center
            ) {
                val circleColor = if (scanUiState is ScanUiState.SuccessPatient) Color(0xFF00875A).copy(alpha = 0.1f) else BioGatePrimary.copy(alpha = 0.05f)
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.85f)
                        .clip(CircleShape)
                        .background(circleColor),
                    contentAlignment = Alignment.Center
                ) {
                    val iconToUse = when (scanType) {
                        "FACE" -> Icons.Filled.Face
                        "FINGERPRINT" -> Icons.Filled.Fingerprint
                        "PALM" -> Icons.Filled.BackHand
                        else -> Icons.Filled.Visibility
                    }

                    Icon(
                        imageVector = iconToUse,
                        contentDescription = "Active scanning target",
                        tint = if (scanUiState is ScanUiState.SuccessPatient) Color(0xFF00875A) else BioGatePrimary,
                        modifier = Modifier.size(80.dp)
                    )

                    // Moving visual scanner line overlay
                    if (scanUiState is ScanUiState.Scanning) {
                        val infiniteOffset = rememberInfiniteTransition(label = "laser")
                        val lineOffset by infiniteOffset.animateFloat(
                            initialValue = 0f,
                            targetValue = 180f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1400, easing = EaseInOutCubic),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "lineOffset"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .align(Alignment.TopCenter)
                                .offset(y = lineOffset.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            BioGatePrimary,
                                            Color.White,
                                            BioGatePrimary,
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Scanner feedback display
        val stateMsg = when (scanUiState) {
            is ScanUiState.Idle -> "Scan Sensor Unit Standby"
            is ScanUiState.Scanning -> (scanUiState as ScanUiState.Scanning).statusMessage
            is ScanUiState.SuccessPatient -> "Match Confirmed (100% Secure Auth)"
            else -> "Ready to Capture"
        }
        val stateDesc = when (scanUiState) {
            is ScanUiState.Idle -> "Align bio-target and initiate terminal query"
            is ScanUiState.Scanning -> ""
            is ScanUiState.SuccessPatient -> "Fetched decrypted index securely from database."
            is ScanUiState.ScanFailed -> (scanUiState as ScanUiState.ScanFailed).message
            else -> ""
        }

        Text(
            text = stateMsg,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (scanUiState is ScanUiState.SuccessPatient) Color(0xFF00875A) else BioGateHeader,
            textAlign = TextAlign.Center
        )
        if (stateDesc.isNotEmpty()) {
            Text(
                text = stateDesc,
                fontSize = 12.sp,
                color = if (scanUiState is ScanUiState.ScanFailed) Color(0xFFD32F2F) else BioGateSubtext,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // PRIMARY ACTION BUTTON
        Button(
            onClick = {
                viewModel.runPatientBiometricScan()
                enrollmentMessage = null
                enrollmentError = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("verify_fetch_button"),
            colors = ButtonDefaults.buttonColors(containerColor = BioGatePrimary),
            shape = RoundedCornerShape(26.dp),
            enabled = scanUiState !is ScanUiState.Scanning
        ) {
            Icon(Icons.Filled.Storage, contentDescription = "Match DB")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Verify & Fetch Patient Record", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // DECISION RESOLUTION VIEWS
        when (scanUiState) {
            is ScanUiState.SuccessPatient -> {
                val success = scanUiState as ScanUiState.SuccessPatient
                PatientMatchedRecordCard(
                    patient = success.patient,
                    biometric = success.biometric,
                    confidence = success.confidence,
                    payload = success.integrationPayload
                )
            }
            is ScanUiState.ScanFailed -> {
                // If scan fails, allow Operator to register patient inside modal/card!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9E6)),
                    border = BorderStroke(1.dp, Color(0xFFF5B041).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = "Alert", tint = Color(0xFFD35400))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Biometric Enroll Flow",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7E5109)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "To register or pair a new patient with this active sensor scan, click enrolling shortcut below.",
                            fontSize = 12.sp,
                            color = Color(0xFF7E5109)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                viewModel.selectTab("VAULT")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD35400)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp).testTag("enroll_shortcut_button")
                        ) {
                            Text("Fast Enrolment: Register New Patient", fontSize = 11.sp)
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

// ==========================================
// CARD: DISPLAY PATIENT MATCHED RECORD
// ==========================================
@Composable
fun PatientMatchedRecordCard(
    patient: PatientEntity,
    biometric: PatientBiometricEntity,
    confidence: Float,
    payload: String
) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFD1E4FF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Patient main detail row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "${patient.firstName} ${patient.lastName}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = BioGateHeader
                        )
                    )
                    Text(
                        text = "MRN: ${patient.mrn}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BioGatePrimary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE2F0D9))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Confidence: %.2f%%".format(confidence),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF385723)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = BioGateDivider)
            Spacer(modifier = Modifier.height(16.dp))

            // Bio Parameters grid
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DATE OF BIRTH", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                    Text(patient.dateOfBirth, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("BLOOD CLASSIFICATION", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                    Text(patient.bloodType, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFC00000))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("ACTIVE CLINICAL ADMISSION REASON", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
            Text(patient.admissionReason, fontWeight = FontWeight.Medium, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4D6))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Dangerous, contentDescription = "Clinical Warning", tint = Color(0xFFC00000))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("CRITICAL MEDICAL ALERTS & ALLERGIES", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC00000))
                        Text(patient.allergies, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFC00000))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = BioGateDivider)
            Spacer(modifier = Modifier.height(16.dp))

            Text("HL7 COMPLIANT FHIR JSON EXPORT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
            Spacer(modifier = Modifier.height(8.dp))

            // HL7 JSON Output Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 140.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BioGateSoftPill)
                    .border(1.dp, BioGateDivider, RoundedCornerShape(8.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                Text(
                    text = payload,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = BioGateText
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(payload))
                        copied = true
                    },
                    modifier = Modifier.weight(1f).height(40.dp).testTag("copy_payload_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = BioGateSoftPill, contentColor = BioGateHeader),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Filled.CheckCircle else Icons.Filled.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (copied) "Copied!" else "Copy FHIR JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        // Simply opens options or updates webhook state
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BioGateActiveLight, contentColor = BioGatePrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = "Sync", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Auto ERP Sync", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// TAB CONTENT: PATIENT REGISTRY & VAULT TAB
// ==========================================
@Composable
fun PatientRegistryTab(viewModel: BiometricViewModel) {
    val patients by viewModel.patients.collectAsState()
    val activeSensor by viewModel.selectedBiometricType.collectAsState()

    var patientsQuery by remember { mutableStateOf("") }
    var isCreatingPatient by remember { mutableStateOf(false) }

    // Forms fields
    val fName by viewModel.newPatientFirstName.collectAsState()
    val lName by viewModel.newPatientLastName.collectAsState()
    val dob by viewModel.newPatientDob.collectAsState()
    val bloodType by viewModel.newPatientBloodType.collectAsState()
    val allergies by viewModel.newPatientAllergies.collectAsState()
    val admissionReason by viewModel.newPatientAdmissionReason.collectAsState()

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Client-side visual forms validation errors
    var fNameError by remember { mutableStateOf<String?>(null) }
    var lNameError by remember { mutableStateOf<String?>(null) }
    var dobError by remember { mutableStateOf<String?>(null) }
    var bloodTypeError by remember { mutableStateOf<String?>(null) }
    var allergiesError by remember { mutableStateOf<String?>(null) }
    var admissionReasonError by remember { mutableStateOf<String?>(null) }

    // Forms validation logic helper
    val checkFormInputAndSetErrors = {
        var isClean = true

        // First Name Validation
        val tFName = fName.trim()
        val namePattern = Regex("^[a-zA-Z\\s'-]+$")
        if (tFName.isEmpty()) {
            fNameError = "First name is required"
            isClean = false
        } else if (!namePattern.matches(tFName)) {
            fNameError = "Only letters, spaces, hyphens, and apostrophes allowed"
            isClean = false
        } else {
            fNameError = null
        }

        // Last Name Validation
        val tLName = lName.trim()
        if (tLName.isEmpty()) {
            lNameError = "Last name is required"
            isClean = false
        } else if (!namePattern.matches(tLName)) {
            lNameError = "Only letters, spaces, hyphens, and apostrophes allowed"
            isClean = false
        } else {
            lNameError = null
        }

        // DOB Validation
        val tDob = dob.trim()
        val dobPattern = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        if (tDob.isEmpty()) {
            dobError = "Date of birth is required"
            isClean = false
        } else if (!dobPattern.matches(tDob)) {
            dobError = "Format must be YYYY-MM-DD"
            isClean = false
        } else {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
                val parsedDate = sdf.parse(tDob)
                if (parsedDate == null) {
                    dobError = "Please enter a valid date"
                    isClean = false
                } else {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse("2026-06-11")!!
                    val minDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse("1900-01-01")!!
                    if (parsedDate.after(today)) {
                        dobError = "Birth date cannot be in the future"
                        isClean = false
                    } else if (parsedDate.before(minDate)) {
                        dobError = "Birth date cannot be before 1900-01-01"
                        isClean = false
                    } else {
                        dobError = null
                    }
                }
            } catch (e: Exception) {
                dobError = "Please enter a valid date"
                isClean = false
            }
        }

        // Blood Type Validation
        val tBlood = bloodType.trim().uppercase()
        val canonicalTypes = setOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        if (tBlood.isEmpty()) {
            bloodTypeError = "Blood classification is required"
            isClean = false
        } else if (!canonicalTypes.contains(tBlood)) {
            bloodTypeError = "Must be: A+, A-, B+, B-, AB+, AB-, O+ or O-"
            isClean = false
        } else {
            bloodTypeError = null
        }

        // Allergies Validation
        val tAllergies = allergies.trim()
        if (tAllergies.isEmpty()) {
            allergiesError = "Allergies state required (type 'None' if none)"
            isClean = false
        } else {
            allergiesError = null
        }

        // Admission Reason Validation
        val tAdmission = admissionReason.trim()
        if (tAdmission.isEmpty()) {
            admissionReasonError = "Admission Reason is required"
            isClean = false
        } else {
            admissionReasonError = null
        }

        isClean
    }

    val filteredPatients = patients.filter {
        val fullName = "${it.firstName} ${it.lastName}".lowercase()
        fullName.contains(patientsQuery.lowercase()) || it.mrn.contains(patientsQuery.lowercase())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (!isCreatingPatient) {
            // Patient List Search Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Secure Patients Ledger", fontWeight = FontWeight.Bold, color = BioGateHeader, fontSize = 18.sp)
                    Text("Local SQLite database repository", fontSize = 11.sp, color = BioGateSubtext)
                }

                Button(
                    onClick = {
                        isCreatingPatient = true
                        errorMessage = null
                        statusMessage = null
                        fNameError = null
                        lNameError = null
                        dobError = null
                        bloodTypeError = null
                        allergiesError = null
                        admissionReasonError = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BioGatePrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("open_register_patient_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                    Text("Enroll Patient", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Search textfield
            OutlinedTextField(
                value = patientsQuery,
                onValueChange = { patientsQuery = it },
                placeholder = { Text("Search MRN, Name...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BioGateSubtext) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("search_ledger_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BioGatePrimary,
                    unfocusedBorderColor = BioGateDivider
                )
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredPatients.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = "Empty Ledger", tint = BioGateSubtext.copy(alpha = 0.5f), modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No patients match query criteria", color = BioGateSubtext, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                items(filteredPatients) { pat ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BioGateDivider)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${pat.firstName} ${pat.lastName}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BioGateHeader)
                                    Text("MRN ID: ${pat.mrn}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BioGatePrimary)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(BioGateActiveLight)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(pat.bloodType, fontSize = 10.sp, fontWeight = FontWeight.Black, color = BioGatePrimary)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = BioGateDivider.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("DATE OF BIRTH", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                                    Text(pat.dateOfBirth, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("MEDICAL ALLERGIES", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                                    Text(pat.allergies, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC00000))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("REASON FOR ADMISSION", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                            Text(pat.admissionReason, fontSize = 12.sp)

                            Spacer(modifier = Modifier.height(10.dp))
                            // Delete record shortcut
                            TextButton(
                                onClick = {
                                    viewModel.deletePatient(pat)
                                },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.align(Alignment.End),
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC00000))
                            ) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Remove Registry Details", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        } else {
            // Patient Enrolment Form Screen
            Text("Physiological Identity Binding", fontWeight = FontWeight.Bold, color = BioGateHeader, fontSize = 18.sp)
            Text("Register a new patient and automatically bind $activeSensor biometric structure into Room DB.", fontSize = 11.sp, color = BioGateSubtext)

            Spacer(modifier = Modifier.height(16.dp))

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
            }
            statusMessage?.let {
                Text(it, color = Color(0xFF00875A), fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fName,
                        onValueChange = {
                            viewModel.newPatientFirstName.value = it
                            fNameError = if (it.trim().isEmpty()) "First name is required"
                                else if (!Regex("^[a-zA-Z\\s'-]+$").matches(it.trim())) "Only letters, spaces, hyphens and apostrophes allowed"
                                else null
                        },
                        label = { Text("First Name") },
                        isError = fNameError != null,
                        supportingText = fNameError?.let { { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } },
                        modifier = Modifier.weight(1f).testTag("new_patient_first_name"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BioGatePrimary,
                            unfocusedBorderColor = BioGateDivider
                        )
                    )
                    OutlinedTextField(
                        value = lName,
                        onValueChange = {
                            viewModel.newPatientLastName.value = it
                            lNameError = if (it.trim().isEmpty()) "Last name is required"
                                else if (!Regex("^[a-zA-Z\\s'-]+$").matches(it.trim())) "Only letters, spaces, hyphens and apostrophes allowed"
                                else null
                        },
                        label = { Text("Last Name") },
                        isError = lNameError != null,
                        supportingText = lNameError?.let { { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } },
                        modifier = Modifier.weight(1f).testTag("new_patient_last_name"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BioGatePrimary,
                            unfocusedBorderColor = BioGateDivider
                        )
                    )
                }
 
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = {
                            viewModel.newPatientDob.value = it
                            dobError = if (it.trim().isEmpty()) "Date of birth is required"
                                else if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(it.trim())) "Format must be YYYY-MM-DD"
                                else {
                                    try {
                                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
                                        val parsedDate = sdf.parse(it.trim())
                                        if (parsedDate == null) {
                                            "Please enter a valid calendar date"
                                        } else {
                                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse("2026-06-11")!!
                                            val minDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse("1900-01-01")!!
                                            if (parsedDate.after(today)) {
                                                "Birth date cannot be in the future"
                                            } else if (parsedDate.before(minDate)) {
                                                "Birth date cannot be before 1900-01-01"
                                            } else {
                                                null
                                            }
                                        }
                                    } catch (e: Exception) {
                                        "Please enter a valid calendar date"
                                    }
                                }
                        },
                        label = { Text("DOB (yyyy-mm-dd)") },
                        isError = dobError != null,
                        supportingText = dobError?.let { { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } },
                        modifier = Modifier.weight(1f).testTag("new_patient_dob"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BioGatePrimary,
                            unfocusedBorderColor = BioGateDivider
                        )
                    )
 
                    OutlinedTextField(
                        value = bloodType,
                        onValueChange = {
                            viewModel.newPatientBloodType.value = it
                            val canonicalTypes = setOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
                            bloodTypeError = if (it.trim().isEmpty()) "Blood classification is required"
                                else if (!canonicalTypes.contains(it.trim().uppercase())) "A+, A-, B+, B-, AB+, AB-, O+ or O-"
                                else null
                        },
                        label = { Text("Blood Type") },
                        isError = bloodTypeError != null,
                        supportingText = bloodTypeError?.let { { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } },
                        modifier = Modifier.weight(1f).testTag("new_patient_blood_type"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BioGatePrimary,
                            unfocusedBorderColor = BioGateDivider
                        )
                    )
                }
 
                OutlinedTextField(
                    value = allergies,
                    onValueChange = {
                        viewModel.newPatientAllergies.value = it
                        allergiesError = if (it.trim().isEmpty()) "Allergies state required (type 'None' if none)" else null
                    },
                    label = { Text("Drug Alerts & Allergies") },
                    isError = allergiesError != null,
                    supportingText = allergiesError?.let { { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } },
                    modifier = Modifier.fillMaxWidth().testTag("new_patient_allergies"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BioGatePrimary,
                        unfocusedBorderColor = BioGateDivider
                    )
                )
 
                OutlinedTextField(
                    value = admissionReason,
                    onValueChange = {
                        viewModel.newPatientAdmissionReason.value = it
                        admissionReasonError = if (it.trim().isEmpty()) "Admission Reason is required" else null
                    },
                    label = { Text("Clinical Admission Reason") },
                    isError = admissionReasonError != null,
                    supportingText = admissionReasonError?.let { { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } },
                    modifier = Modifier.fillMaxWidth().testTag("new_patient_admission_reason"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BioGatePrimary,
                        unfocusedBorderColor = BioGateDivider
                    )
                )
 
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BioGateActiveLight.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.FilterCenterFocus, contentDescription = null, tint = BioGatePrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("AUTOMATIC BIOMETRIC LOCK ON ENROLL", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BioGatePrimary)
                            Text("Enrolling triggers immediate sub-dermal scanning and pairs $activeSensor structure into the patient credentials block.", fontSize = 11.sp, color = BioGateHeader)
                        }
                    }
                }
 
                Spacer(modifier = Modifier.height(10.dp))
 
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { isCreatingPatient = false },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Cancel", color = BioGateSubtext)
                    }
 
                    Button(
                        onClick = {
                            if (checkFormInputAndSetErrors()) {
                                viewModel.enrollPatientWithBiometrics(
                                    onSuccess = { msg ->
                                        statusMessage = msg
                                        errorMessage = null
                                        isCreatingPatient = false
                                        // Reset errors on success
                                        fNameError = null
                                        lNameError = null
                                        dobError = null
                                        bloodTypeError = null
                                        allergiesError = null
                                        admissionReasonError = null
                                    },
                                    onError = { err ->
                                        errorMessage = err
                                        statusMessage = null
                                    }
                                )
                            } else {
                                errorMessage = "Please correct the highlighted validation errors before securing credentials."
                                statusMessage = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BioGatePrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.5f).height(48.dp).testTag("enroll_patient_submit_button")
                    ) {
                        Text("Lock & Register Bio", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB CONTENT: LOG CHRONOLOGICAL AUDITING
// ==========================================
@Composable
fun SecurityLogsTab(viewModel: BiometricViewModel) {
    val logs by viewModel.scanLogs.collectAsState()
    val context = LocalContext.current
    var showPdfReportDialog by remember { mutableStateOf(false) }
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") } // ALL, SUCCESS, FAILED
    var modalityFilter by remember { mutableStateOf("ALL") } // ALL, RETINA, FACE, FINGERPRINT, PALM, PIN

    // Calculate metrics based on ALL logs (total history of attempts)
    val totalAttempts = logs.size
    val successLogs = logs.count { it.outcome == "MATCHED" || it.outcome == "STAFF_AUTHORIZED" }
    val failedLogs = logs.count { it.outcome == "NO_MATCH" || it.outcome == "STAFF_DENIED" }
    val successRate = if (totalAttempts > 0) (successLogs.toFloat() / totalAttempts * 100).toInt() else 100

    // Filtered logs
    val filteredLogs = logs.filter { log ->
        val matchesSearch = log.subjectName.contains(searchQuery, ignoreCase = true) ||
                log.operatorUsername.contains(searchQuery, ignoreCase = true) ||
                log.identityRef.contains(searchQuery, ignoreCase = true)
        
        val matchesStatus = when (statusFilter) {
            "SUCCESS" -> log.outcome == "MATCHED" || log.outcome == "STAFF_AUTHORIZED"
            "FAILED" -> log.outcome == "NO_MATCH" || log.outcome == "STAFF_DENIED"
            else -> true
        }

        val matchesModality = when (modalityFilter) {
            "RETINA" -> log.scannedBiometricType.equals("RETINA", ignoreCase = true)
            "FACE" -> log.scannedBiometricType.equals("FACE", ignoreCase = true)
            "FINGERPRINT" -> log.scannedBiometricType.equals("FINGERPRINT", ignoreCase = true)
            "PALM" -> log.scannedBiometricType.equals("PALM", ignoreCase = true)
            "PIN" -> log.scannedBiometricType.equals("BACKUP_PIN", ignoreCase = true)
            else -> true
        }

        matchesSearch && matchesStatus && matchesModality
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Dashboard Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Recent Access Audit Log",
                    fontWeight = FontWeight.Bold,
                    color = BioGateHeader,
                    fontSize = 20.sp,
                    modifier = Modifier.testTag("audit_logs_dashboard_title")
                )
                Text(
                    text = "Real-time administrative tracking of biometric verification attempts & authentication events.",
                    fontSize = 11.sp,
                    color = BioGateSubtext
                )
            }
            
            Button(
                onClick = {
                    try {
                        val file = PdfReportGenerator.generateHIPAAReport(context, logs)
                        generatedPdfFile = file
                        showPdfReportDialog = true
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BioGatePrimary),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("generate_pdf_report_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Print,
                    contentDescription = "Print PDF Report",
                    modifier = Modifier.size(16.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("HIPAA PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        // Live Administrative Metrics Summary Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Card 1: Total Attempts
            AuditMetricCard(
                title = "TOTAL CHECKS",
                value = totalAttempts.toString(),
                icon = Icons.Filled.List,
                color = BioGatePrimary,
                badgeBg = BioGateActiveLight,
                modifier = Modifier.weight(1f)
            )
            // Card 2: Successful matches
            AuditMetricCard(
                title = "PASS RATE",
                value = "$successRate%",
                icon = Icons.Filled.CheckCircle,
                color = Color(0xFF00875A),
                badgeBg = Color(0xFFE2F0D9),
                modifier = Modifier.weight(1f)
            )
            // Card 3: Failed matches
            AuditMetricCard(
                title = "DEFLECTIONS",
                value = failedLogs.toString(),
                icon = Icons.Filled.Warning,
                color = Color(0xFFC00000),
                badgeBg = Color(0xFFFCE4D6),
                modifier = Modifier.weight(1f)
            )
        }

        // Search & Filter Controls
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BioGateDivider)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Search Input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Staff ID or Patient...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = BioGateSubtext) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("audit_logs_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BioGatePrimary,
                        unfocusedBorderColor = BioGateDivider
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Status Filters Row
                Text(
                    text = "FILTER BY STATUS",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = BioGateSubtext,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("ALL", "SUCCESS", "FAILED").forEach { status ->
                        val isSelected = statusFilter == status
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BioGatePrimary else BioGateSoftPill)
                                .clickable { statusFilter = status }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = status,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else BioGateSubtext
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Modality Filters Row (Scrollable Row)
                Text(
                    text = "FILTER BY DEVICE / METHOD",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = BioGateSubtext,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    listOf("ALL", "RETINA", "FACE", "FINGERPRINT", "PALM", "PIN").forEach { mod ->
                        val isSelected = modalityFilter == mod
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BioGateHeader else BioGateSoftPill)
                                .clickable { modalityFilter = mod }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mod,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else BioGateSubtext
                            )
                        }
                    }
                }
            }
        }

        // Log Items Scrollable List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (filteredLogs.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Inbox,
                            contentDescription = "No events",
                            tint = BioGateSubtext.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No audit log records found",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = BioGateSubtext
                        )
                    }
                }
            }

            items(filteredLogs) { log ->
                val isSuccess = log.outcome == "MATCHED" || log.outcome == "STAFF_AUTHORIZED"
                val statusTextLabel = if (isSuccess) "SUCCESS" else "FAILED"
                val statusBg = if (isSuccess) Color(0xFFE2F0D9) else Color(0xFFFCE4D6)
                val statusBorder = if (isSuccess) Color(0xFFA8D08D) else Color(0xFFF4B084)
                val statusTextCol = if (isSuccess) Color(0xFF385723) else Color(0xFFC00000)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BioGateDivider)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Header: Access Level & Verification Outcome Status Label
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val isStaff = log.outcome.startsWith("STAFF")
                                Icon(
                                    imageVector = if (isStaff) Icons.Filled.VerifiedUser else Icons.Filled.Badge,
                                    contentDescription = null,
                                    tint = BioGatePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isStaff) "STAFF AUTHENTICATION" else "PATIENT SCAN QUERY",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BioGatePrimary
                                )
                            }

                            // Distinct Success/Failed status label
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(statusBg)
                                    .border(1.dp, statusBorder, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$statusTextLabel • ${log.outcome}",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = statusTextCol
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = BioGateDivider.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Subject details & telemetry
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1.3f)) {
                                Text(
                                    text = log.subjectName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = BioGateHeader
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Identifier Ref: ${log.identityRef}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = BioGateSubtext
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BioGateSoftPill)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = log.scannedBiometricType,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BioGateHeader
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Confidence: ${if (isSuccess) "%.2f%%".format(log.accuracyScore) else "0.00%"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSuccess) Color(0xFF00875A) else Color(0xFFC00000)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = BioGateDivider.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))

                        // Staff ID who performed the check, and timestamp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    tint = BioGateSubtext,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Staff ID: ${log.operatorUsername} (${log.operatorRole})",
                                    fontSize = 11.sp,
                                    color = BioGateSubtext,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            val formattedTime = remember(log.timestamp) {
                                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
                                sdf.format(Date(log.timestamp))
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = BioGateSubtext,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formattedTime,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = BioGateSubtext
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPdfReportDialog && generatedPdfFile != null) {
        val file = generatedPdfFile!!
        AlertDialog(
            onDismissRequest = { showPdfReportDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Shield Compliance",
                    tint = Color(0xFF00875A),
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    "HIPAA Audit Report Compiled",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BioGateHeader,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Official cryptographic verify scan ledger and metadata generated successfully.",
                        fontSize = 11.sp,
                        color = BioGateText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Metadata Box
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = BioGateSoftPill),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BioGateDivider)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("FILE NAME:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                                Text(file.name, fontSize = 9.sp, fontWeight = FontWeight.Medium, color = BioGateHeader, modifier = Modifier.testTag("pdf_report_file_name_text"))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("FILE SIZE:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                                Text("${(file.length() / 1024.0).toInt()} KB", fontSize = 9.sp, fontWeight = FontWeight.Medium, color = BioGateHeader)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("AUDIT LENGTH:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                                Text("${logs.size} Events", fontSize = 9.sp, fontWeight = FontWeight.Medium, color = BioGateHeader)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("SECURITY METAMAP:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                                Text("AES-256 ENCRYPTED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00875A))
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Report incorporates active AES-256 encrypted verification fields, staff logs, and scan anomalies. Compliant with HIPAA Security Rule §164.312 Requirements.",
                        fontSize = 10.sp,
                        color = BioGateSubtext,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        try {
                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                context,
                                "com.example.fileprovider",
                                file
                            )
                            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(android.content.Intent.createChooser(shareIntent, "Share HIPAA Audit PDF Report"))
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BioGatePrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("pdf_report_share_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export / Share", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPdfReportDialog = false },
                    modifier = Modifier.testTag("pdf_report_close_button")
                ) {
                    Text("Close", color = BioGateSubtext, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        )
    }
}

// Micro-composable for metrics card
@Composable
fun AuditMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    badgeBg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BioGateDivider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = BioGateHeader
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = BioGateSubtext,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ==========================================
// TAB CONTENT: ERP SYSTEM INTEGRATIONS TAB
// ==========================================
@Composable
fun ERPIntegrationTab(viewModel: BiometricViewModel) {
    val webhookConfig by viewModel.webhookConfig.collectAsState()
    val logs by viewModel.webhookLogs.collectAsState()

    var activeEndpoint by remember { mutableStateOf(webhookConfig.endpointUrl) }
    var autoMatchCheck by remember { mutableStateOf(webhookConfig.triggerOnMatch) }
    var autoEnrollCheck by remember { mutableStateOf(webhookConfig.triggerOnEnroll) }

    var testStatusMessage by remember { mutableStateOf<String?>(null) }
    var isTestingConnection by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text("ERP & Webhook Integrator", fontWeight = FontWeight.Bold, color = BioGateHeader, fontSize = 18.sp)
            Text("Directly routing JSON event payloads and HL7 patient resources to hospital databases.", fontSize = 11.sp, color = BioGateSubtext)
        }

        // Configuration Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BioGateDivider)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("INTEGRATION BROADCAST PARAMETERS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = activeEndpoint,
                    onValueChange = {
                        activeEndpoint = it
                        viewModel.updateWebhookConfig(
                            webhookConfig.copy(endpointUrl = it)
                        )
                    },
                    label = { Text("ERP Destination Gateway URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("webhook_endpoint_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BioGatePrimary,
                        unfocusedBorderColor = BioGateDivider
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("TRIGGER CONDITIONS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Auto-broadcast on Match Confirmed", fontSize = 13.sp)
                    Checkbox(
                        checked = autoMatchCheck,
                        onCheckedChange = {
                            autoMatchCheck = it
                            viewModel.updateWebhookConfig(webhookConfig.copy(triggerOnMatch = it))
                        },
                        modifier = Modifier.testTag("webhook_on_match_toggle"),
                        colors = CheckboxDefaults.colors(checkedColor = BioGatePrimary)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Auto-broadcast on Patient Enrollment", fontSize = 13.sp)
                    Checkbox(
                        checked = autoEnrollCheck,
                        onCheckedChange = {
                            autoEnrollCheck = it
                            viewModel.updateWebhookConfig(webhookConfig.copy(triggerOnEnroll = it))
                        },
                        modifier = Modifier.testTag("webhook_on_enroll_toggle"),
                        colors = CheckboxDefaults.colors(checkedColor = BioGatePrimary)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        isTestingConnection = true
                        testStatusMessage = "Testing endpoint handshake..."
                        viewModel.testWebhookPost { res ->
                            isTestingConnection = false
                            testStatusMessage = res
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("webhook_test_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = BioGateActiveLight, contentColor = BioGatePrimary),
                    shape = RoundedCornerShape(10.dp),
                    enabled = !isTestingConnection
                ) {
                    if (isTestingConnection) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = BioGatePrimary)
                    } else {
                        Icon(Icons.Filled.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Test ERP REST Connection Handshake", fontWeight = FontWeight.Bold)
                }

                testStatusMessage?.let {
                    Text(
                        text = it,
                        fontWeight = FontWeight.SemiBold,
                        color = if (it.contains("Success", ignoreCase = true)) Color(0xFF00875A) else BioGatePrimary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Webhook log stream
        Text("LIVE WEBHOCK EVENT STREAM (HL7 OR JSON TRAFFIC)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BioGateSubtext)
        Spacer(modifier = Modifier.height(6.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = BioGateHeader)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .heightIn(min = 160.dp, max = 300.dp)
            ) {
                if (logs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Waiting for clinical events to trigger JSON posts.",
                            color = Color.White.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(logs) { log ->
                            Text(
                                text = log,
                                color = Color(0xFFE2F0D9),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
