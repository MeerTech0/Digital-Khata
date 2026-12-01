package com.digital.khata.data

import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val shopName: String = "",
    val ownerName: String = "",
    val city: String = "",
    val phone: String = "",
    val pinHash: String = "",
)

@Serializable
data class Customer(
    val id: String,
    val name: String,
    val phone: String = "",
    val note: String = "",
    val archived: Boolean = false,
    val createdAt: Long = 0L,
)

@Serializable
data class Txn(
    val id: String,
    val customerId: String,
    val type: String = "udhaar", // "udhaar" | "jama"
    val amount: Double = 0.0,
    val date: String = "", // yyyy-MM-dd
    val note: String = "",
    val createdAt: Long = 0L,
)

@Serializable
data class KhataState(
    val profile: Profile? = null,
    val customers: List<Customer> = emptyList(),
    val txns: List<Txn> = emptyList(),
    val lang: String = "ur", // "ur" (Roman Urdu) | "en"
)
