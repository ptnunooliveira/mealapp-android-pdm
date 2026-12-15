package upca.example.mealapp.ui.viewmodel.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.mealapp.data.repository.AuthRepository
import upca.example.mealapp.data.repository.ResultWrapper
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository : AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterViewState())
    val uiState : StateFlow<RegisterViewState> = _uiState.asStateFlow()

    fun updateName(
        name : String
    ){
      _uiState.value = _uiState.value.copy(
          name = name,
          error = null,
          isLoading = false
      )
    }

    fun updateEmail(email : String) {
        _uiState.value = _uiState.value.copy(
            email = email,
            error = null,
            isLoading = false
        )
    }

    fun updatePassword(password : String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            error = null,
            isLoading = false
        )
    }

    fun register() {

        val state = _uiState.value

        if (state.email.isBlank() || state.password.isBlank() || state.name.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please fill in all fields")
            return
        }

        repository.register(state.name, state.email, state.password)
            .onEach { result ->
                when (result) {
                    is ResultWrapper.Loading -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = true,
                            error = null
                        )
                    }
                    is ResultWrapper.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isRegistered = true,
                            error = null
                        )
                    }
                    is ResultWrapper.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }
}