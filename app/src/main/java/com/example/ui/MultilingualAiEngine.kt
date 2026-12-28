package com.example.ui

import java.util.Locale

/**
 * Offline-capable multilingual AI assistant engine covering all 12 official
 * South African languages (`en`, `zu`, `xh`, `af`, `nso`, `tn`, `st`, `ts`,
 * `ss`, `ve`, `nr`, `sasl`). Generates complete mother-tongue responses across
 * coding, digital productivity, business, safety, and career topics.
 */
object MultilingualAiEngine {

    enum class Topic {
        HTML, CSS, JAVASCRIPT, PYTHON, BUSINESS, GITHUB, AI_PROMPTS, SECURITY, CAREER, GENERAL
    }

    val supportedLanguageCodes: List<String> = listOf(
        "en", "zu", "xh", "af", "nso", "tn", "st", "ts", "ss", "ve", "nr", "sasl"
    )

    fun resolveLanguageCode(query: String, requestedLang: String): String {
        val clean = requestedLang.lowercase().trim()
        if (clean in supportedLanguageCodes) return clean
        return detectSouthAfricanLanguage(query)
    }

    fun detectSouthAfricanLanguage(query: String): String {
        val q = " ${query.lowercase().trim()} "
        return when {
            q.contains(" sasl") || q.contains("sign language") || q.contains("usayin") -> "sasl"
            q.contains("sawubona") || q.contains("sanibonani") || q.contains("ngiyabonga") ||
                q.contains("ngifuna") || q.contains("kanjani") || q.contains("isitolo") -> "zu"
            q.contains("molo") || q.contains("molweni") || q.contains("enkosi") ||
                q.contains("ndifuna") || q.contains("njani") || q.contains("ivenkile") -> "xh"
            q.contains("goeie") || q.contains("hallo") || q.contains("dankie") ||
                q.contains("hoe gaan") || q.contains("ek wil") || q.contains("begroting") ||
                q.contains("kodeer") || q.contains("webwerf") -> "af"
            q.contains("thobela") || q.contains("ke leboga") || q.contains("ke nyaka") ||
                q.contains("kgwebo") || q.contains("lenaneo") -> "nso"
            q.contains("ke a leboga") || q.contains("ke batla") || q.contains("tsweetswee") ||
                q.contains("kgwebo ya") || q.contains("le kae") -> "tn"
            q.contains("ke a leboha") || q.contains("kea batla") || q.contains("o phela") ||
                q.contains("lebenkele") || q.contains("kgwebo") -> "st"
            q.contains("avuxeni") || q.contains("ndzi lava") || q.contains("ndza khensa") ||
                q.contains("xibathini") || q.contains("xixaka") -> "ts"
            q.contains("yebo make") || q.contains("sawubona make") || q.contains("ngiyacela") ||
                q.contains("emakhaya") || q.contains("tindzaba") -> "ss"
            q.contains("ndaa") || q.contains("madi a") || q.contains("ndi khou") ||
                q.contains("livhuwa") || q.contains("vho-mama") -> "ve"
            q.contains("lotjhani") || q.contains("ngithokoza") || q.contains("ngifuna ukwazi") ||
                q.contains("ibhizinisi") || q.contains("isolo") -> "nr"
            q.contains("dumela") -> "nso"
            else -> "en"
        }
    }

    fun detectTopic(query: String): Topic {
        val q = query.lowercase()
        return when {
            q.contains("html") || q.contains("<h1") || q.contains("invoice") ||
                q.contains("risithi") || q.contains("faktuur") || q.contains("form") -> Topic.HTML
            q.contains("css") || q.contains("color") || q.contains("colour") || q.contains("style") ||
                q.contains("mebala") || q.contains("imibala") || q.contains("mivalo") ||
                q.contains("mivhala") || q.contains("kleur") -> Topic.CSS
            q.contains("javascript") || q.contains("button") || q.contains("click") ||
                q.contains("whatsapp") || q.contains("konopo") || q.contains("xibathini") ||
                q.contains("butheni") || q.contains("knoppie") || q.contains("checklist") -> Topic.JAVASCRIPT
            q.contains("python") || q.contains("budget") || q.contains("stokvel") ||
                q.contains("izibalo") || q.contains("dipalo") || q.contains("tibalo") ||
                q.contains("mbalo") || q.contains("tinhlayo") || q.contains("begroting") -> Topic.PYTHON
            q.contains("github") || q.contains("git") || q.contains("commit") ||
                q.contains("push") || q.contains("repo") -> Topic.GITHUB
            q.contains("security") || q.contains("scam") || q.contains("password") ||
                q.contains("phishing") || q.contains("wagwoord") || q.contains("iphasiwedi") ||
                q.contains("okukhohlisa") || q.contains("2fa") -> Topic.SECURITY
            q.contains("cv") || q.contains("resume") || q.contains("job") ||
                q.contains("interview") || q.contains("portfolio") || q.contains("umsebenzi") ||
                q.contains("mošomo") || q.contains("tiro") || q.contains("werk") -> Topic.CAREER
            q.contains("ai") || q.contains("prompt") || q.contains("gemini") ||
                q.contains("email") || q.contains("csv") || q.contains("excel") -> Topic.AI_PROMPTS
            q.contains("spaza") || q.contains("shop") || q.contains("cart") ||
                q.contains("profit") || q.contains("inzuzo") || q.contains("kgwebo") ||
                q.contains("winkel") || q.contains("price") || q.contains("sales") -> Topic.BUSINESS
            else -> Topic.GENERAL
        }
    }

