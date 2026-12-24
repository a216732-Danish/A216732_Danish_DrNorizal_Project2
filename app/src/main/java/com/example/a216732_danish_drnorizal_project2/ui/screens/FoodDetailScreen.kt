package com.example.a216732_danish_drnorizal_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216732_danish_drnorizal_project2.data.local.iconForStorage
import com.example.a216732_danish_drnorizal_project2.data.local.statusOf
import com.example.a216732_danish_drnorizal_project2.ui.components.IconCircleRes
import com.example.a216732_danish_drnorizal_project2.ui.components.ScreenHeader
import com.example.a216732_danish_drnorizal_project2.ui.components.StatusBadge
import com.example.a216732_danish_drnorizal_project2.ui.theme.AppFont
import com.example.a216732_danish_drnorizal_project2.viewmodel.FoodViewModel

// SCREEN 5: ITEM DETAIL
@Composable
fun FoodDetailScreen(
    vm: FoodViewModel,
    id: Int,
    onBack: () -> Unit,
    onDonated: () -> Unit = {}
) {
    val foods by vm.foodList.collectAsState()

    // Find the item using the id that came through the route
    val item = foods.find { it.id == id }

    val barcode = item?.let { vm.barcodeForName(it.name) }.orEmpty()
    if (barcode.isNotBlank()) {
        Text(
            "Barcode: $barcode",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            fontFamily = AppFont
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ScreenHeader(title = "Food detail", onBack = onBack)

        if (item != null) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconCircleRes(iconForStorage(item.storage), 88.dp)
                        Box(modifier = Modifier.height(16.dp))
                        Text(item.name, color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont)
                        Box(modifier = Modifier.height(8.dp))
                        StatusBadge(statusOf(item))
                        Box(modifier = Modifier.height(12.dp))
                        Text("Stored in: ${item.storage}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp, fontFamily = AppFont)
                        Text("Status: ${if (item.used) "Already used" else item.priority}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp, fontFamily = AppFont)
                    }
                }

                Box(modifier = Modifier.height(20.dp))

                // Allow changing priority anytime
                Text(
                    text = "Update priority",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    fontFamily = AppFont
                )
                Box(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    priorityOptions.forEach { option ->
                        PriorityOption(
                            label = option,
                            selected = !item.used && item.priority == option,
                            onClick = { vm.updatePriority(id, option) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Changes the item in the ViewModel (the status badge updates by itself)
            Button(
                onClick = { vm.markUsed(id) },
                enabled = !item.used,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("Mark as used", fontWeight = FontWeight.Bold, fontFamily = AppFont)
            }

            Box(modifier = Modifier.height(10.dp))

            // Shares to Firestore community_food_bank and removes from local Room DB
            OutlinedButton(
                onClick = {
                    vm.donateFood(item, barcode) // or vm.donateFood(item = item, barcode = barcode) if named params match
                    onDonated()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("Donate to Food Bank", fontWeight = FontWeight.Bold, fontFamily = AppFont)
            }

            Box(modifier = Modifier.height(10.dp))

            // Removes the item from the ViewModel and goes back
            Button(
                onClick = {
                    vm.remove(id)
                    onBack()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            ) {
                Text("Remove", fontWeight = FontWeight.Bold, fontFamily = AppFont)
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Item not found", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = AppFont)
            }
        }
    }
}