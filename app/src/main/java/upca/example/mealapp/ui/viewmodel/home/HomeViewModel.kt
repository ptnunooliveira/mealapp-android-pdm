package upca.example.mealapp.ui.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.mealapp.data.repository.AuthRepository
import upca.example.mealapp.data.repository.FavoritesRepository
import upca.example.mealapp.data.repository.ResultWrapper
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository : AuthRepository,
    private val favoritesRepository : FavoritesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeViewState())
    val uiState : StateFlow<HomeViewState> = _uiState.asStateFlow()

    fun fetchUser() {

        repository.getCurrentUser()
            .onEach { result ->
                when(result) {
                    is ResultWrapper.Loading -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = true,
                            error = null
                        )
                    }
                    is ResultWrapper.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            user = result.data,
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
            }
            .launchIn(viewModelScope)
    }


    fun fetchFavorites() {

        favoritesRepository.getFavorites()
            .onEach { result ->
                when(result) {
                    is ResultWrapper.Loading -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = true,
                            error = null
                        )
                    }
                    is ResultWrapper.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            favorites =  result.data ?: emptyList(),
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
            }
            .launchIn(viewModelScope)
    }
}