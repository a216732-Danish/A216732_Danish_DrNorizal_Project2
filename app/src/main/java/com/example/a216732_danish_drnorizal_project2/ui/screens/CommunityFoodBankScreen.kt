package com.example.a216732_danish_drnorizal_project2.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a216732_danish_drnorizal_project2.ui.components.ScreenHeader
import com.example.a216732_danish_drnorizal_project2.viewmodel.FoodViewModel

@Composable
fun CommunityFoodBankScreen(
    vm: FoodViewModel,
    onBack: () -> Unit
) {
    val donations by vm.communityDonations.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Community Food Bank", onBack = onBack)

        if (donations.isEmpty()) {
            Text(
                text = "No donated items yet. Donate from Food Detail to share.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(donations, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text("From: ${item.storage} • ${item.priority}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}