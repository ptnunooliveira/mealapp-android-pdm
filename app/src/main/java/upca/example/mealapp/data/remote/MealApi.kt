package upca.example.mealapp.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.IOException
import org.json.JSONObject
import upca.example.mealapp.data.model.Category
import upca.example.mealapp.data.model.Meal
import upca.example.mealapp.data.model.MealDetail

object MealApi {

    private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1"

    private val client = OkHttpClient()

    suspend fun getMealsByCategory(category: String): List<Meal> {

        val url = "$BASE_URL/filter.php?c=$category"
        val body = fetch(url)
        val result = JSONObject(body)
        val mealsList = arrayListOf<Meal>()

        if (!result.isNull("meals")) {
            val mealsArray = result.getJSONArray("meals")
            for (index in 0..<mealsArray.length()) {
                val mealJson = mealsArray.getJSONObject(index)
                val meal = Meal.fromJson(mealJson)
                if (meal != null) {
                    mealsList.add(meal)
                }
            }
        }

        return mealsList
    }


    suspend fun getMealById(id: String): MealDetail {

        val url = "$BASE_URL/lookup.php?i=$id"
        val body = fetch(url)
        val result = JSONObject(body)

        if (result.isNull("meals")) {
            throw NoSuchElementException("Meal not found")
        }

        val detail = result.getJSONArray("meals").getJSONObject(0)
        return MealDetail.fromJson(detail) ?: throw IllegalStateException("Invalid meal data")
    }


    suspend fun getRandomMeal() : MealDetail {

        val url = "$BASE_URL/random.php"
        val body = fetch(url)
        val result = JSONObject(body)

        if (result.isNull("meals")) {
            throw NoSuchElementException("Meal not found")
        }

        val detail = result.getJSONArray("meals").getJSONObject(0)
        return MealDetail.fromJson(detail) ?: throw IllegalStateException("Invalid meal data")
    }

    private suspend fun fetch(url: String): String = withContext(Dispatchers.IO) {

        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->

            if (!response.isSuccessful) {
                throw IOException("HTTP Error ${response.code}")
            }

            response.body.string()
        }
    }

    suspend fun getCategories(): List<Category> {

        val body = fetch("$BASE_URL/categories.php")
        val result = JSONObject(body)
        val categories = arrayListOf<Category>()

        if (!result.isNull("categories")) {
            val resultArray = result.getJSONArray("categories")
            for (i in 0..<resultArray.length()) {
                val category = Category.fromJson(resultArray.getJSONObject(i))
                if (category != null) {
                    categories.add(category)
                }
            }
        }

        return categories
    }
}