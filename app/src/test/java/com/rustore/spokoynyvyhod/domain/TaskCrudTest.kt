package com.rustore.spokoynyvyhod.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TaskCrudTest {
    @Test
    fun addAndDeleteCustomTask() {
        val mutable = mutableListOf(
            TaskItem(1, "Выключить свет", "light", true, true, false, 0, false)
        )
        mutable.add(TaskItem(2, "Проверить рюкзак", "bag", false, true, false, 1, false))
        assertThat(mutable).hasSize(2)

        mutable.removeAll { it.id == 2L && !it.isDefault }
        assertThat(mutable).hasSize(1)
        assertThat(mutable.first().title).isEqualTo("Выключить свет")
    }
}
