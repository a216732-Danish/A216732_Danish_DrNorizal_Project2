package com.example.a216732_danish_drnorizal_project2.data.local

import androidx.annotation.DrawableRes
import com.example.a216732_danish_drnorizal_project2.R
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val storage: String,
    val priority: String = "Medium",
    val used: Boolean = false,
    val idDonated: Boolean = false
)

@DrawableRes
fun iconForStorage(storage: String): Int = when (storage) {
    "Freezer" -> R.drawable.freeze
    "Fridge" -> R.drawable.fridge
    else -> R.drawable.inventory
}

fun statusOf(item: FoodItem): String {
    return if (item.used) "Used" else item.priority
}
