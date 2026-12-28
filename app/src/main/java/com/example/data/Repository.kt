package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class Repository(private val db: AppDatabase) {

    val userProfile: Flow<UserProfile?> = db.userDao().getUserProfile()
    val allLessons: Flow<List<Lesson>> = db.lessonDao().getAllLessons()
    val allProgress: Flow<List<UserProgress>> = db.progressDao().getAllProgress()
    val allChallenges: Flow<List<CodingChallenge>> = db.challengeDao().getAllChallenges()
    val allPosts: Flow<List<DiscussionPost>> = db.discussionDao().getAllPosts()
    val aiChats: Flow<List<MentorChat>> = db.chatDao().getAiChats()
    val mentorChats: Flow<List<MentorChat>> = db.chatDao().getMentorChats()
    val allPeople: Flow<List<PersonEntity>> = db.personDao().getAllPeople()
    val allMentors: Flow<List<PersonEntity>> = db.personDao().getMentors()
    val allProjects: Flow<List<BuildProject>> = db.buildProjectDao().getAllProjects()

    suspend fun saveProject(project: BuildProject) {
        db.buildProjectDao().insertProject(project)
    }

    fun getPeopleByRole(role: String): Flow<List<PersonEntity>> =
        db.personDao().getPeopleByRole(role)

    suspend fun getPersonById(id: String): PersonEntity? =
        db.personDao().getPersonById(id)

    suspend fun insertPerson(person: PersonEntity) {
        db.personDao().insertOrUpdatePerson(person)
    }

    suspend fun togglePersonFavorite(id: String) {
        db.personDao().toggleFavorite(id)
    }

    suspend fun deletePerson(id: String) {
        db.personDao().deletePerson(id)
    }

    fun getStepsForLesson(lessonId: String): Flow<List<LessonStep>> =
        db.lessonStepDao().getStepsForLesson(lessonId)

    fun getQuizForLesson(lessonId: String): Flow<List<QuizQuestion>> =
        db.quizDao().getQuizForLesson(lessonId)

    fun getProgressForLesson(lessonId: String): Flow<UserProgress?> =
        db.progressDao().getProgressForLesson(lessonId)

    suspend fun getLessonById(id: String): Lesson? = db.lessonDao().getLessonById(id)

    suspend fun updateProfile(profile: UserProfile) {
        db.userDao().insertOrUpdateProfile(profile)
    }

    suspend fun updateChallengeStatus(id: String, completed: Boolean) {
        db.challengeDao().updateChallengeStatus(id, completed)
        if (completed) {
            // Award XP for completing offline daily challenge
            db.userDao().updateXpAndStreak(xpGained = 20, newStreak = 1)
        }
    }

    suspend fun addDiscussionPost(post: DiscussionPost) {
        db.discussionDao().insertPost(post)
    }

    suspend fun incrementPostLikes(postId: String) {
        db.discussionDao().incrementLikes(postId)
    }

    suspend fun insertChatMessage(message: MentorChat) {
        db.chatDao().insertMessage(message)
    }

    suspend fun clearAiChats() {
        db.chatDao().clearChats(isAi = true)
    }

    suspend fun updateLessonDownloaded(lessonId: String, downloaded: Boolean) {
        db.lessonDao().updateDownloadedStatus(lessonId, downloaded)
    }

    suspend fun updateLessonUnlocked(lessonId: String, unlocked: Boolean) {
        db.lessonDao().updateUnlockedStatus(lessonId, unlocked)
    }

    suspend fun updateUserLanguage(langCode: String) {
        db.userDao().updateLanguage(langCode)
    }

    suspend fun updateDataSaving(enabled: Boolean) {
        db.userDao().updateDataSaving(enabled)
    }

    suspend fun updateDownloadedOfflineStatus(enabled: Boolean) {
        db.userDao().updateDownloadedOfflineStatus(enabled)
    }

    suspend fun updatePremiumStatus(isPremium: Boolean) {
        db.userDao().updatePremiumStatus(isPremium)
    }

    suspend fun saveUserProgress(
        lessonId: String,
        stepIndex: Int,
        completed: Boolean,
        quizCompleted: Boolean,
        score: Int = 0
    ) {
        val existing = db.progressDao().getProgressForLessonSynchronous(lessonId)
        val newProgress = UserProgress(
            id = existing?.id?.ifBlank { lessonId } ?: lessonId,
            lessonId = lessonId,
            currentStepIndex = stepIndex,
            isCompleted = completed || (existing?.isCompleted ?: false),
            quizCompleted = quizCompleted || (existing?.quizCompleted ?: false),
            score = if (score > 0) score else (existing?.score ?: 0),
            lastUpdated = System.currentTimeMillis()
        )
        db.progressDao().insertOrUpdateProgress(newProgress)

        // Give XP if completed
        if (completed && !(existing?.isCompleted ?: false)) {
            db.userDao().updateXpAndStreak(xpGained = 50, newStreak = 1)
            // auto-unlock next lesson
            unlockNextLesson(lessonId)
        }
        if (quizCompleted && !(existing?.quizCompleted ?: false)) {
            db.userDao().updateXpAndStreak(xpGained = 30, newStreak = 1)
        }
    }

    suspend fun recordLessonStarted(lessonId: String) {
        val existing = db.progressDao().getProgressForLessonSynchronous(lessonId)
        if (existing == null) {
            val newProgress = UserProgress(
                id = lessonId,
                lessonId = lessonId,
                currentStepIndex = 1,
                isCompleted = false,
                quizCompleted = false,
                score = 0,
                lastUpdated = System.currentTimeMillis()
            )
            db.progressDao().insertOrUpdateProgress(newProgress)
        }
    }

    suspend fun updateLessonStep(lessonId: String, stepIndex: Int) {
        val existing = db.progressDao().getProgressForLessonSynchronous(lessonId)
        val newProgress = UserProgress(
            id = existing?.id?.ifBlank { lessonId } ?: lessonId,
            lessonId = lessonId,
            currentStepIndex = stepIndex,
            isCompleted = existing?.isCompleted ?: false,
            quizCompleted = existing?.quizCompleted ?: false,
            score = existing?.score ?: 0,
            lastUpdated = System.currentTimeMillis()
        )
        db.progressDao().insertOrUpdateProgress(newProgress)
    }

    private suspend fun unlockNextLesson(currentLessonId: String) {
        val nextId = when (currentLessonId) {
            "html_1" -> "html_2"
            "html_2" -> "html_3"
            "html_3" -> "html_git_1"
            "html_git_1" -> "css_2"
            "css_2" -> "css_3"
            "css_3" -> "css_4"
            "css_4" -> "css_git_1"
            "css_git_1" -> "js_3"
            "js_3" -> "js_4"
            "js_4" -> "js_5"
            "js_5" -> "js_git_1"
            "js_git_1" -> "python_4"
            "python_4" -> "python_5"
            "python_5" -> "python_6"
            "python_6" -> "python_git_1"
            "python_git_1" -> "mobile_1"
            "mobile_1" -> "mobile_2"
            "mobile_2" -> "mobile_3"
            "mobile_3" -> "mobile_git_1"
            "mobile_git_1" -> "ai_1"
            "ai_1" -> "ai_2"
            "ai_2" -> "ai_3"
            "ai_3" -> "ai_git_1"
            "ai_git_1" -> "design_1"
            "design_1" -> "design_2"
            "design_2" -> "design_3"
            "design_3" -> "design_git_1"
            "design_git_1" -> "prod_budget_1"
            "prod_budget_1" -> "prod_invoice_1"
            "prod_invoice_1" -> "prod_excel_1"
            "prod_excel_1" -> "prod_cv_1"
            "prod_cv_1" -> "prod_whatsapp_1"
            "prod_whatsapp_1" -> "prod_security_1"
            "prod_security_1" -> "prod_tasks_1"
            "prod_tasks_1" -> "prod_ai_prod_1"
            else -> ""
        }
        if (nextId.isNotEmpty()) {
            db.lessonDao().updateUnlockedStatus(nextId, unlocked = true)
        }
    }

    suspend fun resetAllProgress() {
        db.progressDao().deleteAllProgress()
        db.userDao().resetStreakAndXp()
    }

    suspend fun prepopulateDatabaseIfEmpty() {
        val existingProfile = db.userDao().getUserProfileSynchronous()
        if (existingProfile == null) {
            db.userDao().insertOrUpdateProfile(
                UserProfile(
                    name = "Nokwazi Nobuhle Xaba",
                    email = "xabanokwazi008@gmail.com",
                    role = "Care-giver",
                    languageCode = "en",
                    streak = 0,
                    xp = 0,
                    dataSavingMode = false,
                    isPremium = false,
                    hasDownloadedOffline = true
                )
            )
        } else if (existingProfile.name == "Mama Lerato" || existingProfile.email == "lerato@kodemamas.org") {
            db.userDao().insertOrUpdateProfile(
                existingProfile.copy(
                    name = if (existingProfile.name == "Mama Lerato") "Nokwazi Nobuhle Xaba" else existingProfile.name,
                    email = if (existingProfile.email == "lerato@kodemamas.org") "xabanokwazi008@gmail.com" else existingProfile.email
                )
            )
        }

        val lessonCount = db.lessonDao().getLessonCount()
        val stepCount = db.lessonStepDao().getStepCount()
        val quizCount = db.quizDao().getQuizCount()
        val hasAiLesson = db.lessonDao().getLessonById("ai_1") != null
        val hasGitLesson = db.lessonDao().getLessonById("design_git_1") != null
        val sampleFixedStep = db.lessonStepDao().getStepById("html_1_s2")
        val hasFixedStepFormat = sampleFixedStep != null &&
            sampleFixedStep.taskInstruction != "RUN_CODE" &&
            sampleFixedStep.taskInstruction != "READ"

        if (lessonCount < 28 || !hasAiLesson || !hasGitLesson || stepCount < 67 || quizCount < 56 || !hasFixedStepFormat) {
            // 2. Prepopulate all 28 comprehensive lessons (including Step-by-Step GitHub Project guides for each category)
            val allLessons = listOf(
                // HTML Category
                Lesson("html_1", "Intro to HTML (Web Layout)", "Mam's Spaza Shop Storefront", "HTML", "Beginner", 10, isUnlocked = true, isDownloaded = true, orderIndex = 1),
                Lesson("html_2", "Interactive Forms & Customer Inputs", "Spaza Digital Order & Delivery Booking", "HTML", "Beginner", 15, isUnlocked = true, isDownloaded = true, orderIndex = 2),
                Lesson("html_3", "Semantic HTML & Township Media", "Adding Community Audio, Video & Gallery", "HTML", "Beginner", 18, isUnlocked = false, isDownloaded = false, orderIndex = 3),
                Lesson("html_git_1", "GitHub Project: Publish Spaza Website", "Step-by-Step Repo, README & Live HTML Page", "HTML", "Beginner", 20, isUnlocked = true, isDownloaded = true, orderIndex = 4),

                // CSS Category
                Lesson("css_2", "Adding Style with CSS", "Beautifying Your Online Catalog", "CSS", "Beginner", 15, isUnlocked = true, isDownloaded = true, orderIndex = 5),
                Lesson("css_3", "Flexbox & Grid Layouts", "Product Shelves & Responsive Cards", "CSS", "Intermediate", 20, isUnlocked = false, isDownloaded = false, orderIndex = 6),
                Lesson("css_4", "Responsive Mobile-First Design", "Media Queries for Low-End Smartphones", "CSS", "Intermediate", 22, isUnlocked = false, isDownloaded = false, orderIndex = 7),
                Lesson("css_git_1", "GitHub Project: CSS Portfolio & Pages", "Step-by-Step Stylesheet Repo & Live Hosting", "CSS", "Beginner", 20, isUnlocked = true, isDownloaded = true, orderIndex = 8),

                // JavaScript Category
                Lesson("js_3", "Interactive JS Calculations", "Calculating Bread & Veggie Orders", "JavaScript", "Beginner", 20, isUnlocked = true, isDownloaded = true, orderIndex = 9),
                Lesson("js_4", "DOM Manipulation & Event Listeners", "Adding to Cart & Real-Time Total", "JavaScript", "Intermediate", 25, isUnlocked = false, isDownloaded = false, orderIndex = 10),
                Lesson("js_5", "Async Data & Fetch APIs", "Live Township Weather & Produce Market Prices", "JavaScript", "Intermediate", 28, isUnlocked = false, isDownloaded = false, orderIndex = 11),
                Lesson("js_git_1", "GitHub Project: Interactive JS Cart Repo", "Step-by-Step Branches, Testing & Push", "JavaScript", "Beginner", 22, isUnlocked = true, isDownloaded = true, orderIndex = 12),

                // Python Category
                Lesson("python_4", "Python Crop Agriculture Tracker", "Harvesting & Pricing Predictions", "Python", "Beginner", 25, isUnlocked = true, isDownloaded = true, orderIndex = 13),
                Lesson("python_5", "Lists, Dictionaries & Store Inventory", "Spaza Stock Management Engine", "Python", "Intermediate", 25, isUnlocked = false, isDownloaded = false, orderIndex = 14),
                Lesson("python_6", "Functions & Automation", "Automated WhatsApp / SMS Receipt Generator", "Python", "Intermediate", 30, isUnlocked = false, isDownloaded = false, orderIndex = 15),
                Lesson("python_git_1", "GitHub Project: Python Tool & README", "Step-by-Step Repo, requirements.txt & Push", "Python", "Beginner", 22, isUnlocked = true, isDownloaded = true, orderIndex = 16),

                // Mobile Dev Category
                Lesson("mobile_1", "Android & Compose Fundamentals", "Building Your First Mobile App Screen", "Mobile Dev", "Beginner", 18, isUnlocked = true, isDownloaded = true, orderIndex = 17),
                Lesson("mobile_2", "State & Interactive Mobile UI", "Township Cart & Real-Time Counter", "Mobile Dev", "Intermediate", 22, isUnlocked = false, isDownloaded = false, orderIndex = 18),
                Lesson("mobile_3", "Offline-First Mobile Architecture", "Room Database & Loadshedding Resilience", "Mobile Dev", "Intermediate", 25, isUnlocked = false, isDownloaded = false, orderIndex = 19),
                Lesson("mobile_git_1", "GitHub Project: Android Compose Repo", "Step-by-Step Safe Keystore, Commit & Push", "Mobile Dev", "Beginner", 24, isUnlocked = true, isDownloaded = true, orderIndex = 20),

                // Data & AI Category
                Lesson("ai_1", "AI & Prompt Engineering Basics", "Querying Gemini AI for Small Businesses", "Data & AI", "Beginner", 18, isUnlocked = true, isDownloaded = true, orderIndex = 21),
                Lesson("ai_2", "Data Analytics with Python & Pandas", "Predicting Spaza Grocery Demand", "Data & AI", "Intermediate", 22, isUnlocked = false, isDownloaded = false, orderIndex = 22),
                Lesson("ai_3", "AI Grounding & Live Search", "Fact-Checking with Real-Time Web Data", "Data & AI", "Intermediate", 25, isUnlocked = false, isDownloaded = false, orderIndex = 23),
                Lesson("ai_git_1", "GitHub Project: Safe AI & Data Repo", "Step-by-Step .env Protection, Prompts & Push", "Data & AI", "Beginner", 24, isUnlocked = true, isDownloaded = true, orderIndex = 24),

                // Design Category
                Lesson("design_1", "UI/UX & Mobile Design Principles", "African Color Palettes & Accessibility", "Design", "Beginner", 15, isUnlocked = true, isDownloaded = true, orderIndex = 25),
                Lesson("design_2", "Figma to Code & Wireframing", "Translating Spaza Mockups to Compose", "Design", "Intermediate", 20, isUnlocked = false, isDownloaded = false, orderIndex = 26),
                Lesson("design_3", "Inclusive Design & Multi-Language UI", "Designing for 12 Languages & Non-Tech Mamas", "Design", "Intermediate", 22, isUnlocked = false, isDownloaded = false, orderIndex = 27),
                Lesson("design_git_1", "GitHub Project: UI Kit & Pull Requests", "Step-by-Step Design Tokens & PR Collaboration", "Design", "Beginner", 20, isUnlocked = true, isDownloaded = true, orderIndex = 28)
            )
            db.lessonDao().insertLessons(allLessons)

            // 3. Prepopulate all 46 Lesson Steps across all 21 lessons
            val allSteps = listOf(
                // HTML 1
                LessonStep(
                    id = "html_1_s1", lessonId = "html_1", stepNumber = 1,
                    title = "Welcome to HTML!",
                    content = "HTML stands for HyperText Markup Language. It's the bone structure of every website! Today, we will code a responsive digital storefront for Mam's Spaza shop in Soweto. Click next to start setting up our shelf structure.",
                    codeSnippet = "<h1>Mam's Spaza Shop</h1>\n<p>Fresh Bread &amp; Milk Daily</p>",
                    language = "HTML",
                    taskInstruction = "Click Next to continue!",
                    expectedOutput = "READ",
                    hintsJson = "Siyakwamukela! HTML yakha amathambo ewebhusayithi. Namuhla sizokwakha isitolo sika-Mama esiku-inthanethi."
                ),
                LessonStep(
                    id = "html_1_s2", lessonId = "html_1", stepNumber = 2,
                    title = "Writing Our First Header (<h1>)",
                    content = "The <h1> tag defines the main and largest heading on your page. Inside your editor layout, write <h1>Mam's Spaza Shop</h1> to give our website a grand, colorful banner at the top!",
                    codeSnippet = "<h1>Mam's Spaza Shop</h1>",
                    language = "HTML",
                    taskInstruction = "Type <h1>Mam's Spaza Shop</h1> in the simulator.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Bhala isihloko esikhulu sesitolo usebenzisa u-<h1> ukuze sitolise iwebhusayithi yakho."
                ),
                LessonStep(
                    id = "html_1_s3", lessonId = "html_1", stepNumber = 3,
                    title = "Listing Product Offerings (<p> & <ul>)",
                    content = "To show paragraph text, we use <p>. To display a list, we use <ul> (unordered list) alongside <li> (list item) tags. Let's list what we have: Bread, Milk, and Rooibos tea! Type a product listing below.",
                    codeSnippet = "<p>Our Fresh Daily Stock:</p>\n<ul>\n  <li>Blue Ribbon Bread</li>\n  <li>Fresh Clover Milk</li>\n  <li>Rooibos Tea Bags</li>\n</ul>",
                    language = "HTML",
                    taskInstruction = "Add <p> and <ul> tags.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Dala uhlu lwemikhiqizo njengesinkwa nobisi usebenzisa amathegi e-<ul> ne-<li>."
                ),

                // HTML 2
                LessonStep(
                    id = "html_2_s1", lessonId = "html_2", stepNumber = 1,
                    title = "Interactive Forms & Customer Inputs",
                    content = "Forms allow township customers to place orders directly on your website! The <form> tag encapsulates input boxes such as customer names, phone numbers, and delivery addresses.",
                    codeSnippet = "<form>\n  <input type=\"text\" placeholder=\"Your Name\">\n</form>",
                    language = "HTML",
                    taskInstruction = "Understand form elements and customer order capture.",
                    expectedOutput = "READ",
                    hintsJson = "Amafomu avumela amakhasimende ukuthi a-ode ngqo kusizindalwazi sakho."
                ),
                LessonStep(
                    id = "html_2_s2", lessonId = "html_2", stepNumber = 2,
                    title = "Creating Customer Text & Telephone Inputs",
                    content = "We use <label> to name each field, and <input> to let users type. For phone numbers, use <input type=\"tel\"> so mobile keyboards show numeric dials! Write an order form below.",
                    codeSnippet = "<form>\n  <label>Your Name:</label>\n  <input type=\"text\" placeholder=\"Enter name\">\n  <label>Phone Number:</label>\n  <input type=\"tel\" placeholder=\"082 123 4567\">\n</form>",
                    language = "HTML",
                    taskInstruction = "Create label and input tags.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Sebenzisa amathegi ka-<label> no-<input> ukuqoqa imininingwane yekhasimende."
                ),
                LessonStep(
                    id = "html_2_s3", lessonId = "html_2", stepNumber = 3,
                    title = "Adding the Action Button (<button>)",
                    content = "Every great form needs an action button to submit the order! Use <button type=\"submit\">Place Spaza Order</button> to enable customers to finalize their purchase.",
                    codeSnippet = "<button type=\"submit\">Place Spaza Order</button>",
                    language = "HTML",
                    taskInstruction = "Add a submit button to the form.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Faka inkinobho yokuthumela i-oda usebenzisa ithegi le-<button>."
                ),

                // HTML 3
                LessonStep(
                    id = "html_3_s1", lessonId = "html_3", stepNumber = 1,
                    title = "Semantic HTML Structure",
                    content = "Modern web standards use semantic tags like <header>, <main>, and <footer> instead of plain <div> tags. This improves accessibility, search ranking, and screen reader clarity for blind and low-vision users.",
                    codeSnippet = "<header>\n  <h1>Mam's Fresh Bakery</h1>\n</header>",
                    language = "HTML",
                    taskInstruction = "Learn semantic web tags.",
                    expectedOutput = "READ",
                    hintsJson = "Sebenzisa amathegi asemthethweni njenge-<header>, <main>, kanye ne-<footer>."
                ),
                LessonStep(
                    id = "html_3_s2", lessonId = "html_3", stepNumber = 2,
                    title = "Adding Images with Alt Descriptions (<img>)",
                    content = "Display your bakery items and fresh fruits using the <img> tag! Remember to always include an `alt` attribute for accessibility.",
                    codeSnippet = "<header>\n  <h1>Mam's Fresh Bakery</h1>\n</header>\n<main>\n  <img src=\"bread.jpg\" alt=\"Fresh baked township artisan bread loaf\">\n</main>",
                    language = "HTML",
                    taskInstruction = "Include header, main, and accessible img tag.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Faka isithombe usebenzisa u-<img> ne-`alt` incazelo yezithombe."
                ),

                // CSS 2
                LessonStep(
                    id = "css_2_s1", lessonId = "css_2", stepNumber = 1,
                    title = "Styling Core Concepts",
                    content = "CSS (Cascading Style Sheets) controls how elements look – colors, margins, fonts, and borders. Let's bring beautiful African warmth to Mam's shop with a Purple and Gold startup theme!",
                    codeSnippet = "h1 {\n  color: #FFD700;\n}",
                    language = "CSS",
                    taskInstruction = "Learn CSS basic styling rule.",
                    expectedOutput = "READ",
                    hintsJson = "I-CSS ishuna imibala nefomethi yewebhusayithi."
                ),
                LessonStep(
                    id = "css_2_s2", lessonId = "css_2", stepNumber = 2,
                    title = "Modifying Colors (color & background)",
                    content = "To set text color to gold, use color: gold;. To set a rich dark background, write background-color: #121212; inside the CSS body selector. Let's write the CSS styling rule now!",
                    codeSnippet = "body {\n  background-color: #121212;\n  color: #FFD700; /* Gold */\n  font-family: sans-serif;\n}",
                    language = "CSS",
                    taskInstruction = "Use background-color and color selectors.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Faka umbala wegolide no-background omnyama kwi-webhusayithi yakho."
                ),

                // CSS 3
                LessonStep(
                    id = "css_3_s1", lessonId = "css_3", stepNumber = 1,
                    title = "Flexbox Product Shelves",
                    content = "Flexbox makes aligning items on a screen effortless! By declaring `display: flex;` on a container, child elements automatically align horizontally side-by-side like items on a supermarket shelf.",
                    codeSnippet = ".product-shelf {\n  display: flex;\n}",
                    language = "CSS",
                    taskInstruction = "Master flex containers and shelf alignment.",
                    expectedOutput = "READ",
                    hintsJson = "I-Flexbox ihlela izinto zibe seshalofini ngendlela ebukekayo nesheshayo."
                ),
                LessonStep(
                    id = "css_3_s2", lessonId = "css_3", stepNumber = 2,
                    title = "Spacing Elements Evenly (justify-content)",
                    content = "Use `justify-content: space-between;` to distribute product cards across the screen with equal margins between them.",
                    codeSnippet = ".product-shelf {\n  display: flex;\n  justify-content: space-between;\n  gap: 16px;\n}",
                    language = "CSS",
                    taskInstruction = "Configure display: flex and justify-content.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Sebenzisa u-justify-content ukuze amakhadi emikhiqizo ahlalelane ngokulinganayo."
                ),

                // CSS 4
                LessonStep(
                    id = "css_4_s1", lessonId = "css_4", stepNumber = 1,
                    title = "Mobile-First Web Design",
                    content = "Over 85% of South African web traffic happens on mobile phones! Mobile-first design ensures your website loads fast, buttons are easy to tap, and text is readable on any screen size.",
                    codeSnippet = ".product-card {\n  width: 100%;\n  padding: 12px;\n}",
                    language = "CSS",
                    taskInstruction = "Understand mobile viewport and responsive principles.",
                    expectedOutput = "READ",
                    hintsJson = "Klama iwebhusayithi yakho ibe lula ukusetshenziswa kumakhalekhukhwini."
                ),
                LessonStep(
                    id = "css_4_s2", lessonId = "css_4", stepNumber = 2,
                    title = "Writing CSS Media Queries (@media)",
                    content = "Media queries adapt CSS rules depending on screen width. If the screen is under 600px wide, stack products vertically for comfortable scrolling!",
                    codeSnippet = "@media (max-width: 600px) {\n  .product-shelf {\n    flex-direction: column;\n    padding: 12px;\n  }\n}",
                    language = "CSS",
                    taskInstruction = "Write a media query for mobile screens.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Sebenzisa i-media query ukushintsha ifomethi yezingcingo ezincane."
                ),

                // JavaScript 3
                LessonStep(
                    id = "js_3_s1", lessonId = "js_3", stepNumber = 1,
                    title = "What is JavaScript?",
                    content = "JavaScript makes websites interactive! It allows us to calculate purchases, update total price, and save orders without refreshing. Let's code a quick cart calculator for Mam's Spaza Shop.",
                    codeSnippet = "const breadPrice = 18.50;\nconsole.log(\"Bread: R\" + breadPrice);",
                    language = "JavaScript",
                    taskInstruction = "Understand JS variables and logic.",
                    expectedOutput = "READ",
                    hintsJson = "U-JavaScript wenza isizindalwazi sisebenze. Sizobala intengo yesinkwa nezithelo."
                ),
                LessonStep(
                    id = "js_3_s2", lessonId = "js_3", stepNumber = 2,
                    title = "Writing Your First Calculator Function",
                    content = "Let's write a function to calculate total order prices! We define variables with const and calculate the total. Type the JS function below:",
                    codeSnippet = "function calculateTotal(breadQty, milkQty) {\n  const breadPrice = 18.50; // Rand (R)\n  const milkPrice = 16.00;  // Rand (R)\n  return (breadQty * breadPrice) + (milkQty * milkPrice);\n}\nconsole.log(\"R\" + calculateTotal(2, 3));",
                    language = "JavaScript",
                    taskInstruction = "Develop calculation formula in Rand.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Bhala umsebenzi ka-JS obala i-total yamakhasimende ethu."
                ),

                // JavaScript 4
                LessonStep(
                    id = "js_4_s1", lessonId = "js_4", stepNumber = 1,
                    title = "DOM Element Selection & Click Events",
                    content = "The DOM (Document Object Model) represents HTML in code. With `document.querySelector`, JavaScript can listen for clicks on an 'Add to Cart' button and trigger instant updates.",
                    codeSnippet = "const buyBtn = document.querySelector(\"#buy-btn\");",
                    language = "JavaScript",
                    taskInstruction = "Understand addEventListener and event handling.",
                    expectedOutput = "READ",
                    hintsJson = "I-DOM ivumela u-JavaScript ukulalela uma umsebenzisi ecofa inkinobho."
                ),
                LessonStep(
                    id = "js_4_s2", lessonId = "js_4", stepNumber = 2,
                    title = "Live Cart Counter Update",
                    content = "Let's write code that increments the cart item badge each time a customer taps Buy! Type the click handler below:",
                    codeSnippet = "const buyBtn = document.querySelector(\"#buy-btn\");\nlet cartCount = 0;\nbuyBtn.addEventListener(\"click\", () => {\n  cartCount += 1;\n  console.log(\"Cart updated: \" + cartCount + \" items\");\n});",
                    language = "JavaScript",
                    taskInstruction = "Attach an addEventListener click listener.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Faka i-event listener yokwengeza inani lezimpahla ekolini."
                ),

                // JavaScript 5
                LessonStep(
                    id = "js_5_s1", lessonId = "js_5", stepNumber = 1,
                    title = "Asynchronous JavaScript & APIs",
                    content = "In real-world applications, web stores fetch stock prices, township weather, and market produce from online databases using `fetch()` and `async/await` without freezing the screen.",
                    codeSnippet = "// Async API calls prevent UI freezing",
                    language = "JavaScript",
                    taskInstruction = "Understand promises and async API data fetching.",
                    expectedOutput = "READ",
                    hintsJson = "Funda ukuthi izinhlelo zokusebenza zithola kanjani idatha eku-inthanethi nge-async/await."
                ),
                LessonStep(
                    id = "js_5_s2", lessonId = "js_5", stepNumber = 2,
                    title = "Fetching Live Produce Market Rates",
                    content = "Let's write an async function that fetches market prices and logs the response in JSON format. Type the fetch function below:",
                    codeSnippet = "async function getMarketPrices() {\n  const response = await fetch(\"https://api.kodemamas.org/market\");\n  const data = await response.json();\n  console.log(\"Fetched Maize price: R\" + data.maize);\n}",
                    language = "JavaScript",
                    taskInstruction = "Write an async function using fetch and await.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Bhala i-async function ecela izintengo zemakethe ye-veggie."
                ),

                // Python 4
                LessonStep(
                    id = "python_4_s1", lessonId = "python_4", stepNumber = 1,
                    title = "Python for Smart Farming",
                    content = "Python is fantastic for calculating crop harvest and market prices! In rural South Africa, farmers use data to forecast crop yield. Today we will build a simplified crop pricing estimator in Python.",
                    codeSnippet = "crop = \"Maize\"\nprint(f\"Tracking harvest for {crop}\")",
                    language = "Python",
                    taskInstruction = "Basic Python syntax and prints.",
                    expectedOutput = "READ",
                    hintsJson = "I-Python iwusizo kakhulu ekubaleni isivuno semikhakha yezolimo ezabelweni zasekhaya."
                ),
                LessonStep(
                    id = "python_4_s2", lessonId = "python_4", stepNumber = 2,
                    title = "Conditional Pricing Estimator (if/else)",
                    content = "Let's write an algorithm that checks temperature and tells us if corn needs more water: If temperature is > 30 degrees Celsius, crop watering must double. Type the script below:",
                    codeSnippet = "temp = 32\nif temp > 30:\n    print(\"Warning: High Heat! Increase irrigation x2.\")\nelse:\n    print(\"Normal climate. Maintain standard water flow.\")",
                    language = "Python",
                    taskInstruction = "Write conditional statements in Python.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Bhala i-Python ehlola izinga lokushisa lenhlabathi."
                ),

                // Python 5
                LessonStep(
                    id = "python_5_s1", lessonId = "python_5", stepNumber = 1,
                    title = "Python Dictionaries for Store Stock",
                    content = "In Python, a dictionary `{key: value}` is the perfect tool for tracking store inventory: item names are keys, and stock quantities are values!",
                    codeSnippet = "stock = {\"maize\": 14, \"milk\": 3, \"bread\": 20}",
                    language = "Python",
                    taskInstruction = "Understand Python key-value dictionaries.",
                    expectedOutput = "READ",
                    hintsJson = "Izichazamazwi (dictionaries) ku-Python zikahle kakhulu ekuphatheni impahla yesitolo."
                ),
                LessonStep(
                    id = "python_5_s2", lessonId = "python_5", stepNumber = 2,
                    title = "Looping to Detect Low Stock",
                    content = "Write a loop that checks each item in Mam's Spaza shop: if stock is less than 5, print an alert to restock! Type the script below:",
                    codeSnippet = "stock = {\"maize\": 14, \"milk\": 3, \"bread\": 20}\nfor item, qty in stock.items():\n    if qty < 5:\n        print(f\"Alert: {item} is low ({qty} left)! Restock now.\")",
                    language = "Python",
                    taskInstruction = "Loop through stock dictionary and check low levels.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Sebenzisa i-loop ehlola ukuthi iyiphi impahla ephelayo esitolo."
                ),

                // Python 6
                LessonStep(
                    id = "python_6_s1", lessonId = "python_6", stepNumber = 1,
                    title = "Python Functions & Automation",
                    content = "Functions in Python let us write code once and run it thousands of times! We can automate receipt generation so customers immediately get an SMS or WhatsApp confirmation.",
                    codeSnippet = "def greet_customer(name):\n    return f\"Sawubona {name}!\"",
                    language = "Python",
                    taskInstruction = "Learn Python def functions and parameters.",
                    expectedOutput = "READ",
                    hintsJson = "Sebenzisa imisebenzi (functions) ku-Python ukwakha amarisidi azithumelayo."
                ),
                LessonStep(
                    id = "python_6_s2", lessonId = "python_6", stepNumber = 2,
                    title = "Building a Receipt Generator Function",
                    content = "Write a function `generate_receipt(customer, total)` that returns an official KodeMamas digital receipt message. Type the function below:",
                    codeSnippet = "def generate_receipt(customer, total):\n    receipt = f\"KodeMamas Spaza - Thanks {customer}! Total Paid: R{total:.2f}\"\n    return receipt\n\nprint(generate_receipt(\"Nokwazi\", 145.50))",
                    language = "Python",
                    taskInstruction = "Define generate_receipt function with return.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Bhala umsebenzi okhiqiza irisidi elisemthethweni lekhasimende."
                ),

                // Mobile Dev 1
                LessonStep(
                    id = "mobile_1_s1", lessonId = "mobile_1", stepNumber = 1,
                    title = "Why Mobile Development Matters in SA",
                    content = "Android powers over 85% of mobile devices across South African townships. In this module, you will learn to build native Android screens using Jetpack Compose, Google's modern declarative UI toolkit.",
                    codeSnippet = "@Composable\nfun Greeting() {\n    Text(\"Sawubona Android!\")\n}",
                    language = "Kotlin",
                    taskInstruction = "Learn why Android and Jetpack Compose matter.",
                    expectedOutput = "READ",
                    hintsJson = "I-Android isebenza ezingcingweni ezingaphezu kuka-85% eNingizimu Afrika. Funda ukwakha izikrini nge-Jetpack Compose."
                ),
                LessonStep(
                    id = "mobile_1_s2", lessonId = "mobile_1", stepNumber = 2,
                    title = "Composable Functions & Text Elements",
                    content = "In Jetpack Compose, we build UI by declaring @Composable functions. Add a banner text for your township app using Text(\"Welcome to KodeMamas Mobile!\").",
                    codeSnippet = "@Composable\nfun WelcomeScreen() {\n    Text(\n        text = \"Welcome to KodeMamas Mobile!\",\n        color = Color.White\n    )\n}",
                    language = "Kotlin",
                    taskInstruction = "Declare a Composable function with Text element.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Ku-Jetpack Compose sisebenzisa i-@Composable ukwakha isikrini sethu."
                ),
                LessonStep(
                    id = "mobile_1_s3", lessonId = "mobile_1", stepNumber = 3,
                    title = "Accessible Touch Targets (48dp)",
                    content = "To make apps accessible for elder mamas and high-sunlight outdoor usage, Material Design 3 requires buttons to have a minimum touch target size of 48.dp. Create an accessible order button!",
                    codeSnippet = "Button(\n    onClick = { /* order placed */ },\n    modifier = Modifier\n        .fillMaxWidth()\n        .heightIn(min = 48.dp)\n) {\n    Text(\"Place Spaza Order\")\n}",
                    language = "Kotlin",
                    taskInstruction = "Create Button with 48dp minimum touch target.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Yakha inkinobho efinyeleleka kalula enamaphuzu okungenani angama-48dp."
                ),

                // Mobile Dev 2
                LessonStep(
                    id = "mobile_2_s1", lessonId = "mobile_2", stepNumber = 1,
                    title = "Understanding State in Compose",
                    content = "When data changes, Compose automatically recomposes only the UI elements that depend on that state. We use remember { mutableStateOf(...) } to hold reactive state.",
                    codeSnippet = "var count by remember { mutableStateOf(0) }",
                    language = "Kotlin",
                    taskInstruction = "Understand reactive state and recomposition.",
                    expectedOutput = "READ",
                    hintsJson = "Ku-Compose sisebenzisa i-state ukuze isikrini sizibuyekeze uma idatha ishintsha."
                ),
                LessonStep(
                    id = "mobile_2_s2", lessonId = "mobile_2", stepNumber = 2,
                    title = "Interactive Counter with State",
                    content = "Build a bread order counter where tapping increment increases the quantity in real time. Write the reactive counter below:",
                    codeSnippet = "var quantity by remember { mutableStateOf(1) }\nRow {\n    Button(onClick = { quantity++ }) { Text(\"+\") }\n    Text(\"Qty: \$quantity\")\n}",
                    language = "Kotlin",
                    taskInstruction = "Implement stateful counter in Compose.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Yakha isibali se-oda lesinkwa esibukhoma usebenzisa u-mutableStateOf."
                ),
                LessonStep(
                    id = "mobile_2_s3", lessonId = "mobile_2", stepNumber = 3,
                    title = "Efficient Lists with LazyColumn",
                    content = "Low-end smartphones have limited RAM. LazyColumn recycles views and only renders items currently on screen. Create a scrollable list of grocery products!",
                    codeSnippet = "LazyColumn {\n    items(productList) { item ->\n        ProductCard(item = item)\n    }\n}",
                    language = "Kotlin",
                    taskInstruction = "Build LazyColumn list with items.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Sebenzisa i-LazyColumn ukuze uhlelo lusebenze ngokushesha kumafoni anenkumbulo encane."
                ),

                // Mobile Dev 3
                LessonStep(
                    id = "mobile_3_s1", lessonId = "mobile_3", stepNumber = 1,
                    title = "Loadshedding & Offline Resiliency",
                    content = "In South Africa, cell towers and mobile networks frequently drop during loadshedding. An offline-first mobile architecture stores all critical data in a local SQLite database using Room so users never lose work.",
                    codeSnippet = "// Local Room SQLite ensures 100% offline access",
                    language = "Kotlin",
                    taskInstruction = "Learn offline-first mobile architecture.",
                    expectedOutput = "READ",
                    hintsJson = "Ukwakheka kwe-Offline-first kusiza abasebenzisi ukuthi baqhubeke nokusebenza ngezikhathi zokucima kukagesi."
                ),
                LessonStep(
                    id = "mobile_3_s2", lessonId = "mobile_3", stepNumber = 2,
                    title = "Declaring Room Entities & DAOs",
                    content = "Define an @Entity for customer orders and a @Dao interface with @Insert and @Query functions.",
                    codeSnippet = "@Entity(tableName = \"orders\")\ndata class CustomerOrder(\n    @PrimaryKey val id: String,\n    val spazaName: String,\n    val totalAmount: Double\n)",
                    language = "Kotlin",
                    taskInstruction = "Define Room Entity for customer orders.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Qoka i-Entity ne-DAO ukuze ulondoloze ama-oda ku-SQLite."
                ),

                // Data & AI 1
                LessonStep(
                    id = "ai_1_s1", lessonId = "ai_1", stepNumber = 1,
                    title = "Introduction to Generative AI & LLMs",
                    content = "Large Language Models like Google Gemini can understand natural language, summarize reports, translate between African languages, and write business copy. Prompt engineering is the skill of guiding AI models to produce accurate, high-value outputs.",
                    codeSnippet = "val prompt = \"Write a warm isiZulu greeting for our bakery\"",
                    language = "AI",
                    taskInstruction = "Learn LLM fundamentals and prompt engineering.",
                    expectedOutput = "READ",
                    hintsJson = "I-Generative AI ne-Gemini zikuvumela ukuthi ubhale imilayezo nemiyalelo ngezilimi zasekhaya."
                ),
                LessonStep(
                    id = "ai_1_s2", lessonId = "ai_1", stepNumber = 2,
                    title = "Persona & Context Prompting",
                    content = "Craft a role-based prompt giving the AI a persona, task, and formatting constraints to create a WhatsApp marketing announcement for fresh vegetable produce.",
                    codeSnippet = "val prompt = \"\"\"Role: Friendly township retail marketing mentor.\nTask: Write a 3-sentence WhatsApp promo for fresh cabbage & spinach.\nLanguage: Conversational with warm Ubuntu greeting.\nFormat: Emoji bullet points with prices in Rand (R).\"\"\"",
                    language = "AI",
                    taskInstruction = "Define structured prompt template.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Yakha umyalo ocacile we-AI ozokhipha isikhangiso se-WhatsApp."
                ),

                // Data & AI 2
                LessonStep(
                    id = "ai_2_s1", lessonId = "ai_2", stepNumber = 1,
                    title = "The Value of Data in Township Commerce",
                    content = "Spaza shops and local bakeries often lose money through stock spoilage or stockouts. Data analytics enables business owners to spot seasonal sales trends and order just enough inventory.",
                    codeSnippet = "# Inspect weekly sales trends before restocking",
                    language = "Python",
                    taskInstruction = "Understand data-driven business decisions.",
                    expectedOutput = "READ",
                    hintsJson = "Ukuhlaziya idatha kusiza izitolo zasemalokishini ukuthi zazi ukuthi iyiphi impahla ethengwa kakhulu."
                ),
                LessonStep(
                    id = "ai_2_s2", lessonId = "ai_2", stepNumber = 2,
                    title = "Loading Datasets with Pandas",
                    content = "Use the Pandas library to read sales records and inspect statistical summaries like total revenue, mean transaction value, and top selling produce.",
                    codeSnippet = "import pandas as pd\ndf = pd.read_csv(\"spaza_sales.csv\")\nprint(df.describe())\ntotal_revenue = df[\"amount_rand\"].sum()\nprint(f\"Total Revenue: R{total_revenue:.2f}\")",
                    language = "Python",
                    taskInstruction = "Analyze sales DataFrame with Pandas.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Funda idatha usebenzisa i-Pandas ubale isamba semali engenile."
                ),

                // Data & AI 3
                LessonStep(
                    id = "ai_3_s1", lessonId = "ai_3", stepNumber = 1,
                    title = "Overcoming AI Hallucinations",
                    content = "AI models sometimes generate plausible-sounding but inaccurate facts. Grounding connects Gemini models directly to live search tools, allowing the AI to fetch verified facts and cite real-world sources.",
                    codeSnippet = "// Grounding verifies facts against live sources",
                    language = "AI",
                    taskInstruction = "Learn AI Grounding and Google Search tools.",
                    expectedOutput = "READ",
                    hintsJson = "I-AI Grounding iqinisekisa ukuthi izimpendulo zithathwe emithonjeni yangempela ephilayo."
                ),
                LessonStep(
                    id = "ai_3_s2", lessonId = "ai_3", stepNumber = 2,
                    title = "Enabling Google Search Tool in Gemini",
                    content = "Configure the Gemini generative model with Google Search retrieval tools to query current market prices.",
                    codeSnippet = "val modelConfig = GeminiConfig(\n    model = \"gemini-3.5-flash\",\n    tools = listOf(Tool.GoogleSearch()),\n    temperature = 0.2f\n)",
                    language = "AI",
                    taskInstruction = "Configure Gemini with Google Search tool.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Lungiselela imodeli ye-Gemini ukuthi ihlanganiswe nosesho lwe-Google."
                ),

                // Design 1
                LessonStep(
                    id = "design_1_s1", lessonId = "design_1", stepNumber = 1,
                    title = "Design with Ubuntu & Cultural Warmth",
                    content = "Design is not just how something looks; it's how accessible and welcoming it feels. In South African communities, high-contrast colors, warm earthy tones, and spacious layouts ensure clarity even on low-cost screens under bright sunlight.",
                    codeSnippet = "val ThemeGold = Color(0xFFFBBF24) // High-visibility accent",
                    language = "Design",
                    taskInstruction = "Understand inclusive visual design in Africa.",
                    expectedOutput = "READ",
                    hintsJson = "Ukuklama kudinga ukuthi kubhekelwe ukufinyelela kwabo bonke abantu nokukhanya kwelanga."
                ),
                LessonStep(
                    id = "design_1_s2", lessonId = "design_1", stepNumber = 2,
                    title = "Accessible Color Contrast (WCAG AAA)",
                    content = "Use color combinations that achieve at least 7:1 contrast ratio for small text and 4.5:1 for headers. Define an accessible theme palette!",
                    codeSnippet = "val ThemeDarkPurple = Color(0xFF1E0635)\nval ThemeGold = Color(0xFFFBBF24)\n// Contrast ratio is > 10:1 (WCAG AAA Compliant)",
                    language = "Design",
                    taskInstruction = "Define high-contrast WCAG AAA palette.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Qinisekisa ukuthi imibala ibonakala ngokucacile emalangeni."
                ),

                // Design 2
                LessonStep(
                    id = "design_2_s1", lessonId = "design_2", stepNumber = 1,
                    title = "Bridging Design & Engineering",
                    content = "Designers create wireframes and UI mockups in tools like Figma. Software engineers inspect padding, margins, font sizes, and layout containers to translate pixels into clean Jetpack Compose code.",
                    codeSnippet = "// 8dp grid spacing keeps layouts balanced",
                    language = "Design",
                    taskInstruction = "Learn Figma wireframes and Compose translation.",
                    expectedOutput = "READ",
                    hintsJson = "Ukufunda ukuguqula imidwebo ye-Figma ibe yikhodi ye-Jetpack Compose."
                ),
                LessonStep(
                    id = "design_2_s2", lessonId = "design_2", stepNumber = 2,
                    title = "The 8dp Spacing Grid",
                    content = "Modern design systems rely on the 8dp grid (8dp, 16dp, 24dp, 32dp) for rhythm and consistency. Build a card with consistent padding.",
                    codeSnippet = "Card(\n    shape = RoundedCornerShape(16.dp),\n    modifier = Modifier.padding(16.dp)\n) {\n    Column(modifier = Modifier.padding(16.dp)) {\n        Text(\"Product Title\")\n        Spacer(modifier = Modifier.height(8.dp))\n        Text(\"Price: R25.00\")\n    }\n}",
                    language = "Design",
                    taskInstruction = "Implement card using 8dp grid spacing.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Sebenzisa i-8dp grid ukuhlela izikhala ngendlela efanayo."
                ),

                // Design 3
                LessonStep(
                    id = "design_3_s1", lessonId = "design_3", stepNumber = 1,
                    title = "Designing for Everyone",
                    content = "Inclusive design recognizes that people have different language backgrounds, digital literacy levels, and accessibility needs. A button that works well in English may truncate when translated into longer isiZulu or isiXhosa words.",
                    codeSnippet = "// Use flexible wrap layouts for all 12 SA languages",
                    language = "Design",
                    taskInstruction = "Learn inclusive multi-language design principles.",
                    expectedOutput = "READ",
                    hintsJson = "Ukuklama okufanele bonke abantu kubhekelela izilimi zonke nezidingo ezahlukene."
                ),
                LessonStep(
                    id = "design_3_s2", lessonId = "design_3", stepNumber = 2,
                    title = "Flexible Width Containers & Text Wrapping",
                    content = "Never hardcode fixed container widths for text buttons or cards. Allow text to wrap cleanly or use flexible sizing.",
                    codeSnippet = "Surface(\n    shape = RoundedCornerShape(16.dp),\n    modifier = Modifier.wrapContentSize()\n) {\n    Text(\n        text = buttonLabel,\n        maxLines = 2,\n        overflow = TextOverflow.Ellipsis,\n        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)\n    )\n}",
                    language = "Design",
                    taskInstruction = "Build flexible multi-language container.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Ungafaki ubukhulu obumisiwe obungashintshi ukuze amagama ezilimi angasikwa."
                ),

                // ---------------- GITHUB PROJECT LESSONS (1 PER CATEGORY) ----------------

                // 1. HTML GitHub Project
                LessonStep(
                    id = "html_git_1_s1", lessonId = "html_git_1", stepNumber = 1,
                    title = "Step 1: What is GitHub & Your Project Folder",
                    content = "Think of Git as a magic notebook that saves snapshots of your code so you never lose your work, and GitHub as the free online library where you store and share those projects! Create one clean folder (e.g. spaza-website) containing index.html and a README.md file that explains what your website does.",
                    codeSnippet = "# My Spaza Storefront Website\n\nA beginner HTML project showcasing fresh bread, milk, and daily specials.\n\n## Files Included\n- index.html\n- README.md",
                    language = "HTML",
                    taskInstruction = "Read how README.md explains your HTML repository to visitors.",
                    expectedOutput = "READ",
                    hintsJson = "I-Git iyancwadi elondoloza umsebenzi wakho; i-GitHub yindawo eku-inthanethi yokugcina nokwabelana ngephrojekthi yakho."
                ),
                LessonStep(
                    id = "html_git_1_s2", lessonId = "html_git_1", stepNumber = 2,
                    title = "Step 2: Save Your First Snapshot (init, add, commit)",
                    content = "Follow these 3 commands in order:\n1) git init — turns your folder into a tracked Git project.\n2) git add index.html README.md — places your chosen files into the packing box.\n3) git commit -m \"...\" — seals the box with a clear label describing what you built!",
                    codeSnippet = "git init\ngit add index.html README.md\ngit commit -m \"Add HTML Spaza storefront\"",
                    language = "HTML",
                    taskInstruction = "Run git init, git add, and git commit in the simulator.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Qala ngo-git init, ufake amafayela ngo-git add, bese ulondoloza ngo-git commit."
                ),
                LessonStep(
                    id = "html_git_1_s3", lessonId = "html_git_1", stepNumber = 3,
                    title = "Step 3: Push Online & Launch on GitHub Pages",
                    content = "Now send your sealed save-point to GitHub! Run git branch -M main, connect your online repo with git remote add origin, and upload with git push -u origin main. On GitHub.com, open Settings → Pages → Source: main branch to get a free live website link!",
                    codeSnippet = "git branch -M main\ngit remote add origin https://github.com/your-name/spaza-website.git\ngit push -u origin main",
                    language = "HTML",
                    taskInstruction = "Run git push to publish your HTML project online.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Sebenzisa u-git push ukuze iphrojekthi yakho ibonakale ku-GitHub Pages mahhala."
                ),

                // 2. CSS GitHub Project
                LessonStep(
                    id = "css_git_1_s1", lessonId = "css_git_1", stepNumber = 1,
                    title = "Step 1: Organizing HTML & CSS Files for GitHub",
                    content = "When hosting a styled site on GitHub, always use relative file paths like href=\"css/style.css\" instead of private phone/laptop paths like C:\\Users\\... That way anyone opening your GitHub website sees your colors and Flexbox cards properly!",
                    codeSnippet = "<link rel=\"stylesheet\" href=\"css/style.css\">",
                    language = "CSS",
                    taskInstruction = "Review how relative CSS paths keep your GitHub website styled for everyone.",
                    expectedOutput = "READ",
                    hintsJson = "Sebenzisa indlela elula njengo-'css/style.css' ukuze imibala isebenze kuwo wonke amadivayisi."
                ),
                LessonStep(
                    id = "css_git_1_s2", lessonId = "css_git_1", stepNumber = 2,
                    title = "Step 2: Commit Your Stylesheet Changes",
                    content = "Whenever you improve your design, run git status to see modified files, stage them with git add css/style.css, and save a descriptive commit. Clear commit messages help teammates and future employers understand every design upgrade!",
                    codeSnippet = "git status\ngit add css/style.css\ngit commit -m \"Style responsive Spaza cards with Flexbox\"",
                    language = "CSS",
                    taskInstruction = "Stage css/style.css and create a clear commit message.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Hlola amafayela ngo-git status bese ulondoloza isitayela sakho ngo-git commit."
                ),
                LessonStep(
                    id = "css_git_1_s3", lessonId = "css_git_1", stepNumber = 3,
                    title = "Step 3: Push & Verify Mobile Layout on GitHub Pages",
                    content = "Push your updated CSS to GitHub with git push origin main. Within a minute, your GitHub Pages website refreshes automatically so you can test your mobile-first layout right on your smartphone!",
                    codeSnippet = "git add README.md css/style.css\ngit commit -m \"Add mobile media query and README preview\"\ngit push origin main",
                    language = "CSS",
                    taskInstruction = "Push your CSS portfolio updates to GitHub.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Thumela ushintsho ku-GitHub nge-git push ukuze uhlole isizindalwazi ocingweni."
                ),

                // 3. JavaScript GitHub Project
                LessonStep(
                    id = "js_git_1_s1", lessonId = "js_git_1", stepNumber = 1,
                    title = "Step 1: Why Use Git Branches for JavaScript Features",
                    content = "Imagine practicing a new cake recipe in a side pot before serving customers! A Git branch (like feature/cart-total) lets you build and test interactive JavaScript code safely without risking errors on your live main shop website.",
                    codeSnippet = "git checkout -b feature/cart-total",
                    language = "JavaScript",
                    taskInstruction = "Understand how feature branches protect your working main website.",
                    expectedOutput = "READ",
                    hintsJson = "I-branch ikuvumela ukuthi uhlole ikhodi entsha ye-JS ngokuphepha ngaphandle kokuphazamisa iwebhusayithi esebenzayo."
                ),
                LessonStep(
                    id = "js_git_1_s2", lessonId = "js_git_1", stepNumber = 2,
                    title = "Step 2: Build & Commit app.js on Your Branch",
                    content = "After testing your Rand cart calculator in app.js, create the feature branch, stage your JavaScript file, and commit it clearly so you have a clean checkpoint.",
                    codeSnippet = "git checkout -b feature/cart-total\ngit add app.js\ngit commit -m \"Add interactive Rand cart total calculator\"",
                    language = "JavaScript",
                    taskInstruction = "Create a feature branch and commit app.js.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Dala i-branch entsha ngo-git checkout -b bese ulondoloza i-app.js."
                ),
                LessonStep(
                    id = "js_git_1_s3", lessonId = "js_git_1", stepNumber = 3,
                    title = "Step 3: Merge Safely & Push Live to GitHub",
                    content = "Once your cart math works cleanly, switch back to main (git checkout main), combine your work (git merge feature/cart-total), and run git push origin main to share your interactive JS app!",
                    codeSnippet = "git checkout main\ngit merge feature/cart-total\ngit push origin main",
                    language = "JavaScript",
                    taskInstruction = "Merge your JS branch into main and push to GitHub.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Hlanganisa i-branch yakho ku-main nge-git merge bese wenza u-git push."
                ),

                // 4. Python GitHub Project
                LessonStep(
                    id = "python_git_1_s1", lessonId = "python_git_1", stepNumber = 1,
                    title = "Step 1: Clean Python Repo Blueprint",
                    content = "A great Python GitHub project includes: main.py (your code), requirements.txt (a list of packages someone needs to run your code), README.md (step-by-step run instructions), and .gitignore (telling Git to skip messy temporary __pycache__/ folders).",
                    codeSnippet = "# .gitignore for Python\n__pycache__/\n*.pyc\n.env",
                    language = "Python",
                    taskInstruction = "Learn why .gitignore keeps Python temporary cache files out of GitHub.",
                    expectedOutput = "READ",
                    hintsJson = "I-.gitignore ivimbela amafayela esikhashana afana ne-__pycache__/ ukuthi angaphazamisi i-GitHub."
                ),
                LessonStep(
                    id = "python_git_1_s2", lessonId = "python_git_1", stepNumber = 2,
                    title = "Step 2: Add Setup Instructions in README.md",
                    content = "Write a clear README.md showing beginners how to run your Python Spaza stock script. Documenting exact commands like `python main.py` makes your project easy for anyone to test!",
                    codeSnippet = "# Spaza Inventory Tracker\n## How to Run\n1. Install Python 3\n2. Run: python main.py\n\ngit add main.py README.md .gitignore",
                    language = "Python",
                    taskInstruction = "Stage main.py, README.md, and .gitignore.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Bhala izinyathelo ezicacile ku-README.md ukuze noma ubani akwazi ukusebenzisa uhlelo lwakho."
                ),
                LessonStep(
                    id = "python_git_1_s3", lessonId = "python_git_1", stepNumber = 3,
                    title = "Step 3: Commit & Push Your Python Tool",
                    content = "Seal your Python inventory tracker with a clear commit and push it to GitHub! Employers love seeing clean Python tools with documentation and .gitignore.",
                    codeSnippet = "git add main.py requirements.txt README.md .gitignore\ngit commit -m \"Publish Python Spaza stock tracker\"\ngit push -u origin main",
                    language = "Python",
                    taskInstruction = "Commit and push your Python project to GitHub.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Faka ikhodi yakho ku-GitHub nge-git commit ne-git push."
                ),

                // 5. Mobile Dev GitHub Project
                LessonStep(
                    id = "mobile_git_1_s1", lessonId = "mobile_git_1", stepNumber = 1,
                    title = "Step 1: What Belongs in an Android GitHub Repo",
                    content = "In Android Studio projects, push app/src/, build.gradle.kts, and README.md. NEVER push local.properties, build/, or *.keystore signing files — keep those listed in .gitignore so your app stays secure and builds cleanly on any computer!",
                    codeSnippet = "# Android .gitignore\n*.iml\n.gradle/\nlocal.properties\nbuild/\n*.keystore",
                    language = "Kotlin",
                    taskInstruction = "Inspect the Android .gitignore rules protecting builds and signing keys.",
                    expectedOutput = "READ",
                    hintsJson = "Ungalokothi ufake i-local.properties noma ama-keystore ku-GitHub; zigcine ku-.gitignore."
                ),
                LessonStep(
                    id = "mobile_git_1_s2", lessonId = "mobile_git_1", stepNumber = 2,
                    title = "Step 2: Commit Your Jetpack Compose Screens",
                    content = "Check git status first to confirm no secret keystore files are tracked, then stage your Kotlin Compose source folder and commit with a clear feature summary.",
                    codeSnippet = "git status\ngit add app/src/main/java/ README.md\ngit commit -m \"Add Jetpack Compose SpazaOrderScreen\"",
                    language = "Kotlin",
                    taskInstruction = "Stage your Android Kotlin files and commit them.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Sebenzisa u-git status ukuqinisekisa ukuphepha bese u-commit i-Compose UI yakho."
                ),
                LessonStep(
                    id = "mobile_git_1_s3", lessonId = "mobile_git_1", stepNumber = 3,
                    title = "Step 3: Add App Highlights & Push to GitHub",
                    content = "Add app feature notes and offline-first screenshots to README.md, then push your Android project to GitHub so mentors and recruiters can review your Kotlin skills!",
                    codeSnippet = "git add README.md app/build.gradle.kts\ngit commit -m \"Update Android README and offline guide\"\ngit push origin main",
                    language = "Kotlin",
                    taskInstruction = "Push your Android Compose repository to GitHub.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Thumela uhlelo lwakho lwe-Android ku-GitHub ukuze abaqeqeshi bakubone."
                ),

                // 6. Data & AI GitHub Project
                LessonStep(
                    id = "ai_git_1_s1", lessonId = "ai_git_1", stepNumber = 1,
                    title = "Step 1: Protect API Keys with .env and .env.example",
                    content = "Golden rule of AI projects: NEVER upload real API keys to GitHub! Keep your secret key inside a private .env file (listed in .gitignore), and push a safe template called .env.example showing teammates what variable name to create.",
                    codeSnippet = "# .env.example (SAFE to push to GitHub)\nGEMINI_API_KEY=your_api_key_here\n\n# .gitignore (HIDES real secrets)\n.env",
                    language = "AI",
                    taskInstruction = "Understand the difference between secret .env and public .env.example.",
                    expectedOutput = "READ",
                    hintsJson = "Ungalokothi ufake i-API key yangempela ku-GitHub! Sebenzisa i-.env.example efihla eyakho."
                ),
                LessonStep(
                    id = "ai_git_1_s2", lessonId = "ai_git_1", stepNumber = 2,
                    title = "Step 2: Stage Safe Prompts, Sample CSV & .gitignore",
                    content = "Verify with .gitignore that .env is hidden, then add your .env.example, reusable AI prompt templates, and sample CSV dataset so learners can run your AI project safely.",
                    codeSnippet = "git add .gitignore .env.example prompts/spaza_promo.txt data/sample_sales.csv\ngit commit -m \"Add safe Gemini prompt templates and sample data\"",
                    language = "AI",
                    taskInstruction = "Stage safe AI templates without real API keys and commit.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Faka ama-prompts nedatha eyisibonelo kuphela ngaphandle kokhiye abayimfihlo."
                ),
                LessonStep(
                    id = "ai_git_1_s3", lessonId = "ai_git_1", stepNumber = 3,
                    title = "Step 3: Push Your AI & Data Repo Safely",
                    content = "Run git push origin main to share your AI prompt engineering and Pandas analytics repository with clear data privacy practices!",
                    codeSnippet = "git add README.md\ngit commit -m \"Document safe AI setup steps\"\ngit push origin main",
                    language = "AI",
                    taskInstruction = "Push your documented AI repository to GitHub.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Thumela iphrojekthi yakho ye-AI ephephile ku-GitHub nge-git push."
                ),

                // 7. Design GitHub Project
                LessonStep(
                    id = "design_git_1_s1", lessonId = "design_git_1", stepNumber = 1,
                    title = "Step 1: Sharing UI Tokens & Design Guides on GitHub",
                    content = "Great designers and developers share UI systems on GitHub! Store your African color tokens (like Theme.kt or tokens.json), font sizes, and screen guidelines in a repository so developers use exact approved colors and 48dp touch sizes.",
                    codeSnippet = "# KodeMamas UI Kit\n- Primary Gold: #FBBF24\n- Deep Midnight: #0C0219\n- Min Touch Target: 48.dp",
                    language = "Design",
                    taskInstruction = "Learn how design tokens help designers and coders stay aligned on GitHub.",
                    expectedOutput = "READ",
                    hintsJson = "Abaklami nabo basebenzisa i-GitHub ukuze babelane ngemibala nemithetho ye-UI."
                ),
                LessonStep(
                    id = "design_git_1_s2", lessonId = "design_git_1", stepNumber = 2,
                    title = "Step 2: Branch & Commit an Accessibility Upgrade",
                    content = "Create a branch named fix/contrast-buttons, commit your improved high-contrast colors and multi-language button wrapping rules, and describe why the change helps users.",
                    codeSnippet = "git checkout -b fix/contrast-buttons\ngit add ui/theme/Theme.kt README.md\ngit commit -m \"Improve button contrast and 12-language wrapping\"",
                    language = "Design",
                    taskInstruction = "Create a design improvement branch and commit Theme.kt.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "Dala i-branch yekuklama bese ulondoloza ushintsho lwezinkinobho ezicacile."
                ),
                LessonStep(
                    id = "design_git_1_s3", lessonId = "design_git_1", stepNumber = 3,
                    title = "Step 3: Open a Pull Request (PR) for Team Review",
                    content = "Push your branch (`git push -u origin fix/contrast-buttons`) and click 'Compare & pull request' on GitHub! A Pull Request lets mentors and teammates review your UI screens and approve them before merging into main.",
                    codeSnippet = "git push -u origin fix/contrast-buttons\n# Next on GitHub.com: Click 'Compare & pull request' -> Request Review -> Merge!",
                    language = "Design",
                    taskInstruction = "Push your branch ready for a GitHub Pull Request.",
                    expectedOutput = "RUN_CODE",
                    hintsJson = "I-Pull Request ivumela iqembu ukuthi lihlole umsebenzi wakho ngaphambi kokwengeza ku-main."
                )
            )
            db.lessonStepDao().insertSteps(allSteps)

            // 4. Prepopulate Quiz Questions for all 12 lessons
            val allQuizzes = listOf(
                // HTML 1
                QuizQuestion(
                    "q_html_1_1", "html_1",
                    "What tag is used to write the largest headers or website titles in HTML?",
                    "Yiliphi ithegi elisetshenziselwa izihloko ezinkulu ku-HTML?",
                    "<p>", "<h1>", "<img>", "<body>", 1,
                    "<h1> is the largest heading tag. Lower headings use <h2> down to <h6>."
                ),
                QuizQuestion(
                    "q_html_1_2", "html_1",
                    "Which tag should you use to bundle individual list items (<li>) into an unnumbered list?",
                    "Yiliphi ithegi elakha uhlu olungena-nombolo lomkhiqizo?",
                    "<ul>", "<ol>", "<p>", "<a>", 0,
                    "<ul> stands for Unordered List, which creates bullet points around list items (<li>)."
                ),

                // HTML 2
                QuizQuestion(
                    "q_html_2_1", "html_2",
                    "Which tag wraps all interactive inputs and buttons when submitting customer orders?",
                    "Yiliphi ithegi eligoqa zonke izinto zokufaka i-oda?",
                    "<form>", "<div>", "<input>", "<table>", 0,
                    "<form> groups all order input fields together for submission."
                ),
                QuizQuestion(
                    "q_html_2_2", "html_2",
                    "Which input type should be used for customer telephone numbers?",
                    "Yiluphi uhlobo lwe-input olufanele izinombolo zocingo?",
                    "type=\"phone\"", "type=\"tel\"", "type=\"number\"", "type=\"digits\"", 1,
                    "<input type=\"tel\"> triggers numeric phone keypads on smartphones."
                ),

                // HTML 3
                QuizQuestion(
                    "q_html_3_1", "html_3",
                    "What attribute is required on <img> tags to describe images for accessibility?",
                    "Iyiphi i-attribute edingekayo ku-<img> ukuchaza isithombe kubantu abangaboni?",
                    "title", "alt", "desc", "src", 1,
                    "The 'alt' attribute gives screen readers descriptive text for visually impaired learners."
                ),
                QuizQuestion(
                    "q_html_3_2", "html_3",
                    "Which semantic tag should be used for the bottom section of a webpage?",
                    "Yiliphi ithegi elisemthethweni lengxenye engezansi yewebhusayithi?",
                    "<bottom>", "<footer>", "<end>", "<section>", 1,
                    "<footer> represents the footer/closing section of a web document."
                ),

                // CSS 2
                QuizQuestion(
                    "q_css_2_1", "css_2",
                    "Which property is used in CSS to declare text colors?",
                    "Iyiphi i-property eshintsha umbala wombhalo ku-CSS?",
                    "font-color", "background-color", "color", "text-paint", 2,
                    "The 'color' property regulates text color directly in Cascading Style Sheets."
                ),
                QuizQuestion(
                    "q_css_2_2", "css_2",
                    "How do you change the background color of an entire webpage?",
                    "Ushintsha kanjani umbala we-background yewebhusayithi yonke?",
                    "body { background-color: #121212; }", "body { color: black; }", "all { bg: dark; }", "screen { fill: black; }", 0,
                    "Targeting the 'body' selector with 'background-color' sets the canvas color."
                ),

                // CSS 3
                QuizQuestion(
                    "q_css_3_1", "css_3",
                    "Which CSS declaration turns a container into a flexible horizontal layout?",
                    "Yisiphi isimemezelo se-CSS esenza izinto zihambisane ngomugqa?",
                    "display: flex;", "display: block;", "display: inline;", "float: left;", 0,
                    "'display: flex;' activates Flexbox formatting on any element container."
                ),
                QuizQuestion(
                    "q_css_3_2", "css_3",
                    "Which property spaces items evenly with equal margins across a flex row?",
                    "Iyiphi i-property ehlukanisa izinto ngokulinganayo?",
                    "align-items: center;", "justify-content: space-between;", "margin: auto;", "gap: 0;", 1,
                    "'justify-content: space-between;' spaces children across the main horizontal axis."
                ),

                // CSS 4
                QuizQuestion(
                    "q_css_4_1", "css_4",
                    "Which CSS rule allows styles to change conditionally based on smartphone screen size?",
                    "Yimuphi umthetho we-CSS olungiselela amakhodi ezingcingo ezincane?",
                    "@import", "@media", "@screen", "@device", 1,
                    "@media queries allow responsive styles tailored to specific screen resolutions."
                ),
                QuizQuestion(
                    "q_css_4_2", "css_4",
                    "What is the recommended minimum touch target height for mobile action buttons?",
                    "Yiliphi izinga elincane elinconywayo lokucofa ngenkinobho efonini?",
                    "20px", "48px", "100px", "12px", 1,
                    "Material Design standards require a minimum touch target size of 48px."
                ),

                // JS 3
                QuizQuestion(
                    "q_js_3_1", "js_3",
                    "How do we declare constant variables in modern JavaScript?",
                    "Sizimisa kanjani izinto ezingashintshi (constants) ku-JS?",
                    "var", "let", "const", "def", 2,
                    "'const' is used for modern block-scoped, non-reassignable constant variables."
                ),
                QuizQuestion(
                    "q_js_3_2", "js_3",
                    "What operator calculates the product of item price and quantity in JavaScript?",
                    "Yiluphi uphawu olubala inani lokuthenga ngokuphindaphinda?",
                    "+", "*", "%", "/", 1,
                    "The asterisk '*' is the multiplication operator in JavaScript."
                ),

                // JS 4
                QuizQuestion(
                    "q_js_4_1", "js_4",
                    "Which method attaches an interaction listener when a customer clicks a button?",
                    "Iyiphi i-method elalela ukucofwa kwenkinobho ku-JS?",
                    "addEventListener()", "onClickEvent()", "listen()", "watchClick()", 0,
                    "'addEventListener(\"click\", callback)' handles user clicks and taps."
                ),
                QuizQuestion(
                    "q_js_4_2", "js_4",
                    "Which property changes the visible text inside an HTML element?",
                    "Iyiphi i-property ebuyekeza umbhalo obonakalayo ku-HTML?",
                    "textContent", "innerHTML", "value", "text()", 0,
                    "'textContent' safely updates the text inside a selected DOM node."
                ),

                // JS 5
                QuizQuestion(
                    "q_js_5_1", "js_5",
                    "Which keyword pauses execution inside an async function until data returns?",
                    "Yiliphi igama elilindisa umsebenzi we-async kuze kubuye idatha?",
                    "wait", "await", "pause", "defer", 1,
                    "'await' pauses the execution of an async function until a Promise settles."
                ),
                QuizQuestion(
                    "q_js_5_2", "js_5",
                    "What data interchange format is most commonly used by modern web APIs?",
                    "Yiyiphi ifomethi ejwayelekile yokudlulisa idatha eku-inthanethi?",
                    "XML", "JSON", "CSV", "TXT", 1,
                    "JSON (JavaScript Object Notation) is the universal format for web APIs."
                ),

                // Python 4
                QuizQuestion(
                    "q_python_4_1", "python_4",
                    "What is the correct indentation requirement for 'if' statements in Python code?",
                    "Uhlelo lwe-Python lusebenzisa ini ukuze luhlukanise izinkomba (if block)?",
                    "Curly braces {}", "Semi-colons ;", "Tabs or 4 Spaces", "Parentheses ()", 2,
                    "Python uses whitespace/tabs indentation instead of curly braces to establish code blocks."
                ),
                QuizQuestion(
                    "q_python_4_2", "python_4",
                    "Which built-in Python function displays text output to the screen or console?",
                    "Iyiphi i-function ye-Python ebonisa umbhalo esikrinini?",
                    "echo()", "display()", "print()", "show()", 2,
                    "'print()' outputs values directly to the console in Python."
                ),

                // Python 5
                QuizQuestion(
                    "q_python_5_1", "python_5",
                    "Which data structure stores items as key-value pairs in Python?",
                    "Iyiphi i-data structure egcina izinto ngamapheya (key-value)?",
                    "List", "Tuple", "Dictionary", "Set", 2,
                    "Dictionaries (dict) store data in key: value associations."
                ),
                QuizQuestion(
                    "q_python_5_2", "python_5",
                    "Which method iterates over both keys and values in a Python dictionary?",
                    "Iyiphi i-method ehlola kokubili amagama namanani esichazamazwini?",
                    ".keys()", ".values()", ".items()", ".all()", 2,
                    "The '.items()' method yields tuples of (key, value) pairs during loops."
                ),

                // Python 6
                QuizQuestion(
                    "q_python_6_1", "python_6",
                    "Which keyword is used to define a new function in Python?",
                    "Yiliphi igama elisetshenziselwa ukudala i-function entsha ku-Python?",
                    "function", "def", "func", "define", 1,
                    "'def' is the Python keyword for defining functions."
                ),
                QuizQuestion(
                    "q_python_6_2", "python_6",
                    "Which keyword sends a calculated result back to the caller of a function?",
                    "Yiliphi igama elibuyisela umphumela womsebenzi ku-Python?",
                    "send", "return", "output", "give", 1,
                    "'return' sends the output value back to the caller."
                ),

                // Mobile Dev 1
                QuizQuestion(
                    "q_mobile_1_1", "mobile_1",
                    "What is Jetpack Compose in Android development?",
                    "Kuyini i-Jetpack Compose ku-Android?",
                    "An XML layout parser", "A modern declarative UI toolkit in Kotlin", "A local SQLite database", "A background network service", 1,
                    "Jetpack Compose is Google's modern declarative UI toolkit for Android."
                ),
                QuizQuestion(
                    "q_mobile_1_2", "mobile_1",
                    "What is the recommended minimum touch target size according to Material Design 3 accessibility?",
                    "Liyini inani elincane elinconywayo lokucofa inkinobho?",
                    "24dp", "32dp", "48dp", "64dp", 2,
                    "Material 3 accessibility guidelines require touch targets to be at least 48x48dp."
                ),

                // Mobile Dev 2
                QuizQuestion(
                    "q_mobile_2_1", "mobile_2",
                    "Which Compose API is used to retain mutable state across recompositions?",
                    "Iyiphi i-API ye-Compose egcina i-state uma isikrini sizibuyekeza?",
                    "remember { mutableStateOf() }", "val state = staticState()", "useState()", "observeAsState()", 0,
                    "'remember { mutableStateOf(initialValue) }' preserves reactive state across Compose recompositions."
                ),
                QuizQuestion(
                    "q_mobile_2_2", "mobile_2",
                    "Why is 'LazyColumn' preferred over a standard 'Column' for large lists on mobile devices?",
                    "Kungani i-LazyColumn ingcono kune-Column ejwayelekile ezinhlwini ezinde?",
                    "It only renders visible items to conserve memory and RAM", "It forces the screen to rotate", "It only works with images", "It runs synchronously on the main thread", 0,
                    "LazyColumn renders only the items visible in the viewport, saving critical RAM on entry-level Android devices."
                ),

                // Mobile Dev 3
                QuizQuestion(
                    "q_mobile_3_1", "mobile_3",
                    "Which Jetpack library provides an abstraction layer over SQLite for local database persistence?",
                    "Iyiphi ilabhulali ye-Jetpack esetshenziselwa ukugcina idatha ku-SQLite?",
                    "Room", "Retrofit", "Glide", "WorkManager", 0,
                    "Room provides compile-time SQLite query verification and object mapping in modern Android."
                ),
                QuizQuestion(
                    "q_mobile_3_2", "mobile_3",
                    "What is a primary benefit of offline-first mobile architecture?",
                    "Yini inzuzo enkulu yokusebenzisa i-offline-first architecture?",
                    "The app works seamlessly during network outages and loadshedding", "It requires 5G connectivity", "It deletes old databases automatically", "It prevents users from taking screenshots", 0,
                    "Offline-first apps store data locally first, ensuring full usability even when network signals or electricity are unavailable."
                ),

                // Data & AI 1
                QuizQuestion(
                    "q_ai_1_1", "ai_1",
                    "What is Prompt Engineering in modern AI development?",
                    "Kuyini i-Prompt Engineering ekuthuthukisweni kwe-AI?",
                    "Writing hardware machine code", "Designing and refining text inputs to guide AI models effectively", "Training deep neural networks from scratch", "Installing GPU drivers", 1,
                    "Prompt engineering is the craft of structuring natural language instructions to steer AI models to desired outputs."
                ),
                QuizQuestion(
                    "q_ai_1_2", "ai_1",
                    "Which technique helps an LLM produce domain-accurate responses?",
                    "Iyiphi indlela esiza i-LLM ukuthi ikhiphe izimpendulo ezinembile?",
                    "Providing clear persona, context, and output format examples", "Using only one single word", "Writing prompt in ALL CAPS", "Deleting system instructions", 0,
                    "Giving the AI a clear role, domain context, and few-shot formatting examples yields the most accurate responses."
                ),

                // Data & AI 2
                QuizQuestion(
                    "q_ai_2_1", "ai_2",
                    "Which Python library is the industry standard for tabular data manipulation and analysis?",
                    "Iyiphi ilabhulali ye-Python ejwayelekile yokuhlaziya idatha yamatafula?",
                    "Pandas", "PyGame", "Flask", "Tkinter", 0,
                    "Pandas is the leading Python data manipulation library offering DataFrame and Series structures."
                ),
                QuizQuestion(
                    "q_ai_2_2", "ai_2",
                    "Which method in Pandas provides summary statistics like count, mean, min, and max?",
                    "Iyiphi i-method ku-Pandas ekhipha izibalo ezibalulekile njenge-mean ne-min?",
                    ".describe()", ".summarize()", ".stats()", ".calculate()", 0,
                    "The '.describe()' method returns key summary statistics for numerical columns in a DataFrame."
                ),

                // Data & AI 3
                QuizQuestion(
                    "q_ai_3_1", "ai_3",
                    "What is AI Grounding?",
                    "Kuyini ukuxhuma i-AI emithonjeni yangempela (Grounding)?",
                    "Connecting an AI model to external verifiable data sources like Google Search", "Connecting a device to an electrical earth ground", "Shutting down the AI model during night hours", "Deleting previous user chat logs", 0,
                    "AI Grounding anchors model responses in verifiable external data, reducing hallucinations and citing current facts."
                ),
                QuizQuestion(
                    "q_ai_3_2", "ai_3",
                    "How does grounding improve user trust in AI responses?",
                    "Kusiza kanjani ukuxhuma i-AI ekutheni abasebenzisi bayethembe?",
                    "By citing real-time verifiable sources and facts", "By making responses longer", "By generating random numbers", "By refusing to answer", 0,
                    "Providing verifiable sources and search citations lets users verify facts and trust business insights."
                ),

                // Design 1
                QuizQuestion(
                    "q_design_1_1", "design_1",
                    "Why is high color contrast critical for mobile applications in township communities?",
                    "Kungani ukuhlukana kwemibala okucacile kubalulekile ezinhlelweni zeselula?",
                    "It allows screens to remain readable outdoors in bright South African sunlight", "It makes the battery last 10 times longer", "It increases download speed", "It is only useful in dark rooms", 0,
                    "High contrast ensures high legibility under strong outdoor lighting and aids users with visual impairments."
                ),
                QuizQuestion(
                    "q_design_1_2", "design_1",
                    "What is visual hierarchy in UI design?",
                    "Kuyini ukuhleleka kokubonakalayo (visual hierarchy)?",
                    "Arranging elements to show their order of importance and guide the user's attention", "Sorting files in alphabetical order", "Adding as many bright colors as possible", "Making all text the exact same font size", 0,
                    "Visual hierarchy uses size, weight, color, and spacing to intuitively signal importance."
                ),

                // Design 2
                QuizQuestion(
                    "q_design_2_1", "design_2",
                    "What is the industry-standard spacing grid interval used by Material Design 3 and Figma?",
                    "Iyiphi igridi yesikhala ejwayelekile ku-Material Design ne-Figma?",
                    "8dp grid", "3dp grid", "11dp grid", "17dp grid", 0,
                    "The 8dp grid creates consistent visual rhythm and aligns with standard screen pixel densities."
                ),
                QuizQuestion(
                    "q_design_2_2", "design_2",
                    "When translating a vertical card mockup from Figma to Compose, which layout container should you use?",
                    "Uma uguqula ikhadi elimi mpo lisuka ku-Figma liya ku-Compose, usebenzisa ini?",
                    "Column", "Row", "LazyRow", "Spacer", 0,
                    "Column arranges items vertically, one after the other."
                ),

                // Design 3
                QuizQuestion(
                    "q_design_3_1", "design_3",
                    "Why must mobile UI containers avoid fixed widths when supporting multiple languages?",
                    "Kungani izakhiwo zokubamba umbhalo kungafanele zibe nobukhulu obungashintshi?",
                    "Translated phrases in languages like isiZulu or Sepedi may be longer than English and need room to wrap", "Because phones don't support width", "Fixed widths make the internet slower", "Languages always have the exact same number of letters", 0,
                    "Different languages vary significantly in phrase length; flexible containers prevent ugly text clipping."
                ),
                QuizQuestion(
                    "q_design_3_2", "design_3",
                    "What is the best practice for making navigation buttons clear to first-time tech learners?",
                    "Iyiphi indlela engcono yokwenza izinkinobho zokuhamba zicace kubafundi abasha?",
                    "Pair recognizable icons with localized descriptive text", "Use complex technical jargon", "Remove all text and use only abstract symbols", "Hide buttons inside deep nested menus", 0,
                    "Combining clear visual icons with descriptive localized labels provides the best accessibility and comprehension."
                ),

                // ---------------- GITHUB PROJECT QUIZZES (14 QUESTIONS) ----------------
                QuizQuestion(
                    "q_html_git_1_1", "html_git_1",
                    "What is the main purpose of a README.md file inside a GitHub project?",
                    "Uyini umsebenzi oyinhloko wefayela le-README.md kuphrojekthi ye-GitHub?",
                    "It deletes old code", "It explains what the project does and how to run or view it", "It stores secret bank passwords", "It compiles HTML into Python", 1,
                    "README.md acts like the welcome page of your repository, clearly explaining your project to visitors and employers."
                ),
                QuizQuestion(
                    "q_html_git_1_2", "html_git_1",
                    "Which command saves your staged files as a labeled snapshot before pushing to GitHub?",
                    "Yimuphi umyalo olondoloza amafayela akho ngesihloko esicacile ngaphambi kwe-git push?",
                    "git commit -m \"message\"", "git delete", "git rename", "git browser", 0,
                    "'git commit -m \"...\"' seals your staged changes as a permanent checkpoint with a clear description."
                ),
                QuizQuestion(
                    "q_css_git_1_1", "css_git_1",
                    "Why should an HTML file link to a relative CSS path like 'css/style.css' on GitHub?",
                    "Kungani kufanele usebenzise indlela elula njengo-'css/style.css' ku-GitHub?",
                    "So styles load on any computer and live GitHub Pages site", "To hide the website colors", "Because GitHub only reads C:\\Users paths", "To make CSS files heavier", 0,
                    "Relative paths work reliably everywhere, whereas local computer folder paths break once uploaded online."
                ),
                QuizQuestion(
                    "q_css_git_1_2", "css_git_1",
                    "Which command uploads your committed CSS updates from your device to GitHub?",
                    "Yimuphi umyalo othumela ushintsho lwe-CSS kusuka ocingweni noma ekhompyutheni kuya ku-GitHub?",
                    "git push", "git pause", "git paint", "git download", 0,
                    "'git push' sends your committed snapshots from your local branch to the remote GitHub repository."
                ),
                QuizQuestion(
                    "q_js_git_1_1", "js_git_1",
                    "Why do developers create a feature branch (e.g., feature/cart-total) before editing JavaScript?",
                    "Kungani abathuthukisi bedala i-branch entsha ngaphambi kokuhlela i-JavaScript?",
                    "To safely test new features without breaking the live 'main' website", "To erase all HTML tags", "To slow down the browser", "Because JavaScript cannot run on main", 0,
                    "Feature branches isolate work-in-progress experiments so the main branch stays stable and reliable."
                ),
                QuizQuestion(
                    "q_js_git_1_2", "js_git_1",
                    "Which Git command combines a tested feature branch back into main?",
                    "Yimuphi umyalo ohlanganisa i-branch esihlolwe kahle ibuyele ku-main?",
                    "git merge", "git split", "git erase", "git lock", 0,
                    "'git merge' brings verified changes from your feature branch cleanly into the main branch."
                ),
                QuizQuestion(
                    "q_python_git_1_1", "python_git_1",
                    "What does requirements.txt do in a Python GitHub repository?",
                    "Wenzani u-requirements.txt kuphrojekthi ye-Python ku-GitHub?",
                    "It lists the external Python packages needed to run the project", "It stores customer phone numbers", "It replaces Python syntax", "It deletes .py files", 0,
                    "Listing packages in requirements.txt lets anyone install everything needed with one command: pip install -r requirements.txt."
                ),
                QuizQuestion(
                    "q_python_git_1_2", "python_git_1",
                    "Which file keeps temporary '__pycache__/' folders out of your GitHub repository?",
                    "Yiliphi ifayela elivimbela amafolda wesikhashana afana ne-__pycache__/ ku-GitHub?",
                    ".gitignore", "README.md", "main.py", "styles.css", 0,
                    ".gitignore tells Git which temporary or sensitive files to skip when staging and committing."
                ),
                QuizQuestion(
                    "q_mobile_git_1_1", "mobile_git_1",
                    "Which files MUST stay in .gitignore and NEVER be pushed in an Android GitHub repo?",
                    "Yimaphi amafayela OKUNGAFANELE alokothe afakwe ku-GitHub ye-Android?",
                    "*.keystore signing keys and local.properties", "README.md and Kotlin UI screens", "Colors and icons", "Strings.xml", 0,
                    "Keystore files and local.properties contain private signing credentials and machine-specific paths that must stay private."
                ),
                QuizQuestion(
                    "q_mobile_git_1_2", "mobile_git_1",
                    "What command helps you check which Android files are modified or untracked before committing?",
                    "Yimuphi umyalo okusiza ubone ukuthi yimaphi amafayela e-Android ashintshile ngaphambi kwe-commit?",
                    "git status", "git apk", "git wipe", "git play", 0,
                    "Running 'git status' shows exact changed and untracked files so you never accidentally commit secrets."
                ),
                QuizQuestion(
                    "q_ai_git_1_1", "ai_git_1",
                    "Why do AI repositories share '.env.example' instead of pushing the real '.env' file?",
                    "Kungani izinhlelo ze-AI zabelana nge-'.env.example' esikhundleni se-'.env' yangempela?",
                    "To show required key names safely without exposing private API keys online", "Because .env files cannot hold text", "To break the Gemini model", "To increase mobile data usage", 0,
                    "Real API keys in .env must stay private; .env.example safely documents the expected variable names."
                ),
                QuizQuestion(
                    "q_ai_git_1_2", "ai_git_1",
                    "How should you handle sensitive customer data or secret keys in a public Data & AI GitHub repo?",
                    "Kufanele uziphathe kanjani izihluthulelo ze-API kanye nedatha eyimfihlo ku-GitHub?",
                    "Exclude real secrets with .gitignore and share only anonymized sample data", "Paste secret keys into README.md", "Email keys inside HTML tags", "Push .env directly to main", 0,
                    "Protecting secrets via .gitignore and using anonymized sample CSVs keeps users and keys safe."
                ),
                QuizQuestion(
                    "q_design_git_1_1", "design_git_1",
                    "What is a Pull Request (PR) on GitHub?",
                    "Kuyini i-Pull Request (PR) ku-GitHub?",
                    "A polite request asking teammates or mentors to review your branch changes before merging", "A command that erases design tokens", "A type of smartphone battery", "An automatic billing invoice", 0,
                    "A Pull Request opens a conversation where teammates can review, comment on, and approve your changes before merging."
                ),
                QuizQuestion(
                    "q_design_git_1_2", "design_git_1",
                    "Why are design tokens (colors, spacing, touch sizes) valuable inside a shared GitHub repo?",
                    "Kungani ama-design tokens afana nemibala nezikhala ebalulekile ku-GitHub?",
                    "They keep designers and engineers aligned on accessible colors and 48dp touch targets", "They remove all fonts from Android", "They prevent README files from opening", "They disable offline mode", 0,
                    "Shared tokens ensure every UI screen stays consistent, readable, and accessible across updates."
                )
            )
            db.quizDao().insertQuizQuestions(allQuizzes)
        }

        // 4b. Additively seed productive real-world lessons (never overwrites existing progress)
        ProductiveLessonsData.seedProductiveLessonsIfNeeded(db)

        // 5. Prepopulate Coding Challenges
        val defaultChallenges = listOf(
            CodingChallenge(
                "chall_1", "Township Bakery Order System",
                "A local community bakery charges R8 per muffin. Calculate total price for 12 muffins in JS.",
                "Create a variable 'pricePerMuffin' equal to 8, and 'quantity' equal to 12. Log the total R-value (quantity * pricePerMuffin) using console.log().",
                "const pricePerMuffin = 8;\nconst quantity = 12;\nconsole.log(pricePerMuffin * quantity);",
                "96", false, "Beginner"
            ),
            CodingChallenge(
                "chall_2", "Spaza Shop Discount Checker",
                "Write a Python script that prints 'Discount Approved!' if spending is over R150.",
                "Create a variable 'spending = 180'. Print 'Discount Approved!' if spending is greater than 150.",
                "spending = 180\nif spending > 150:\n    print(\"Discount Approved!\")",
                "Discount Approved!", false, "Easy"
            )
        )
        db.challengeDao().insertChallenges(defaultChallenges)

        // 6. Prepopulate Discussion Posts
        val defaultPosts = listOf(
            DiscussionPost(
                "post_welcome", "Nokwazi Nobuhle Xaba", "Solo Founder & Mentor",
                "Sanibonani and welcome to the KodeMamas Community Circle! I founded this platform in Bloemfontein to empower women and youth through offline-first digital literacy and practical coding. Feel free to ask questions, share your code progress, and connect!",
                System.currentTimeMillis() - 3600000 * 2, 42, 10, "en"
            )
        )
        for (post in defaultPosts) {
            db.discussionDao().insertPost(post)
        }

        // 7. Add primary greeting messages of mentor helper
        db.chatDao().insertMessage(
            MentorChat(
                isAi = true,
                isUser = false,
                messageText = """Key professionals who use it include:
1. **Business & Systems Analysts:**
They examine it to see if the idea is realistic (feasibility analysis) and start planning requirements.
2. **IT Steering Committee & Project Managers:** Decision-makers who review it to say, *"Yes, let's fund and build this!"* or *"Not right now."*
3. **Developers & Designers:** They reference it to understand the big-picture purpose before building.

Think like a tech leader: If you were creating a system request to solve a challenge in your own community, what problem would you address at your local spaza shop, clinic, or school?"""
            )
        )
        db.chatDao().insertMessage(
            MentorChat(
                isAi = false,
                isUser = false,
                messageText = "Sanibonani and welcome to KodeMamas! I am Nokwazi Nobuhle Xaba, solo founder and lead tech mentor from Bloemfontein. Whether you need your CV reviewed, guidance on IT and Computer Science studies, or help solving coding bugs, I am here to support you. Leave a message here anytime!"
            )
        )
    }
}
