package info.firozansari.cleanarchitecture.core.common

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CancellationException
import org.junit.Test

class AppResultTest {

    @Test
    fun `map and flatMap transform Success values`() {
        val result: AppResult<Int> = AppResult.Success(10)

        val mapped = result
            .map { it * 2 }
            .flatMap { AppResult.Success("value=$it") }

        assertThat(mapped).isEqualTo(AppResult.Success("value=20"))
        assertThat(mapped.getOrNull()).isEqualTo("value=20")
        assertThat(mapped.errorOrNull()).isNull()
    }

    @Test
    fun `map and flatMap preserve Failure without invoking lambdas`() {
        val error = AppError.Validation("Invalid")
        val result: AppResult<Int> = AppResult.Failure(error)
        var invoked = false

        val mapped = result
            .map {
                invoked = true
                it * 2
            }
            .flatMap {
                invoked = true
                AppResult.Success(it.toString())
            }

        assertThat(invoked).isFalse()
        assertThat(mapped).isEqualTo(AppResult.Failure(error))
        assertThat(mapped.getOrNull()).isNull()
        assertThat(mapped.errorOrNull()).isEqualTo(error)
    }

    @Test
    fun `onSuccess and onFailure invoke only the matching callback`() {
        var successValue: String? = null
        var failureError: AppError? = null

        AppResult.Success("ok")
            .onSuccess { successValue = it }
            .onFailure { failureError = it }

        assertThat(successValue).isEqualTo("ok")
        assertThat(failureError).isNull()

        val notFound = AppError.NotFound("User", 42L)
        AppResult.Failure(notFound)
            .onSuccess { successValue = "unexpected" }
            .onFailure { failureError = it }

        assertThat(successValue).isEqualTo("ok")
        assertThat(failureError).isEqualTo(notFound)
        assertThat(notFound.message).contains("42")
    }

    @Test
    fun `runAppCatching converts standard exceptions into Failure`() {
        val result = runAppCatching<Int> {
            error("boom")
        }

        assertThat(result).isInstanceOf(AppResult.Failure::class.java)
        assertThat(result.errorOrNull()?.message).isEqualTo("boom")
    }

    @Test(expected = CancellationException::class)
    fun `runAppCatching rethrows CancellationException`() {
        runAppCatching {
            throw CancellationException("cancelled")
        }
    }
}
