package com.rustore.spokoynyvyhod.domain

object TaskStateCodec {
    fun encode(items: List<TaskItem>): String = items.joinToString("|") { "${it.id},${it.isCompleted}" }

    fun decode(encoded: String): Map<Long, Boolean> = encoded
        .split("|")
        .filter { it.contains(",") }
        .associate {
            val parts = it.split(",")
            (parts[0].toLongOrNull() ?: -1L) to (parts.getOrNull(1)?.toBooleanStrictOrNull() ?: false)
        }
        .filterKeys { it >= 0 }
}
