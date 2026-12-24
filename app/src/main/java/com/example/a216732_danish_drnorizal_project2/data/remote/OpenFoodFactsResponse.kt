package com.example.a216732_danish_drnorizal_project2.data.remote

import com.google.gson.annotations.SerializedName

data class OpenFoodFactsResponse(
    @SerializedName("status") val status: Int = 0,
    @SerializedName("product") val product: ProductDto? = null
)

data class ProductDto(
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("brands") val brands: String? = null,
    @SerializedName("categories") val categories: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null
)