package com.hospice.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.lifecycleScope
import com.hospice.app.data.database.AppDatabase
import com.hospice.app.data.repository.AuthRepository
import com.hospice.app.navigation.AppNavigation
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Block screenshots / recent-apps thumbnails of patient data.
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        val auth = AuthRepository(AppDatabase.get(this))
        lifecycleScope.launch { auth.seedIfEmpty() }

        setContent {
            MaterialTheme {
                Surface { AppNavigation(auth) }
            }
        }
    }
}
