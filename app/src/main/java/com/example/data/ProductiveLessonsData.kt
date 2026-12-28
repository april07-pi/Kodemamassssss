package com.example.data

/**
 * Additional real-world, productivity-focused lessons designed to help learners
 * save time, manage money, build portfolios, stay safe online, and automate
 * daily work using code and AI tools.
 *
 * Inserted additively via [seedProductiveLessonsIfNeeded] so existing learners'
 * completed and unlocked lesson progress is never overwritten.
 */
object ProductiveLessonsData {

    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "prod_budget_1",
            title = "Monthly Budget & Stokvel Tracker",
            description = "Track Income, Expenses & Group Savings in Python",
            category = "Python",
            difficulty = "Beginner",
            durationMinutes = 18,
            isUnlocked = true,
            isDownloaded = true,
            orderIndex = 29
        ),
        Lesson(
            id = "prod_invoice_1",
            title = "Digital Invoice & Receipt Maker",
            description = "Create Printable Client Receipts with HTML",
            category = "HTML",
            difficulty = "Beginner",
            durationMinutes = 16,
            isUnlocked = true,
            isDownloaded = true,
            orderIndex = 30
        ),
        Lesson(
            id = "prod_excel_1",
            title = "Spreadsheets & CSV Profit Analysis",
            description = "Find Best-Selling Items & Profit Margins",
            category = "Data & AI",
            difficulty = "Beginner",
            durationMinutes = 20,
            isUnlocked = true,
            isDownloaded = true,
            orderIndex = 31
        ),
        Lesson(
            id = "prod_cv_1",
            title = "Tech CV & Online Portfolio Builder",
            description = "Design an ATS-Friendly CV & Project Card",
            category = "Design",
            difficulty = "Beginner",
            durationMinutes = 18,
            isUnlocked = true,
            isDownloaded = true,
            orderIndex = 32
        ),
        Lesson(
            id = "prod_whatsapp_1",
            title = "WhatsApp Order Message Builder",
            description = "Format Instant Customer Order Summaries in JS",
            category = "JavaScript",
            difficulty = "Beginner",
            durationMinutes = 20,
            isUnlocked = true,
            isDownloaded = true,
            orderIndex = 33
        ),
        Lesson(
            id = "prod_security_1",
            title = "Digital Safety, Passwords & Scam Checks",
            description = "Strong Passphrases, 2FA & Phishing Protection",
            category = "Mobile Dev",
            difficulty = "Beginner",
            durationMinutes = 15,
            isUnlocked = true,
            isDownloaded = true,
            orderIndex = 34
        ),
        Lesson(
            id = "prod_tasks_1",
            title = "Daily Task & Habit Checklist App",
            description = "Build a Goal Tracker with Completion Counts",
            category = "JavaScript",
            difficulty = "Beginner",
            durationMinutes = 20,
            isUnlocked = true,
            isDownloaded = true,
            orderIndex = 35
        ),
        Lesson(
            id = "prod_ai_prod_1",
            title = "AI Productivity Prompts for Work & Study",
            description = "Draft Emails, Study Notes & Plans Faster",
            category = "Data & AI",
            difficulty = "Beginner",
            durationMinutes = 16,
            isUnlocked = true,
            isDownloaded = true,
            orderIndex = 36
        )
    )

    val steps: List<LessonStep> = listOf(
        // 1. Monthly Budget & Stokvel Tracker
        LessonStep(
            id = "prod_budget_1_s1", lessonId = "prod_budget_1", stepNumber = 1,
            title = "Plan Income & Fixed Expenses",
            content = "Start every month by listing your total income and essential expenses (rent, groceries, transport, electricity). Storing these in clear Python variables makes your budget reusable every month.",
            codeSnippet = "income = 5200\nrent = 1800\ngroceries = 1400\ntransport = 600\nprint('Total expenses: R', rent + groceries + transport)",
            language = "Python",
            taskInstruction = "Tap Run to calculate total monthly expenses.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Qala ngokubhala iholo nezindleko ezibalulekile zenyanga ku-Python."
        ),
        LessonStep(
            id = "prod_budget_1_s2", lessonId = "prod_budget_1", stepNumber = 2,
            title = "Calculate Savings & Stokvel Share",
            content = "Subtract your expenses from your income to find your remaining balance, then split a steady contribution into your emergency savings and stokvel fund.",
            codeSnippet = "income = 5200\nexpenses = 3800\nsavings = income - expenses\nstokvel = 500\nprint('After stokvel: R', savings - stokvel)",
            language = "Python",
            taskInstruction = "Run the script to see how much remains after stokvel savings.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Susa izindleko eholweni ukuze ubone imali esalayo ne-stokvel."
        ),
        LessonStep(
            id = "prod_budget_1_s3", lessonId = "prod_budget_1", stepNumber = 3,
            title = "Project Yearly Stokvel Payout",
            content = "Multiply your monthly contribution by 12 months (plus the number of group members) to predict a fair year-end payout for everyone.",
            codeSnippet = "monthly = 500\nmembers = 6\npayout = monthly * 12\nprint('Per member yearly: R', payout)",
            language = "Python",
            taskInstruction = "Run the code to calculate the annual stokvel payout.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Phindaphinda umnikelo wenyanga ngo-12 ukuze ubone isamba sonyaka."
        ),

        // 2. Digital Invoice & Receipt Maker
        LessonStep(
            id = "prod_invoice_1_s1", lessonId = "prod_invoice_1", stepNumber = 1,
            title = "Create the Invoice Header",
            content = "A professional invoice builds instant trust with clients. Start with your business name, date, and invoice number inside clean HTML headings.",
            codeSnippet = "<h1>Mam's Catering</h1>\n<p>Invoice #0042 • 20 Dec 2026</p>",
            language = "HTML",
            taskInstruction = "Preview your invoice heading in the simulator.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Qala nge-<h1> yegama lebhizinisi lakho nenombolo ye-invoyisi."
        ),
        LessonStep(
            id = "prod_invoice_1_s2", lessonId = "prod_invoice_1", stepNumber = 2,
            title = "List Items in a Clean Table",
            content = "Use an HTML <table> with headers for Item, Quantity, and Price so customers see exactly what they are paying for.",
            codeSnippet = "<table border=\"1\">\n  <tr><th>Item</th><th>Qty</th><th>Total</th></tr>\n  <tr><td>Scones</td><td>12</td><td>R144</td></tr>\n</table>",
            language = "HTML",
            taskInstruction = "Add a row to the invoice table and run.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Sebenzisa i-<table> ukuze izinto namanani kuhlelwe ngokucacile."
        ),
        LessonStep(
            id = "prod_invoice_1_s3", lessonId = "prod_invoice_1", stepNumber = 3,
            title = "Add Payment & Thank-You Footer",
            content = "Finish every receipt with clear payment details, contact info, and a warm thank-you note so customers order again.",
            codeSnippet = "<h2>Total Due: R144.00</h2>\n<p>Thank you for supporting local business!</p>",
            language = "HTML",
            taskInstruction = "Preview the complete invoice footer.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Vala irisithi ngesamba esiphelele nomyalezo wokubonga."
        ),

        // 3. Spreadsheets & CSV Profit Analysis
        LessonStep(
            id = "prod_excel_1_s1", lessonId = "prod_excel_1", stepNumber = 1,
            title = "Understand CSV Sales Rows",
            content = "CSV (Comma-Separated Values) files work in Excel, Google Sheets, and Python. Each row represents one product with its cost price, selling price, and units sold.",
            codeSnippet = "product,cost,price,sold\nBread,12,18,40\nMilk,16,24,25\nEggs,20,30,15",
            language = "Python",
            taskInstruction = "Read how each column tracks product profit.",
            expectedOutput = "READ",
            hintsJson = "Ifayela le-CSV ligcina idatha yametheyibula efana ne-Excel."
        ),
        LessonStep(
            id = "prod_excel_1_s2", lessonId = "prod_excel_1", stepNumber = 2,
            title = "Calculate Unit Profit Margin",
            content = "Revenue is not profit! Subtract the cost price from the selling price, then multiply by quantity sold to measure real take-home profit.",
            codeSnippet = "bread_profit = (18 - 12) * 40\nmilk_profit = (24 - 16) * 25\nprint('Total profit: R', bread_profit + milk_profit)",
            language = "Python",
            taskInstruction = "Run to calculate real profit from bread and milk.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Inzuzo = (inani lokuthengisa - izindleko) × ubuningi."
        ),
        LessonStep(
            id = "prod_excel_1_s3", lessonId = "prod_excel_1", stepNumber = 3,
            title = "Spot Your Best-Selling Item",
            content = "Comparing profits helps you restock items that earn the most money instead of guessing.",
            codeSnippet = "profits = {'Bread': 240, 'Milk': 200, 'Eggs': 150}\nbest = max(profits, key=profits.get)\nprint('Top earner:', best)",
            language = "Python",
            taskInstruction = "Run to find the highest-earning product.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Umsebenzi we-max() uthola umkhiqizo onenzuzo enkulu."
        ),

        // 4. Tech CV & Online Portfolio Builder
        LessonStep(
            id = "prod_cv_1_s1", lessonId = "prod_cv_1", stepNumber = 1,
            title = "Lead with a Clear Headline & Skills",
            content = "Recruiters scan CVs in under 10 seconds. Put your name, target role, city, and core skills clearly at the top using clean sections.",
            codeSnippet = "<h1>Nokwazi Learner</h1>\n<p>Junior Web Developer • Bloemfontein</p>\n<p>Skills: HTML, CSS, JavaScript, Python, GitHub</p>",
            language = "HTML",
            taskInstruction = "Preview your CV header card.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Faka igama lakho, indima oyifunayo, namakhono akho phezulu ku-CV."
        ),
        LessonStep(
            id = "prod_cv_1_s2", lessonId = "prod_cv_1", stepNumber = 2,
            title = "Show Real Results with Action Verbs",
            content = "Replace vague phrases like 'Helped with website' with measurable impact such as 'Built a mobile-friendly Spaza catalog with 12 products and published it on GitHub'.",
            codeSnippet = "<ul>\n  <li>Built offline-ready HTML catalog for local business.</li>\n  <li>Published 3 documented projects on GitHub.</li>\n</ul>",
            language = "HTML",
            taskInstruction = "Update one bullet with your own real achievement.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Sebenzisa izenzo ezicacile nezinombolo ezibonisa umsebenzi wakho."
        ),
        LessonStep(
            id = "prod_cv_1_s3", lessonId = "prod_cv_1", stepNumber = 3,
            title = "Keep Layout ATS-Friendly",
            content = "Applicant Tracking Systems prefer single-column layouts, readable headings, and standard text instead of heavy graphics or hidden tables.",
            codeSnippet = "ATS Checklist:\n[x] Clear section headings\n[x] Standard readable text\n[x] Working GitHub & contact links",
            language = "Design",
            taskInstruction = "Review the ATS checklist before saving your CV.",
            expectedOutput = "READ",
            hintsJson = "Gcina i-CV ilula futhi ifundeka kalula kuma-system okuqasha."
        ),

        // 5. WhatsApp Order Message Builder
        LessonStep(
            id = "prod_whatsapp_1_s1", lessonId = "prod_whatsapp_1", stepNumber = 1,
            title = "Store Customer Order Details",
            content = "Save the customer's name, item, quantity, and price in JavaScript variables so you never miscalculate an order total.",
            codeSnippet = "const customer = 'Thandi';\nconst item = 'Scone Box';\nconst qty = 2;\nconst price = 60;\nconsole.log(customer, qty * price);",
            language = "JavaScript",
            taskInstruction = "Run to calculate the order total.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Gcina imininingwane ye-oda kuma-variables e-JavaScript."
        ),
        LessonStep(
            id = "prod_whatsapp_1_s2", lessonId = "prod_whatsapp_1", stepNumber = 2,
            title = "Format a Clean WhatsApp Summary",
            content = "Use template strings with backticks (`) to create a friendly, mistake-free confirmation message ready to copy and send.",
            codeSnippet = "const msg = `Hi \${customer}, order confirmed: \${qty}x \${item} = R\${qty * price}.`;\nconsole.log(msg);",
            language = "JavaScript",
            taskInstruction = "Run to preview the formatted WhatsApp confirmation.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Sebenzisa ama-backticks ukuhlanganisa igama nenani emyalezweni."
        ),
        LessonStep(
            id = "prod_whatsapp_1_s3", lessonId = "prod_whatsapp_1", stepNumber = 3,
            title = "Add Delivery Fee Safely",
            content = "Add a simple condition so orders over R150 get free delivery while smaller orders include a R20 delivery fee.",
            codeSnippet = "const subtotal = 120;\nconst delivery = subtotal >= 150 ? 0 : 20;\nconsole.log('Total due: R' + (subtotal + delivery));",
            language = "JavaScript",
            taskInstruction = "Test the delivery fee rule in the simulator.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Inani lokuletha liyashintsha ngokuya ngemali ye-oda."
        ),

        // 6. Digital Safety, Passwords & Scam Checks
        LessonStep(
            id = "prod_security_1_s1", lessonId = "prod_security_1", stepNumber = 1,
            title = "Create Strong Passphrases",
            content = "Avoid birthdays, phone numbers, or '123456'. Use a long passphrase of 4 unrelated words plus numbers and symbols, and never reuse it across banking and email.",
            codeSnippet = "Weak:   thandi1995\nStrong: Blue-Mango-Train-48!\nTip: Use a different passphrase per account.",
            language = "Security",
            taskInstruction = "Compare weak vs strong passphrases.",
            expectedOutput = "READ",
            hintsJson = "Iphasiwedi ende enamagama ahlukene ivikeleke kakhulu."
        ),
        LessonStep(
            id = "prod_security_1_s2", lessonId = "prod_security_1", stepNumber = 2,
            title = "Spot Phishing Links Before Tapping",
            content = "Scammers send urgent SMS or WhatsApp messages pretending to be banks or couriers. Check the exact domain name carefully and NEVER share OTPs or PINs.",
            codeSnippet = "Suspicious: http://bank-verify-login.xyz\nSafe Rule:  Open your official banking app directly!",
            language = "Security",
            taskInstruction = "Learn to pause and inspect links before clicking.",
            expectedOutput = "READ",
            hintsJson = "Ungachofozi izixhumanisi ezingaziwa futhi ungabelani nge-OTP."
        ),
        LessonStep(
            id = "prod_security_1_s3", lessonId = "prod_security_1", stepNumber = 3,
            title = "Turn On Two-Factor Authentication",
            content = "2FA adds a second lock to your email, GitHub, and banking accounts. Even if someone learns your password, they still cannot enter without your second code.",
            codeSnippet = "Security Checklist:\n[x] Unique passphrases\n[x] 2FA enabled on Email & GitHub\n[x] App updates kept current",
            language = "Security",
            taskInstruction = "Review your personal digital safety checklist.",
            expectedOutput = "READ",
            hintsJson = "I-2FA yengeza ukuvikeleka okwesibili kuma-akhawunti akho."
        ),

        // 7. Daily Task & Habit Checklist App
        LessonStep(
            id = "prod_tasks_1_s1", lessonId = "prod_tasks_1", stepNumber = 1,
            title = "Represent Daily Tasks as an Array",
            content = "Breaking a big goal into 3 daily tasks keeps you consistent without burnout. Store your task list inside a JavaScript array.",
            codeSnippet = "const tasks = [\n  'Practice 1 KodeMamas lesson',\n  'Update budget sheet',\n  'Push project to GitHub'\n];\nconsole.log('Today:', tasks.length, 'tasks');",
            language = "JavaScript",
            taskInstruction = "Run to count today's planned tasks.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Sebenzisa i-array ukugcina uhlu lwemisebenzi yosuku."
        ),
        LessonStep(
            id = "prod_tasks_1_s2", lessonId = "prod_tasks_1", stepNumber = 2,
            title = "Calculate Completion Percentage",
            content = "Dividing completed tasks by total tasks shows real daily momentum and helps celebrate small wins.",
            codeSnippet = "const done = 2;\nconst total = 3;\nconst pct = Math.round((done / total) * 100);\nconsole.log(`Progress: \${pct}%`);",
            language = "JavaScript",
            taskInstruction = "Run to compute your daily progress percentage.",
            expectedOutput = "RUN_CODE",
            hintsJson = "Hlukanisa okuphothuliwe ngesamba ukuze uthole iphesenti."
        ),
        LessonStep(
            id = "prod_tasks_1_s3", lessonId = "prod_tasks_1", stepNumber = 3,
            title = "Show an Encouraging Message",
            content = "Use an if/else check to encourage yourself when you finish every task for the day.",
            codeSnippet = "const remaining = 0;\nif (remaining === 0) {\n  console.log('All done! Great consistency!');\n} else {\n  console.log(remaining + ' task(s) left.');\n}",
            language = "JavaScript",
            taskInstruction = "Run to see the completion message.",
            expectedOutput = "RUN_CODE",
            hintsJson = "I-if/else ikukhombisa umyalezo okhuthazayo."
        ),

        // 8. AI Productivity Prompts for Work & Study
        LessonStep(
            id = "prod_ai_prod_1_s1", lessonId = "prod_ai_prod_1", stepNumber = 1,
            title = "Use the 4-Part Prompt Formula",
            content = "Better prompts produce better answers. Combine: Role (who AI should act as), Task (exact output), Context (your SA business/study details), and Format (bullets, table, email).",
            codeSnippet = "Role: Friendly small-business coach\nTask: Write a WhatsApp promo\nContext: Weekend bakery special, R12 scones\nFormat: 3 short lines in isiZulu",
            language = "AI",
            taskInstruction = "Study the 4-part prompt structure.",
            expectedOutput = "READ",
            hintsJson = "Sebenzisa izigaba ezi-4: Indima, Umsebenzi, Isimo, neFomu."
        ),
        LessonStep(
            id = "prod_ai_prod_1_s2", lessonId = "prod_ai_prod_1", stepNumber = 2,
            title = "Draft Customer Replies Faster",
            content = "Give AI the exact tone you want—polite, concise, and clear—and ask it to respond in your customer's home language.",
            codeSnippet = "Prompt:\n\"Write a polite reply confirming pickup at 14:00\nin Bloemfontein for R144 order. Respond in Sesotho.\"",
            language = "AI",
            taskInstruction = "Review how tone and language improve replies.",
            expectedOutput = "READ",
            hintsJson = "Cela i-AI iphendule ngolimi lomthengi wakho ngenhlonipho."
        ),
        LessonStep(
            id = "prod_ai_prod_1_s3", lessonId = "prod_ai_prod_1", stepNumber = 3,
            title = "Always Fact-Check & Protect Privacy",
            content = "Never paste bank PINs, ID numbers, passwords, or private customer data into AI prompts. Always double-check prices, dates, and facts before sending.",
            codeSnippet = "Safe AI Rules:\n[x] No ID numbers, PINs, or passwords\n[x] Verify prices & dates before sending\n[x] Personalize final draft in your voice",
            language = "AI",
            taskInstruction = "Review the privacy and fact-check rules.",
            expectedOutput = "READ",
            hintsJson = "Ungafaki izinombolo ze-ID, ama-PIN, noma amaphasiwedi ku-AI."
        )
    )

    val quizzes: List<QuizQuestion> = listOf(
        // Budget
        QuizQuestion(
            "q_prod_budget_1_1", "prod_budget_1",
            "How do you calculate remaining monthly savings in Python?",
            "Uyibala kanjani imali esalayo yenyanga ku-Python?",
            "income - expenses", "income + expenses", "expenses / 2", "income * 0", 0,
            "Subtracting total expenses from total income shows your actual savings."
        ),
        QuizQuestion(
            "q_prod_budget_1_2", "prod_budget_1",
            "Why store income and expenses in named variables?",
            "Kungani kufanele ugcine iholo nezindleko kuma-variables?",
            "So you can update numbers easily every month without rewriting formulas", "To hide the numbers from Python", "Because Python forbids numbers", "To delete the budget", 0,
            "Named variables make your budget calculator reusable and easy to read."
        ),
        // Invoice
        QuizQuestion(
            "q_prod_invoice_1_1", "prod_invoice_1",
            "Which HTML element organizes invoice items into neat rows and columns?",
            "Yiliphi ithegi le-HTML elihlela izinto ze-invoyisi zibe yimigqa namakholomu?",
            "<table>", "<br>", "<img>", "<meta>", 0,
            "HTML <table> arranges line items, quantities, and totals clearly."
        ),
        QuizQuestion(
            "q_prod_invoice_1_2", "prod_invoice_1",
            "What makes a digital invoice feel trustworthy to clients?",
            "Yini eyenza i-invoyisi yedijithali ithembeke kumakhasimende?",
            "Clear business name, invoice number, date, itemized prices, and total", "Random emojis only", "Missing total amount", "Blank header", 0,
            "Complete, accurate details reduce confusion and help you get paid faster."
        ),
        // CSV Profit
        QuizQuestion(
            "q_prod_excel_1_1", "prod_excel_1",
            "Which formula calculates real profit for a product?",
            "Yiliphi ifomula elibala inzuzo yangempela yomkhiqizo?",
            "(selling_price - cost_price) * units_sold", "selling_price + cost_price", "units_sold / 2", "cost_price * 10", 0,
            "Profit is what remains after subtracting your cost price from the selling price."
        ),
        QuizQuestion(
            "q_prod_excel_1_2", "prod_excel_1",
            "Why are CSV files useful for small businesses?",
            "Kungani amafayela e-CSV ebalulekile emabhizinisini amancane?",
            "They open in Excel, Google Sheets, and Python for easy tracking", "They only work on TVs", "They erase prices automatically", "They require paid servers", 0,
            "CSV is a lightweight universal format supported across spreadsheets and code."
        ),
        // CV
        QuizQuestion(
            "q_prod_cv_1_1", "prod_cv_1",
            "What makes a CV bullet point stronger for employers?",
            "Yini eyenza iphuzu le-CV libe namandla kakhulu kubaqashi?",
            "Action verbs plus measurable results and project links", "Vague sentences with no outcomes", "Long paragraphs without headings", "Hidden white text", 0,
            "Clear outcomes and links to real work show employers what you can deliver."
        ),
        QuizQuestion(
            "q_prod_cv_1_2", "prod_cv_1",
            "Which layout works best with Applicant Tracking Systems (ATS)?",
            "Yisiphi isakhiwo esisebenza kahle kuma-ATS?",
            "Clean single-column layout with clear section headings", "Complex nested graphics only", "Text inside blurry screenshots", "No headings at all", 0,
            "Simple, readable structure lets both software and recruiters scan your skills fast."
        ),
        // WhatsApp
        QuizQuestion(
            "q_prod_whatsapp_1_1", "prod_whatsapp_1",
            "Which JavaScript feature cleanly inserts variables into a message string?",
            "Yisiphi isici se-JavaScript esifaka ama-variables ngokucacile emyalezweni?",
            "Template literals using backticks (`Hi \${name}`)", "HTML <br> only", "Deleting quotes", "Random numbers", 0,
            "Template literals make dynamic messages readable and less error-prone."
        ),
        QuizQuestion(
            "q_prod_whatsapp_1_2", "prod_whatsapp_1",
            "How does an automated order summary help a small shop?",
            "Isifinyezo se-oda esizenzakalelayo sisiza kanjani isitolo esincane?",
            "It saves time and prevents calculation mistakes with customers", "It hides prices", "It slows replies down", "It removes totals", 0,
            "Fast, accurate confirmations build trust and save minutes on every order."
        ),
        // Security
        QuizQuestion(
            "q_prod_security_1_1", "prod_security_1",
            "Which is the safest password habit?",
            "Yimuphi umkhuba wephasiwedi ophephe kakhulu?",
            "Long unique passphrases for each important account", "Using '123456' everywhere", "Sharing passwords on WhatsApp", "Writing your PIN on your card", 0,
            "Unique passphrases prevent one leak from unlocking all your other accounts."
        ),
        QuizQuestion(
            "q_prod_security_1_2", "prod_security_1",
            "What should you do when an urgent SMS asks for your bank OTP or PIN?",
            "Yini okufanele uyenze uma i-SMS icela i-OTP noma i-PIN yakho?",
            "Never share it and check your official banking app directly", "Reply immediately with the OTP", "Forward it to strangers", "Tap every link in the SMS", 0,
            "Banks will never ask you to send an OTP or PIN via SMS or WhatsApp."
        ),
        // Tasks
        QuizQuestion(
            "q_prod_tasks_1_1", "prod_tasks_1",
            "Which JavaScript property gives the total number of items in a tasks array?",
            "Yisiphi isici se-JavaScript esinikeza inani lezinto ku-array?",
            "tasks.length", "tasks.count()", "tasks.color", "tasks.open", 0,
            "The .length property returns how many tasks are currently stored in the array."
        ),
        QuizQuestion(
            "q_prod_tasks_1_2", "prod_tasks_1",
            "Why calculate a daily completion percentage?",
            "Kungani kufanele ubale iphesenti lemisebenzi ephothuliwe yosuku?",
            "To track real momentum and celebrate steady progress", "To stop learning", "To erase unfinished tasks", "To skip testing", 0,
            "Visible progress encourages consistent daily practice and focus."
        ),
        // AI Productivity
        QuizQuestion(
            "q_prod_ai_prod_1_1", "prod_ai_prod_1",
            "What are the 4 parts of a productive AI prompt?",
            "Yiziphi izigaba ezi-4 ze-prompt ephumelelayo ye-AI?",
            "Role, Task, Context, and Format", "Only a single emoji", "Random guessing", "Password, PIN, ID, and Address", 0,
            "Giving clear role, task, context, and format yields focused, usable replies."
        ),
        QuizQuestion(
            "q_prod_ai_prod_1_2", "prod_ai_prod_1",
            "What should you NEVER include inside an AI prompt?",
            "Yini okungafanele nanini uyifake ku-prompt ye-AI?",
            "Passwords, bank PINs, ID numbers, or private secrets", "A request for a study plan", "A request to translate a greeting", "A formatting instruction", 0,
            "Protecting private personal and client information keeps everyone safe."
        )
    )

    suspend fun seedProductiveLessonsIfNeeded(db: AppDatabase) {
        val missingLessons = lessons.filter { db.lessonDao().getLessonById(it.id) == null }
        if (missingLessons.isNotEmpty()) {
            db.lessonDao().insertLessons(missingLessons)
        }
        val missingSteps = steps.filter { db.lessonStepDao().getStepById(it.id) == null }
        if (missingSteps.isNotEmpty()) {
            db.lessonStepDao().insertSteps(missingSteps)
        }
        val existingQuizCount = db.quizDao().getQuizCount()
        val expectedMinQuizzes = 56 + quizzes.size
        if (existingQuizCount < expectedMinQuizzes) {
            db.quizDao().insertQuizQuestions(quizzes)
        }
    }
}
