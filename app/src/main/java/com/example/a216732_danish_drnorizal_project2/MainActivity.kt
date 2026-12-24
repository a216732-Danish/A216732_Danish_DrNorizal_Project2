package com.example.a216732_danish_drnorizal_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a216732_danish_drnorizal_project2.ui.screens.AddFoodScreen
import com.example.a216732_danish_drnorizal_project2.ui.screens.BarcodeScannerScreen
import com.example.a216732_danish_drnorizal_project2.ui.screens.CommunityFoodBankScreen
import com.example.a216732_danish_drnorizal_project2.ui.screens.ExpiryCheckScreen
import com.example.a216732_danish_drnorizal_project2.ui.screens.FoodDetailScreen
import com.example.a216732_danish_drnorizal_project2.ui.screens.FoodListScreen
import com.example.a216732_danish_drnorizal_project2.ui.screens.HomeScreen
import com.example.a216732_danish_drnorizal_project2.ui.theme.A216732_Danish_DrNorizal_Project2Theme
import com.example.a216732_danish_drnorizal_project2.viewmodel.FoodViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { A216732_Danish_DrNorizal_Project2Theme { AppNavigation() } }
    }
}

// NAVIGATION: seven screens, seven routes
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // One ViewModel shared by all screens
    val vm: FoodViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {

        // Screen 1: Home Menu
        composable("home") {
            HomeScreen(
                vm = vm,
                onAdd = { navController.navigate("add") },
                onCheck = { navController.navigate("check") },
                onList = { navController.navigate("list") },
                onOpen = { id -> navController.navigate("detail/$id") },
                onFoodBank = { navController.navigate("food_bank") }
            )
        }

        // Screen 2: Form Input
        composable("add") {
            AddFoodScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                // after saving, show the new item on the list screen
                onSaved = { navController.navigate("list") { popUpTo("home") } },
                onOpenScanner = { navController.navigate("scanner") }
            )
        }

        // Screen 3: Calculation / Processing
        composable("check") {
            ExpiryCheckScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onOpen = { id -> navController.navigate("detail/$id") }
            )
        }

        // Screen 4: Summary List
        composable("list") {
            FoodListScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate("add") },
                onOpen = { id -> navController.navigate("detail/$id") }
            )
        }

        // Screen 5: Item Detail
        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            FoodDetailScreen(
                vm = vm,
                id = id,
                onBack = { navController.popBackStack() },
                onDonated = {
                    navController.navigate("food_bank") {
                        popUpTo("list")
                    }
                }
            )
        }

        // Screen 6: Barcode Scanner
        composable("scanner") {
            BarcodeScannerScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onUseScannedProduct = { barcode, productName ->
                    vm.setScannedDraft(barcode, productName)
                    navController.popBackStack()
                }
            )
        }

        // Screen 7: Community Food Bank (Firestore)
        composable("food_bank") {
            CommunityFoodBankScreen(
                vm = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}