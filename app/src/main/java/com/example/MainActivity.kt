package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.BusRepository
import com.example.ui.screens.BusBuilderScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.BusViewModel
import com.example.viewmodel.BusViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "bus-database"
        ).build()
        val repository = BusRepository(db.busDao())

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BusApp(repository)
                }
            }
        }
    }
}

@Composable
fun BusApp(repository: BusRepository) {
    val navController = rememberNavController()
    val viewModel: BusViewModel = viewModel(factory = BusViewModelFactory(repository))

    NavHost(navController = navController, startDestination = "builder") {
        composable("builder") {
            BusBuilderScreen(
                viewModel = viewModel,
                context = androidx.compose.ui.platform.LocalContext.current,
                onGoToGallery = { navController.navigate("gallery") }
            )
        }
        composable("gallery") {
            GalleryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
