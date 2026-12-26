package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object ProductCategories {
    const val HOME = "Home"
    const val ALL = "All Items"
    const val FLAGS = "Flags & Banners"
    const val DECOR = "Home & Office Decor"
    const val BADGES = "Badges & Accessories"
    const val BALLOONS = "Balloons & Garlands"
    const val COMBOS = "Festive Combo Packs"

    val allFilterTabs = listOf(HOME, ALL, FLAGS, DECOR, BADGES, BALLOONS, COMBOS)
    val sellerCategories = listOf(FLAGS, DECOR, BADGES, BALLOONS, COMBOS)
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val priceInr: Double,
    val category: String,
    val description: String,
    val rating: Double = 4.8,
    val reviewCount: Int = 12,
    val imageSource: String = "drawable:img_prod_flags",
    val badgeTag: String = "New Arrival",
    val createdAt: Long = System.currentTimeMillis(),
)
