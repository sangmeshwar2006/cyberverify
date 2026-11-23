package com.cyberverify

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import com.cyberverify.data.local.AppDatabase
import com.cyberverify.data.repository.FirestoreRepository
import com.cyberverify.data.repository.ScanRepository
import com.cyberverify.presentation.viewmodel.AuthViewModel
import com.cyberverify.presentation.viewmodel.AuthViewModelFactory
import com.cyberverify.presentation.viewmodel.HistoryViewModel
import com.cyberverify.presentation.viewmodel.HistoryViewModelFactory
import com.cyberverify.presentation.viewmodel.HomeViewModel
import com.cyberverify.presentation.viewmodel.HomeViewModelFactory
import com.cyberverify.presentation.viewmodel.ScanViewModel
import com.cyberverify.presentation.viewmodel.ScanViewModelFactory
import com.cyberverify.ui.navigation.MainAppNavigation
import com.cyberverify.ui.theme.CyberVerifyTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase
    private lateinit var repository: ScanRepository

    private val authViewModel by viewModels<AuthViewModel> {
        AuthViewModelFactory(repository, application)
    }

    private val homeViewModel by viewModels<HomeViewModel> {
        HomeViewModelFactory(repository)
    }

    private val scanViewModel by viewModels<ScanViewModel> {
        ScanViewModelFactory(repository)
    }

    private val historyViewModel by viewModels<HistoryViewModel> {
        HistoryViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (e: Exception) {
            Log.w("MainActivity", "FirebaseApp initialization skipped or failed: ${e.message}")
        }

        database = AppDatabase.getInstance(applicationContext)
        val firestoreRepo = try {
            FirestoreRepository()
        } catch (e: Exception) {
            Log.w("MainActivity", "FirestoreRepository init failed: ${e.message}")
            null
        }
        repository = ScanRepository(database.scanDao(), null, firestoreRepo)

        requestPermissions()

        setContent {
            CyberVerifyTheme {
                MainAppNavigation(
                    authViewModel = authViewModel,
                    homeViewModel = homeViewModel,
                    scanViewModel = scanViewModel,
                    historyViewModel = historyViewModel
                )
            }
        }
    }

    private fun requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissions = arrayOf(
                Manifest.permission.POST_NOTIFICATIONS,
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_AUDIO
            )
            requestPermissions(permissions, 1001)
        }
    }
}
