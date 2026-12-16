package com.pripayer.eventorganizer.data

import com.google.gson.annotations.SerializedName

data class TiketItem(
    val id: Int,
    val kategori: String,
    val harga: Int,
    val kuota: Int,
    @SerializedName("nama_event") val namaEvent: String? = null
)

data class TiketRequest(
    val kategori: String,
    val harga: Int,
    val kuota: Int,
    @SerializedName("event_id") val eventId: Int
)

data class IdData(
    val id: Int
)

data class TiketListResponse(
    val status: Boolean,
    val message: String,
    val data: List<TiketItem>?
)

data class TiketDetailResponse(
    val status: Boolean,
    val message: String,
    val data: TiketItem?
)

data class ActionResponse(
    val status: Boolean,
    val message: String,
    val data: IdData?
)

data class ErrorResponse(
    val status: Boolean? = null,
    val message: String? = null
)