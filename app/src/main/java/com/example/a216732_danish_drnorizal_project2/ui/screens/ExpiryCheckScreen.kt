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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216732_danish_drnorizal_project2.data.local.statusOf
import com.example.a216732_danish_drnorizal_project2.ui.components.FoodRow
import com.example.a216732_danish_drnorizal_project2.ui.components.ScreenHeader
import com.example.a216732_danish_drnorizal_project2.ui.theme.AppFont
import com.example.a216732_danish_drnorizal_project2.viewmodel.FoodViewModel

// SCREEN 3: CALCULATION / PROCESSING
@Composable
fun ExpiryCheckScreen(
    vm: FoodViewModel,
    onBack: () -> Unit,
    onOpen: (Int) -> Unit
) {
    val foods by vm.foodList.collectAsState()

    // PROCESSING: count the items by status, calculate percentage, and list urgent ones first
    val fresh = foods.count { statusOf(it) == "Fresh" }
    val soon = foods.count { statusOf(it) == "Eat soon" }
    val urgent = foods.count { statusOf(it) == "Urgent" }
    val active = foods.count { !it.used }
    val percent = if (active == 0) 0 else (soon + urgent) * 100 / active

    // Show "Urgent" items at the top, followed by "Eat soon" items
    val useFirst = foods
        .filter { !it.used && (it.priority == "Urgent" || it.priority == "Eat soon") }
        .sortedBy { if (it.priority == "Urgent") 0 else 1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ScreenHeader(title = "Priority check", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Percentage card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("$percent%",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 40.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont)
                    Text("of your kitchen items need attention",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 15.sp, fontFamily = AppFont)
                }
            }

            Box(modifier = Modifier.height(16.dp))

            // Three count cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CountCard("Fresh", fresh, MaterialTheme.colorScheme.surfaceContainerHigh,
                    Modifier.weight(1f))
                CountCard("Eat soon", soon, MaterialTheme.colorScheme.tertiaryContainer,
                    Modifier.weight(1f))
                CountCard("Urgent", urgent, MaterialTheme.colorScheme.errorContainer,
                    Modifier.weight(1f))
            }

            Box(modifier = Modifier.height(24.dp))

            Text("Use these first", color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont)
            Box(modifier = Modifier.height(10.dp))

            if (useFirst.isEmpty()) {
                Text("Everything is fresh. Great job!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp, fontFamily = AppFont)
            } else {
                useFirst.forEach { item ->
                    FoodRow(item = item, onClick = { onOpen(item.id) })
                    Box(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun CountCard(label: String, count: Int, container: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$count", color = MaterialTheme.colorScheme.onSurface, fontSize = 28.sp,
                fontWeight = FontWeight.Bold, fontFamily = AppFont)
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp,
                fontFamily = AppFont)
        }
    }
}
