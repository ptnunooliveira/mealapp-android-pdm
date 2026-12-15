package upca.example.mealapp.ui.viewmodel.meallist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.mealapp.data.repository.MealRepository
import upca.example.mealapp.data.repository.ResultWrapper
import javax.inject.Inject

@HiltViewModel
class MealListViewModel @Inject constructor(
    private val repository : MealRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealListViewState())
    val uiState : StateFlow<MealListViewState> = _uiState.asStateFlow()

    fun fetchMeals(category: String) {

        repository.getMealsByCategory(category)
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
                            mealList = result.data ?: emptyList(),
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