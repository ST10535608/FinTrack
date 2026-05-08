package com.makayla.fintrack.data.model

enum class Category(val displayName: String, val emoji: String) {
    FOOD("Food", "🍔"),
    TRANSPORT("Transport", "🚗"),
    ENTERTAINMENT("Entertainment", "🎮"),
    SHOPPING("Shopping", "🛍️"),
    HEALTH("Health", "💊"),
    EDUCATION("Education", "📚"),
    UTILITIES("Utilities", "💡"),
    OTHER("Other", "📦")
}