package com.example.ui.theme

/**
 * Multilingual quiz translations across all 11 non-English South African official
 * languages for key productive lesson quizzes.
 */
internal val curriculumProductiveQuizzes: Map<String, Map<String, QuizLocaleText>> = mapOf(
    "q_prod_budget_1_1" to mapOf(
        "zu" to QuizLocaleText("Uyibala kanjani imali esalayo yenyanga ku-Python?", "Ukukhipha izindleko eholweni kuveza okusala ngempela.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "xh" to QuizLocaleText("Uyibala njani imali eseleyo ngenyanga kwi-Python?", "Ukuthabatha iindleko kwingeniso kubonisa uqokelelo.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "af" to QuizLocaleText("Hoe bereken jy oorblywende spaargeld in Python?", "Trek uitgawes van inkomste af vir jou regte spaargeld.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "nso" to QuizLocaleText("O bala bjang poloko ya kgwedi go Python?", "Ntšha ditshenyegelo mo letsenong go bona poloko.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "tn" to QuizLocaleText("O bala jang poloko ya kgwedi mo Python?", "Ntsha ditshenyegelo mo lotsenong go bona poloko.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "st" to QuizLocaleText("O bala jwang polokelo ya kgwedi ho Python?", "Tlosa ditshenyehelo ho keno ho fumana polokelo.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "ts" to QuizLocaleText("U hlayela njhani mali leyi seleke eka Python?", "Susa swikoloto eka mali leyi nghenaka.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "ss" to QuizLocaleText("Uyibala njani imali lesalako ku-Python?", "Susa tindleko emalini lengenako.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "ve" to QuizLocaleText("Ni vhala hani tshelede yo salaho kha Python?", "Bvisani ndozwo kha mbuelo u vhona tshelede yo salaho.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "nr" to QuizLocaleText("Uyibala njani imali eseleko ku-Python?", "Susa iindleko emalini engenako.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0")),
        "sasl" to QuizLocaleText("[SASL] How to calculate savings?", "Income minus Expenses = Real Savings.", listOf("income - expenses", "income + expenses", "expenses / 2", "income * 0"))
    ),
    "q_prod_security_1_2" to mapOf(
        "zu" to QuizLocaleText("Yini okufanele uyenze uma i-SMS icela i-OTP noma i-PIN yakho?", "Amabhange awaceli i-OTP noma i-PIN nge-SMS.", listOf("Ungabelani ngayo, hlola uhlelo lwebhange", "Phendula nge-OTP", "Yithumele kubantu ongabazi", "Chofoza zonke izixhumanisi")),
        "xh" to QuizLocaleText("Ufanele wenze ntoni xa i-SMS icela i-OTP okanye i-PIN?", "Iibhanki azize zicele i-OTP nge-SMS.", listOf("Ungabelani ngayo, jonga i-app yebhanki", "Phendula nge-OTP", "Yithumele ebantwini", "Cofa zonke iilinki")),
        "af" to QuizLocaleText("Wat doen jy as 'n SMS jou OTP of bank-PIN vra?", "Banke vra nooit jou OTP of PIN per SMS nie.", listOf("Deel dit nooit, maak jou bank-app oop", "Stuur die OTP terug", "Stuur aan vreemdelinge", "Klik elke skakel")),
        "nso" to QuizLocaleText("O dira eng ge SMS e kgopela OTP goba PIN?", "Dipanka ga di kgopele OTP ka SMS.", listOf("O se ke wa e fa motho, bula app ya panka", "Phetola ka OTP", "Romela batho ba bangwe", "Tobetsa dikgokagano ka moka")),
        "tn" to QuizLocaleText("O dira eng fa SMS e kopa OTP kgotsa PIN?", "Dibanka ga di kope OTP ka SMS.", listOf("Se neye ope, bula app ya banka", "Araba ka OTP", "Romela basele", "Tobetsa dikgolagano tsotlhe")),
        "st" to QuizLocaleText("O etsa eng ha SMS e kopa OTP kapa PIN?", "Dibanka ha di kope OTP ka SMS.", listOf("Se ke wa e fana, bula app ya banka", "Araba ka OTP", "E romele ho ba bang", "Tobetsa dihokelo kaofela")),
        "ts" to QuizLocaleText("U endla yini loko SMS yi kombela OTP kumbe PIN?", "Tibanki a ti kombeli OTP hi SMS.", listOf("U nga nyiki munhu, pfula app ya banki", "Hlamula hi OTP", "Rhumela vanhu", "Cina swikhongelo hinkwaswo")),
        "ss" to QuizLocaleText("Yini lokufanele uyente uma i-SMS icela i-OTP?", "Emabhange awaceli i-OTP nge-SMS.", listOf("Ungabelani ngayo, vula i-app yebhange", "Phendvula nge-OTP", "Yitfumele kubantfu", "Chafata tonkhe tixhumanisi")),
        "ve" to QuizLocaleText("Ni ita mini arali SMS i tshi humbela OTP kana PIN?", "Bannga a dzi humbeli OTP nga SMS.", listOf("Ni songo i ṋea muthu, vulani app ya bannga", "Fhindulani nga OTP", "I rumeleni vhaṅwe", "Puṱedzani zwiṱumanyi zwoṱhe")),
        "nr" to QuizLocaleText("Yini okufanele uyenze lokha i-SMS ibawa i-OTP?", "Amabhange akabawi i-OTP nge-SMS.", listOf("Ungabelani ngayo, vula i-app yebhange", "Phendula nge-OTP", "Yithumele ebantwini", "Cindezela zoke iinhlanganiso")),
        "sasl" to QuizLocaleText("[SASL] SMS asks for OTP/PIN?", "Banks NEVER ask OTP or PIN by SMS.", listOf("Never share -> open official bank app", "Reply with OTP", "Forward to strangers", "Tap every link"))
    ),
    "q_prod_ai_prod_1_1" to mapOf(
        "zu" to QuizLocaleText("Yiziphi izigaba ezi-4 ze-prompt ephumelelayo ye-AI?", "Indima, umsebenzi, isimo nefomu kunika izimpendulo ezicacile.", listOf("Indima, Umsebenzi, Isimo, neFomu", "I-emoji eyodwa kuphela", "Ukuqagela nje", "Iphasiwedi ne-PIN")),
        "xh" to QuizLocaleText("Ziziphi iinxalenye ezi-4 ze-prompt efanelekileyo ye-AI?", "I-Role, i-Task, i-Context ne-Format zenza iimpendulo zicace.", listOf("I-Role, i-Task, i-Context, ne-Format", "I-emoji enye kuphela", "Ukuqikelela", "Iphasiwedi ne-PIN")),
        "af" to QuizLocaleText("Wat is die 4 dele van 'n produktiewe AI-opdrag?", "Rol, Taak, Konteks en Formaat lewer beter antwoorde.", listOf("Rol, Taak, Konteks en Formaat", "Net een emoji", "Raaiwerk", "Wagwoord en PIN")),
        "nso" to QuizLocaleText("Ke dikarolo dife tše 4 tša prompt ye botse ya AI?", "Role, Task, Context le Format di fa dikarabo tše botse.", listOf("Role, Task, Context le Format", "Emoji e tee fela", "Go phopholetsa", "Phasiwedi le PIN")),
        "tn" to QuizLocaleText("Ke dikarolo dife tse 4 tsa prompt e e siameng ya AI?", "Role, Task, Context le Format di tlisa dikarabo tse di tlhamaletseng.", listOf("Role, Task, Context le Format", "Emoji e le nngwe fela", "Go fopholetsa", "Phasiwete le PIN")),
        "st" to QuizLocaleText("Ke dikarolo dife tse 4 tsa prompt e ntle ya AI?", "Role, Task, Context le Format di fana ka dikarabo tse hlakileng.", listOf("Role, Task, Context le Format", "Emoji e le nngwe feela", "Ho hakanya", "Phasiwete le PIN")),
        "ts" to QuizLocaleText("Hi swihi swiphemu swa 4 swa prompt ya kahle ya AI?", "Role, Task, Context na Format swi humesa tinhlamulo leti twalaka.", listOf("Role, Task, Context na Format", "Emoji yin'we ntsena", "Ku qambha", "Phasiwedi na PIN")),
        "ss" to QuizLocaleText("Yitiphi tingaba leti-4 te-prompt lenhle ye-AI?", "I-Role, i-Task, i-Context ne-Format tiniketa timphendvulo leticacile.", listOf("Role, Task, Context, ne-Format", "I-emoji yinye kuphela", "Kucagela", "Iphasiwedi ne-PIN")),
        "ve" to QuizLocaleText("Ndi zwipiḓa zwifhio zwa 4 zwa prompt ya vhudi ya AI?", "Role, Task, Context na Format zwi bveledza phindulo dzo khwaṱhaho.", listOf("Role, Task, Context na Format", "Emoji nthihi fhedzi", "U bvumba", "Phasiwede na PIN")),
        "nr" to QuizLocaleText("Yiziphi iingaba ezi-4 ze-prompt ehle ye-AI?", "I-Role, i-Task, i-Context ne-Format zinikela iimpendulo ezicacileko.", listOf("Role, Task, Context, ne-Format", "I-emoji eyodwa kwaphela", "Ukudubela", "Iphasiwedi ne-PIN")),
        "sasl" to QuizLocaleText("[SASL] 4 parts of smart AI prompt?", "Role + Task + Context + Format = Better Output.", listOf("Role, Task, Context, Format", "Single emoji", "Random guess", "Password & PIN"))
    )
)
