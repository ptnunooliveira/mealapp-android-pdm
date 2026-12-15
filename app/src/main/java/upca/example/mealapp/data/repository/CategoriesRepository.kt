package upca.example.mealapp.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import upca.example.mealapp.data.model.Category
import upca.example.mealapp.data.remote.MealApi
import javax.inject.Inject

class CategoriesRepository @Inject constructor(
    private val api : MealApi
) {

    fun getCategories() : Flow<ResultWrapper<List<Category>>> = flow {

        try {
            emit(ResultWrapper.Loading())
            val categories = api.getCategories().sortedBy { it.name }
            emit(ResultWrapper.Success<List<Category>>(categories))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not load categories"))
        }
    }.flowOn(Dispatchers.IO)
}