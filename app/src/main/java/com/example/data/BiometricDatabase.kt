package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// ROOM ENTITIES
// ==========================================

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mrn: String, // Medical Record Number (e.g. PT-1092-X)
    val firstName: String,
    val lastName: String,
    val dateOfBirth: String,
    val bloodType: String,
    val allergies: String,
    val admissionReason: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "patient_biometrics",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["patientId"])]
)
data class PatientBiometricEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: Int,
    val biometricType: String, // "RETINA", "FINGERPRINT", "PALM", "FACE"
    val signatureHash: EncryptedString,  // Simulated signature representation
    val scanDescription: String, // Feature points count, quality index, etc.
    val registeredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "staff_profiles")
data class StaffProfileEntity(
    @PrimaryKey val username: String,
    val fullName: String,
    val role: String,
    val pinCode: String,
    val hasFaceRegistered: Boolean,
    val hasFingerprintRegistered: Boolean,
    val hasPalmRegistered: Boolean,
    val faceSignature: EncryptedString?,
    val fingerprintSignature: EncryptedString?,
    val palmSignature: EncryptedString?
)

@Entity(tableName = "scan_logs")
data class ScanAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val scannedBiometricType: String,
    val operatorUsername: String,
    val operatorRole: String,
    val outcome: String, // "MATCHED", "NO_MATCH", "STAFF_AUTHORIZED", "STAFF_DENIED"
    val subjectName: String, // Patient Name or Staff Name
    val identityRef: String, // MRN or Staff Username
    val accuracyScore: Float // Simulated confidence level e.g. 99.85f
)

// ==========================================
// ROOM DAOS
// ==========================================

@Dao
interface BiometricDao {
    // Patients Queries
    @Query("SELECT * FROM patients ORDER BY createdAt DESC")
    fun getAllPatients(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun getPatientById(id: Int): PatientEntity?

    @Query("SELECT * FROM patients WHERE mrn = :mrn")
    suspend fun getPatientByMrn(mrn: String): PatientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: PatientEntity): Long

    @Delete
    suspend fun deletePatient(patient: PatientEntity)

    // Biometrics Queries
    @Query("SELECT * FROM patient_biometrics WHERE patientId = :patientId")
    fun getBiometricsForPatient(patientId: Int): Flow<List<PatientBiometricEntity>>

    @Query("SELECT * FROM patient_biometrics")
    suspend fun getAllPatientBiometrics(): List<PatientBiometricEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatientBiometric(biometric: PatientBiometricEntity): Long

    // Staff Queries
    @Query("SELECT * FROM staff_profiles")
    fun getAllStaffProfiles(): Flow<List<StaffProfileEntity>>

    @Query("SELECT * FROM staff_profiles WHERE username = :username")
    suspend fun getStaffProfile(username: String): StaffProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffProfile(profile: StaffProfileEntity)

    // Scan Audit Logs Queries
    @Query("SELECT * FROM scan_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllScanLogs(): Flow<List<ScanAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanLog(log: ScanAuditLogEntity)
}

// ==========================================
// DATABASE DEF
// ==========================================

data class EncryptedString(val value: String) {
    override fun toString(): String = value
}

class EncryptedStringConverter {
    @TypeConverter
    fun toDatabaseValue(encryptedString: EncryptedString?): String? {
        if (encryptedString == null) return null
        return EncryptionUtils.encrypt(encryptedString.value)
    }

    @TypeConverter
    fun fromDatabaseValue(encryptedValue: String?): EncryptedString? {
        if (encryptedValue == null) return null
        val decrypted = EncryptionUtils.decrypt(encryptedValue) ?: return null
        return EncryptedString(decrypted)
    }
}

@Database(
    entities = [
        PatientEntity::class,
        PatientBiometricEntity::class,
        StaffProfileEntity::class,
        ScanAuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(EncryptedStringConverter::class)
abstract class BiometricDatabase : RoomDatabase() {
    abstract fun biometricDao(): BiometricDao

    companion object {
        @Volatile
        private var INSTANCE: BiometricDatabase? = null

        fun getDatabase(context: Context): BiometricDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BiometricDatabase::class.java,
                    "biogate_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ==========================================
// REPOSITORY
// ==========================================

class BiometricRepository(private val dao: BiometricDao) {
    // Patients
    val patients: Flow<List<PatientEntity>> = dao.getAllPatients()
    
    suspend fun getPatientById(id: Int) = dao.getPatientById(id)
    suspend fun getPatientByMrn(mrn: String) = dao.getPatientByMrn(mrn)
    
    suspend fun insertPatient(patient: PatientEntity): Long {
        return dao.insertPatient(patient)
    }

    suspend fun deletePatient(patient: PatientEntity) {
        dao.deletePatient(patient)
    }

    // Biometrics
    suspend fun getAllPatientBiometrics() = dao.getAllPatientBiometrics()
    
    suspend fun insertPatientBiometric(biometric: PatientBiometricEntity): Long {
        return dao.insertPatientBiometric(biometric)
    }

    fun getBiometricsForPatient(patientId: Int) = dao.getBiometricsForPatient(patientId)

    // Staff
    val staffProfiles: Flow<List<StaffProfileEntity>> = dao.getAllStaffProfiles()
    
    suspend fun getStaffProfile(username: String) = dao.getStaffProfile(username)
    
    suspend fun insertStaffProfile(profile: StaffProfileEntity) {
        dao.insertStaffProfile(profile)
    }

    // Scan Logs
    val scanLogs: Flow<List<ScanAuditLogEntity>> = dao.getAllScanLogs()
    
    suspend fun insertScanLog(log: ScanAuditLogEntity) {
        dao.insertScanLog(log)
    }
}
