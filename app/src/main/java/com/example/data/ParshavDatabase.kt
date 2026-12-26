package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ProductEntity::class], version = 1, exportSchema = false)
abstract class ParshavDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: ParshavDatabase? = null

        fun getInstance(context: Context): ParshavDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ParshavDatabase::class.java,
                    "parshav_sales.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object SeedCatalog {
    fun initialProducts(): List<ProductEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            ProductEntity(
                name = "Premium Tricolor Handheld Flag (Pack of 12)",
                priceInr = 149.0,
                category = ProductCategories.FLAGS,
                description = "Crisp satin-finish Indian national flags with smooth wooden staffs, ideal for school assemblies and rallies.",
                rating = 4.8,
                reviewCount = 342,
                imageSource = "drawable:img_prod_flags",
                badgeTag = "Bestseller",
                createdAt = now - 80_000L,
            ),
            ProductEntity(
                name = "Table Khadi Flag with Brass Stand",
                priceInr = 350.0,
                category = ProductCategories.FLAGS,
                description = "Authentic woven Khadi cotton tricolor desk flag mounted on a weighted polished brass rod and base.",
                rating = 4.9,
                reviewCount = 218,
                imageSource = "drawable:img_prod_flags",
                badgeTag = "Khadi Craft",
                createdAt = now - 70_000L,
            ),
            ProductEntity(
                name = "Tricolor Enamel Lapel Pin Badges (Set of 10)",
                priceInr = 99.0,
                category = ProductCategories.BADGES,
                description = "Gold-rimmed glossy enamel lapel pins with secure butterfly clutch backs for offices and events.",
                rating = 4.7,
                reviewCount = 485,
                imageSource = "drawable:img_prod_badges",
                badgeTag = "Top Rated",
                createdAt = now - 60_000L,
            ),
            ProductEntity(
                name = "Satin Tricolor Ribbon Rosettes (Pack of 6)",
                priceInr = 179.0,
                category = ProductCategories.BADGES,
                description = "Hand-pleated saffron, white, and emerald satin rosette badges with Ashoka Chakra centerpiece.",
                rating = 4.6,
                reviewCount = 164,
                imageSource = "drawable:img_prod_badges",
                badgeTag = "Event Pick",
                createdAt = now - 50_000L,
            ),
            ProductEntity(
                name = "Tricolor Metallic Balloon Set (60 Pcs)",
                priceInr = 199.0,
                category = ProductCategories.BALLOONS,
                description = "High-gloss latex balloons in saffron orange, pearl white, and emerald green with curling ribbon.",
                rating = 4.8,
                reviewCount = 529,
                imageSource = "drawable:img_prod_decor",
                badgeTag = "Festive Hit",
                createdAt = now - 40_000L,
            ),
            ProductEntity(
                name = "Republic Day Wall Fan & Bunting Garland",
                priceInr = 249.0,
                category = ProductCategories.DECOR,
                description = "Foldable pleated paper fan garlands in bright Indian tricolor shades for lobbies, halls, and classrooms.",
                rating = 4.7,
                reviewCount = 203,
                imageSource = "drawable:img_prod_decor",
                badgeTag = "Easy Hang",
                createdAt = now - 30_000L,
            ),
            ProductEntity(
                name = "Tricolor Satin Table Runner & Silk Drape",
                priceInr = 399.0,
                category = ProductCategories.DECOR,
                description = "Lustrous wrinkle-resistant tricolor satin drape for reception desks, stage podiums, and dining tables.",
                rating = 4.8,
                reviewCount = 117,
                imageSource = "drawable:img_republic_hero",
                badgeTag = "Premium",
                createdAt = now - 20_000L,
            ),
            ProductEntity(
                name = "26 January Grand Celebration Combo Pack",
                priceInr = 699.0,
                category = ProductCategories.COMBOS,
                description = "Complete office & home kit: 60 balloons, paper garlands, 12 hand flags, 10 lapel pins & satin runner.",
                rating = 4.9,
                reviewCount = 412,
                imageSource = "drawable:img_prod_decor",
                badgeTag = "Save 25%",
                createdAt = now - 10_000L,
            ),
        )
    }
}
