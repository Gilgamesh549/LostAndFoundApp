package com.example.lostandfoundapp

data class LostFoundItem(
    val id: Long = 0L,
    val postType: String,
    val itemName: String,
    val category: String,
    val description: String,
    val location: String,
    val contactName: String,
    val contactPhone: String,
    val imageUri: String,
    val createdAt: Long
)
