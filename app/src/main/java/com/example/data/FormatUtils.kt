package com.example.data

import android.content.Context
import android.net.Uri
import com.example.R
import java.io.File
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

object CurrencyFormatter {
    private val inrFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    private val inrDecimalFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }

    fun formatCompact(amount: Double): String {
        return if (amount % 1.0 == 0.0) inrFormat.format(amount) else inrDecimalFormat.format(amount)
    }

    fun formatWithDecimals(amount: Double): String = inrDecimalFormat.format(amount)
}

object ProductImageResolver {
    fun resolveModel(imageSource: String): Any {
        return when (imageSource) {
            "drawable:img_prod_flags" -> R.drawable.img_prod_flags
            "drawable:img_prod_badges" -> R.drawable.img_prod_badges
            "drawable:img_prod_decor" -> R.drawable.img_prod_decor
            "drawable:img_republic_hero" -> R.drawable.img_republic_hero
            else -> if (imageSource.startsWith("http://") ||
                imageSource.startsWith("https://") ||
                imageSource.startsWith("file://") ||
                imageSource.startsWith("content://")
            ) {
                imageSource
            } else {
                val file = File(imageSource)
                if (file.exists()) file else R.drawable.img_prod_decor
            }
        }
    }

    fun defaultDrawableForCategory(category: String): String {
        return when (category) {
            ProductCategories.FLAGS -> "drawable:img_prod_flags"
            ProductCategories.BADGES -> "drawable:img_prod_badges"
            ProductCategories.BALLOONS -> "drawable:img_prod_decor"
            ProductCategories.COMBOS -> "drawable:img_prod_decor"
            else -> "drawable:img_republic_hero"
        }
    }

    fun fallbackDrawableRes(category: String): Int {
        return when (category) {
            ProductCategories.FLAGS -> R.drawable.img_prod_flags
            ProductCategories.BADGES -> R.drawable.img_prod_badges
            ProductCategories.BALLOONS -> R.drawable.img_prod_decor
            ProductCategories.COMBOS -> R.drawable.img_prod_decor
            else -> R.drawable.img_republic_hero
        }
    }

    fun copyPickedPhotoToInternalStorage(context: Context, uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "product_images").apply { mkdirs() }
            val dest = File(dir, "prod_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            Uri.fromFile(dest).toString()
        }.getOrNull()
    }
}
