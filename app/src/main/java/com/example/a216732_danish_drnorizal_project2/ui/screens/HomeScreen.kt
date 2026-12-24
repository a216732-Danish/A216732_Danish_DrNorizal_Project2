package com.example.a216732_danish_drnorizal_project2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216732_danish_drnorizal_project2.data.local.FoodItem
import com.example.a216732_danish_drnorizal_project2.data.local.statusOf
import com.example.a216732_danish_drnorizal_project2.ui.components.AppIcon
import com.example.a216732_danish_drnorizal_project2.ui.components.FoodRow
import com.example.a216732_danish_drnorizal_project2.ui.components.IconCircle
import com.example.a216732_danish_drnorizal_project2.ui.components.dashedBorder
import com.example.a216732_danish_drnorizal_project2.ui.theme.AppFont
import com.example.a216732_danish_drnorizal_project2.viewmodel.FoodViewModel

// SCREEN 1: HOME
@Composable
fun HomeScreen(
    vm: FoodViewModel,
    onAdd: () -> Unit,
    onCheck: () -> Unit,
    onList: () -> Unit,
    onOpen: (Int) -> Unit,
    onFoodBank: () -> Unit = {} // ADJUSTED: added navigation callback for Community Food Bank
) {
    val foods by vm.foodList.collectAsState()
    val tracking = foods.count { !it.used }
    val needAttention = foods.count {
        statusOf(it) == "Eat soon" || statusOf(it) == "Urgent"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        TopHeader()

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            KitchenCard(
                foods = foods,
                trackingCount = tracking,
                needAttentionCount = needAttention,
                onCheck = onCheck,
                onNewFood = onAdd,
                onOpen = onOpen,
                onFoodBank = onFoodBank // ADJUSTED: forwarded onFoodBank to KitchenCard
            )
        }

        // Bottom summary bar (replaces SelectedListsBar and opens the full Food List screen)
        BottomSummaryBar(
            trackingCount = tracking,
            needAttentionCount = needAttention,
            onViewList = onList
        )
    }
}

@Composable
fun TopHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "UseItUp",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AppFont,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = "Reduce food waste",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AppFont,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun KitchenCard(
    foods: List<FoodItem>,
    trackingCount: Int,
    needAttentionCount: Int,
    onCheck: () -> Unit,
    onNewFood: () -> Unit,
    onOpen: (Int) -> Unit,
    onFoodBank: () -> Unit = {} // ADJUSTED: added optional callback parameter
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // House header row (just like old version)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconCircle(Icons.Default.Home, 56.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Text("My Kitchen", color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont)
                    Text("$trackingCount items tracked",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp, fontFamily = AppFont, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("All", color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp, fontFamily = AppFont)
                }
                Box(modifier = Modifier.padding(start = 12.dp)) {
                    AppIcon(
                        Icons.Default.KeyboardArrowUp,
                        MaterialTheme.colorScheme.onSurface, 22.dp
                    )
                }
            }

            Box(modifier = Modifier.height(16.dp))

            // Priority check row (replaces old Expiry date calendar row)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onCheck() }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconCircle(Icons.Default.DateRange, 48.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        Text(
                            text = "Priority check",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = AppFont
                        )
                        Text(
                            text = "$needAttentionCount items need attention",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontFamily = AppFont
                        )
                    }
                    AppIcon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        MaterialTheme.colorScheme.onSurfaceVariant, 22.dp
                    )
                }
            }

            // ADJUSTED: added Community Food Bank card right below Priority check
            Box(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFoodBank() }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconCircle(Icons.Default.Home, 48.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        Text(
                            text = "Community food bank",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = AppFont
                        )
                        Text(
                            text = "View shared donations",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontFamily = AppFont
                        )
                    }
                    AppIcon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        MaterialTheme.colorScheme.onSurfaceVariant, 22.dp
                    )
                }
            }

            // Divider line
            Box(
                modifier = Modifier
                    .padding(vertical = 14.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            // Food items list inside the Kitchen card (tapping opens FoodDetailScreen)
            foods.forEach { item ->
                FoodRow(item = item, onClick = { onOpen(item.id) })
                Box(modifier = Modifier.height(10.dp))
            }

            // Dashed "New food" button (just like old "New inventory" button)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .dashedBorder(MaterialTheme.colorScheme.onSurfaceVariant, 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onNewFood() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(Icons.Default.Add, MaterialTheme.colorScheme.primary, 18.dp)
                    Text(
                        text = "  New food",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 16.sp,
                        fontFamily = AppFont
                    )
                }
            }
        }
    }
}

@Composable
fun BottomSummaryBar(
    trackingCount: Int,
    needAttentionCount: Int,
    onViewList: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(Icons.AutoMirrored.Filled.List, MaterialTheme.colorScheme.onPrimary, 24.dp)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp)
        ) {
            Text(
                text = "$trackingCount items in kitchen",
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = AppFont
            )
            Text(
                text = "$needAttentionCount urgent / eat soon",
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontFamily = AppFont
            )
        }
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { onViewList() }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "List",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AppFont
            )
            AppIcon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                MaterialTheme.colorScheme.onPrimary, 20.dp
            )
        }
    }
}
