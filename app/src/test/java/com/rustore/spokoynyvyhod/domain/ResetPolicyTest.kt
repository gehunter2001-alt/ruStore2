package com.rustore.spokoynyvyhod.domain

import com.google.common.truth.Truth.assertThat
import com.rustore.spokoynyvyhod.worker.ResetPolicy
import org.junit.Test

class ResetPolicyTest {
    @Test
    fun reset_whenDateChanged() {
        assertThat(ResetPolicy.shouldReset("2026-03-12", "2026-03-13")).isTrue()
    }

    @Test
    fun noReset_whenSameDate() {
        assertThat(ResetPolicy.shouldReset("2026-03-13", "2026-03-13")).isFalse()
    }
}
