package com.cyberverify

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val database by lazy {
        AppDatabase.getInstance(applicationContext)
    }

    private val repository by lazy {
        val firestoreRepo = try {
            FirestoreRepository()
        } catch (e: Exception) {
            Log.w("MainActivity", "FirestoreRepository init failed: ${e.message}")
            null
        }
        ScanRepository(database.scanDao(), null, firestoreRepo)
    }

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

        // Defer Firebase initialization to a non-blocking background thread
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (FirebaseApp.getApps(applicationContext).isEmpty()) {
                    FirebaseApp.initializeApp(applicationContext)
                }
            } catch (e: Exception) {
                Log.w("MainActivity", "FirebaseApp initialization skipped or failed: ${e.message}")
            }
        }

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
            try {
                requestPermissions(permissions, 1001)
            } catch (e: Exception) {
                Log.w("MainActivity", "Permission request failed: ${e.message}")
            }
        }
    }
}
