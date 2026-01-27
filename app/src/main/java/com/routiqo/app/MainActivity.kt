package com.routiqo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.compose.rememberNavController
import com.routiqo.app.data.repository.ThemeRepository
import com.routiqo.app.navigation.NavGraph
import com.routiqo.app.ui.theme.RoutiqoTheme
import com.routiqo.app.ui.theme.ThemeMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            val themeRepository = remember { ThemeRepository(applicationContext) }
            val themeMode by themeRepository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val scope = rememberCoroutineScope()
            
            RoutiqoTheme(themeMode = themeMode) {
                val navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    currentThemeMode = themeMode,
                    onThemeModeChange = { newMode ->
                        scope.launch {
                            themeRepository.setThemeMode(newMode)
                        }
                    }
                )
            }
        }
    }
}
