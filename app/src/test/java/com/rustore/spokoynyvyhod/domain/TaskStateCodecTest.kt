package com.rustore.spokoynyvyhod.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TaskStateCodecTest {
    @Test
    fun encodeDecode_roundtrip() {
        val encoded = TaskStateCodec.encode(
            listOf(
                TaskItem(1, "A", "custom", false, true, true, 0, false),
                TaskItem(2, "B", "custom", false, true, false, 1, false)
            )
        )

        val restored = TaskStateCodec.decode(encoded)
        assertThat(restored[1]).isTrue()
        assertThat(restored[2]).isFalse()
    }
}
