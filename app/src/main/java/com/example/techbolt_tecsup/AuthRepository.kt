package com.example.techbolt_tecsup.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

data class UserProfile(val uid: String = "", val name: String = "", val email: String = "", val fingerprintId: Int? = null)

class AuthRepository(context: Context) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    fun currentUser(): FirebaseUser? = auth.currentUser

    fun registerWithEmail(name: String, email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser!!.uid
                    val profile = hashMapOf(
                        "uid" to uid,
                        "name" to name,
                        "email" to email,
                        "fingerprintId" to null
                    )
                    db.collection("users").document(uid).set(profile)
                        .addOnSuccessListener { onResult(true, null) }
                        .addOnFailureListener { e -> onResult(false, e.message) }
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun loginWithEmail(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) onResult(true, null)
                else onResult(false, task.exception?.message)
            }
    }

    fun logout() {
        auth.signOut()
    }

    fun fetchProfile(onResult: (UserProfile?) -> Unit) {
        val user = auth.currentUser
        if (user == null) { onResult(null); return }
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val p = UserProfile(
                        uid = doc.getString("uid") ?: user.uid,
                        name = doc.getString("name") ?: "",
                        email = doc.getString("email") ?: user.email ?: "",
                        fingerprintId = doc.getLong("fingerprintId")?.toInt()
                    )
                    onResult(p)
                } else onResult(null)
            }
            .addOnFailureListener { _ -> onResult(null) }
    }
}
