package com.rustore.spokoynyvyhod

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.lifecycleScope
import com.rustore.spokoynyvyhod.ui.AppViewModel
import com.rustore.spokoynyvyhod.ui.navigation.AppNavHost
import com.rustore.spokoynyvyhod.ui.theme.SpokoynyVyhodTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<AppViewModel>()
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.onAppForeground()
            }
        }

        setContent {
            val openQuickCheck = intent?.getBooleanExtra("open_quick_check", false) == true
            SpokoynyVyhodTheme {
                LaunchedEffect(Unit) {
                    viewModel.onAppForeground()
                }
                AppNavHost(viewModel = viewModel, openQuickCheck = openQuickCheck)
            }
        }
    }
}
