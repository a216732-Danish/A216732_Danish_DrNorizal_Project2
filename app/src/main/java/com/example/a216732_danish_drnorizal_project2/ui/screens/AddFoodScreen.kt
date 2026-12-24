package com.example.a216732_danish_drnorizal_project2.ui.screens

import com.example.a216732_danish_drnorizal_project2.ui.theme.AppFont

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216732_danish_drnorizal_project2.data.local.iconForStorage
import com.example.a216732_danish_drnorizal_project2.ui.components.AppIcon
import com.example.a216732_danish_drnorizal_project2.ui.components.ScreenHeader
import com.example.a216732_danish_drnorizal_project2.viewmodel.FoodViewModel

val storageOptions = listOf("Fridge", "Freezer", "Pantry")
val priorityOptions = listOf("Fresh", "Eat soon", "Urgent")

// SCREEN 2: FORM INPUT
@Composable
fun AddFoodScreen(
    vm: FoodViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onOpenScanner: () -> Unit = {}
) {
    // STATE: what the user types and picks on this form
    var name by remember { mutableStateOf("") }
    var storage by remember { mutableStateOf("Fridge") }
    var priority by remember { mutableStateOf("Fresh") }
    var error by remember { mutableStateOf("") }

    val fieldColors = TextFieldDefaults.colors(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent
    )

    val draftBarcode by vm.draftBarcode.collectAsState()
    val draftProductName by vm.draftProductName.collectAsState()

    LaunchedEffect(draftProductName) {
        if (draftProductName.isNotBlank() && name.isBlank()) {
            name = draftProductName
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        ScreenHeader(title = "Add food", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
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
                Column(modifier = Modifier.padding(16.dp)) {

                    // Scan button (opens CameraX + ML Kit screen)
                    OutlinedButton(
                        onClick = onOpenScanner,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (draftBarcode.isNotBlank()) "Scan Again (Last: $draftBarcode)"
                            else "Scan Barcode",
                            fontFamily = AppFont
                        )
                    }

                    Box(modifier = Modifier.height(16.dp))

                    // Field 1: food name
                    Text("Food or ingredient name", color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp, fontFamily = AppFont)
                    Box(modifier = Modifier.height(8.dp))
                    TextField(
                        value = name,
                        onValueChange = {
                            name = it
                            error = ""
                        },
                        placeholder = { Text("e.g. Yogurt or Chicken", fontFamily = AppFont) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(14.dp))
                    )

                    Box(modifier = Modifier.height(20.dp))

                    // Field 2: where it is stored
                    Text("Stored in", color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp, fontFamily = AppFont)
                    Box(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        storageOptions.forEach { option ->
                            StorageOption(
                                storage = option,
                                selected = storage == option,
                                onClick = { storage = option },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Box(modifier = Modifier.height(20.dp))

                    // Field 3: consumption priority
                    Text("Condition / Priority",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp, fontFamily = AppFont)
                    Box(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        priorityOptions.forEach { option ->
                            PriorityOption(
                                label = option,
                                selected = priority == option,
                                onClick = { priority = option },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (error.isNotEmpty()) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontFamily = AppFont,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }

        // SAVE: checks the input, writes it into the ViewModel, then moves on
        Button(
            onClick = {
                if (name.trim().isEmpty()) {
                    error = "Enter a food name first"
                } else {
                    vm.add(name.trim(), storage, priority)
                    vm.clearScannedDraft()
                    onSaved()
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Save", fontWeight = FontWeight.Bold, fontFamily = AppFont)
        }
    }
}

// One selectable storage card (Fridge / Freezer / Pantry)
@Composable
fun StorageOption(
    storage: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIcon(iconForStorage(storage), MaterialTheme.colorScheme.primary, 30.dp)
            Box(modifier = Modifier.height(8.dp))
            Text(storage, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp,
                fontWeight = FontWeight.Medium, fontFamily = AppFont)
        }
    }
}

// One selectable priority card (Fresh / Eat soon / Urgent)
@Composable
fun PriorityOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = AppFont
            )
        }
    }
}