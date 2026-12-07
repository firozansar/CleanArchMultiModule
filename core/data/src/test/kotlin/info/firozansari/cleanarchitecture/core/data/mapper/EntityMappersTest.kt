package info.firozansari.cleanarchitecture.core.data.mapper

import com.google.common.truth.Truth.assertThat
import info.firozansari.cleanarchitecture.core.testing.TestFixtures
import org.junit.Test

class EntityMappersTest {

    @Test
    fun `user domain and entity mappers round-trip losslessly`() {
        val user = TestFixtures.amina
        assertThat(user.toEntity().toDomain()).isEqualTo(user)
    }

    @Test
    fun `task domain and entity mappers round-trip losslessly`() {
        val task = TestFixtures.highPriorityTodo
        assertThat(task.toEntity().toDomain()).isEqualTo(task)
    }
}
