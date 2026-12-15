package upca.example.mealapp.ui.viewmodel.mealdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.mealapp.data.model.Meal
import upca.example.mealapp.data.repository.FavoritesRepository
import upca.example.mealapp.data.repository.MealRepository
import upca.example.mealapp.data.repository.ResultWrapper
import javax.inject.Inject

@HiltViewModel
class MealDetailViewModel @Inject constructor(
    private val repository : MealRepository,
    private val favoritesRepository : FavoritesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealDetailViewState())
    val uiState: StateFlow<MealDetailViewState> = _uiState.asStateFlow()

    fun fetchMeal(id: String) {

        repository.getMealById(id)
            .onEach { result ->
                when (result) {
                    is ResultWrapper.Loading -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = true,
                            meal = null,
                            isFavorite = false,
                            error = null
                        )
                    }

                    is ResultWrapper.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            meal = result.data,
                            error = null
                        )
                        result.data?.let { mealDetail ->
                            checkFavorite(mealDetail.id)
                        }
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

    fun fetchRandomMeal() {

        repository.getRandomMeal()
            .onEach { result ->
                when (result) {
                    is ResultWrapper.Loading -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = true,
                            meal = null,
                            isFavorite = false,
                            error = null
                        )
                    }

                    is ResultWrapper.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            meal = result.data,
                            error = null
                        )
                        result.data?.let { mealDetail ->
                            checkFavorite(mealDetail.id)
                        }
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


    private fun checkFavorite(
        idMeal: String
    ) {

        favoritesRepository.isFavorite(idMeal)
            .onEach { result ->
                when (result) {
                    is ResultWrapper.Loading -> Unit
                    is ResultWrapper.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isFavorite = result.data ?: false,
                        )
                    }
                    is ResultWrapper.Error -> Unit
                }
            }.launchIn(viewModelScope)
    }


    fun toggleFavorite() {
        val meal = _uiState.value.meal
        if(meal == null) return

        val wasFavorite = _uiState.value.isFavorite

        val action = if (wasFavorite) {
            favoritesRepository.removeFavorite(meal.id)
        } else {
            favoritesRepository.addFavorite(
                Meal(
                    id = meal.id,
                    name = meal.name,
                    thumb = meal.thumb,
                    country = meal.country
                )
            )
        }

        action
            .onEach { result ->
                when (result) {
                    is ResultWrapper.Loading -> Unit
                    is ResultWrapper.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isFavorite = !wasFavorite
                        )
                    }

                    is ResultWrapper.Error -> Unit
                }
            }
            .launchIn(viewModelScope)
    }
}