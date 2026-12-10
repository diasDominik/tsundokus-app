package uk.tsundokus.features.settings.domain.passkeys

import uk.tsundokus.core.domain.auth.PasskeyCeremony
import uk.tsundokus.core.domain.util.DataError
import uk.tsundokus.core.domain.util.EmptyResult
import uk.tsundokus.core.domain.util.Result

// Enrolling needs an existing session (a passkey is another way into an account, never a way to open one),
// so this lives with the account settings rather than with sign-in.
interface PasskeyService {
    suspend fun passkeys(): Result<List<Passkey>, DataError.Remote>

    suspend fun beginEnrolment(): Result<PasskeyCeremony, DataError.Remote>

    suspend fun finishEnrolment(
        ceremonyId: String,
        responseJson: String,
        label: String?,
    ): Result<Passkey, DataError.Remote>

    suspend fun delete(credentialId: String): EmptyResult<DataError.Remote>
}
