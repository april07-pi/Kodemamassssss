package com.example.ui.theme

/**
 * Multilingual step translations across all 11 non-English South African official
 * languages for the 8 productive lessons added in [com.example.data.ProductiveLessonsData].
 */
private fun makeStepLocale(
    enPair: Pair<String, String> = "" to "",
    zu: StepLocaleText,
    xh: StepLocaleText,
    af: StepLocaleText,
    nso: StepLocaleText,
    tn: StepLocaleText,
    st: StepLocaleText,
    ts: StepLocaleText,
    ss: StepLocaleText,
    ve: StepLocaleText,
    nr: StepLocaleText,
    sasl: StepLocaleText
): Map<String, StepLocaleText> = mapOf(
    "zu" to zu, "xh" to xh, "af" to af, "nso" to nso, "tn" to tn,
    "st" to st, "ts" to ts, "ss" to ss, "ve" to ve, "nr" to nr, "sasl" to sasl
)

internal val curriculumProductiveSteps: Map<String, Map<String, StepLocaleText>> = mapOf(
    "prod_budget_1_s1" to makeStepLocale(
        zu = StepLocaleText("Hlela Iholo Nezindleko", "Qala inyanga ngokubhala iholo nezindleko ezibalulekile kuma-variables e-Python.", "Cindezela Run ukubala izindleko."),
        xh = StepLocaleText("Cwangcisa Ingeniso Neendleko", "Qala inyanga ngokudwelisa ingeniso neendleko ezibalulekileyo kwi-Python.", "Cofa Run ukubala iindleko."),
        af = StepLocaleText("Beplan Inkomste & Uitgawes", "Lys jou maandelikse inkomste en vaste uitgawes in Python-veranderlikes.", "Tik Run om uitgawes te bereken."),
        nso = StepLocaleText("Rera Letseno le Ditshenyegelo", "Thoma kgwedi ka go ngwala letseno le ditshenyegelo ka go Python.", "Tobetsa Run go bala ditshenyegelo."),
        tn = StepLocaleText("Rulaganya Lotseno le Ditshenyegelo", "Simolola kgwedi ka go kwala lotseno le ditshenyegelo mo Python.", "Tobetsa Run go bala ditshenyegelo."),
        st = StepLocaleText("Rera Keno le Ditshenyehelo", "Qala kgwedi ka ho ngola keno le ditshenyehelo ho Python.", "Tobetsa Run ho bala ditshenyehelo."),
        ts = StepLocaleText("Kunguhata Mali na Swikoloto", "Sungula n'hweti hi ku tsala mali na swikoloto eka Python.", "Cina Run ku hlayela swikoloto."),
        ss = StepLocaleText("Hlela Mali Netindleko", "Cala inyanga ngekubhala imali netindleko ku-Python.", "Chafata Run kubala tindleko."),
        ve = StepLocaleText("Rera Mbuelo na Ndozwo", "Thomani ṅwedzi nga u ṅwala mbuelo na ndozwo kha Python.", "Puṱedzani Run u vhala ndozwo."),
        nr = StepLocaleText("Hlela Imali Neendleko", "Thoma inyanga ngokutlola imali neendleko ku-Python.", "Cindezela Run ukubala iindleko."),
        sasl = StepLocaleText("[SASL] Plan Monthly Budget", "1. List income. 2. List rent, food, transport. 3. Add total in Python.", "Tap Run to see total.")
    ),
    "prod_invoice_1_s1" to makeStepLocale(
        zu = StepLocaleText("Dala Isihloko Se-invoyisi", "Qala irisithi yebhizinisi lakho ngesihloko se-<h1>, inombolo ye-invoyisi, nosuku.", "Hlola isihloko ku-simulator."),
        xh = StepLocaleText("Yenza Isihloko Se-invoyisi", "Qala irisi yakho ngesihloko se-<h1>, inombolo ye-invoyisi, kunye nomhla.", "Jonga isihloko kwi-simulator."),
        af = StepLocaleText("Skep die Faktuur-opskrif", "Begin jou kwitansie met jou besigheidsnaam, faktuurnommer en datum in HTML.", "Voorskou in die simulator."),
        nso = StepLocaleText("Dira Hlogo ya Invoice", "Thoma risithi ya gago ka leina la kgwebo, nomoro ya invoice le letšatši.", "Lekola hlogo ka go simulator."),
        tn = StepLocaleText("Dira Tlhogo ya Invoisiti", "Simolola risithi ka leina la kgwebo, nomoro ya invoisiti le letlha.", "Leba tlhogo mo simulator."),
        st = StepLocaleText("Etsa Hlooho ya Invoice", "Qala risithi ka lebitso la kgwebo, nomoro ya invoice le letsatsi.", "Sheba hlooho ho simulator."),
        ts = StepLocaleText("Vumba Nhlokomhaka ya Invoice", "Sungula risithi hi vito ra bindzu, nomboro ya invoice na siku.", "Vona eka simulator."),
        ss = StepLocaleText("Yenta Sihloko Se-invoice", "Cala irisithi ngeligama lebhizinisi, inombolo, nelusuku.", "Hlola ku-simulator."),
        ve = StepLocaleText("Itani Thoho ya Invoice", "Thomani risithi nga dzina ḽa bindu, nomboro na ḓuvha.", "Lingani kha simulator."),
        nr = StepLocaleText("Yenza Isihloko Se-invoice", "Thoma irisithi ngeligama lebhizinisi, inombolo, nelanga.", "Hlola ku-simulator."),
        sasl = StepLocaleText("[SASL] Invoice Header", "<h1> = Business Name | <p> = Invoice # + Date.", "Run preview in simulator.")
    ),
    "prod_excel_1_s2" to makeStepLocale(
        zu = StepLocaleText("Bala Inzuzo Yangempela", "Susa izindleko enanini lokuthengisa bese uphindaphinda ngokuthengisiwe.", "Cindezela Run ukubala inzuzo."),
        xh = StepLocaleText("Bala Inzuzo Yokwenyani", "Thabatha iindleko kwixabiso lokuthengisa uze uphindaphinde ngokuthengisiweyo.", "Cofa Run ukubala inzuzo."),
        af = StepLocaleText("Bereken Regte Wins", "Trek kosprys van verkoopprys af en maal met eenhede verkoop.", "Tik Run om wins te sien."),
        nso = StepLocaleText("Bala Poelo ya Kgonthe", "Ntšha ditshenyegelo mo thekong gomme o atiše ka palo yeo e rekišitšwego.", "Tobetsa Run go bala poelo."),
        tn = StepLocaleText("Bala Poelo ya Nnete", "Ntsha ditlhwatlhwa tsa theko mo thekisong o bo o atisa ka se se rekisitsweng.", "Tobetsa Run go bala poelo."),
        st = StepLocaleText("Bala Phaello ya Nnete", "Tlosa ditšenyehelo ho theko ya thekiso ebe o atisa ka se rekisitsweng.", "Tobetsa Run ho bala phaello."),
        ts = StepLocaleText("Hlayela Bindzu ra Xiviri", "Susa ntsengo wa ku xava eka wa ku xavisa u andzisa hi leswi xavisiweke.", "Cina Run ku vona bindzu."),
        ss = StepLocaleText("Bala Inzuzo Yangempela", "Susa tindleko enanini lekutsengisa uphindzaphindze ngekutsengisiwe.", "Chafata Run kubala inzuzo."),
        ve = StepLocaleText("Vhalani Mbuelo ya Vhukuma", "Bvisani ndozwo kha mutengo wa u rengisa ni andise nga zwo rengiswaho.", "Puṱedzani Run u vhala mbuelo."),
        nr = StepLocaleText("Bala Inzuzo Yamambala", "Susa iindleko enanini lokuthengisa uphindaphinde ngokuthengisiweko.", "Cindezela Run ukubala inzuzo."),
        sasl = StepLocaleText("[SASL] Real Profit Formula", "(Sell Price - Cost) x Quantity Sold = Real Profit.", "Tap Run to check total.")
    ),
    "prod_cv_1_s1" to makeStepLocale(
        zu = StepLocaleText("Qala Ngesihloko Namakhono", "Faka igama lakho, indima oyifunayo, idolobha, namakhono phezulu ku-CV.", "Hlola ikhadi lakho le-CV."),
        xh = StepLocaleText("Qala Ngesihloko Nezakhono", "Beka igama lakho, indima, isixeko, kunye nezakhono phezulu kwi-CV.", "Jonga ikhadi le-CV."),
        af = StepLocaleText("Begin met Opskrif & Vaardighede", "Plaas jou naam, teikenrol, stad en sleutelvaardighede boaan jou CV.", "Voorskou jou CV-opskrif."),
        nso = StepLocaleText("Thoma ka Hlogo le Bokgoni", "Bea leina la gago, mošomo, toropo le bokgoni godimo ga CV.", "Lekola hlogo ya CV."),
        tn = StepLocaleText("Simolola ka Tlhogo le Bokgoni", "Baya leina, tiro, toropo le bokgoni kwa godimo ga CV.", "Leba tlhogo ya CV."),
        st = StepLocaleText("Qala ka Hlooho le Tsebo", "Beha lebitso, mosebetsi, toropo le tsebo hodimo ho CV.", "Sheba hlooho ya CV."),
        ts = StepLocaleText("Sungula hi Nhlokomhaka na Vuswikoti", "Veka vito, ntirho, doroba na vuswikoti ehenhla ka CV.", "Vona khadi ra CV."),
        ss = StepLocaleText("Cala Ngesihloko Nemakhono", "Faka ligama lakho, umsebenti, lidolobha, nemakhono etulu ku-CV.", "Hlola likhadi le-CV."),
        ve = StepLocaleText("Thomani nga Thoho na Vhukoni", "Vheani dzina, mushumo, ḓorobo na vhukoni nṱha ha CV.", "Vhonani thoho ya CV."),
        nr = StepLocaleText("Thoma Ngesihloko Namakghono", "Faka igama lakho, umsebenzi, idorobha namakghono phezulu ku-CV.", "Hlola ikhadi le-CV."),
        sasl = StepLocaleText("[SASL] CV Header Card", "Top of CV: Name + Role + City + Key Tech Skills.", "Preview your CV card.")
    ),
    "prod_whatsapp_1_s2" to makeStepLocale(
        zu = StepLocaleText("Hlela Umyalezo We-WhatsApp", "Sebenzisa ama-backticks e-JavaScript ukudala isifinyezo se-oda esicacile.", "Cindezela Run ukubona umyalezo."),
        xh = StepLocaleText("Yila Umyalezo We-WhatsApp", "Sebenzisa ama-backticks kwi-JavaScript ukwenza isishwankathelo se-oda.", "Cofa Run ukubona umyalezo."),
        af = StepLocaleText("Formateer WhatsApp-Opsomming", "Gebruik sjabloonlettergrepe in JavaScript vir 'n foutlose bestellingsboodskap.", "Tik Run om te voorskou."),
        nso = StepLocaleText("Hlaola Molaetša wa WhatsApp", "Diriša di-backtick go JavaScript go bopa molaetša o mobotse wa odara.", "Tobetsa Run go bona molaetša."),
        tn = StepLocaleText("Baakanya Molaetsa wa WhatsApp", "Dirisa di-backtick mo JavaScript go dira tshobokanyo ya odara.", "Tobetsa Run go bona molaetsa."),
        st = StepLocaleText("Hlophisa Molaetsa wa WhatsApp", "Sebedisa di-backtick ho JavaScript ho etsa kakaretso ya odara.", "Tobetsa Run ho bona molaetsa."),
        ts = StepLocaleText("Lulamisa Rungula ra WhatsApp", "Tirhisa ti-backtick eka JavaScript ku vumba rungula ra odara.", "Cina Run ku vona rungula."),
        ss = StepLocaleText("Hlela Umyalezo We-WhatsApp", "Sebentisa ema-backtick ku-JavaScript kwenta sifinyeto se-oda.", "Chafata Run kubona umyalezo."),
        ve = StepLocaleText("Dzudzanyani Mulaedza wa WhatsApp", "Shumisani backticks kha JavaScript u ita tshifanyiso tsha odara.", "Puṱedzani Run u vhona mulaedza."),
        nr = StepLocaleText("Hlela Umlayezo We-WhatsApp", "Sebenzisa ama-backticks ku-JavaScript ukwenza isifinyezo se-oda.", "Cindezela Run ukubona umlayezo."),
        sasl = StepLocaleText("[SASL] WhatsApp Order Message", "Use backticks (` `) to merge Customer + Item + Total.", "Tap Run to preview message.")
    ),
    "prod_security_1_s2" to makeStepLocale(
        zu = StepLocaleText("Bona Izixhumanisi Ezikhohlisayo", "Hlola igama lewebhusayithi ngaphambi kokuchofoza futhi ungabelani nge-OTP noma i-PIN.", "Funda izimpawu zokukhwabanisa."),
        xh = StepLocaleText("Qaphela Iilinki Zobuqhetseba", "Jonga idomeyini ngaphambi kokucofa kwaye ungaze wabelane nge-OTP okanye i-PIN.", "Funda imiqondiso yokhuseleko."),
        af = StepLocaleText("Herken Uitvisskakels", "Gaan die webadres na voor jy klik en deel nooit 'n OTP of bank-PIN nie.", "Hersien die veiligheidsreël."),
        nso = StepLocaleText("Bona Dikgokagano tša Boradia", "Hlola aterese ya wepsaete pele o tobetsa gomme o se ke wa fa motho OTP.", "Bala melao ya polokego."),
        tn = StepLocaleText("Lemoga Dikgolagano tsa Tsietso", "Tlhatlhoba aterese pele o tobetsa mme o se neye ope OTP kgotsa PIN.", "Bala melao ya tshireletso."),
        st = StepLocaleText("Bona Dihokelo tsa Bomenemene", "Hlahloba aterese pele o tobetsa mme o se ke wa fana ka OTP kapa PIN.", "Bala melao ya tshireletso."),
        ts = StepLocaleText("Vona Swikhongelo swa Vuxisi", "Kambela web address u nga si cina naswona u nga nyiki munhu OTP.", "Hlaya milawu ya vuhlayiseki."),
        ss = StepLocaleText("Bona Tixhumanisi Letikhohlisako", "Hlola ligama lewebhusayithi ngaphambi kwekuchafata ungabelani nge-OTP.", "Fundza timphawu tekuvikeleka."),
        ve = StepLocaleText("Ṱalukanyani Zwitumanyi zwa Vhufhura", "Lavhelesani ḓiresi ni sa athu puṱedza nahone ni songo ṋea muthu OTP.", "Vhalani milayo ya tsireledzo."),
        nr = StepLocaleText("Bona Iinhlanganiso Ezikhohlisako", "Hlola igama lewebhusayithi ngaphambi kokuchofoza ungabelani nge-OTP.", "Funda imithetho yokuphepha."),
        sasl = StepLocaleText("[SASL] Stop Phishing Links", "Check URL carefully. Urgent SMS? Open official app. NEVER share OTP/PIN.", "Read safety rule.")
    ),
    "prod_tasks_1_s2" to makeStepLocale(
        zu = StepLocaleText("Bala Iphesenti Losuku", "Hlukanisa imisebenzi ephothuliwe ngesamba ukuze ubone intuthuko yakho.", "Cindezela Run ukubona iphesenti."),
        xh = StepLocaleText("Bala Ipesenti Yosuku", "Yahlula imisebenzi egqityiweyo ngexabiso elipheleleyo ukubona inkqubela.", "Cofa Run ukubona ipesenti."),
        af = StepLocaleText("Bereken Daaglikse Persentasie", "Deel voltooide take deur die totaal om jou vordering te meet.", "Tik Run om % te bereken."),
        nso = StepLocaleText("Bala Phesente ya Letšatši", "Arola mešomo ye e phethilwego ka palomoka go bona tšwelopele.", "Tobetsa Run go bona phesente."),
        tn = StepLocaleText("Bala Phesente ya Letsatsi", "Kgaoganya ditiro tse di feditsweng ka palogotlhe go bona tswelelopele.", "Tobetsa Run go bona phesente."),
        st = StepLocaleText("Bala Phesente ya Letsatsi", "Arola mesebetsi e phethilweng ka palo yohle ho bona tswelopele.", "Tobetsa Run ho bona phesente."),
        ts = StepLocaleText("Hlayela Phesente ya Siku", "Ava mintirho leyi hetiweke hi nhlayo hinkwayo ku vona nhluvuko.", "Cina Run ku vona phesente."),
        ss = StepLocaleText("Bala Liphesenti Lelusuku", "Yehlukanisa imisebenti lephotsuliwe ngesamba kubona inchubekela phambili.", "Chafata Run kubona liphesenti."),
        ve = StepLocaleText("Vhalani Phesenthe ya Ḓuvha", "Kovhani mishumo yo fhelaho nga ṱhoḓea yoṱhe u vhona mvelaphanḓa.", "Puṱedzani Run u vhona phesenthe."),
        nr = StepLocaleText("Bala Iphesenti Lelanga", "Hlukanisa imisebenzi ephelileko ngesamba ukubona ituthuko.", "Cindezela Run ukubona iphesenti."),
        sasl = StepLocaleText("[SASL] Daily Progress %", "done / total x 100 = Your Daily Progress %.", "Tap Run to compute %.")
    ),
    "prod_ai_prod_1_s1" to makeStepLocale(
        zu = StepLocaleText("Sebenzisa Ifomula Ye-Prompt Ezi-4", "Hlanganisa Indima (Role), Umsebenzi (Task), Isimo (Context), neFomu (Format).", "Funda lesi sakhiwo se-prompt."),
        xh = StepLocaleText("Sebenzisa Ifomula Enezigaqa ezi-4", "Dibanisa i-Role, i-Task, i-Context, kunye ne-Format kwi-prompt yakho.", "Funda esi sakhelo se-prompt."),
        af = StepLocaleText("Gebruik die 4-Deel Opdragformule", "Kombineer Rol, Taak, Konteks en Formaat vir beter AI-antwoorde.", "Bestudeer die 4-deel voorbeeld."),
        nso = StepLocaleText("Diriša Fomula ya Dikarolo tše 4", "Kopanya Role, Task, Context le Format go hwetša dikarabo tše kaone.", "Ithute sebopego sa prompt."),
        tn = StepLocaleText("Dirisa Fomula ya Dikarolo tse 4", "Kopanya Role, Task, Context le Format mo dipotsong tsa gago tsa AI.", "Ithute sebopego sa prompt."),
        st = StepLocaleText("Sebedisa Fomula ya Dikarolo tse 4", "Kopanya Role, Task, Context le Format ho fumana dikarabo tse ntle.", "Ithute sebopeho sa prompt."),
        ts = StepLocaleText("Tirhisa Fomula ya Swiphemu swa 4", "Hlanganisa Role, Task, Context na Format eka swivutiso swa AI.", "Dyondza xivumbeko lexi."),
        ss = StepLocaleText("Sebentisa Ifomula Yetingaba leti-4", "Hlanganisa i-Role, i-Task, i-Context, ne-Format ku-prompt yakho.", "Fundza lesakhiwo."),
        ve = StepLocaleText("Shumisani Fomula ya Zwipiḓa zwa 4", "Ṱanganyani Role, Task, Context na Format kha mbudziso dza AI.", "Gudani tshivhumbeo itshi."),
        nr = StepLocaleText("Sebenzisa Ifomula Yezigaba ezi-4", "Hlanganisa i-Role, i-Task, i-Context ne-Format ku-prompt yakho.", "Funda lesi sakhiwo."),
        sasl = StepLocaleText("[SASL] 4-Part AI Prompt", "1. ROLE  2. TASK  3. CONTEXT  4. FORMAT = Smart AI Reply.", "Read the 4 blocks.")
    )
)
