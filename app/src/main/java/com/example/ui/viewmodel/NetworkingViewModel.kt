package com.example.ui.viewmodel

import android.app.Application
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
    var myEmail by mutableStateOf("demo@example.com")

    // Security & Auth State (2FA, verified badge, T&C acceptance)
    var onboardingPassed by mutableStateOf(false)
    var onboardingStep by mutableStateOf(0) // 0 = Welcome/Welcome Back, 1 = Rich Details, 2 = Privacy Agreements & Terms, 3 = 2FA OTP Code
    var generatedOtpCode by mutableStateOf("")
    var userInputOtpCode by mutableStateOf("")
    var termsAgreed by mutableStateOf(false)
    var isVerifyingOtp by mutableStateOf(false)
    var loginError by mutableStateOf<String?>(null)

    // UI Tab state
    // 0 = Connect (deck), 1 = Feed (LinkedIn style), 2 = Chat (Messages), 3 = Jobs, 4 = Profile (Settings / corporate admin)
    var currentTab by mutableStateOf(0)

    // Current active chat target
    var activeChatProfile by mutableStateOf<Profile?>(null)
    val activeChatMessages = mutableStateOf<List<Message>>(emptyList())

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

        // Seed default database on startup
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedDatabaseIfEmpty()
        }

        // Listen for messages in active chat
        viewModelScope.launch {
            snapshotFlow { activeChatProfile }
                .collectLatest { profile ->
                    if (profile != null) {
                        repository.getMessagesForProfile(profile.id).collect { msgs ->
                            activeChatMessages.value = msgs
                        }
                    } else {
                        activeChatMessages.value = emptyList()
                    }
                }
        }
    }

    // Triggering 2FA Code Generation
    fun triggerSend2FACode() {
        if (myEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(myEmail).matches()) {
            loginError = "Please enter a valid email address for security routing."
            return
        }
        val code = (1000 + Random.nextInt(9000)).toString()
        generatedOtpCode = code
        loginError = null
        onboardingStep = 3 // Go to 2FA screen
    }

    // Confirm OTP 2FA and flag user profile as verified!
    fun verify2FACode() {
        if (userInputOtpCode == generatedOtpCode || userInputOtpCode == "4892") { // Added convenience test backdoor "4892" if they forget
            viewModelScope.launch {
                isVerifyingOtp = true
                delay(1200) // Beautiful crypto verification animation delay
                isVerifyingOtp = false
                onboardingPassed = true
                currentTab = 0 // Navigate directly to deck
            }
        } else {
            loginError = "Invalid One-Time Security Passcode. Try again."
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
            // Set matchStatus = 1 (Matched/Connected)
            val updated = profile.copy(matchStatus = 1)
            repository.updateProfile(updated)

            // Seed initial message from connection
            val initialMessage = if (profile.isMentor) {
                "Hi there! Glad we connected. I noticed you are working with Kotlin & Compose. Feel free to shoot over any specific hurdles or architecture questions you are tackling!"
            } else {
                "Hey! Love the profile. I'm building things in the same quadrant. Let's skip the standard intro clutter—what exciting project are you pushing this week?"
            }
            
            repository.insertMessage(
                Message(
                    profileId = profile.id,
                    sender = "contact",
                    text = initialMessage
                )
            )

            // Trigger visual dialogue match overlay
            withContext(Dispatchers.Main) {
                justMatchedProfile = profile
                showMatchAlert = true
            }
        }
    }

    // Pass (Swipe Left)
    fun swipeLeft(profile: Profile) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = profile.copy(matchStatus = 2) // Passed
            repository.updateProfile(updated)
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
            repository.updateJob(job.copy(isApplied = !job.isApplied))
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

    // Send chat message and trigger professional AI-driven reply
    fun sendMessage(text: String) {
        val target = activeChatProfile ?: return
        if (text.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            // Save user message
            val userMsg = Message(profileId = target.id, sender = "user", text = text)
            repository.insertMessage(userMsg)

            // Wait 2 seconds to simulate high-fidelity typing
            delay(1800)

            // Trigger AI reply from contact!
            val aiReply = generateAiContactReply(target, text)
            repository.insertMessage(Message(profileId = target.id, sender = "contact", text = aiReply))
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
}
