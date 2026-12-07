package info.firozansari.cleanarchitecture.core.database

import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.model.TaskPriority
import info.firozansari.cleanarchitecture.core.model.TaskStatus
import info.firozansari.cleanarchitecture.core.model.UserRole
import org.junit.Test

class RoomTypeConvertersTest {
    private val converters = RoomTypeConverters()

    @Test
    fun `converters round-trip all enum values and fall back safely on unknown names`() {
        UserRole.entries.forEach { role ->
            assertThat(converters.toUserRole(converters.fromUserRole(role))).isEqualTo(role)
        }
        TaskStatus.entries.forEach { status ->
            assertThat(converters.toTaskStatus(converters.fromTaskStatus(status))).isEqualTo(status)
        }
        TaskPriority.entries.forEach { priority ->
            assertThat(converters.toTaskPriority(converters.fromTaskPriority(priority))).isEqualTo(priority)
        }

        assertThat(converters.toUserRole("UNKNOWN")).isEqualTo(UserRole.ENGINEERING)
        assertThat(converters.toTaskStatus("UNKNOWN")).isEqualTo(TaskStatus.TODO)
        assertThat(converters.toTaskPriority("UNKNOWN")).isEqualTo(TaskPriority.MEDIUM)
    }
}
