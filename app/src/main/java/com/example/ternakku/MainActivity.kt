package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.repository.TernakRepository
import com.example.ternakku.ui.navigation.AppNavigation
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = TernakRepository(TokenManager(applicationContext))
        val factory = ViewModelFactory(repository)

        setContent {
            // Boleh dibungkus tema bawaan project (mis. TernakkuTheme { ... }) menggantikan MaterialTheme
            MaterialTheme {
                Surface {
                    val authVm: AuthViewModel = viewModel(factory = factory)
                    val hewanVm: HewanViewModel = viewModel(factory = factory)
                    AppNavigation(authVm, hewanVm)
                }
            }
        }
    }
}

