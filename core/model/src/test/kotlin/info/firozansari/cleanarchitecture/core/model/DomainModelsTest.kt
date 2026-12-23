package info.firozansari.cleanarchitecture.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DomainModelsTest {

    @Test
    fun `user initials derive up to two uppercase letters`() {
        val fullNameUser =
            User(
                fullName = "  amina   patel  ",
                email = "amina@cleanarch.dev",
                role = UserRole.ENGINEERING,
            )
        val singleNameUser =
            User(
                fullName = "Prince",
                email = "prince@cleanarch.dev",
                role = UserRole.DESIGN,
            )
        val blankNameUser =
            User(
                fullName = "   ",
                email = "blank@cleanarch.dev",
                role = UserRole.QA,
            )

        assertThat(fullNameUser.initials).isEqualTo("AP")
        assertThat(singleNameUser.initials).isEqualTo("P")
        assertThat(blankNameUser.initials).isEqualTo("?")
    }

    @Test
    fun `task status cycles deterministically`() {
        assertThat(TaskStatus.TODO.next()).isEqualTo(TaskStatus.IN_PROGRESS)
        assertThat(TaskStatus.IN_PROGRESS.next()).isEqualTo(TaskStatus.DONE)
        assertThat(TaskStatus.DONE.next()).isEqualTo(TaskStatus.TODO)
    }

    @Test
    fun `task priority sort weights rank HIGH above MEDIUM above LOW`() {
        assertThat(TaskPriority.HIGH.sortWeight).isGreaterThan(TaskPriority.MEDIUM.sortWeight)
        assertThat(TaskPriority.MEDIUM.sortWeight).isGreaterThan(TaskPriority.LOW.sortWeight)
    }
}
