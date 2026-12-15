package upca.example.mealapp.data.repository

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.mealapp.data.model.MealDao
import upca.example.mealapp.data.model.User
import javax.inject.Inject


class AuthRepository @Inject constructor(
    private val db : FirebaseFirestore,
    private val auth : FirebaseAuth,
    private val mealDao : MealDao
){

    fun register(
        name: String,
        email: String,
        password: String
    ): Flow<ResultWrapper<User>> = flow {

        try {
            emit(ResultWrapper.Loading())

            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("User not created")

            val user = User(id = uid, name = name, email = email)

            db.collection("users")
                .document(uid)
                .set(user)
                .await()

            emit(ResultWrapper.Success(user))
        } catch (e : Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not create account"))
        }
    }.flowOn(Dispatchers.IO)


    fun login(
        email: String,
        password: String
    ): Flow<ResultWrapper<User>> = flow {

        try {
            emit(ResultWrapper.Loading())

            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("User not found")

            val user = fetchUser(uid)
            emit(ResultWrapper.Success(user))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not login"))
        }
    }.flowOn(Dispatchers.IO)


    fun getCurrentUser() : Flow<ResultWrapper<User>> = flow {

        try {
            emit(ResultWrapper.Loading())

            val uid = auth.currentUser?.uid ?: throw IllegalStateException("User not found")
            val user = fetchUser(uid)

            emit(ResultWrapper.Success(user))
        } catch (e : Exception){
            emit(ResultWrapper.Error(e.localizedMessage ?: "Could not get user"))
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun fetchUser(uid: String): User {
        val document = db.collection("users")
            .document(uid)
            .get()
            .await()

        return document.toObject<User>() ?: throw NoSuchElementException("User profile not found")
    }


    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }


    suspend fun logout() {
        auth.signOut()
        mealDao.deleteAll()
    }
}