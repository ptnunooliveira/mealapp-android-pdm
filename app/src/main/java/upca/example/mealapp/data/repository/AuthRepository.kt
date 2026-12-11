package upca.example.mealapp.data.repository

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.mealapp.data.model.User


class AuthRepository {

    private val auth = Firebase.auth
    private val db = Firebase.firestore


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


    fun logout() {
        auth.signOut()
    }
}