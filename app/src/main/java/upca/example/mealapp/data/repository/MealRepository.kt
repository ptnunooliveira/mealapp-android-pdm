package upca.example.mealapp.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import upca.example.mealapp.data.model.Meal
import upca.example.mealapp.data.model.MealDetail
import upca.example.mealapp.data.remote.MealApi
import javax.inject.Inject

class MealRepository @Inject constructor(
    private val api : MealApi
){

    fun getMealsByCategory(category: String) : Flow<ResultWrapper<List<Meal>>> = flow {

        try {
            emit(ResultWrapper.Loading())
            val meals = api.getMealsByCategory(category).sortedBy { it.name }
            emit(ResultWrapper.Success<List<Meal>>(meals))
        } catch (e : Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not load meals"))
        }
    }


    fun getMealById(id: String) : Flow<ResultWrapper<MealDetail>> = flow {

        try {
            emit(ResultWrapper.Loading())
            val mealDetail = api.getMealById(id)
            emit(ResultWrapper.Success<MealDetail>(mealDetail))
        } catch (e : Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not load meal detail"))
        }
    }

    fun getRandomMeal() : Flow<ResultWrapper<MealDetail>> = flow {

        try {
            emit(ResultWrapper.Loading())
            val mealDetail = api.getRandomMeal()
            emit(ResultWrapper.Success<MealDetail>(mealDetail))
        } catch (e : Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not load surprise meal"))
        }
    }
}