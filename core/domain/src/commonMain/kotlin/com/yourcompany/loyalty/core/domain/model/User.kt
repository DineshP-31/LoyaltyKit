package com.yourcompany.loyalty.core.domain.model

/** The signed-in customer. */
data class User(
    val id: String,
    val name: String,
    val email: String,
)
