package com.example.data.repository

import com.example.data.dao.JobDao
import com.example.data.dao.MessageDao
import com.example.data.dao.ProfileDao
import com.example.data.dao.FeedPostDao
import com.example.data.dao.CompanyDao
import com.example.data.model.Job
import com.example.data.model.Message
import com.example.data.model.Profile
import com.example.data.model.FeedPost
import com.example.data.model.Company
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class NetworkingRepository(
    private val profileDao: ProfileDao,
    private val messageDao: MessageDao,
    private val jobDao: JobDao,
    private val feedPostDao: FeedPostDao,
    private val companyDao: CompanyDao
) {
    val unswipedProfiles: Flow<List<Profile>> = profileDao.getUnswipedProfiles()
    val matchedProfiles: Flow<List<Profile>> = profileDao.getMatchedProfiles()
    val allJobs: Flow<List<Job>> = jobDao.getAllJobs()
    val allFeedPosts: Flow<List<FeedPost>> = feedPostDao.getAllFeedPosts()
    val allCompanies: Flow<List<Company>> = companyDao.getAllCompanies()

    fun getMessagesForProfile(profileId: Long): Flow<List<Message>> =
        messageDao.getMessagesForProfile(profileId)

    suspend fun insertMessage(message: Message) = messageDao.insertMessage(message)

    suspend fun updateProfile(profile: Profile) = profileDao.updateProfile(profile)

    suspend fun insertProfile(profile: Profile) = profileDao.insertProfile(profile)

    suspend fun insertJob(job: Job) = jobDao.insertJob(job)

    suspend fun updateJob(job: Job) = jobDao.updateJob(job)

    suspend fun insertFeedPost(post: FeedPost) = feedPostDao.insertFeedPost(post)

    suspend fun updateFeedPost(post: FeedPost) = feedPostDao.updateFeedPost(post)

    suspend fun insertCompany(company: Company) = companyDao.insertCompany(company)

    suspend fun updateCompany(company: Company) = companyDao.updateCompany(company)

    suspend fun endorseSkill(profileId: Long, skillName: String) {
        val profile = profileDao.getProfileById(profileId) ?: return
        val endorsementList = profile.endorsements.split(",").toMutableList()
        var updated = false
        for (i in endorsementList.indices) {
            val part = endorsementList[i].split(":")
            if (part.size == 2 && part[0].equals(skillName, ignoreCase = true)) {
                val score = part[1].toIntOrNull() ?: 0
                endorsementList[i] = "${part[0]}:${score + 1}"
                updated = true
                break
            }
        }
        if (!updated) {
            endorsementList.add("$skillName:1")
        }
        val updatedProfile = profile.copy(endorsements = endorsementList.joinToString(","))
        profileDao.updateProfile(updatedProfile)
    }

    suspend fun seedDatabaseIfEmpty() {
        // 1. Seeding Profiles
        val currentProfiles = profileDao.getUnswipedProfiles().first()
        val currentMatches = profileDao.getMatchedProfiles().first()
        if (currentProfiles.isEmpty() && currentMatches.isEmpty()) {
            val seedProfiles = listOf(
                Profile(
                    name = "Riya Sen",
                    headline = "Founder & Creator @ ByteSize",
                    company = "ByteSize",
                    bio = "Building micro-SaaS and mobile products without any fluff. Passionate about Kotlin Multiplatform and lean mvp models. Ex-Razorpay.",
                    imageUrl = "riya",
                    verified = true,
                    skills = "Kotlin, KMP, Compose, Product Strategy",
                    isMentor = true,
                    isIncomingLike = true,
                    endorsements = "Kotlin:28,KMP:19,Product Strategy:14",
                    companyRole = "Founder",
                    gender = "Female",
                    age = 27,
                    interests = "Kotlin Multiplatform, Lean MVPs, Indie Hacking, SaaS Sales",
                    dislikes = "Over-engineered systems, bloated codebases, pitch-decks",
                    city = "Mumbai",
                    country = "India",
                    area = "Bandra",
                    email = "riya@bytesize.co"
                ),
                Profile(
                    name = "Karan Verma",
                    headline = "Lead Interaction Designer @ CRED",
                    company = "CRED",
                    bio = "Obsessed with pitch-black dark elements, custom physical components, and gorgeous micro-renders. If you love design craft, swipe right.",
                    imageUrl = "karan",
                    verified = true,
                    skills = "Design Systems, Figma, UI/UX, Motion Design",
                    isMentor = true,
                    isIncomingLike = false,
                    endorsements = "Design Systems:45,UI/UX:38,Motion Design:21",
                    companyRole = "Lead Designer",
                    gender = "Male",
                    age = 29,
                    interests = "Design Systems, Motion Design, Figma, Premium Dark Themes, Porsche Aesthetics",
                    dislikes = "Boring standard white interfaces, flat components, no-touch targets",
                    city = "Bangalore",
                    country = "India",
                    area = "Indiranagar",
                    email = "karan@cred.club"
                ),
                Profile(
                    name = "Maya Lin",
                    headline = "Staff Systems Architect @ Stripe",
                    company = "Stripe",
                    bio = "Leading global payment infrastructure. Dedicated to helping early-career developers design ultra-scalable ledger architectures.",
                    imageUrl = "maya",
                    verified = true,
                    skills = "Backend Scaling, System Architecture, Leadership, JVM",
                    isMentor = true,
                    isIncomingLike = true,
                    endorsements = "System Architecture:52,Backend Scaling:44,Leadership:31",
                    companyRole = "Manager",
                    gender = "Female",
                    age = 34,
                    interests = "Distributed Ledgers, JVM, Scala, Backend Scaling, Payment Routing, Mentorship",
                    dislikes = "Slow api endpoints, database locks, unmonitored failures",
                    city = "San Francisco",
                    country = "USA",
                    area = "SOMA",
                    email = "maya@stripe.com"
                ),
                Profile(
                    name = "Devon Carter",
                    headline = "AI Alignment Scientist @ Anthropic",
                    company = "Anthropic",
                    bio = "Training models to follow constitutional frameworks. Ex-OpenAI research lead. Looking to talk about reasoning models over coffee.",
                    imageUrl = "devon",
                    verified = true,
                    skills = "LLMs, PyTorch, Alignments, Neural Nets",
                    isMentor = false,
                    isIncomingLike = true,
                    endorsements = "LLMs:39,PyTorch:22,Alignments:18",
                    companyRole = "Researcher",
                    gender = "Male",
                    age = 28,
                    interests = "Constitutional AI, Large Language Models, PyTorch, Neural Nets, Philosophy",
                    dislikes = "Spam bios, traditional static parsers, fake AI wrappers",
                    city = "San Francisco",
                    country = "USA",
                    area = "Mission District",
                    email = "devon@anthropic.com"
                ),
                Profile(
                    name = "Anjali Rao",
                    headline = "VP Growth & Community @ Vercel",
                    company = "Vercel",
                    bio = "Scaling global developer communities. Ex-Next.js core advocate. Obsessed with high-relevance tech storytelling and dev products.",
                    imageUrl = "anjali",
                    verified = true,
                    skills = "Community, Next.js, Growth Hacking, Marketing",
                    isMentor = false,
                    isIncomingLike = false,
                    endorsements = "Community:32,Next.js:18,Marketing:15",
                    companyRole = "Leader",
                    gender = "Female",
                    age = 31,
                    interests = "Next.js, UI frameworks, Growth Hacking, Community Building, Direct Sales",
                    dislikes = "Legacy servers, complex deployment steps, slow turnaround",
                    city = "New York",
                    country = "USA",
                    area = "Brooklyn",
                    email = "anjali@vercel.com"
                ),
                Profile(
                    name = "Alex Mercer",
                    headline = "Indie Creator & YouTube Educator",
                    company = "IndieTech",
                    bio = "Bootstrap engineer turned digital nomad. Built and exited 3 micro-apps code in public. Showing Gen-Z engineers how to launch fast.",
                    imageUrl = "alex",
                    verified = false,
                    skills = "Firebase, Node.js, Next.js, Startup Speed",
                    isMentor = false,
                    isIncomingLike = true,
                    endorsements = "Startup Speed:41,Node.js:22,Firebase:18",
                    companyRole = "Solo Founder",
                    gender = "Male",
                    age = 24,
                    interests = "Firebase, Node.js, Next.js, Fast MVPs, Solopreneurship, Public Coding",
                    dislikes = "Long roadmap meetings, enterprise contracts, traditional resume reviews",
                    city = "Austin",
                    country = "USA",
                    area = "Downtown",
                    email = "alex@indietech.io"
                )
            )
            profileDao.insertProfiles(seedProfiles)
        }

        // 2. Seeding Companies
        val currentCompanies = companyDao.getAllCompanies().first()
        if (currentCompanies.isEmpty()) {
            val seedCompanies = listOf(
                Company(
                    name = "Stripe",
                    industry = "Financial Technology / Developer Payments",
                    headquarters = "San Francisco, CA",
                    employeesCount = 8500,
                    about = "Stripe is a financial infrastructure platform for the internet. Millions of companies—from the world's largest enterprises to the most ambitious startups—use Stripe to accept payments, grow their revenue, and accelerate new business opportunities.",
                    website = "stripe.com",
                    isFollowed = true,
                    logoAccentColorHex = "#6366F1"
                ),
                Company(
                    name = "CRED",
                    industry = "Financial Services / Cyber Lifestyle",
                    headquarters = "Bangalore, KA",
                    employeesCount = 900,
                    about = "CRED is a high-trust community of credit-worthy individuals, enabling premium members to manage pay cards, access customized micro-finance lines, and sample luxury direct-to-consumer brand privileges.",
                    website = "cred.club",
                    isFollowed = false,
                    logoAccentColorHex = "#F5F5F7"
                ),
                Company(
                    name = "Vercel",
                    industry = "Cloud Infrastructure / Front-End Dev",
                    headquarters = "New York City, NY",
                    employeesCount = 650,
                    about = "Vercel provides developer tools and serverless deployment pipelines for front-end frameworks (Next.js, Svelte, Nuxt). We help developers ship delightful, hyper-personalized web experiences at the network edge with zero manual configs.",
                    website = "vercel.com",
                    isFollowed = true,
                    logoAccentColorHex = "#000000"
                ),
                Company(
                    name = "ByteSize",
                    industry = "Mobile SaaS / Micro-Products",
                    headquarters = "Mumbai, MH",
                    employeesCount = 12,
                    about = "ByteSize constructs elegant, lightweight mobile micro-utilities optimized for developer performance, zero-friction time trackers, and focus widgets built with Jetpack Compose & Kotlin Multiplatform.",
                    website = "bytesize.co",
                    isFollowed = true,
                    logoAccentColorHex = "#10B981"
                )
            )
            companyDao.insertCompanies(seedCompanies)
        }

        // 3. Seeding Jobs
        val currentJobs = jobDao.getAllJobs().first()
        if (currentJobs.isEmpty()) {
            val seedJobs = listOf(
                Job(
                    title = "Staff Android Architect",
                    company = "Stripe",
                    location = "Remote (Asia-Pac)",
                    salary = "₹48L - ₹72L",
                    matchScore = 98,
                    skillsRequired = "Kotlin, Compose, System Design, Payments",
                    description = "Lead the architecture for next-generation terminal SDKs. Collaborate with payments optimization engine. Work closely with product leads."
                ),
                Job(
                    title = "Lead Interaction Designer",
                    company = "CRED",
                    location = "Bangalore (On-site)",
                    salary = "₹32L - ₹48L",
                    matchScore = 96,
                    skillsRequired = "Design Systems, Motion Design, Figma, UI/UX",
                    description = "Take visual craft to absolute limits. Prototype luxury dark-mode screens, physical-feeling swipe gestures, and clean layouts."
                ),
                Job(
                    title = "Senior DevRel Engineer",
                    company = "Vercel",
                    location = "Remote (India)",
                    salary = "₹28L - ₹42L",
                    matchScore = 91,
                    skillsRequired = "Next.js, Community, Technical Writing, SEO",
                    description = "Champion Next.js best practices, write technical resources, build high-fidelity starter packs, and host community events."
                ),
                Job(
                    title = "AI Product Specialist",
                    company = "Google AI Team",
                    location = "Hyderabad (Hybrid)",
                    salary = "₹35L - ₹56L",
                    matchScore = 88,
                    skillsRequired = "Product Strategy, Generative AI, LLMs",
                    description = "Own integration roadmaps for server-side Gemini. Help corporate and consumer products adopt conversational intelligence."
                )
            )
            jobDao.insertJobs(seedJobs)
        }

        // 4. Seeding Feed Posts & Blogs
        val currentPosts = feedPostDao.getAllFeedPosts().first()
        if (currentPosts.isEmpty()) {
            val seedPosts = listOf(
                FeedPost(
                    authorName = "Riya Sen",
                    authorHeadline = "Founder & Creator @ ByteSize",
                    authorCompany = "ByteSize",
                    authorRole = "Founder",
                    textContent = "Overjoyed to announce that ByteSize just passed 10,000 active developers this morning! 🚀 We built the whole core using Compose + KMP in under 12 weeks. Ship tiny products, gather customer signals immediately, and skip the VC presentation fluff. This is the indie model for beating massive enterprises.",
                    imageType = "achievement",
                    likesCount = 384,
                    timestamp = "2 hours ago",
                    achievementBadge = "NEW VENTURE"
                ),
                FeedPost(
                    authorName = "Stripe",
                    authorHeadline = "Financial platform for the internet",
                    authorCompany = "Stripe",
                    textContent = "Today we're launching the terminal API updates enabling direct sub-second routing across 18 new emerging currencies. The new SDK minimizes overhead to less than 40KB on Android payloads, delivering reliable ledger handshakes even on spotty 2G coverage. Scale your apps globally.",
                    imageType = "tech",
                    likesCount = 1290,
                    timestamp = "5 hours ago",
                    isCompanyPost = true
                ),
                FeedPost(
                    authorName = "Karan Verma",
                    authorHeadline = "Lead Interaction Designer @ CRED",
                    authorCompany = "CRED",
                    authorRole = "Lead Designer",
                    textContent = "Just pushed the draft outlines for the CRED Neomorphic design suite v3. Every single physical layout is designed to react dynamically to the device gyro, utilizing real-time rendering curves rather than pre-baked visual sprites. Drop feedback if you're a purist designer! 👇",
                    imageType = "office",
                    likesCount = 512,
                    timestamp = "1 day ago",
                    achievementBadge = "DESIGN SUITE"
                ),
                FeedPost(
                    authorName = "Vercel",
                    authorHeadline = "The frontend cloud",
                    authorCompany = "Vercel",
                    textContent = "Sub-100ms cold starts on Kotlin Multiplatform edge servers are now universally accessible page-wide. We optimized DNS lookups and pre-warmed JVM isolated runtimes to give developers the fastest possible startup metrics globally.",
                    imageType = "tech",
                    likesCount = 820,
                    timestamp = "2 days ago",
                    isCompanyPost = true
                )
            )
            feedPostDao.insertFeedPosts(seedPosts)
        }
    }
}
