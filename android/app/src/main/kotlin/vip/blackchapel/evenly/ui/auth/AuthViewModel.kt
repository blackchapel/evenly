package vip.blackchapel.evenly.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vip.blackchapel.evenly.domain.auth.AuthRepository
import vip.blackchapel.evenly.domain.auth.AuthState
import vip.blackchapel.evenly.domain.auth.SignIn
import vip.blackchapel.evenly.domain.auth.SignInException
import vip.blackchapel.evenly.domain.auth.SignInFailure
import vip.blackchapel.evenly.domain.auth.SignOut
import javax.inject.Inject

data class SignInUiState(val busy: Boolean = false, val failure: SignInFailure? = null)

@HiltViewModel
class AuthViewModel @Inject constructor(
    repository: AuthRepository,
    private val signInUseCase: SignIn,
    private val signOutUseCase: SignOut,
) : ViewModel() {
    val authState: StateFlow<AuthState> =
        repository.state.stateIn(viewModelScope, SharingStarted.Eagerly, AuthState.Loading)

    private val _signIn = MutableStateFlow(SignInUiState())
    val signInState: StateFlow<SignInUiState> = _signIn.asStateFlow()

    fun signIn() {
        if (_signIn.value.busy) return
        _signIn.value = SignInUiState(busy = true)
        viewModelScope.launch {
            try {
                signInUseCase()
                _signIn.value = SignInUiState()
            } catch (e: SignInException) {
                // Closing the Google sheet is not an error worth showing.
                _signIn.value = SignInUiState(failure = e.failure.takeIf { it != SignInFailure.CANCELLED })
            }
        }
    }

    fun signOut() {
        _signIn.update { SignInUiState() }
        viewModelScope.launch { signOutUseCase() }
    }
}
