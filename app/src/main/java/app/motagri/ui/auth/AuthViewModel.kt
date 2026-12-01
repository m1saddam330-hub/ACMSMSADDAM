package app.motagri.ui.auth
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.motagri.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(private val repo: AuthRepository) : ViewModel() {
    fun signIn(email: String, pass: String, signUp: Boolean, storeName: String,
               onDone: (Result<Unit>) -> Unit) = viewModelScope.launch {
        onDone(if (signUp) repo.signUpWithEmail(email, pass, storeName)
               else repo.signInWithEmail(email, pass))
    }
}