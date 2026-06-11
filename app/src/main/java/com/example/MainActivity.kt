package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.BiometricDatabase
import com.example.data.BiometricRepository
import com.example.ui.BiometricViewModel
import com.example.ui.BiometricViewModelFactory
import com.example.ui.PatientVaultComponent
import com.example.ui.StaffLoginComponent
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize local Room database and repository
        val database = BiometricDatabase.getDatabase(applicationContext)
        val repository = BiometricRepository(database.biometricDao())
        
        // Instantiating the unified viewmodel
        val viewModelFactory = BiometricViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[BiometricViewModel::class.java]
        
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    when (currentScreen) {
                        "STAFF_LOGIN" -> {
                            StaffLoginComponent(
                                viewModel = viewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        "PATIENT_VAULT" -> {
                            PatientVaultComponent(
                                viewModel = viewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
