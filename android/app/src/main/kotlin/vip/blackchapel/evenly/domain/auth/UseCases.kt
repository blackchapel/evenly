package vip.blackchapel.evenly.domain.auth

import javax.inject.Inject

class SignIn @Inject constructor(
    private val identity: IdentityProvider,
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() = repository.signIn(identity.requestToken())
}

class SignOut @Inject constructor(
    private val identity: IdentityProvider,
    private val repository: AuthRepository,
) {
    suspend operator fun invoke() {
        repository.signOut()
        identity.forget()
    }
}