    fun generateResponse(
        query: String,
        requestedLang: String = "en",
        isOnline: Boolean = true
    ): String {
        val lang = resolveLanguageCode(query, requestedLang)
        val topic = detectTopic(query)
        val body = responsesByLang[lang]?.get(topic)
            ?: responsesByLang["en"]!!.getValue(topic)
        val offlineNote = if (!isOnline) offlineNotices[lang] ?: "" else ""
        return if (offlineNote.isNotEmpty()) "$body\n\n$offlineNote" else body
    }

    fun getSpeechTag(langCode: String): String = when (langCode.lowercase().trim()) {
        "zu" -> "zu-ZA"
        "xh" -> "xh-ZA"
        "af" -> "af-ZA"
        "nso" -> "nso-ZA"
        "tn" -> "tn-ZA"
        "st" -> "st-ZA"
        "ts" -> "ts-ZA"
        "ss" -> "ss-ZA"
        "ve" -> "ve-ZA"
        "nr" -> "nr-ZA"
        else -> "en-ZA"
    }

    fun toJavaLocale(langCode: String): Locale = when (langCode.lowercase().trim()) {
        "zu" -> Locale.Builder().setLanguage("zu").setRegion("ZA").build()
        "xh" -> Locale.Builder().setLanguage("xh").setRegion("ZA").build()
        "af" -> Locale.Builder().setLanguage("af").setRegion("ZA").build()
        "nso" -> Locale.Builder().setLanguage("nso").setRegion("ZA").build()
        "tn" -> Locale.Builder().setLanguage("tn").setRegion("ZA").build()
        "st" -> Locale.Builder().setLanguage("st").setRegion("ZA").build()
        "ts" -> Locale.Builder().setLanguage("ts").setRegion("ZA").build()
        "ss" -> Locale.Builder().setLanguage("ss").setRegion("ZA").build()
        "ve" -> Locale.Builder().setLanguage("ve").setRegion("ZA").build()
        "nr" -> Locale.Builder().setLanguage("nr").setRegion("ZA").build()
        else -> Locale.Builder().setLanguage("en").setRegion("ZA").build()
    }

    private val offlineNotices = mapOf(
        "en" to "Offline mode active: all 36 lessons, simulator exercises, and multilingual guides work without data.",
        "zu" to "Imodi engaxhunyiwe ku-inthanethi iyasebenza: zonke izifundo ezingama-36 ne-simulator zisebenza ngaphandle kwedatha.",
        "xh" to "Imodi engekhoyo kwi-intanethi iyasebenza: zonke izifundo ezingama-36 ne-simulator zisebenza ngaphandle kwedatha.",
        "af" to "Vanlyn-modus is aktief: al 36 lesse en die simulator werk sonder data.",
        "nso" to "Mokgwa wa ka ntle ga inthanete o a šoma: dithuto ka moka tše 36 le simulator di šoma ntle le data.",
        "tn" to "Mokgwa wa kwa ntle ga inthanete o a dira: dithuto tsotlhe tse 36 le simulator di dira kwa ntle ga data.",
        "st" to "Mokgwa wa offline o a sebetsa: dithuto kaofela tse 36 le simulator di sebetsa ntle le data.",
        "ts" to "Ndlela ya offline ya tirha: tidyondzo hinkwato ta 36 na simulator swi tirha handle ka data.",
        "ss" to "Imodi lengakaxhunywa iyasebenta: tonkhe tifundvo letingu-36 ne-simulator tisebenta ngaphandle kwedatha.",
        "ve" to "Maitele a offline a khou shuma: ngudo dzothe dza 36 na simulator zwi shuma hu si na data.",
        "nr" to "Imodi engakaxhunywa iyasebenza: zoke iimfundo ezima-36 ne-simulator zisebenza ngaphandle kwedatha.",
        "sasl" to "[OFFLINE] All 36 lessons + simulator work without data."
    )

