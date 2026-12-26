package app.orbis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.orbis.ui.MainViewModel
import app.orbis.ui.OrbisRootScreen
import app.orbis.ui.theme.OrbisTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = hiltViewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            OrbisTheme(
                themeMode = state.themeMode,
                dynamicColor = state.dynamicColor,
            ) {
                OrbisRootScreen(vm = vm, state = state)
            }
        }
    }
}
