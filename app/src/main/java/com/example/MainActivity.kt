package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AuditPreferencesRepository
import com.example.ui.NodeAuditApp
import com.example.ui.NodeAuditViewModel
import com.example.ui.theme.NodeAuditTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val repository = AuditPreferencesRepository(applicationContext)

    setContent {
      val nodeAuditViewModel: NodeAuditViewModel =
        viewModel(factory = NodeAuditViewModel.Factory(repository))
      val uiState by nodeAuditViewModel.uiState.collectAsStateWithLifecycle()

      NodeAuditTheme(darkTheme = uiState.darkTheme) {
        NodeAuditApp(viewModel = nodeAuditViewModel)
      }
    }
  }
}
