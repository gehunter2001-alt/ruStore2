package com.rustore.spokoynyvyhod.util

import androidx.annotation.DrawableRes
import com.rustore.spokoynyvyhod.R

object IconCatalog {
    val availableKeys = listOf("water", "stove", "light", "iron", "door", "window", "pet", "custom", "bag", "keys")

    @DrawableRes
    fun resolve(key: String): Int = when (key) {
        "water" -> R.drawable.ic_task_water
        "stove" -> R.drawable.ic_task_stove
        "light" -> R.drawable.ic_task_light
        "iron" -> R.drawable.ic_task_iron
        "door" -> R.drawable.ic_task_door
        "window" -> R.drawable.ic_task_window
        "pet" -> R.drawable.ic_task_pet
        "bag" -> R.drawable.ic_task_bag
        "keys" -> R.drawable.ic_task_keys
        else -> R.drawable.ic_task_custom
    }
}
