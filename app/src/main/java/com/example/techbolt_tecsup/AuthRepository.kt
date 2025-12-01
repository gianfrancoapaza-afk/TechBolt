package com.example.techbolt_tecsup.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.security.MessageDigest

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val lastname: String = "",
    val email: String = "",
    val phone: String = "",
    val code: String = "",
    val department: String = "",
    val fingerprintId: Int? = null
)

class AuthRepository(context: Context) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    fun currentUser(): FirebaseUser? = auth.currentUser

    /**
     * registerWithEmail:
     * - name, email, password: obligatorios
     * - lastname, phone, code, department: opcionales (por defecto "")
     * - onResult: callback (ok, message)
     *
     * Guarda el usuario en Firebase Auth y además crea el documento en Firestore
     * con los campos adicionales.
     */
    fun registerWithEmail(
        name: String,
        email: String,
        password: String,
        lastname: String = "",
        phone: String = "",
        code: String = "",
        department: String = "",
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser!!.uid
                    val profile = hashMapOf(
                        "uid" to uid,
                        "name" to name,
                        "lastname" to lastname,
                        "email" to email,
                        "phone" to phone,
                        "code" to code,
                        "department" to department,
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

    /**
     * Guarda/actualiza campos del profile en Firestore (merge).
     */
    fun saveUserProfile(
        uid: String,
        profileMap: Map<String, Any?>,
        onResult: (Boolean, String?) -> Unit
    ) {
        db.collection("users").document(uid).set(profileMap, SetOptions.merge())
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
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
                        lastname = doc.getString("lastname") ?: "",
                        email = doc.getString("email") ?: user.email ?: "",
                        phone = doc.getString("phone") ?: "",
                        code = doc.getString("code") ?: "",
                        department = doc.getString("department") ?: "",
                        fingerprintId = doc.getLong("fingerprintId")?.toInt()
                    )
                    onResult(p)
                } else onResult(null)
            }
            .addOnFailureListener { _ -> onResult(null) }
    }

    // -------------------------
    // Métodos nuevos: PIN (hash + verify)
    // -------------------------

    /**
     * Guarda el hash SHA-256 del PIN para el usuario (merge).
     * NO guarda el PIN en texto plano.
     */
    fun setPinForUser(uid: String, plainPin: String, onResult: (Boolean, String?) -> Unit) {
        try {
            val hashed = sha256(plainPin)
            val map = mapOf<String, Any?>("pinHash" to hashed)
            db.collection("users").document(uid).set(map, SetOptions.merge())
                .addOnSuccessListener { onResult(true, null) }
                .addOnFailureListener { e -> onResult(false, e.message) }
        } catch (e: Exception) {
            onResult(false, e.message)
        }
    }

    /**
     * Verifica el PIN comparando el hash SHA-256.
     * onResult(true, null) si coincide; onResult(false, mensaje) en caso contrario.
     */
    fun verifyPinForUser(uid: String, plainPin: String, onResult: (Boolean, String?) -> Unit) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) { onResult(false, "Usuario no encontrado"); return@addOnSuccessListener }
                val stored: String? = doc.getString("pinHash")
                if (stored == null) { onResult(false, "No hay PIN registrado"); return@addOnSuccessListener }
                val hashed = try { sha256(plainPin) } catch (e: Exception) { null }
                if (hashed == null) { onResult(false, "Error al procesar PIN"); return@addOnSuccessListener }
                onResult(hashed == stored, if (hashed == stored) null else "PIN incorrecto")
            }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }

    // Helper SHA-256 (sin salt)
    private fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
    /**
     * Crea un documento en la colección access_requests.
     * requestMap puede contener keys: uid, classroomCode, timestamp, status, etc.
     */
    fun createAccessRequest(requestMap: Map<String, Any?>, onResult: (Boolean, String?) -> Unit) {
        db.collection("access_requests").add(requestMap)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }

}
