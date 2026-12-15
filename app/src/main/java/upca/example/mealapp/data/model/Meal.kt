package upca.example.mealapp.data.model

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import org.json.JSONObject
import upca.example.mealapp.utils.optStringOrNull

@Entity
data class Meal (
    @PrimaryKey
    val id : String,
    val name : String?,
    val thumb : String?,
    val country : String?
){

    companion object {

        fun fromJson(mealJson : JSONObject) : Meal? {

            val id = mealJson.optStringOrNull("idMeal") ?: return null

            return Meal (
                id = id,
                name = mealJson.optStringOrNull("strMeal"),
                thumb = mealJson.optStringOrNull("strMealThumb"),
                country = mealJson.optStringOrNull("strCountry")
            )
        }
    }
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meal")
    suspend fun getAllFavorites(): List<Meal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: Meal)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(meals: List<Meal>)

    @Query("DELETE FROM meal WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM meal")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(meals: List<Meal>) {
        deleteAll()
        insertAll(meals)
    }
}
