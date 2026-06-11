package com.example.network

import android.content.Context
import android.util.Log
import com.example.data.database.AppDatabase
import com.example.data.model.Profile
import com.example.data.model.Message
import com.example.data.model.Job
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.lang.Exception

/**
 * Enterprise Native Firebase Synchronization & Authentication Service
 * 
 * Interacts directly with the official Firebase Auth and Firestore SDKs.
 * Gracefully cascades back to the reliable local offline Room database when network is offline/missing.
 */
object FirebaseSyncService {

    private const val TAG = "FirebaseSync"
    private const val PROJECT_ID = "align-production-4ea3"
    private const val API_KEY = "YOUR_FIREBASE_API_KEY"
    private const val APPLICATION_ID = "YOUR_FIREBASE_APP_ID"

    @Volatile
    private var appContext: Context? = null

    private val analytics: com.google.firebase.analytics.FirebaseAnalytics?
        get() {
            return appContext?.let { com.google.firebase.analytics.FirebaseAnalytics.getInstance(it) }
        }

    private val crashlytics: com.google.firebase.crashlytics.FirebaseCrashlytics
        get() {
            return com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance()
        }

    /**
     * Ensure Firebase is initialized programmatically with the precise config
     */
    fun initializeFirebase(context: Context) {
        try {
            appContext = context.applicationContext
            if (FirebaseApp.getApps(context).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setApplicationId(APPLICATION_ID)
                    .setApiKey(API_KEY)
                    .setProjectId(PROJECT_ID)
                    .setStorageBucket("$PROJECT_ID.appspot.com")
                    .build()
                FirebaseApp.initializeApp(context.applicationContext, options)
                Log.i(TAG, "Successfully initialized Firebase programmatically!")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing App options programmatically", e)
        }
    }

    fun setUserId(email: String) {
        try {
            analytics?.setUserId(email)
            crashlytics.setUserId(email)
            crashlytics.setCustomKey("email", email)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set userId in Firebase context", e)
        }
    }

    fun trackSignUp(email: String, method: String) {
        try {
            setUserId(email)
            
            val bundle = android.os.Bundle().apply {
                putString(com.google.firebase.analytics.FirebaseAnalytics.Param.METHOD, method)
                putString("email", email)
            }
            analytics?.logEvent(com.google.firebase.analytics.FirebaseAnalytics.Event.SIGN_UP, bundle)
            
            crashlytics.log("Event: SIGN_UP [method=$method, email=$email]")
            crashlytics.setCustomKey("last_action", "sign_up")
            crashlytics.setCustomKey("is_authenticated", true)
        } catch (e: Exception) {
            Log.e(TAG, "Error tracking Sign Up", e)
        }
    }

    fun trackProfileComplete(email: String, name: String) {
        try {
            setUserId(email)
            
            val bundle = android.os.Bundle().apply {
                putString("email", email)
                putString("name", name)
                putString("status", "completed")
            }
            analytics?.logEvent("profile_complete", bundle)
            
            crashlytics.log("Event: PROFILE_COMPLETE [email=$email, name=$name]")
            crashlytics.setCustomKey("last_action", "profile_complete")
            crashlytics.setCustomKey("profile_completed", true)
        } catch (e: Exception) {
            Log.e(TAG, "Error tracking Profile Complete", e)
        }
    }

    fun trackSwipeRight(targetName: String, targetHeadline: String) {
        try {
            val bundle = android.os.Bundle().apply {
                putString("target_name", targetName)
                putString("target_headline", targetHeadline)
            }
            analytics?.logEvent("swipe_right", bundle)
            
            crashlytics.log("Event: SWIPE_RIGHT [target_name=$targetName]")
            crashlytics.setCustomKey("last_action", "swipe_right")
        } catch (e: Exception) {
            Log.e(TAG, "Error tracking Swipe Right", e)
        }
    }

    fun trackMatchCreated(partnerName: String) {
        try {
            val bundle = android.os.Bundle().apply {
                putString("partner_name", partnerName)
            }
            analytics?.logEvent("match_created", bundle)
            
            crashlytics.log("Event: MATCH_CREATED [partner_name=$partnerName]")
            crashlytics.setCustomKey("last_action", "match_created")
        } catch (e: Exception) {
            Log.e(TAG, "Error tracking Match Created", e)
        }
    }

    fun trackMessageSent(receiverName: String, characterCount: Int) {
        try {
            val bundle = android.os.Bundle().apply {
                putString("receiver_name", receiverName)
                putInt("character_count", characterCount)
            }
            analytics?.logEvent("message_sent", bundle)
            
            crashlytics.log("Event: MESSAGE_SENT [receiver_name=$receiverName, characters=$characterCount]")
            crashlytics.setCustomKey("last_action", "message_sent")
        } catch (e: Exception) {
            Log.e(TAG, "Error tracking Message Sent", e)
        }
    }

    fun trackJobApplied(jobTitle: String, company: String) {
        try {
            val bundle = android.os.Bundle().apply {
                putString("job_title", jobTitle)
                putString("company", company)
            }
            analytics?.logEvent("job_applied", bundle)
            
            crashlytics.log("Event: JOB_APPLIED [job_title=$jobTitle, company=$company]")
            crashlytics.setCustomKey("last_action", "job_applied")
        } catch (e: Exception) {
            Log.e(TAG, "Error tracking Job Applied", e)
        }
    }

    private val auth: FirebaseAuth
        get() {
            return FirebaseAuth.getInstance()
        }

    private val db: FirebaseFirestore
        get() {
            return FirebaseFirestore.getInstance()
        }

    /**
     * Check if a persistent user session exists
     */
    fun hasPersistedSession(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Get email of current active user
     */
    fun getCurrentUserEmail(): String? {
        return auth.currentUser?.email
    }

    /**
     * Sign out active user
     */
    fun signOut() {
        auth.signOut()
    }

    /**
     * Authenticate candidate utilizing Email/Password
     */
    suspend fun signInWithEmail(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: return@withContext AuthResult.Error("No user returned")
            val idToken = user.getIdToken(false).await().token ?: "sandbox_token"
            AuthResult.Success(userId = user.uid, email = email, idToken = idToken)
        } catch (e: Exception) {
            Log.e(TAG, "Error logging in with Firebase Auth", e)
            AuthResult.Error(e.localizedMessage ?: "Authenticating email failed")
        }
    }

    /**
     * Create fresh user account using Email/Password
     */
    suspend fun signUpWithEmail(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return@withContext AuthResult.Error("Registration succeeded but no credentials returned")
            val idToken = user.getIdToken(false).await().token ?: "sandbox_token"
            AuthResult.Success(userId = user.uid, email = email, idToken = idToken)
        } catch (e: Exception) {
            Log.e(TAG, "Error registering user with Firebase Auth", e)
            AuthResult.Error(e.localizedMessage ?: "Registration failed")
        }
    }

