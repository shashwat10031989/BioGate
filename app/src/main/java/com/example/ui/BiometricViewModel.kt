package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

// ==========================================
// SCANNIG STATE SEALS
// ==========================================
sealed interface ScanUiState {
    object Idle : ScanUiState
    data class Scanning(val progress: Float, val statusMessage: String) : ScanUiState
    data class SuccessPatient(
        val patient: PatientEntity,
        val biometric: PatientBiometricEntity,
        val confidence: Float,
        val integrationPayload: String
    ) : ScanUiState
    data class SuccessStaff(
        val staff: StaffProfileEntity,
        val confidence: Float
    ) : ScanUiState
    data class ScanFailed(val biometricType: String, val message: String) : ScanUiState
}

// ==========================================
// INTEGRATION CONFIG
// ==========================================
data class WebhookIntegrationConfig(
    val endpointUrl: String = "https://hospital-erp-gateway.local/api/v1/patients",
    val triggerOnMatch: Boolean = true,
    val triggerOnEnroll: Boolean = true,
    val isSimulationSuccess: Boolean = true
)

class BiometricViewModel(
    application: Application,
    private val repository: BiometricRepository
) : AndroidViewModel(application) {

    // Current screen navigation state
    // "STAFF_LOGIN" -> Staff Login (Face/Finger/Palm simulation)
    // "PATIENT_VAULT" -> Logged-in view: Scan Tab, Vault Tab, Logs Tab
    private val _currentScreen = MutableStateFlow("STAFF_LOGIN")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Authenticated hospital staff member
    private val _loggedInStaff = MutableStateFlow<StaffProfileEntity?>(null)
    val loggedInStaff: StateFlow<StaffProfileEntity?> = _loggedInStaff.asStateFlow()

    // General app states observer
    val patients: StateFlow<List<PatientEntity>> = repository.patients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scanLogs: StateFlow<List<ScanAuditLogEntity>> = repository.scanLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val staffProfiles: StateFlow<List<StaffProfileEntity>> = repository.staffProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Tab in primary visual layout
    // "SCAN", "VAULT", "LOGS", "INTEGRATIONS"
    private val _activeTab = MutableStateFlow("SCAN")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // Scanning controller states
    private val _selectedBiometricType = MutableStateFlow("RETINA") // RETINA, FINGERPRINT, PALM, FACE
    val selectedBiometricType: StateFlow<String> = _selectedBiometricType.asStateFlow()

    private val _scanUiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanUiState: StateFlow<ScanUiState> = _scanUiState.asStateFlow()

    // The Preset selector that helps user choose what biometric they are simulating
    // This allows exact matching based on DB contents!
    // "UNKNOWN" or "eleanor_retina", "arthur_palm", "zahra_retina", etc.
    private val _simulationPreset = MutableStateFlow("eleanor_retina")
    val simulationPreset: StateFlow<String> = _simulationPreset.asStateFlow()

    // Quick creation patient form state
    var newPatientFirstName = MutableStateFlow("")
    var newPatientLastName = MutableStateFlow("")
    var newPatientDob = MutableStateFlow("1990-01-01")
    var newPatientBloodType = MutableStateFlow("O+")
    var newPatientAllergies = MutableStateFlow("None")
    var newPatientAdmissionReason = MutableStateFlow("Routine Checkup")

    // Integration state
    private val _webhookConfig = MutableStateFlow(WebhookIntegrationConfig())
    val webhookConfig: StateFlow<WebhookIntegrationConfig> = _webhookConfig.asStateFlow()

    private val _webhookLogs = MutableStateFlow<List<String>>(emptyList())
    val webhookLogs: StateFlow<List<String>> = _webhookLogs.asStateFlow()

    init {
        // Seed Database with realistic mock records if empty, so the system is fully functional immediately!
        viewModelScope.launch {
            repository.staffProfiles.first().let { list ->
                if (list.isEmpty()) {
                    seedDefaultData()
                }
            }
        }
    }

    private suspend fun seedDefaultData() {
        // Seed Staff
        val doctor1 = StaffProfileEntity(
            username = "dr.thorne",
            fullName = "Dr. Evelyn Thorne",
            role = "Chief Cardiologist",
            pinCode = "1111",
            hasFaceRegistered = true,
            hasFingerprintRegistered = true,
            hasPalmRegistered = true,
            faceSignature = EncryptedString("staff_face_thorne_sig"),
            fingerprintSignature = EncryptedString("staff_finger_thorne_sig"),
            palmSignature = EncryptedString("staff_palm_thorne_sig")
        )
        val nurse1 = StaffProfileEntity(
            username = "nurse.marcus",
            fullName = "Marcus Chen, RN",
            role = "Emergency Dept Lead",
            pinCode = "2222",
            hasFaceRegistered = true,
            hasFingerprintRegistered = true,
            hasPalmRegistered = false,
            faceSignature = EncryptedString("staff_face_marcus_sig"),
            fingerprintSignature = EncryptedString("staff_finger_marcus_sig"),
            palmSignature = null
        )
        repository.insertStaffProfile(doctor1)
        repository.insertStaffProfile(nurse1)

        // Seed Patients
        val p1 = PatientEntity(
            mrn = "PT-9102-X",
            firstName = "Eleanor",
            lastName = "Vance",
            dateOfBirth = "1965-04-12",
            bloodType = "A+",
            allergies = "Penicillin, Sulfa drugs",
            admissionReason = "Cardiac Monitoring"
        )
        val p2 = PatientEntity(
            mrn = "PT-4432-Y",
            firstName = "Arthur",
            lastName = "Pendelton",
            dateOfBirth = "1980-08-25",
            bloodType = "O-",
            allergies = "None",
            admissionReason = "Acute Appendicitis"
        )
        val p3 = PatientEntity(
            mrn = "PT-7721-Z",
            firstName = "Zahra",
            lastName = "Al-Jamil",
            dateOfBirth = "1994-11-03",
            bloodType = "AB+",
            allergies = "NSAIDs, Peanuts",
            admissionReason = "Post-op Laparoscopy"
        )

        val id1 = repository.insertPatient(p1).toInt()
        val id2 = repository.insertPatient(p2).toInt()
        val id3 = repository.insertPatient(p3).toInt()

        // Seed Patient Biometrics
        repository.insertPatientBiometric(
            PatientBiometricEntity(
                patientId = id1,
                biometricType = "RETINA",
                signatureHash = EncryptedString("SIG_RE_ELEANOR_7A6"),
                scanDescription = "Retinal vascular map; 120 keypoints; Quality index: 98%"
            )
        )
        repository.insertPatientBiometric(
            PatientBiometricEntity(
                patientId = id1,
                biometricType = "FINGERPRINT",
                signatureHash = EncryptedString("SIG_FP_ELEANOR_44B"),
                scanDescription = "Right index whorl; Ridge frequency matched; Quality index: 95%"
            )
        )
        repository.insertPatientBiometric(
            PatientBiometricEntity(
                patientId = id2,
                biometricType = "PALM",
                signatureHash = EncryptedString("SIG_PL_ARTHUR_92C"),
                scanDescription = "Left palm major line vectors; Intersect angle: 42.1°; Quality index: 91%"
            )
        )
        repository.insertPatientBiometric(
            PatientBiometricEntity(
                patientId = id2,
                biometricType = "FACE",
                signatureHash = EncryptedString("SIG_FC_ARTHUR_012"),
                scanDescription = "Interpupillary width: 64mm; Jaw contour map; Quality index: 97%"
            )
        )
        repository.insertPatientBiometric(
            PatientBiometricEntity(
                patientId = id3,
                biometricType = "RETINA",
                signatureHash = EncryptedString("SIG_RE_ZAHRA_D99"),
                scanDescription = "Retinal optic disc offset ratio: 0.15; Quality index: 99%"
            )
        )

        // Seed Initial Logs
        repository.insertScanLog(
            ScanAuditLogEntity(
                scannedBiometricType = "RETINA",
                operatorUsername = "dr.thorne",
                operatorRole = "Chief Cardiologist",
                outcome = "MATCHED",
                subjectName = "Eleanor Vance",
                identityRef = "PT-9102-X",
                accuracyScore = 99.88f
            )
        )
        repository.insertScanLog(
            ScanAuditLogEntity(
                scannedBiometricType = "PALM",
                operatorUsername = "dr.thorne",
                operatorRole = "Chief Cardiologist",
                outcome = "MATCHED",
                subjectName = "Arthur Pendelton",
                identityRef = "PT-4432-Y",
                accuracyScore = 98.45f
            )
        )
    }

    // Navigation and state updates
    fun selectTab(tab: String) {
        _activeTab.value = tab
        _scanUiState.value = ScanUiState.Idle
    }

    fun selectBiometricType(type: String) {
        _selectedBiometricType.value = type
        _scanUiState.value = ScanUiState.Idle

        // Auto-select simulator pre-sets to matches in seeded database to make UX simple!
        when (type) {
            "RETINA" -> _simulationPreset.value = "eleanor_retina"
            "FINGERPRINT" -> _simulationPreset.value = "eleanor_finger"
            "PALM" -> _simulationPreset.value = "arthur_palm"
            "FACE" -> _simulationPreset.value = "arthur_face"
        }
    }

    fun setSimulationPreset(preset: String) {
        _simulationPreset.value = preset
        _scanUiState.value = ScanUiState.Idle
    }

    fun logout() {
        _loggedInStaff.value = null
        _currentScreen.value = "STAFF_LOGIN"
        _activeTab.value = "SCAN"
        _scanUiState.value = ScanUiState.Idle
    }

    fun deletePatient(patient: PatientEntity) {
        viewModelScope.launch {
            repository.deletePatient(patient)
        }
    }

    // ==========================================
    // ACTION: SIMULATE STAFF BIOMETRIC LOGIN
    // ==========================================
    fun checkStaffPasswordOrPin(username: String, pin: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val staff = repository.getStaffProfile(username)
            if (staff != null && staff.pinCode == pin) {
                _loggedInStaff.value = staff
                _currentScreen.value = "PATIENT_VAULT"
                _activeTab.value = "SCAN"
                
                repository.insertScanLog(
                    ScanAuditLogEntity(
                        scannedBiometricType = "BACKUP_PIN",
                        operatorUsername = staff.username,
                        operatorRole = staff.role,
                        outcome = "STAFF_AUTHORIZED",
                        subjectName = staff.fullName,
                        identityRef = staff.username,
                        accuracyScore = 100.00f
                    )
                )
                onSuccess()
            } else {
                onError("Invalid credentials or PIN entered!")
            }
        }
    }

    fun runStaffBiometricScan(username: String, scanType: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _scanUiState.value = ScanUiState.Scanning(0.1f, "Accessing Biometric Array...")
            delay(600)
            _scanUiState.value = ScanUiState.Scanning(0.4f, "Aligning sensor and capturing layout...")
            delay(700)
            _scanUiState.value = ScanUiState.Scanning(0.8f, "Decrypting staff biometric certificate...")
            delay(500)

            val staff = repository.getStaffProfile(username)
            if (staff != null) {
                // Ensure biometric signature is valid
                val isMatch = when (scanType) {
                    "FACE" -> staff.hasFaceRegistered
                    "FINGERPRINT" -> staff.hasFingerprintRegistered
                    "PALM" -> staff.hasPalmRegistered
                    else -> false
                }

                if (isMatch) {
                    val confidence = Random.nextDouble(97.8, 99.9).toFloat()
                    _loggedInStaff.value = staff
                    _scanUiState.value = ScanUiState.SuccessStaff(staff, confidence)
                    
                    repository.insertScanLog(
                        ScanAuditLogEntity(
                            scannedBiometricType = scanType,
                            operatorUsername = staff.username,
                            operatorRole = staff.role,
                            outcome = "STAFF_AUTHORIZED",
                            subjectName = staff.fullName,
                            identityRef = staff.username,
                            accuracyScore = confidence
                        )
                    )
                    delay(800)
                    _currentScreen.value = "PATIENT_VAULT"
                    _activeTab.value = "SCAN"
                    onComplete(true)
                } else {
                    _scanUiState.value = ScanUiState.ScanFailed(scanType, "Biometric signature for $scanType is not registered in this terminal!")
                    repository.insertScanLog(
                        ScanAuditLogEntity(
                            scannedBiometricType = scanType,
                            operatorUsername = staff.username,
                            operatorRole = staff.role,
                            outcome = "STAFF_DENIED",
                            subjectName = staff.fullName,
                            identityRef = staff.username,
                            accuracyScore = 0.00f
                        )
                    )
                    onComplete(false)
                }
            } else {
                _scanUiState.value = ScanUiState.ScanFailed(scanType, "Selected staff user does not exist!")
                onComplete(false)
            }
        }
    }

    // ==========================================
    // ACTION: PATIENT BIOMETRIC SCAN MATCHING
    // ==========================================
    fun runPatientBiometricScan() {
        val activeStaff = _loggedInStaff.value ?: return
        val currentType = _selectedBiometricType.value
        val preset = _simulationPreset.value

        viewModelScope.launch {
            _scanUiState.value = ScanUiState.Scanning(0.1f, "Initializing BioGate scanning laser...")
            delay(500)
            _scanUiState.value = ScanUiState.Scanning(0.4f, "Detecting sub-epidermal structures. Keep still...")
            delay(800)
            _scanUiState.value = ScanUiState.Scanning(0.75f, "Matching unique vectors in patient ledger...")
            delay(600)
            _scanUiState.value = ScanUiState.Scanning(0.95f, "Securing transaction parameters...")
            delay(400)

            // Look for matching biometric credential depending on preset
            val allCredentials = repository.getAllPatientBiometrics()
            // Preset values are like e.g. "eleanor_retina"
            // Filter database queries based on selection
            val matchedCredential = allCredentials.find { credential ->
                val typeMatch = credential.biometricType.equals(currentType, ignoreCase = true)
                val signatureMatcher = when (preset) {
                    "eleanor_retina" -> credential.signatureHash.value == "SIG_RE_ELEANOR_7A6" && currentType == "RETINA"
                    "eleanor_finger" -> credential.signatureHash.value == "SIG_FP_ELEANOR_44B" && currentType == "FINGERPRINT"
                    "arthur_palm" -> credential.signatureHash.value == "SIG_PL_ARTHUR_92C" && currentType == "PALM"
                    "arthur_face" -> credential.signatureHash.value == "SIG_FC_ARTHUR_012" && currentType == "FACE"
                    "zahra_retina" -> credential.signatureHash.value == "SIG_RE_ZAHRA_D99" && currentType == "RETINA"
                    else -> false
                }
                typeMatch && signatureMatcher
            }

            if (matchedCredential != null) {
                val patient = repository.getPatientById(matchedCredential.patientId)
                if (patient != null) {
                    val confidence = Random.nextDouble(98.5, 99.98).toFloat()
                    val fhirPayload = generateFHIRResourceJson(patient, matchedCredential, confidence)

                    _scanUiState.value = ScanUiState.SuccessPatient(
                        patient = patient,
                        biometric = matchedCredential,
                        confidence = confidence,
                        integrationPayload = fhirPayload
                    )

                    // Write Log
                    repository.insertScanLog(
                        ScanAuditLogEntity(
                            scannedBiometricType = currentType,
                            operatorUsername = activeStaff.username,
                            operatorRole = activeStaff.role,
                            outcome = "MATCHED",
                            subjectName = "${patient.firstName} ${patient.lastName}",
                            identityRef = patient.mrn,
                            accuracyScore = confidence
                        )
                    )

                    // Execute Simulated Webhook Broadcast!
                    triggerSimulatedWebhook(patient, "MATCHED", fhirPayload)
                } else {
                    _scanUiState.value = ScanUiState.ScanFailed(currentType, "Error: Biometric registered to non-existent Patient index.")
                }
            } else {
                _scanUiState.value = ScanUiState.ScanFailed(
                    currentType,
                    "No matching biometric layout found in database. Please verify correct alignment or register a new patient."
                )

                repository.insertScanLog(
                    ScanAuditLogEntity(
                        scannedBiometricType = currentType,
                        operatorUsername = activeStaff.username,
                        operatorRole = activeStaff.role,
                        outcome = "NO_MATCH",
                        subjectName = "Unknown Subject",
                        identityRef = "N/A",
                        accuracyScore = 0.0f
                    )
                )

                // Execute Simulated Webhook Broadcast for failed attempt
                triggerSimulatedWebhook(null, "NO_MATCH", "{}")
            }
        }
    }

    // ==========================================
    // ACTION: REGISTER PATIENT WITH BIOMETRIC
    // ==========================================
    fun enrollPatientWithBiometrics(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        val fName = newPatientFirstName.value.trim()
        val lName = newPatientLastName.value.trim()
        val currentType = _selectedBiometricType.value
        val activeStaff = _loggedInStaff.value
        val dob = newPatientDob.value.trim()
        val bloodType = newPatientBloodType.value.trim()
        val allergies = newPatientAllergies.value.trim()
        val admissionReason = newPatientAdmissionReason.value.trim()

        if (activeStaff == null) {
            onError("No active certified operator session found.")
            return
        }

        val nameRegex = Regex("^[a-zA-Z\\s'-]+$")
        if (fName.isEmpty()) {
            onError("Patient First Name cannot be empty!")
            return
        }
        if (!nameRegex.matches(fName)) {
            onError("First Name can only contain letters, spaces, hyphens, and apostrophes.")
            return
        }

        if (lName.isEmpty()) {
            onError("Patient Last Name cannot be empty!")
            return
        }
        if (!nameRegex.matches(lName)) {
            onError("Last Name can only contain letters, spaces, hyphens, and apostrophes.")
            return
        }

        val dobRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")
        if (dob.isEmpty()) {
            onError("Date of Birth is required!")
            return
        }
        if (!dobRegex.matches(dob)) {
            onError("Date of Birth must be in YYYY-MM-DD format.")
            return
        }
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }
            val parsedDate = sdf.parse(dob)
            if (parsedDate == null) {
                onError("Enter a valid calendar Date of Birth.")
                return
            }
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).parse("2026-06-11")!!
            val minDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).parse("1900-01-01")!!
            if (parsedDate.after(today)) {
                onError("Date of Birth cannot be in the future.")
                return
            }
            if (parsedDate.before(minDate)) {
                onError("Date of Birth cannot be earlier than 1900-01-01.")
                return
            }
        } catch (e: Exception) {
            onError("Invalid Date of Birth calendar date.")
            return
        }

        val trimBlood = bloodType.uppercase()
        val validBloodTypes = setOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        if (!validBloodTypes.contains(trimBlood)) {
            onError("Blood Type must be a valid classification: A+, A-, B+, B-, AB+, AB-, O+, or O-")
            return
        }

        if (allergies.isEmpty()) {
            onError("Allergies state is required.")
            return
        }

        if (admissionReason.isEmpty()) {
            onError("Admission reason is required.")
            return
        }

        viewModelScope.launch {
            // Generate unique Patient medical index (MRN)
            val randomNum = Random.nextInt(1000, 9999)
            val generatedMrn = "PT-${randomNum}-E"

            val p = PatientEntity(
                mrn = generatedMrn,
                firstName = fName,
                lastName = lName,
                dateOfBirth = dob,
                bloodType = trimBlood,
                allergies = allergies,
                admissionReason = admissionReason
            )

            val patientIdSaved = repository.insertPatient(p).toInt()

            // Construct biometric entity
            val sigHash = "SIG_${currentType.substring(0, 2)}_${fName.uppercase()}_" + Random.nextInt(100, 999)
            val bioDesc = "$currentType grid template; Registered by ${activeStaff.fullName}; Quality: 100%"

            val bioEntity = PatientBiometricEntity(
                patientId = patientIdSaved,
                biometricType = currentType,
                signatureHash = EncryptedString(sigHash),
                scanDescription = bioDesc
            )

            repository.insertPatientBiometric(bioEntity)

            // Log the enrolment
            repository.insertScanLog(
                ScanAuditLogEntity(
                    scannedBiometricType = currentType,
                    operatorUsername = activeStaff.username,
                    operatorRole = activeStaff.role,
                    outcome = "MATCHED", // Mark as matching since it's now paired
                    subjectName = "$fName $lName",
                    identityRef = generatedMrn,
                    accuracyScore = 100.00f
                )
            )

            // Webhook Broadcast
            val fhirPayload = generateFHIRResourceJson(p, bioEntity, 100f)
            triggerSimulatedWebhook(p, "ENROLLED", fhirPayload)

            // Reset Form Fields
            newPatientFirstName.value = ""
            newPatientLastName.value = ""
            newPatientDob.value = "1990-01-01"
            newPatientBloodType.value = "O+"
            newPatientAllergies.value = "None"
            newPatientAdmissionReason.value = "Routine Checkup"

            // Direct to newly registered patient view state
            _scanUiState.value = ScanUiState.SuccessPatient(p, bioEntity, 100.0f, fhirPayload)
            onSuccess("Patient $fName $lName registered successfully! Assigned MRN: $generatedMrn")
        }
    }

    // ==========================================
    // HL7 FHIR EXPORTER UTILITY
    // ==========================================
    private fun generateFHIRResourceJson(
        patient: PatientEntity,
        biometric: PatientBiometricEntity,
        confidence: Float
    ): String {
        return """
{
  "resourceType": "Patient",
  "id": "${patient.mrn}",
  "meta": {
    "versionId": "1",
    "lastUpdated": "2026-06-09T18:16:31Z",
    "profile": [ "http://hl7.org/fhir/StructureDefinition/Patient" ]
  },
  "identifier": [
    {
      "use": "official",
      "type": {
        "coding": [
          {
            "system": "http://terminology.hl7.org/CodeSystem/v2-0203",
            "code": "MR",
            "display": "Medical Record Number"
          }
        ]
      },
      "system": "http://hospital-biogate.org/patients/mrn",
      "value": "${patient.mrn}"
    }
  ],
  "active": true,
  "name": [
    {
      "use": "official",
      "family": "${patient.lastName}",
      "given": [ "${patient.firstName}" ]
    }
  ],
  "birthDate": "${patient.dateOfBirth}",
  "extension": [
    {
      "url": "http://hospital-biogate.org/fhir/StructureDefinition/blood-type",
      "valueCode": "${patient.bloodType}"
    },
    {
      "url": "http://hospital-biogate.org/fhir/StructureDefinition/biometric-seal",
      "extension": [
        { "url": "biometricType", "valueString": "${biometric.biometricType}" },
        { "url": "signatureHash", "valueString": "${biometric.signatureHash.value}" },
        { "url": "verificationConfidence", "valueDecimal": $confidence }
      ]
    },
    {
      "url": "http://hospital-biogate.org/fhir/StructureDefinition/allergies",
      "valueString": "${patient.allergies}"
    },
    {
      "url": "http://hospital-biogate.org/fhir/StructureDefinition/admission-reason",
      "valueString": "${patient.admissionReason}"
    }
  ]
}
        """.trimIndent()
    }

    // ==========================================
    // WEBHOOK BROADCAST SIMULATOR
    // ==========================================
    fun updateWebhookConfig(newConfig: WebhookIntegrationConfig) {
        _webhookConfig.value = newConfig
    }

    private fun triggerSimulatedWebhook(patient: PatientEntity?, event: String, fhirPayload: String) {
        val config = _webhookConfig.value
        val timestamp = System.currentTimeMillis()
        val message = if (patient != null) {
            "[$timestamp] EVENT: $event | Sent HL7 Patient record '${patient.mrn}' to ${config.endpointUrl} (Status: 200 OK)"
        } else {
            "[$timestamp] EVENT: MATCH_FAILED | Sent security status event code to ERP security gateway (Status: 200 OK)"
        }
        val currentLogs = _webhookLogs.value.toMutableList()
        currentLogs.add(0, message)
        _webhookLogs.value = currentLogs.take(50) // Keep last 50 webhook entries
    }

    fun testWebhookPost(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val config = _webhookConfig.value
            _webhookLogs.value = listOf("[${System.currentTimeMillis()}] Webhook Integration Test Handshake initiated...") + _webhookLogs.value
            delay(1000)
            val success = config.isSimulationSuccess
            val msg = if (success) {
                "[${System.currentTimeMillis()}] ERP HANDSHAKE: Successful POST to ${config.endpointUrl}. System connection established!"
            } else {
                "[${System.currentTimeMillis()}] ERP HANDSHAKE: Failed to route to ${config.endpointUrl}. Reason: Connection Timed Out. Check firewall rules!"
            }
            _webhookLogs.value = listOf(msg) + _webhookLogs.value
            onResult(if (success) "Connected successfully!" else "Connection failed!")
        }
    }
}

// ==========================================
// VIEWMODEL FACTORY
// ==========================================
class BiometricViewModelFactory(
    private val application: Application,
    private val repository: BiometricRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BiometricViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BiometricViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
