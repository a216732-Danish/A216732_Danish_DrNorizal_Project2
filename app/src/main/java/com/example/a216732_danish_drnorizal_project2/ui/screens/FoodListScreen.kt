package com.example.a216732_danish_drnorizal_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216732_danish_drnorizal_project2.ui.components.FoodRow
import com.example.a216732_danish_drnorizal_project2.ui.components.ScreenHeader
import com.example.a216732_danish_drnorizal_project2.ui.theme.AppFont
import com.example.a216732_danish_drnorizal_project2.viewmodel.FoodViewModel

// SCREEN 4: SUMMARY LIST
@Composable
fun FoodListScreen(
    vm: FoodViewModel,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit
) {
    val foods by vm.foodList.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ScreenHeader(title = "Food list", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("${foods.size} items",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp, fontFamily = AppFont)
            Box(modifier = Modifier.height(10.dp))

            if (foods.isEmpty()) {
                Text("No food added yet. Tap Add food below.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp, fontFamily = AppFont)
            }

            // One Card for every item in the ViewModel's list
            foods.forEach { item ->
                FoodRow(item = item, onClick = { onOpen(item.id) })
                Box(modifier = Modifier.height(10.dp))
            }
        }

        Button(
            onClick = onAdd,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Add food", fontWeight = FontWeight.Bold, fontFamily = AppFont)
        }
    }
}