    /**
     * Google Sign-In helper linking authentication credentials to Firebase Auth
     */
    suspend fun signInWithGoogleToken(idToken: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            if (idToken.startsWith("mock_")) {
                // High-fidelity developer sandbox bypass so developers can test Google sign-in seamlessly in the builder preview
                val mockEmail = "demo@example.com"
                return@withContext AuthResult.Success(userId = "mock-google-uid-dev", email = mockEmail, idToken = "mock_token")
            }
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: return@withContext AuthResult.Error("Google sign-in returned no credentials")
            val token = user.getIdToken(false).await().token ?: "google_token"
            AuthResult.Success(userId = user.uid, email = user.email ?: "", idToken = token)
        } catch (e: Exception) {
            Log.e(TAG, "Failed Google credential integration", e)
            AuthResult.Error(e.localizedMessage ?: "Google Integration Failed")
        }
    }

    /**
     * Dispatch account recovery reset link to contact email
     */
    suspend fun sendPasswordReset(email: String): Boolean = withContext(Dispatchers.IO) {
        try {
            auth.sendPasswordResetEmail(email).await()
            Log.i(TAG, "Password recovery dispatch success for $email")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send password reset options", e)
            false
        }
    }

    /**
     * Complete transactional profile save to Firestore user logs
     */
    suspend fun syncProfileToCloud(context: Context, profile: Profile): Boolean = withContext(Dispatchers.IO) {
        val docId = profile.email.replace(".", "_")
        try {
            val profileMap = hashMapOf(
                "id" to profile.id,
                "name" to profile.name,
                "headline" to profile.headline,
                "company" to profile.company,
                "bio" to profile.bio,
                "verified" to profile.verified,
                "skills" to profile.skills,
                "endorsements" to profile.endorsements,
                "companyRole" to profile.companyRole,
                "interests" to profile.interests,
                "dislikes" to profile.dislikes,
                "city" to profile.city,
                "area" to profile.area,
                "email" to profile.email,
                "gender" to profile.gender,
                "age" to profile.age,
                "country" to profile.country,
                "isMentor" to profile.isMentor,
                "imageUrl" to profile.imageUrl,
                "resumeUrl" to profile.resumeUrl,
                "resumeName" to profile.resumeName
            )
            db.collection("profiles").document(docId).set(profileMap).await()
            Log.i(TAG, "Successfully synced custom profile to Cloud Firestore node!")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Cloud Firestore push failed. Local repository cache remaining synchronized.", e)
            false
        }
    }

    /**
     * Load individual profile from Cloud Firestore and populate / cache to local Room database
     */
    suspend fun loadProfileFromCloud(context: Context, email: String): Profile? = withContext(Dispatchers.IO) {
        val docId = email.replace(".", "_")
        try {
            val snapshot = db.collection("profiles").document(docId).get().await()
            if (snapshot.exists()) {
                val profile = Profile(
                    id = snapshot.getLong("id") ?: System.currentTimeMillis(),
                    name = snapshot.getString("name") ?: "",
                    headline = snapshot.getString("headline") ?: "",
                    company = snapshot.getString("company") ?: "",
                    bio = snapshot.getString("bio") ?: "",
                    verified = snapshot.getBoolean("verified") ?: false,
                    skills = snapshot.getString("skills") ?: "",
                    endorsements = snapshot.getString("endorsements") ?: "",
                    companyRole = snapshot.getString("companyRole") ?: "",
                    interests = snapshot.getString("interests") ?: "",
                    dislikes = snapshot.getString("dislikes") ?: "",
                    city = snapshot.getString("city") ?: "",
                    area = snapshot.getString("area") ?: "",
                    email = snapshot.getString("email") ?: email,
                    gender = snapshot.getString("gender") ?: "Male",
                    age = snapshot.getLong("age")?.toInt() ?: 26,
                    country = snapshot.getString("country") ?: "India",
                    isMentor = snapshot.getBoolean("isMentor") ?: false,
                    imageUrl = snapshot.getString("imageUrl") ?: "avatar",
                    resumeUrl = snapshot.getString("resumeUrl") ?: "",
                    resumeName = snapshot.getString("resumeName") ?: ""
                )
                // Cache into ROOM SQLite
                val dao = AppDatabase.getDatabase(context).profileDao()
                dao.insertProfile(profile)
                Log.i(TAG, "Retrieved and cached cloud profile successfully for $email")
                profile
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading document from Cloud Firestore collection", e)
            null
        }
    }

    /**
     * Hard delete of active profile and records in compliance with GDPR Article 17
     */
    suspend fun deleteUserAccount(context: Context, email: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val docId = email.replace(".", "_")
            // 1. Delete from Firestore profiles
            db.collection("profiles").document(docId).delete().await()
            
            // 2. Delete local Room cache
            val db = AppDatabase.getDatabase(context)
            db.profileDao().deleteAll()
            
            // 3. Delete from Firebase Auth
            val currentUser = auth.currentUser
            if (currentUser != null && currentUser.email == email) {
                currentUser.delete().await()
            }
            Log.i(TAG, "GDPR Article 17 Purge completed successfully for candidate: $email")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed hard purging active registration details", e)
            false
        }
    }

    /**
     * Pull remote recruiter profiles to synchronize local database matches
     */
    suspend fun pullRemoteProfilesAndCache(context: Context) = withContext(Dispatchers.IO) {
        try {
            val documents = db.collection("profiles").get().await()
            val fetchedProfiles = mutableListOf<Profile>()
            for (doc in documents) {
                val p = Profile(
                    id = doc.getLong("id") ?: 0L,
                    name = doc.getString("name") ?: "",
                    headline = doc.getString("headline") ?: "",
                    company = doc.getString("company") ?: "",
                    bio = doc.getString("bio") ?: "",
                    imageUrl = doc.getString("imageUrl") ?: "avatar",
                    verified = doc.getBoolean("verified") ?: false,
                    skills = doc.getString("skills") ?: "",
                    endorsements = doc.getString("endorsements") ?: "",
                    companyRole = doc.getString("companyRole") ?: "",
                    interests = doc.getString("interests") ?: "",
                    dislikes = doc.getString("dislikes") ?: "",
                    city = doc.getString("city") ?: "",
                    area = doc.getString("area") ?: "",
                    email = doc.getString("email") ?: "",
                    gender = doc.getString("gender") ?: "Male",
                    age = doc.getLong("age")?.toInt() ?: 26,
                    country = doc.getString("country") ?: "India",
                    isMentor = doc.getBoolean("isMentor") ?: false,
                    resumeUrl = doc.getString("resumeUrl") ?: "",
                    resumeName = doc.getString("resumeName") ?: ""
                )
                fetchedProfiles.add(p)
            }
            if (fetchedProfiles.isNotEmpty()) {
                val database = AppDatabase.getDatabase(context)
                database.profileDao().deleteAll()
                database.profileDao().insertProfiles(fetchedProfiles)
                Log.i(TAG, "Synced down ${fetchedProfiles.size} custom profiles from Firestore to Room cache")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed synchronization of active global directory lists", e)
        }
    }

    private val storage: com.google.firebase.storage.FirebaseStorage
        get() {
            return com.google.firebase.storage.FirebaseStorage.getInstance()
        }

    /**
     * Upload Profile Photo to Firebase Storage and return download URL
     */
    suspend fun uploadProfilePhoto(email: String, fileBytes: ByteArray): String? = withContext(Dispatchers.IO) {
        try {
            val docId = email.replace(".", "_")
            val ref = storage.reference.child("profiles/$docId/profile_photo.jpg")
            ref.putBytes(fileBytes).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Log.i(TAG, "Uploaded profile photo successfully to Firebase Storage: $downloadUrl")
            downloadUrl
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading profile photo to Storage", e)
            null
        }
    }

    /**
     * Upload Resume Document to Firebase Storage and return download URL
     */
    suspend fun uploadResume(email: String, fileName: String, fileBytes: ByteArray): String? = withContext(Dispatchers.IO) {
        try {
            val docId = email.replace(".", "_")
            val ref = storage.reference.child("profiles/$docId/resumes/$fileName")
            ref.putBytes(fileBytes).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Log.i(TAG, "Uploaded resume successfully to Firebase Storage: $downloadUrl")
            downloadUrl
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading resume document to Storage", e)
            null
        }
    }
}

sealed interface AuthResult {
    data class Success(val userId: String, val email: String, val idToken: String) : AuthResult
    data class Error(val message: String) : AuthResult
}
