package com.example.a216732_danish_drnorizal_project2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a216732_danish_drnorizal_project2.data.local.AppDatabase
import com.example.a216732_danish_drnorizal_project2.data.local.FoodItem
import com.example.a216732_danish_drnorizal_project2.data.remote.DonationItem
import com.example.a216732_danish_drnorizal_project2.data.remote.FirestoreRepository
import com.example.a216732_danish_drnorizal_project2.data.remote.ProductDto
import com.example.a216732_danish_drnorizal_project2.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FoodViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).foodDao()

    // Live list from Room — updates your UI automatically whenever the DB changes
    val foodList: StateFlow<List<FoodItem>> = dao.getAllItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val foods: List<FoodItem>
        get() = foodList.value

    private val _scannedProduct = MutableStateFlow<ProductDto?>(null)
    val scannedProduct: StateFlow<ProductDto?> = _scannedProduct.asStateFlow()

    private val _apiError = MutableStateFlow<String?>(null)
    val apiError: StateFlow<String?> = _apiError.asStateFlow()

    private val _draftBarcode = MutableStateFlow("")
    val draftBarcode: StateFlow<String> = _draftBarcode.asStateFlow()

    private val _draftProductName = MutableStateFlow("")
    val draftProductName: StateFlow<String> = _draftProductName.asStateFlow()

    private val firestoreRepo = FirestoreRepository()

    val communityDonations: StateFlow<List<DonationItem>> = firestoreRepo.observeDonations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val scannedBarcodesByName = mutableMapOf<String, String>()

    fun donateFood(item: FoodItem, barcode: String = "") {
        viewModelScope.launch {
            try {
                firestoreRepo.donateItem(
                    DonationItem(
                        name = item.name,
                        storage = item.storage,
                        priority = item.priority,
                        barcode = barcode
                    )
                )
            } catch (_: Exception) {
                // Ignore exception to complete local operation
            }
            dao.deleteItem(item)
        }
    }

    fun add(name: String, storage: String, priority: String) {
        viewModelScope.launch {
            dao.insertItem(FoodItem(name = name, storage = storage, priority = priority))
        }
    }

    fun addFood(item: FoodItem) {
        viewModelScope.launch {
            dao.insertItem(item)
        }
    }

    fun updateFood(item: FoodItem) {
        viewModelScope.launch {
            dao.updateItem(item)
        }
    }

    fun updatePriority(id: Int, priority: String) {
        viewModelScope.launch {
            val item = foodList.value.find { it.id == id } ?: return@launch
            dao.updateItem(item.copy(priority = priority))
        }
    }

    fun markUsed(id: Int) {
        viewModelScope.launch {
            val item = foodList.value.find { it.id == id } ?: return@launch
            dao.updateItem(item.copy(used = true))
        }
    }

    fun deleteFood(item: FoodItem) {
        viewModelScope.launch {
            dao.deleteItem(item)
        }
    }

    fun remove(id: Int) {
        viewModelScope.launch {
            dao.deleteById(id)
        }
    }

    fun findById(id: Int): FoodItem? {
        return foodList.value.find { it.id == id }
    }

    fun fetchProductByBarcode(barcode: String) {
        viewModelScope.launch {
            _apiError.value = null
            try {
                val response = RetrofitClient.api.getProductByBarcode(barcode)
                if (response.status == 1 && response.product != null) {
                    _scannedProduct.value = response.product
                } else {
                    _apiError.value = "Product not found for barcode: $barcode"
                }
            } catch (e: Exception) {
                _apiError.value = "Failed to fetch product: ${e.message}"
            }
        }
    }

    fun setScannedDraft(barcode: String, productName: String) {
        _draftBarcode.value = barcode
        _draftProductName.value = productName
        if (productName.isNotBlank() && barcode.isNotBlank()) {
            scannedBarcodesByName[productName.trim().lowercase()] = barcode.trim()
        }
    }

    fun clearScannedDraft() {
        _draftBarcode.value = ""
        _draftProductName.value = ""
    }

    fun clearScannedProduct() {
        _scannedProduct.value = null
        _apiError.value = null
    }

    fun barcodeForName(name: String): String {
        return scannedBarcodesByName[name.trim().lowercase()].orEmpty()
    }
}

