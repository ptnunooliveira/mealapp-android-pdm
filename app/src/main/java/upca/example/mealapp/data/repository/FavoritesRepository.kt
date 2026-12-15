package upca.example.mealapp.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.mealapp.data.model.Meal
import upca.example.mealapp.data.model.MealDao
import javax.inject.Inject

class FavoritesRepository @Inject constructor(
    private val db : FirebaseFirestore,
    private val auth : FirebaseAuth,
    private val mealDao: MealDao
){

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

            mealDao.insert(meal)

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

            mealDao.deleteById(idMeal)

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

            val id = auth.currentUser?.uid
            if(id == null) {
                emit(ResultWrapper.Success(getLocalFavorites()))
                return@flow
            }

            // Source.SERVER fails when offline, instead of returning Firestore's own cache
            val result = try {
                db.collection("users")
                    .document(id)
                    .collection("favorites")
                    .get(Source.SERVER)
                    .await()
            } catch (e: FirebaseFirestoreException) {
                emit(ResultWrapper.Success(getLocalFavorites()))
                return@flow
            }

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

            mealDao.replaceAll(favorites)

            emit(ResultWrapper.Success<List<Meal>>(favorites.sortedBy { it.name }))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not load favorites"))
        }
    }.flowOn(Dispatchers.IO)


    private suspend fun getLocalFavorites(): List<Meal> =
        mealDao.getAllFavorites().sortedBy { it.name }
}