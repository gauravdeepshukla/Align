package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.Job
import com.example.data.model.Message
import com.example.data.model.Profile
import com.example.data.model.FeedPost
import com.example.data.model.Company
import com.example.data.repository.NetworkingRepository
import com.example.network.GeminiClient
import com.example.network.GenerateContentRequest
import com.example.network.Content
import com.example.network.Part
import com.example.network.GenerationConfig
import com.example.network.RetrofitClient
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class NetworkingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NetworkingRepository

    // Native state Flows
    val unswipedProfiles: StateFlow<List<Profile>>
    val matchedProfiles: StateFlow<List<Profile>>
    val allJobs: StateFlow<List<Job>>
    val allFeedPosts: StateFlow<List<FeedPost>>
    val allCompanies: StateFlow<List<Company>>

    // User's own interactive profile state
    var myName by mutableStateOf("Gaurav Shukla")
    var myHeadline by mutableStateOf("Senior Mobile Engineer & Lead Builder")
    var myCompany by mutableStateOf("Align Dev")
    var myBio by mutableStateOf("Obsessed with visual craft, custom interactions, and clean architectures. Building Align to eliminate professional noise and foster direct peer-to-peer collaborations.")
    var mySkills by mutableStateOf("Kotlin, Compose, Product Craft, API Integration, Architecture")
    var myEndorsements by mutableStateOf("Kotlin:18,Compose:14,Product Craft:11")

    // Additional User fields for deep matchmaking algorithm
    var myGender by mutableStateOf("Male")
    var myAge by mutableStateOf(26)
    var myInterests by mutableStateOf("Design Systems, Mobile Dev, Scaling Systems, Architecture")
    var myDislikes by mutableStateOf("Cluttered code, long meetings, micro-management")
    var myCity by mutableStateOf("Mumbai")
    var myCountry by mutableStateOf("India")
    var myArea by mutableStateOf("Bandra")
    var myEmail by mutableStateOf("")

    // Security & Auth State (Verified badge, T&C acceptance)
    var onboardingPassed by mutableStateOf(false)
    var onboardingStep by mutableStateOf(0) // 0 = Welcome/Welcome Back, 1 = Rich Details, 2 = Privacy Agreements & Terms
    var termsAgreed by mutableStateOf(false)
    var isVerifyingOtp by mutableStateOf(false)
    var loginError by mutableStateOf<String?>(null)

    // Image & Resume File Persistence state
    var myImageUrl by mutableStateOf("avatar")
    var myResumeUrl by mutableStateOf("")
    var myResumeName by mutableStateOf("")
    var isUploadingFile by mutableStateOf(false)
    var uploadStatusMessage by mutableStateOf<String?>(null)
    var uploadProgress by mutableStateOf(0)
    var failedUploadType by mutableStateOf<String?>(null) // "photo" or "resume"
    var failedUploadBytes by mutableStateOf<ByteArray?>(null)
    var failedUploadFileName by mutableStateOf<String?>(null)

    // Dedicated Email/Password authentication states
    var onboardingPassword by mutableStateOf("")
    var isLoginMode by mutableStateOf(false)

    // UI Tab state
    // 0 = Connect (deck), 1 = Feed (LinkedIn style), 2 = Chat (Messages), 3 = Jobs, 4 = Profile (Settings / corporate admin)
    var currentTab by mutableStateOf(0)

    // Current active chat target
    var activeChatProfile by mutableStateOf<Profile?>(null)
    val activeChatMessages = mutableStateOf<List<Message>>(emptyList())
    private var activeChatListener: com.google.firebase.firestore.ListenerRegistration? = null

    // AI generated icebreakers state
    var icebreakers by mutableStateOf<List<String>>(emptyList())
    var isGeneratingIcebreakers by mutableStateOf(false)

    // Match dialogue alert state (When swipe right triggers a match)
    var showMatchAlert by mutableStateOf(false)
    var justMatchedProfile by mutableStateOf<Profile?>(null)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = NetworkingRepository(
            database.profileDao(),
            database.messageDao(),
            database.jobDao(),
            database.feedPostDao(),
            database.companyDao()
        )

        unswipedProfiles = repository.unswipedProfiles
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        matchedProfiles = repository.matchedProfiles
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allJobs = repository.allJobs
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allFeedPosts = repository.allFeedPosts
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allCompanies = repository.allCompanies
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Initialize Firebase SDK
        com.example.network.FirebaseSyncService.initializeFirebase(application)

        // Session Persistence: Auto restore logins on app relaunch/restart
        viewModelScope.launch {
            if (com.example.network.FirebaseSyncService.hasPersistedSession()) {
                val email = com.example.network.FirebaseSyncService.getCurrentUserEmail()
                if (email != null) {
                    val cloudProfile = com.example.network.FirebaseSyncService.loadProfileFromCloud(application, email)
                    val localProfile = if (cloudProfile == null) {
                        com.example.data.database.AppDatabase.getDatabase(application).profileDao().getProfileById(99999L)
                    } else null
                    
                    val profileToRestore = cloudProfile ?: localProfile
                    if (profileToRestore != null) {
                        myName = profileToRestore.name
                        myHeadline = profileToRestore.headline
                        myCompany = profileToRestore.company
                        myBio = profileToRestore.bio
                        mySkills = profileToRestore.skills
                        myEndorsements = profileToRestore.endorsements
                        myGender = profileToRestore.gender
                        myAge = profileToRestore.age
                        myInterests = profileToRestore.interests
                        myDislikes = profileToRestore.dislikes
                        myCity = profileToRestore.city
                        myCountry = profileToRestore.country
                        myArea = profileToRestore.area
                        myEmail = profileToRestore.email
                        myImageUrl = profileToRestore.imageUrl
                        myResumeUrl = profileToRestore.resumeUrl
                        myResumeName = profileToRestore.resumeName
                        
                        onboardingPassed = true
                        Log.i("NetworkingViewModel", "Successfully auto-restored persistent session for: $email")
                    }
                }
            }
        }

        // Seed default database on startup
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedDatabaseIfEmpty()
            com.example.network.FirebaseSyncService.seedCollectionsIfEmpty()
        }

        // Listen for messages in active chat (real-time snapshot listener)
        viewModelScope.launch {
            snapshotFlow { activeChatProfile }
                .collectLatest { profile ->
                    activeChatListener?.remove()
                    activeChatListener = null
                    if (profile != null) {
                        val senderEmail = myEmail.ifBlank { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email ?: "user@example.com" }
                        val receiverEmail = profile.email
                        activeChatListener = com.example.network.FirebaseSyncService.listenToMessages(senderEmail, receiverEmail) { msgs ->
                            viewModelScope.launch(Dispatchers.IO) {
                                // Save to local room db for "Chat history persistence"
                                for (m in msgs) {
                                    val localMsg = m.copy(profileId = profile.id)
                                    repository.insertMessage(localMsg)
                                }
                            }
                            // Update the state
                            val prevCount = activeChatMessages.value.size
                            activeChatMessages.value = msgs.map { it.copy(profileId = profile.id) }
                            
                            // Trigger notification for: New message
                            if (prevCount > 0 && msgs.size > prevCount) {
                                val lastMsg = msgs.last()
                                if (lastMsg.sender == "contact") {
                                    com.example.network.triggerLocalNotification(
                                        getApplication(),
                                        "New Message from ${profile.name}",
                                        lastMsg.text
                                    )
                                }
                            }
                            
                            // Mark messages as seen!
                            com.example.network.FirebaseSyncService.markMessagesAsRead(senderEmail, receiverEmail)
                        }
                    } else {
                        activeChatMessages.value = emptyList()
                    }
                }
        }
    }

    // Direct real Account Registration
    fun signUpUserAccount() {
        if (myEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(myEmail).matches()) {
            loginError = "Please enter a valid email address."
            return
        }
        if (onboardingPassword.length < 6) {
            loginError = "Security password must be at least 6 characters long."
            return
        }
        
        // Track signup_started event safely
        com.example.network.FirebaseSyncService.trackSignUpStarted(myEmail)

        viewModelScope.launch {
            isVerifyingOtp = true
            loginError = null
            
            // 1. Authenticate with Firebase Auth (Sign up)
            val result = com.example.network.FirebaseSyncService.signUpWithEmail(myEmail, onboardingPassword)
            when (result) {
                is com.example.network.AuthResult.Success -> {
                    // 2. Commit profile save to Firestore and Room
                    saveProfileStateToCloud()
                    
                    // Analytics Event: Sign Up
                    com.example.network.FirebaseSyncService.trackSignUp(myEmail, "email_auth")

                    isVerifyingOtp = false
                    onboardingPassed = true
                    currentTab = 4 // Navigate directly to settings screen after setup
                    loginError = null
                    registerFcmToken()
                }
                is com.example.network.AuthResult.Error -> {
                    isVerifyingOtp = false
                    loginError = result.message
                }
            }
        }
    }

    /**
     * Firebase Authentication: Email & Password Login
     */
    fun loginUserAccount() {
        if (myEmail.isBlank() || onboardingPassword.isBlank()) {
            loginError = "Credentials cannot be empty."
            return
        }
        viewModelScope.launch {
            isVerifyingOtp = true
            val result = com.example.network.FirebaseSyncService.signInWithEmail(myEmail, onboardingPassword)
            when (result) {
                is com.example.network.AuthResult.Success -> {
                    // Load Profile document from cloud Firestore
                    val cloudProfile = com.example.network.FirebaseSyncService.loadProfileFromCloud(getApplication(), myEmail)
                    if (cloudProfile != null) {
                        myName = cloudProfile.name
                        myHeadline = cloudProfile.headline
                        myCompany = cloudProfile.company
                        myBio = cloudProfile.bio
                        mySkills = cloudProfile.skills
                        myEndorsements = cloudProfile.endorsements
                        myGender = cloudProfile.gender
                        myAge = cloudProfile.age
                        myInterests = cloudProfile.interests
                        myDislikes = cloudProfile.dislikes
                        myCity = cloudProfile.city
                        myCountry = cloudProfile.country
                        myArea = cloudProfile.area
                        myEmail = cloudProfile.email
                        myImageUrl = cloudProfile.imageUrl
                        myResumeUrl = cloudProfile.resumeUrl
                        myResumeName = cloudProfile.resumeName
                    } else {
                        // Create default cloud profile if document is missing
                        saveProfileStateToCloud()
                    }
                    isVerifyingOtp = false
                    onboardingPassed = true
                    currentTab = 0
                    loginError = null
                    registerFcmToken()
                }
                is com.example.network.AuthResult.Error -> {
                    isVerifyingOtp = false
                    loginError = result.message
                }
            }
        }
    }

    /**
     * Fetch & associate current FCM token with active Firestore authenticated user
     */
    fun registerFcmToken() {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful && task.result != null) {
                val token = task.result
                if (com.example.BuildConfig.DEBUG) {
                    Log.d("FCM", "Current registration token registered: $token")
                }
                val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(uid)
                        .update("fcmToken", token)
                        .addOnSuccessListener { Log.i("FCM", "Successfully updated FCM token in user document") }
                }
            }
        }
    }

    /**
     * Firebase Authentication: Google Sign-In helper Link
     */
    fun completeGoogleSignIn(idToken: String) {
        // Track signup_started event safely
        com.example.network.FirebaseSyncService.trackSignUpStarted(myEmail)

        viewModelScope.launch {
            isVerifyingOtp = true
            val result = com.example.network.FirebaseSyncService.signInWithGoogleToken(idToken)
            when (result) {
                is com.example.network.AuthResult.Success -> {
                    myEmail = result.email
                    val cloudProfile = com.example.network.FirebaseSyncService.loadProfileFromCloud(getApplication(), myEmail)
                    if (cloudProfile != null) {
                        myName = cloudProfile.name
                        myHeadline = cloudProfile.headline
                        myCompany = cloudProfile.company
                        myBio = cloudProfile.bio
                        mySkills = cloudProfile.skills
                        myEndorsements = cloudProfile.endorsements
                        myGender = cloudProfile.gender
                        myAge = cloudProfile.age
                        myInterests = cloudProfile.interests
                        myDislikes = cloudProfile.dislikes
                        myCity = cloudProfile.city
                        myCountry = cloudProfile.country
                        myArea = cloudProfile.area
                        myEmail = cloudProfile.email
                        myImageUrl = cloudProfile.imageUrl
                        myResumeUrl = cloudProfile.resumeUrl
                        myResumeName = cloudProfile.resumeName
                    } else {
                        saveProfileStateToCloud()
                    }
                    
                    // Analytics Event: Sign Up
                    com.example.network.FirebaseSyncService.trackSignUp(myEmail, "google")

                    isVerifyingOtp = false
                    onboardingPassed = true
                    currentTab = 0
                    loginError = null
                }
                is com.example.network.AuthResult.Error -> {
                    isVerifyingOtp = false
                    loginError = result.message
                }
            }
        }
    }

    /**
     * Firebase Authentication: Password Reset helper dispatch
     */
    fun requestPasswordReset() {
        if (myEmail.isBlank()) {
            loginError = "Please key in your contact email address first."
            return
        }
        viewModelScope.launch {
            val success = com.example.network.FirebaseSyncService.sendPasswordReset(myEmail)
            if (success) {
                loginError = "Account recovery dispatch success. Check your inbox!"
            } else {
                loginError = "Recovery request dispatch failed. Check network."
            }
        }
    }

    /**
     * Terminate active sessions (Sign out)
     */
    fun logoutUser() {
        com.example.network.FirebaseSyncService.signOut()
        viewModelScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(getApplication())
            db.profileDao().deleteAll() // Clear local profiles on signout
        }
        // Restore fallback states
        onboardingPassed = false
        onboardingStep = 0
        onboardingPassword = ""
        termsAgreed = false
        loginError = null
        myImageUrl = "avatar"
        myResumeUrl = ""
        myResumeName = ""
        uploadStatusMessage = null
    }

    /**
     * GDPR - Permanent erasure and delete user account
     */
    fun deleteAccountPurge(onDone: () -> Unit) {
        viewModelScope.launch {
            isVerifyingOtp = true
            val success = com.example.network.FirebaseSyncService.deleteUserAccount(getApplication(), myEmail)
            isVerifyingOtp = false
            if (success) {
                logoutUser()
                onDone()
            } else {
                loginError = "Failed to permanently purge credentials. Re-authenticate first."
            }
        }
    }

    /**
     * Profiles: Firestore Profile Save and Load
     */
    fun saveProfileStateToCloud() {
        viewModelScope.launch {
            val profile = Profile(
                id = 99999L,
                name = myName,
                headline = myHeadline,
                company = myCompany,
                bio = myBio,
                imageUrl = myImageUrl,
                verified = true,
                skills = mySkills,
                endorsements = myEndorsements,
                companyRole = "Developer",
                gender = myGender,
                age = myAge,
                interests = myInterests,
                dislikes = myDislikes,
                city = myCity,
                country = myCountry,
                area = myArea,
                email = myEmail,
                resumeUrl = myResumeUrl,
                resumeName = myResumeName
            )
            // Save local Room cache
            repository.insertProfile(profile)
            // Sync to firestore cloud profiles /{email}
            com.example.network.FirebaseSyncService.syncProfileToCloud(getApplication(), profile)
            
            // Analytics Event: Profile Complete
            com.example.network.FirebaseSyncService.trackProfileComplete(myEmail, myName)
        }
    }

    /**
     * Upload Profile Photo byte array to Firebase Storage and update states
     */
    fun uploadProfilePhoto(bytes: ByteArray) {
        viewModelScope.launch {
            isUploadingFile = true
            uploadProgress = 0
            failedUploadType = null
            failedUploadBytes = null
            failedUploadFileName = null
            uploadStatusMessage = "Uploading profile photo... 0%"
            val downloadUrl = com.example.network.FirebaseSyncService.uploadProfilePhoto(myEmail, bytes) { progress ->
                uploadProgress = progress
                uploadStatusMessage = "Uploading profile photo... $progress%"
            }
            isUploadingFile = false
            if (downloadUrl != null) {
                myImageUrl = downloadUrl
                uploadStatusMessage = "Profile photo uploaded successfully!"
                // Save immediately to Cloud and Room cache
                saveProfileStateToCloud()
            } else {
                failedUploadType = "photo"
                failedUploadBytes = bytes
                uploadStatusMessage = "Failed to upload profile photo to cloud storage."
            }
        }
    }

    /**
     * Upload Resume byte array to Firebase Storage and update states
     */
    fun uploadResumeFile(fileName: String, bytes: ByteArray) {
        viewModelScope.launch {
            isUploadingFile = true
            uploadProgress = 0
            failedUploadType = null
            failedUploadBytes = null
            failedUploadFileName = null
            uploadStatusMessage = "Uploading resume '$fileName'... 0%"
            val downloadUrl = com.example.network.FirebaseSyncService.uploadResume(myEmail, fileName, bytes) { progress ->
                uploadProgress = progress
                uploadStatusMessage = "Uploading resume '$fileName'... $progress%"
            }
            isUploadingFile = false
            if (downloadUrl != null) {
                myResumeUrl = downloadUrl
                myResumeName = fileName
                uploadStatusMessage = "Resume '$fileName' uploaded successfully!"
                // Save immediately to Cloud and Room cache
                saveProfileStateToCloud()
            } else {
                failedUploadType = "resume"
                failedUploadBytes = bytes
                failedUploadFileName = fileName
                uploadStatusMessage = "Failed to upload resume to cloud storage."
            }
        }
    }

    /**
     * Retry the failed upload
     */
    fun retryUpload() {
        val type = failedUploadType ?: return
        val bytes = failedUploadBytes ?: return
        if (type == "photo") {
            uploadProfilePhoto(bytes)
        } else if (type == "resume") {
            val fileName = failedUploadFileName ?: "resume.pdf"
            uploadResumeFile(fileName, bytes)
        }
    }

    fun selectTab(tabIndex: Int) {
        currentTab = tabIndex
        if (tabIndex != 2) {
            // Clear icebreakers and chat targets when leaving chat
            activeChatProfile = null
            icebreakers = emptyList()
        }
    }

    fun selectChat(profile: Profile) {
        activeChatProfile = profile
        icebreakers = emptyList()
        // Generate automatic networking prompts if not loaded
        generateNetworkingPrompts(profile)
    }

    fun dismissMatchAlert() {
        showMatchAlert = false
        justMatchedProfile = null
    }

    // Connect (Swipe Right)
    fun swipeRight(profile: Profile) {
        viewModelScope.launch(Dispatchers.IO) {
            // Track events
            com.example.network.FirebaseSyncService.trackSwipeRight(profile.name, profile.headline)
            com.example.network.FirebaseSyncService.trackMatchCreated(profile.name)
            com.example.network.FirebaseSyncService.createMatchInCloud(profile.id, profile.name)

            // Set matchStatus = 1 (Matched/Connected)
            val updated = profile.copy(matchStatus = 1)
            repository.updateProfile(updated)

            // Seed initial message from connection to Firestore
            val initialMessage = if (profile.isMentor) {
                "Hi there! Glad we connected. I noticed you are working with Kotlin & Compose. Feel free to shoot over any specific hurdles or architecture questions you are tackling!"
            } else {
                "Hey! Love the profile. I'm building things in the same quadrant. Let's skip the standard intro clutter—what exciting project are you pushing this week?"
            }
            val userEmail = myEmail.ifBlank { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email ?: "user@example.com" }
            com.example.network.FirebaseSyncService.sendMessageToCloud(profile.email, userEmail, initialMessage)

            // Trigger visual dialogue match overlay
            withContext(Dispatchers.Main) {
                justMatchedProfile = profile
                showMatchAlert = true
                
                // Trigger notification for: New match
                com.example.network.triggerLocalNotification(
                    getApplication(),
                    "New Connection! 🤝",
                    "You and ${profile.name} are now matched. Spark a chat!"
                )
            }
        }
    }

    // Pass (Swipe Left)
    fun swipeLeft(profile: Profile) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = profile.copy(matchStatus = 2) // Passed
            repository.updateProfile(updated)
            com.example.network.FirebaseSyncService.trackSwipeLeft(profile.name, profile.headline)
        }
    }

    // Endorse a profile's skill from swipe card
    fun endorseSkill(profile: Profile, skill: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.endorseSkill(profile.id, skill)
        }
    }

    // Job application toggle
    fun toggleApplyJob(job: Job) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextState = !job.isApplied
            repository.updateJob(job.copy(isApplied = nextState))
            if (nextState) {
                com.example.network.FirebaseSyncService.trackJobApplied(job.title, job.company)
                
                // Trigger notification for: Job application received
                com.example.network.triggerLocalNotification(
                    getApplication(),
                    "Job Application Received! 🎯",
                    "Your match application for ${job.title} at ${job.company} has been received successfully."
                )
            }
        }
    }

    // Create a new feed update, professional post, blog post, or corporate announcement
    fun addFeedPost(text: String, achievementBadgeText: String = "", isCompany: Boolean = false) {
        if (text.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val post = FeedPost(
                authorName = if (isCompany) myCompany else myName,
                authorHeadline = if (isCompany) "Official Corporate Page" else myHeadline,
                authorCompany = myCompany,
                authorRole = if (isCompany) "" else "Lead Contributor",
                textContent = text,
                imageType = if (achievementBadgeText.isNotEmpty()) "achievement" else "none",
                likesCount = 0,
                isLikedByMe = false,
                timestamp = "Just now",
                achievementBadge = achievementBadgeText,
                isCompanyPost = isCompany
            )
            repository.insertFeedPost(post)
        }
    }

    // Like / Unlike toggle for posts (simulating micro-interactions)
    fun togglePostLike(post: FeedPost) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = post.copy(
                isLikedByMe = !post.isLikedByMe,
                likesCount = if (post.isLikedByMe) post.likesCount - 1 else post.likesCount + 1
            )
            repository.updateFeedPost(updated)
        }
    }

    // Follow / unfollow company page
    fun toggleFollowCompany(company: Company) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCompany(company.copy(isFollowed = !company.isFollowed))
        }
    }

    // Allow corporate accounts to post directly custom jobs
    fun postCustomJob(title: String, location: String, salary: String, skills: String, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val score = 80 + Random.nextInt(20) // Simulated matching algorithm rating
            val job = Job(
                title = title,
                company = myCompany,
                location = location,
                salary = salary,
                matchScore = score,
                skillsRequired = skills,
                description = description
            )
            repository.insertJob(job)
        }
    }

    // Generate AI networking prompts / icebreakers using Gemini
    fun generateNetworkingPrompts(targetProfile: Profile) {
        if (isGeneratingIcebreakers) return
        isGeneratingIcebreakers = true
        viewModelScope.launch {
            val skillsList = mySkills.split(",").map { it.trim() }
            val targetSkillsList = targetProfile.skills.split(",").map { it.trim() }
            
            val aiPrompts = withContext(Dispatchers.IO) {
                GeminiClient.generateIcebreakers(
                    userName = myName,
                    userHeadline = myHeadline,
                    userSkills = skillsList,
                    targetName = targetProfile.name,
                    targetHeadline = targetProfile.headline,
                    targetSkills = targetSkillsList,
                    isMentorConnection = targetProfile.isMentor
                )
            }
            icebreakers = aiPrompts
            isGeneratingIcebreakers = false
        }
    }

    // Send chat message
    fun sendMessage(text: String) {
        val target = activeChatProfile ?: return
        if (text.isBlank()) return

        // Track Event: Message Sent
        com.example.network.FirebaseSyncService.trackMessageSent(target.name, text.length)

        viewModelScope.launch(Dispatchers.IO) {
            val senderEmail = myEmail.ifBlank { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email ?: "user@example.com" }
            val receiverEmail = target.email
            com.example.network.FirebaseSyncService.sendMessageToCloud(senderEmail, receiverEmail, text)
        }
    }

    private suspend fun generateAiContactReply(profile: Profile, userText: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getFallbackResponse(profile)
        }

        // Construct high-relevance prompt to simulate the contact's authentic professional persona
        val prompt = """
            You are $profile.name, working as $profile.headline.
            Your professional background summary: $profile.bio
            My background: $myName, working as $myHeadline (Bio: $myBio)
            
            The user just sent you this message in a professional networking chat:
            "$userText"
            
            Write a professional, highly engaging, direct response representing yourself. 
            Keep it strictly business, millennial/Gen-Z tech-focused, no generic 'LinkedIn fluff', no spamming emojis (maybe 1 relevant max). 
            Answer their query directly and propose a useful thought, question, or peer perspective. Keep it under 200 characters for high readability.
        """.trimIndent()

        try {
            val request = GenerateContentRequest(
                contents = listOf(
                    Content(parts = listOf(Part(text = prompt)))
                ),
                generationConfig = GenerationConfig(
                    temperature = 0.8f,
                    maxOutputTokens = 150
                ),
                systemInstruction = Content(
                    parts = listOf(Part(text = "You are roleplaying as a professional contact. Your messages are focused, realistic, modern, and direct. You never break character."))
                )
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!text.isNullOrBlank()) {
                return text.trim()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return getFallbackResponse(profile)
    }

    private fun getFallbackResponse(profile: Profile): String {
        return when (profile.name) {
            "Riya Sen" -> "That's a very solid perspective! In ByteSize, we focus heavily on validating with lean MVPs before polishing visual details. Are you looking to launch a product soon?"
            "Karan Verma" -> "Interesting! For our CRED layouts, we prototype interactions at 60fps first because static mockups never convey the true cognitive friction. Let me know if you want to review layouts."
            "Maya Lin" -> "Excellent focus area. Scaled payment flows require strict ledger guarantees before you optimize latency. What kind of load metrics are you currently architecting for?"
            "Devon Carter" -> "Fascinating alignment viewpoint. We spend a lot of time adjusting neural weights for steerability. What model architectures have you deployed recently?"
            else -> "Appreciate you sharing that. Align is all about skipping the fluff. Let's set up a 10-minute huddle next week to brainstorm options!"
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeChatListener?.remove()
        activeChatListener = null
    }
}
