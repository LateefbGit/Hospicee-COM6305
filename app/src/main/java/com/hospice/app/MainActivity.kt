package com.hospice.app

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hospice.app.data.ServiceLocator
import com.hospice.app.navigation.AppNavigation
import com.hospice.app.security.SessionManager
import com.hospice.app.ui.common.LoadingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Block screenshots / recent-apps thumbnails of patient data in release builds.
        // Debug builds (synthetic data only) stay capturable so evidence screenshots and the demo video can be recorded.
        val debuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!debuggable) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        ServiceLocator.init(applicationContext)

        setContent {
            MaterialTheme {
                Surface {
                    var ready by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        withContext(Dispatchers.IO) { ServiceLocator.bootstrap() }
                        ready = true
                    }
                    if (ready) AppNavigation() else LoadingState()
                }
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        // Activity counts as "not idle" only while the session is still valid.
        if (SessionManager.validate()) SessionManager.touch()
    }

    override fun onResume() {
        super.onResume()
        SessionManager.validate()
    }
}
