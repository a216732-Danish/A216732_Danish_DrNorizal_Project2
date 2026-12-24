package com.example.a216732_danish_drnorizal_project2.data.remote

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await

data class DonationItem(
    val id: String = "",
    val name: String = "",
    val storage: String = "",
    val priority: String = "",
    val barcode: String = "",
    val donatedAt: Long = System.currentTimeMillis()
)

class FirestoreRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val collection = db.collection("community_food_bank")

    suspend fun donateItem(item: DonationItem) {
        try {
            val docRef = collection.document()
            docRef.set(item.copy(id = docRef.id)).await()
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to donate item to Firestore: ${e.message}")
        }
    }

    fun observeDonations(): Flow<List<DonationItem>> = callbackFlow {
        val listener = collection
            .orderBy("donatedAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("FirestoreRepository", "Firestore snapshot listener warning: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(DonationItem::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }.catch { e ->
        Log.e("FirestoreRepository", "Error observing donations: ${e.message}")
        emit(emptyList())
    }
}