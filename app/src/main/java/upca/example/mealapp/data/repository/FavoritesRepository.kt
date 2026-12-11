package upca.example.mealapp.data.repository

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.mealapp.data.model.Meal

class FavoritesRepository {

    private val auth = Firebase.auth
    private val db = Firebase.firestore

    fun addFavorite(meal: Meal): Flow<ResultWrapper<Unit>> = flow {

        try {
            emit(ResultWrapper.Loading())

            val id = auth.currentUser?.uid ?: throw IllegalStateException("User not found")

            db.collection("users")
                .document(id)
                .collection("favorites")
                .document(meal.id)
                .set(meal)
                .await()

            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not add favorite"))
        }
    }.flowOn(Dispatchers.IO)


    fun removeFavorite(idMeal: String): Flow<ResultWrapper<Unit>> = flow {

        try {
            emit(ResultWrapper.Loading())

            val id = auth.currentUser?.uid ?: throw IllegalStateException("User not found")

            db.collection("users")
                .document(id)
                .collection("favorites")
                .document(idMeal)
                .delete()
                .await()

            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not remove favorite"))
        }
    }.flowOn(Dispatchers.IO)


    fun isFavorite(idMeal: String): Flow<ResultWrapper<Boolean>> = flow {

        try {
            emit(ResultWrapper.Loading())

            val id = auth.currentUser?.uid ?: throw IllegalStateException("User not found")

            val document = db.collection("users")
                .document(id)
                .collection("favorites")
                .document(idMeal)
                .get()
                .await()

            emit(ResultWrapper.Success(document.exists()))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not check favorite"))
        }
    }.flowOn(Dispatchers.IO)


    fun getFavorites(): Flow<ResultWrapper<List<Meal>>> = flow {

        try {
            emit(ResultWrapper.Loading())

            val id = auth.currentUser?.uid ?: throw IllegalStateException("User not found")

            val result = db.collection("users")
                .document(id)
                .collection("favorites")
                .get()
                .await()

            val favorites = mutableListOf<Meal>()
            for (doc in result.documents) {
                val meal = Meal(
                    id = doc.id,
                    name = doc.getString("name"),
                    thumb = doc.getString("thumb"),
                    country = doc.getString("country")
                )
                favorites.add(meal)
            }

            emit(ResultWrapper.Success<List<Meal>>(favorites.sortedBy { it.name }))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not load favorites"))
        }
    }.flowOn(Dispatchers.IO)
}