    private val responsesByLang: Map<String, Map<Topic, String>> = mapOf(
        "en" to mapOf(
            Topic.HTML to "HTML builds the structure of every web page and invoice. Use <h1> for main titles, <p> for text, <table> for receipts, and <button> for actions. Test it in the Code Studio tab!",
            Topic.CSS to "CSS controls colors, spacing, and mobile layouts. Try 'background: #00796B; color: white; border-radius: 12px; padding: 12px;' for crisp, easy-to-read cards.",
            Topic.JAVASCRIPT to "JavaScript powers buttons, totals, checklists, and WhatsApp order messages. Use functions and variables to update your screen as soon as a user clicks.",
            Topic.PYTHON to "Python makes budgets, stokvel payouts, and stock math simple: 'income = 5000; expenses = 3200; print(\"Savings: R\", income - expenses)'. Clear and fast!",
            Topic.BUSINESS to "To grow a spaza or side hustle digitally, list prices clearly, track daily profit (sales minus costs), and use a digital invoice or WhatsApp order summary.",
            Topic.GITHUB to "On GitHub, follow 3 easy steps: 'git add .' to stage files, 'git commit -m \"message\"' to save a checkpoint, and 'git push' to share safely (never commit .env keys!).",
            Topic.AI_PROMPTS to "For productive AI results, include 4 parts: Role (who the AI is), Task (what to create), Context (South African business/study details), and Format (list, table, or message).",
            Topic.SECURITY to "Protect your accounts: use long unique passphrases, turn on 2-factor authentication (2FA), check links before clicking, and never share OTPs or bank PINs.",
            Topic.CAREER to "Build a strong tech CV with clear action verbs, measurable results, links to your GitHub projects, and clean spacing so hiring systems read it easily.",
            Topic.GENERAL to "Sawubona! Break every goal into small steps: plan the problem, write a tiny working version, test it offline in the simulator, and save your progress on GitHub."
        ),
        "zu" to mapOf(
            Topic.HTML to "Yebo Mama! I-HTML yakha uhlaka lwewebhusayithi ne-invoyisi. Sebenzisa u-<h1> ngesihloko esikhulu, u-<p> ngombhalo, u-<table> ngerisithi, no-<button> ngezinkinobho. Zama ku-Code Studio!",
            Topic.CSS to "Yebo Mama! I-CSS iklama imibala nezakhiwo zesikrini. Zama: 'background: #00796B; color: white; border-radius: 12px;' ukuze amakhadi akho abukeke emuhle ocingweni.",
            Topic.JAVASCRIPT to "Yebo Mama! I-JavaScript yenza izinkinobho, izibalo zenqola, nemiyalezo ye-WhatsApp isebenze. Dala umsebenzi (function) obuyekeza inani eliphelele ngokushesha lapho umthengi ecindezela.",
            Topic.PYTHON to "Yebo Mama! I-Python ilula kakhulu ezibalweni zesabelomali ne-stokvel: 'mali = 5000; izindleko = 3200; print(\"Okusele: R\", mali - izindleko)'.",
            Topic.BUSINESS to "Yebo Mama! Ukuze ukhulise ibhizinisi lakho lespaza, bhala amanani acacile, bala inzuzo yansuku zonke (okuthengisiwe kususwe izindleko), bese usebenzisa irisithi yedijithali.",
            Topic.GITHUB to "Yebo Mama! Ku-GitHub landela izinyathelo ezi-3: 'git add .' ukulungisa amafayela, 'git commit -m \"umyalezo\"' ukulondoloza, no-'git push' ukuthumela ngokuphepha (ungafaki i-.env!).",
            Topic.AI_PROMPTS to "Yebo Mama! Uma usebenzisa i-AI, bhala izinto ezi-4: Indima (Role), Umsebenzi (Task), Isimo sebhizinisi lakho (Context), nefomu lempendulo (Format) njengohlu noma i-email.",
            Topic.SECURITY to "Yebo Mama! Zivikele ku-inthanethi: sebenzisa amaphasiwedi amade ahlukile, vula i-2FA, hlola izixhumanisi ngaphambi kokuchofoza, futhi ungalokothi unikeze muntu i-OTP noma i-PIN.",
            Topic.CAREER to "Yebo Mama! Yakha i-CV eqinile yezobuchwepheshe: faka izenzo ezicacile, izinombolo zokuphumelela, izixhumanisi ze-GitHub, bese ugcina umbhalo uhlanzekile.",
            Topic.GENERAL to "Sawubona Mama! Hlukanisa noma yimuphi umsebenzi ube yizinyathelo ezincane: qala nge-HTML, engeza imibala nge-CSS, uxhume i-JavaScript, bese uhlola ku-simulator yethu!"
        ),
        "xh" to mapOf(
            Topic.HTML to "Ewe Mama! I-HTML yakha isakhelo sewebhusayithi ne-invoyisi. Sebenzisa u-<h1> ngesihloko, u-<p> ngeteksti, u-<table> ngerisithi, no-<button> ngamaqhosha. Zama kwi-Code Studio!",
            Topic.CSS to "Ewe Mama! I-CSS ilawula imibala kunye noyilo lwefowuni. Zama 'background: #00796B; color: white; border-radius: 12px;' ukwenza amakhadi acace kwaye amahle.",
            Topic.JAVASCRIPT to "Ewe Mama! I-JavaScript yenza amaqhosha, imibiko ye-WhatsApp, kunye noluhlu lwemisebenzi zisebenze ngokukhawuleza xa umthengi ecofa.",
            Topic.PYTHON to "Ewe Mama! I-Python yenza uhlahlo-lwabiwo-mali kunye ne-stokvel zibe lula: 'ingeniso = 5000; iindleko = 3200; print(\"Okuqokelelweyo: R\", ingeniso - iindleko)'.",
            Topic.BUSINESS to "Ewe Mama! Ukukhulisa ishishini lakho, bonisa amaxabiso ngokucacileyo, bala inzuzo yemihla ngemihla, kwaye usebenzise irisi yedijithali ne-WhatsApp.",
            Topic.GITHUB to "Ewe Mama! Kwi-GitHub sebenzisa amanyathelo ama-3: 'git add .' ukulungisa, 'git commit -m \"umyalezo\"' ukugcina, no-'git push' ukuthumela (ungaze ulayishe i-.env!).",
            Topic.AI_PROMPTS to "Ewe Mama! Ukufumana iimpendulo ezingcono kwi-AI, chaza i-Role, i-Task, i-Context yeshishini lakho, kunye ne-Format oyifunayo.",
            Topic.SECURITY to "Ewe Mama! Zikhusele kwi-intanethi: sebenzisa amagama okugqitha amade, vula i-2FA, uze ungaze wabelane nge-OTP okanye i-PIN yakho.",
            Topic.CAREER to "Ewe Mama! Yakha i-CV ecacileyo eneziphumo ezinokulinganiswa, izixhumanisi zokusebenza kwi-GitHub, kunye noyilo olulula ukufundwa.",
            Topic.GENERAL to "Molo Mama! Yahlula umsebenzi omkhulu ibe ngamanyathelo amancinci. Qala nge-HTML, wongeze i-CSS, udibanise i-JavaScript, uvavanye kwi-simulator engasebenzisi datha."
        ),
        "af" to mapOf(
            Topic.HTML to "Goeie vraag, Mama! HTML bou die struktuur van elke webblad en faktuur. Gebruik <h1> vir opskrifte, <p> vir teks, <table> vir kwitansies, en <button> vir knoppies. Toets dit in Code Studio!",
            Topic.CSS to "Goeie vraag, Mama! CSS beheer kleure en selfoonuitleg. Probeer 'background: #00796B; color: white; border-radius: 12px;' vir netjiese, leesbare kaarte.",
            Topic.JAVASCRIPT to "Goeie vraag, Mama! JavaScript laat knoppies, mandjietotale, taaklyste en WhatsApp-bestellings lewendig reageer sodra 'n kliënt klik.",
            Topic.PYTHON to "Goeie vraag, Mama! Python maak begrotings en stokvel-berekeninge eenvoudig: 'inkomste = 5000; uitgawes = 3200; print(\"Spaargeld: R\", inkomste - uitgawes)'.",
            Topic.BUSINESS to "Goeie vraag, Mama! Laat jou spaza- of sybesigheid groei met duidelike pryse, daaglikse winsberekening (verkope minus koste), en 'n digitale faktuur.",
            Topic.GITHUB to "Goeie vraag, Mama! Op GitHub gebruik jy 3 stappe: 'git add .', 'git commit -m \"boodskap\"', en 'git push'. Moet nooit geheime .env-sleutels oplaai nie!",
            Topic.AI_PROMPTS to "Goeie vraag, Mama! Sluit 4 dele in jou AI-opdrag in: Rol, Taak, Konteks (jou besigheid/studie), en Formaat (lys, tabel of e-pos).",
            Topic.SECURITY to "Goeie vraag, Mama! Bly veilig aanlyn: gebruik lang unieke wagwoorde, aktiveer 2FA, kyk eers na skakels, en deel nooit jou OTP of bank-PIN nie.",
            Topic.CAREER to "Goeie vraag, Mama! Bou 'n sterk tegnologie-CV met aksiewoorde, meetbare resultate, en skakels na jou GitHub-projekte.",
            Topic.GENERAL to "Hallo Mama! Deel elke groot doel op in klein stappe: begin met HTML, styl met CSS, voeg interaksie met JavaScript by, en toets vanlyn in die simulator."
        ),
        "nso" to mapOf(
            Topic.HTML to "Dumela Mme! HTML e aga sebopego sa wepsaete le invoice. Diriša <h1> go dihlogo, <p> go mongwalo, <table> go risithi, le <button> go dikgobo. Leka go Code Studio!",
            Topic.CSS to "Dumela Mme! CSS e laola mebala le sebopego sa sellathekeng. Leka 'background: #00796B; color: white; border-radius: 12px;' gore dikarata di bonale gabotse.",
            Topic.JAVASCRIPT to "Dumela Mme! JavaScript e dira gore dikonopo, lenaneo la mešomo, le melaetša ya WhatsApp di šome ka bonako ge modiriši a tobetsa.",
            Topic.PYTHON to "Dumela Mme! Python e dira dipalo tša tekanyetšo le stokvel go ba bonolo: 'letseno = 5000; ditshenyegelo = 3200; print(\"Poloko: R\", letseno - ditshenyegelo)'.",
            Topic.BUSINESS to "Dumela Mme! Godiša kgwebo ya gago ka ditheko tše di kwagalago, o bale poelo ya letšatši ka letšatši, gomme o diriše risithi ya dijithale.",
            Topic.GITHUB to "Dumela Mme! Mo GitHub latela dikgato tše 3: 'git add .', 'git commit -m \"molaetša\"', le 'git push' (o se ke wa tsenya faele ya .env!).",
            Topic.AI_PROMPTS to "Dumela Mme! Gore o hwetše dikarabo tše kaone go AI, bolela Tema (Role), Mošomo (Task), Maemo (Context), le Sebopego (Format).",
            Topic.SECURITY to "Dumela Mme! Itšhireletše inthaneteng: diriša mantšu a sephiri a matelele, bula 2FA, gomme o se ke wa fa motho OTP goba PIN ya panka.",
            Topic.CAREER to "Dumela Mme! Aga CV ya theknolotši ye botse ka dipoelo tše di balegegago le dikgokagano tša diprotšeke tša gago tša GitHub.",
            Topic.GENERAL to "Thobela Mme! Arola mošomo o mogolo ka dikgato tše nnyane. Thoma ka HTML, tsenya mebala ka CSS, gomme o leke offline ka simulator."
        ),
        "tn" to mapOf(
            Topic.HTML to "Dumela Mme! HTML e aga sebopego sa tsebe ya webo le invoisiti. Dirisa <h1> go ditlhogo, <p> go mokwalo, <table> go risithi, le <button> go dikonopo.",
            Topic.CSS to "Dumela Mme! CSS e tlhopha mebala le kago ya mogala. Leka 'background: #00796B; color: white; border-radius: 12px;' gore dikarata di lebege sentle.",
            Topic.JAVASCRIPT to "Dumela Mme! JavaScript e dira gore dikonopo, lenaneo la ditiro, le melaetsa ya WhatsApp di dire ka bonako fa moreki a tobetsa.",
            Topic.PYTHON to "Dumela Mme! Python e dira dipalo tsa tekanyetso le stokvel go nna bonolo: 'lotseno = 5000; ditshenyegelo = 3200; print(\"Poloko: R\", lotseno - ditshenyegelo)'.",
            Topic.BUSINESS to "Dumela Mme! Godisa kgwebo ya gago ka ditlhwatlhwa tse di bonalang, bala poelo ya letsatsi, mme o dirise risithi ya dijithale.",
            Topic.GITHUB to "Dumela Mme! Mo GitHub dirisa dikgato tse 3: 'git add .', 'git commit -m \"molaetsa\"', le 'git push' (se romele faele ya sephiri ya .env!).",
            Topic.AI_PROMPTS to "Dumela Mme! Go bona dikarabo tse di molemo mo AI, tlhalosa Role, Task, Context ya kgwebo ya gago, le Format e o e batlang.",
            Topic.SECURITY to "Dumela Mme! Itshireletse mo inthaneteng: dirisa diphasiwete tse ditelele, bula 2FA, mme o se neye ope OTP kgotsa PIN ya banka.",
            Topic.CAREER to "Dumela Mme! Aga CV e e nonofileng ka ditlamorago tse di balegegang le dikgolagano tsa diporojeke tsa gago mo GitHub.",
            Topic.GENERAL to "Dumela Mme! Kgaoganya tiro e kgolo ka dikgato tse dinnye. Simolola ka HTML, tsenya CSS, kopanya JavaScript, o leke mo simulator ya rona."
        ),
        "st" to mapOf(
            Topic.HTML to "Dumela Mme! HTML e haha sebopeho sa wepsaete le invoice. Sebedisa <h1> bakeng sa dihlooho, <p> bakeng sa mongolo, <table> bakeng sa risithi, le <button> bakeng sa dikonopo.",
            Topic.CSS to "Dumela Mme! CSS e laola mebala le sebopeho sa mohala. Leka 'background: #00796B; color: white; border-radius: 12px;' ho etsa dikarete tse ntle.",
            Topic.JAVASCRIPT to "Dumela Mme! JavaScript e etsa hore dikonopo, lenane la mesebetsi, le melaetsa ya WhatsApp di sebetse hang-hang.",
            Topic.PYTHON to "Dumela Mme! Python e nolofatsa dipalo tsa tekanyetso le stokvel: 'keno = 5000; ditshenyehelo = 3200; print(\"Polokelo: R\", keno - ditshenyehelo)'.",
            Topic.BUSINESS to "Dumela Mme! Hodisa kgwebo ya hao ka ditheko tse hlakileng, bala phaello ya letsatsi, mme o sebedise risithi ya dijithale.",
            Topic.GITHUB to "Dumela Mme! Ho GitHub latela mehato e 3: 'git add .', 'git commit -m \"molaetsa\"', le 'git push' (se ke wa kenya faele ya .env!).",
            Topic.AI_PROMPTS to "Dumela Mme! Ho fumana dikarabo tse matla ho AI, bolela Role, Task, Context ya kgwebo ya hao, le Format eo o e batlang.",
            Topic.SECURITY to "Dumela Mme! Itshireletse marang-rang: sebedisa diphasiwete tse telele, bulela 2FA, mme o se ke wa arolelana ka OTP kapa PIN.",
            Topic.CAREER to "Dumela Mme! Haha CV e ntle ya theknoloji ka diphetho tse hlakileng le dihokelo tsa diprojeke tsa hao tsa GitHub.",
            Topic.GENERAL to "Dumela Mme! Arola mosebetsi o moholo ka mehato e menyenyane. Qala ka HTML, eketsa CSS, hokela JavaScript, mme o leke offline."
        ),
        "ts" to mapOf(
            Topic.HTML to "Avuxeni Manana! HTML yi aka xivumbeko xa website na invoice. Tirhisa <h1> eka nhlokomhaka, <p> eka marito, <table> eka risithi, na <button> eka swibathini.",
            Topic.CSS to "Avuxeni Manana! CSS yi lawula mivalo na mafambiselo ya xikirini. Ringeta 'background: #00796B; color: white; border-radius: 12px;' eka makhadi lama vonakaka kahle.",
            Topic.JAVASCRIPT to "Avuxeni Manana! JavaScript yi endla swibathini, minongonoko ya mintirho, na marungula ya WhatsApp swi tirha hi xihatla.",
            Topic.PYTHON to "Avuxeni Manana! Python yi olovisa tinhlayo ta bajete na stokvel: 'mali = 5000; swikoloto = 3200; print(\"Le'yi seleke: R\", mali - swikoloto)'.",
            Topic.BUSINESS to "Avuxeni Manana! Kurisa bindzu ra wena hi mixavo leyi twalaka, hlayela bindzu ra siku, u tirhisa risithi ya dijithali.",
            Topic.GITHUB to "Avuxeni Manana! Eka GitHub tirhisa magoza manharhu: 'git add .', 'git commit -m \"rungula\"', na 'git push' (unga rhumeri fayele ya .env!).",
            Topic.AI_PROMPTS to "Avuxeni Manana! Eka AI vula Role, Task, Context ya bindzu ra wena, na Format leyi u yi lavaka leswaku u kuma nhlamulo yo tlhariha.",
            Topic.SECURITY to "Avuxeni Manana! Tisirhelele eka inthanete: tirhisa maphasiwedi yo leha, pfula 2FA, u nga nyiki munhu OTP kumbe PIN ya banki.",
            Topic.CAREER to "Avuxeni Manana! Aka CV ya kahle ya theknoloji leyi nga na mimbuyelo leyi hlayekaka na swikhongelo swa GitHub.",
            Topic.GENERAL to "Avuxeni Manana! Ava ntirho wukulu wu va magoza lamantsongo. Sungula hi HTML, engetela CSS, hlanganisa JavaScript, u ringeta eka simulator."
        ),
        "ss" to mapOf(
            Topic.HTML to "Yebo Make! I-HTML yakha luhlaka lwewebhusayithi ne-invoice. Sebentisa u-<h1> ngesihloko, u-<p> ngembhalo, u-<table> ngerisithi, na-<button> ngetinkinobho.",
            Topic.CSS to "Yebo Make! I-CSS ilawula imibala nendlela sikrini lesibukeka ngayo. Zama 'background: #00796B; color: white; border-radius: 12px;' kwenta emakhadi lacacile.",
            Topic.JAVASCRIPT to "Yebo Make! I-JavaScript yenta tinkinobho, luhla lwemisebenti, nemiyalezo ye-WhatsApp isebente ngekushesha.",
            Topic.PYTHON to "Yebo Make! I-Python yenta tibalo tesabelomali ne-stokvel tibe melula: 'mali = 5000; tindleko = 3200; print(\"Lokusala: R\", mali - tindleko)'.",
            Topic.BUSINESS to "Yebo Make! Khulisa ibhizinisi lakho ngekunika tinombolo leticacile, bala inzuzo yelusuku, bese usebentisa irisithi yedijithali.",
            Topic.GITHUB to "Yebo Make! Ku-GitHub landzela tinyatselo leti-3: 'git add .', 'git commit -m \"umyalezo\"', na 'git push' (ungafaki i-.env!).",
            Topic.AI_PROMPTS to "Yebo Make! Kute utfole imphendvulo lenhle ku-AI, faka i-Role, i-Task, i-Context yebhizinisi lakho, ne-Format loyifunako.",
            Topic.SECURITY to "Yebo Make! Tivikele ku-inthanethi: sebentisa emaphasiwedi lamadze, vula i-2FA, unganiki muntfu i-OTP nome i-PIN.",
            Topic.CAREER to "Yebo Make! Yakha i-CV letinhle yetheknoloji lenemiphumela lecacile netixhumanisi te-GitHub.",
            Topic.GENERAL to "Sawubona Make! Yehlukanisa umsebenti lomkhulu ube tinyatselo letincane. Cala nge-HTML, ngeta i-CSS, hlanganisa i-JavaScript, uhlole ku-simulator."
        ),
        "ve" to mapOf(
            Topic.HTML to "Aa Vho-Mama! HTML i fhaṱa tshivhumbeo tsha webusaiti na invoice. Shumisani <h1> kha thoho, <p> kha maipfi, <table> kha risithi, na <button> kha zwibathini.",
            Topic.CSS to "Aa Vho-Mama! CSS i laula mivhala na maitele a tshikirini. Lingedzani 'background: #00796B; color: white; border-radius: 12px;' u ita magarata o naka.",
            Topic.JAVASCRIPT to "Aa Vho-Mama! JavaScript i ita uri zwibathini, milaedza ya WhatsApp, na mutevhe wa mishumo zwi shume nga u ṱavhanya.",
            Topic.PYTHON to "Aa Vho-Mama! Python i leludza mbalo dza bajete na stokvel: 'mbuelo = 5000; ndozwo = 3200; print(\"Zwo salaho: R\", mbuelo - ndozwo)'.",
            Topic.BUSINESS to "Aa Vho-Mama! Alusani bindu ḽaṋu nga mitengo i pfalaho, vhalani mbuelo ya ḓuvha, na u shumisa risithi ya didzhithala.",
            Topic.GITHUB to "Aa Vho-Mama! Kha GitHub tevhelani maga mararu: 'git add .', 'git commit -m \"mulaedza\"', na 'git push' (ni songo ruma faela ya .env!).",
            Topic.AI_PROMPTS to "Aa Vho-Mama! Kha AI ṱalutshedzani Role, Task, Context ya bindu ḽaṋu, na Format ine na i ṱoḓa.",
            Topic.SECURITY to "Aa Vho-Mama! Ḓitsireledzeni kha inthanethe: shumisani phasiwede ndapfu, vulani 2FA, ni songo ṋea muthu OTP kana PIN.",
            Topic.CAREER to "Aa Vho-Mama! Fhaṱani CV ya vhuḓi ya thekhinoḽodzhi i re na mvelelo dzo fhelaho na zwiṱumanyi zwa GitHub.",
            Topic.GENERAL to "Ndaa Vho-Mama! Khaulani mushumo muhulwane u vhe maga maṱuku. Thomani nga HTML, engedzani CSS, ṱanganyani JavaScript, ni linge kha simulator."
        ),
        "nr" to mapOf(
            Topic.HTML to "Lotjhani Mama! I-HTML yakha isakhiwo sewebhusayithi ne-invoice. Sebenzisa u-<h1> ngesihloko, u-<p> ngomtlolo, u-<table> ngerisithi, no-<button> ngeenbhadini.",
            Topic.CSS to "Lotjhani Mama! I-CSS ilawula imibala nendlela isikrini esibonakala ngayo. Zama 'background: #00796B; color: white; border-radius: 12px;' ukwenza amakhadi acacileko.",
            Topic.JAVASCRIPT to "Lotjhani Mama! I-JavaScript yenza iinbhadini, irhelo lemisebenzi, nemilayezo ye-WhatsApp isebenze msinyana.",
            Topic.PYTHON to "Lotjhani Mama! I-Python yenza iimbalo zesabelomali ne-stokvel zibe lula: 'imali = 5000; iindleko = 3200; print(\"Okuseleko: R\", imali - iindleko)'.",
            Topic.BUSINESS to "Lotjhani Mama! Khulisa ibhizinisi lakho ngamanani acacileko, bala inzuzo yelanga, bewusebenzise irisithi yedijithali.",
            Topic.GITHUB to "Lotjhani Mama! Ku-GitHub landela amagadango ama-3: 'git add .', 'git commit -m \"umlayezo\"', no-'git push' (ungafaki i-.env!).",
            Topic.AI_PROMPTS to "Lotjhani Mama! Bona uthole iimpendulo ezihle ku-AI, faka i-Role, i-Task, i-Context yebhizinisi lakho, ne-Format oyifunako.",
            Topic.SECURITY to "Lotjhani Mama! Zivikele ku-inthanethi: sebenzisa amaphasiwedi amade, vula i-2FA, ungatjeli muntu i-OTP namkha i-PIN.",
            Topic.CAREER to "Lotjhani Mama! Yakha i-CV eqinileko yetheknoloji eneemiphumela ecacileko neenhlanganiso ze-GitHub.",
            Topic.GENERAL to "Lotjhani Mama! Hlukanisa umsebenzi omkhulu ube ngamagadango amancani. Thoma nge-HTML, engeza i-CSS, hlanganisa i-JavaScript, ulinge ku-simulator."
        ),
        "sasl" to mapOf(
            Topic.HTML to "[SASL VISUAL GUIDE]\n1. HTML = Page bones / structure.\n2. <h1> = Big Title | <p> = Text | <table> = Invoice | <button> = Tap button.\n3. Action: Open Code Studio -> Edit -> Tap Run.",
            Topic.CSS to "[SASL VISUAL GUIDE]\n1. CSS = Paint & Layout.\n2. background: #00796B (Teal) | color: white | border-radius: 12px.\n3. Result: Clean, high-contrast mobile cards.",
            Topic.JAVASCRIPT to "[SASL VISUAL GUIDE]\n1. JavaScript = Action Brain.\n2. Button Tap -> Function Runs -> Price / WhatsApp / Checklist Updates.\n3. Test offline inside Simulator.",
            Topic.PYTHON to "[SASL VISUAL GUIDE]\n1. Python = Simple Math & Budget.\n2. income = 5000 | expenses = 3200 | savings = income - expenses.\n3. Output: R1800 saved!",
            Topic.BUSINESS to "[SASL VISUAL GUIDE]\n1. Business Steps: Show clear price -> Track cost -> Calculate daily profit.\n2. Use HTML invoice + WhatsApp order message.",
            Topic.GITHUB to "[SASL VISUAL GUIDE]\n1. git add . (Pack box)\n2. git commit -m \"msg\" (Label box)\n3. git push (Send to GitHub — NEVER send .env secrets!).",
            Topic.AI_PROMPTS to "[SASL VISUAL GUIDE]\n4 Prompt Blocks:\n1. ROLE -> 2. TASK -> 3. CONTEXT (SA business/study) -> 4. FORMAT (list/table/email).",
            Topic.SECURITY to "[SASL VISUAL GUIDE]\nSTOP Scams:\n1. Long password | 2. Turn ON 2FA | 3. Check link before tap | 4. NEVER share OTP or PIN.",
            Topic.CAREER to "[SASL VISUAL GUIDE]\nTech CV Checklist:\n1. Strong action verbs | 2. Real numbers | 3. GitHub project links | 4. Clean layout.",
            Topic.GENERAL to "[SASL VISUAL GUIDE]\nStep-by-Step Rule:\n1. HTML (Structure) -> 2. CSS (Colors) -> 3. JS/Python (Logic) -> 4. Save on GitHub!"
        )
    )
}
