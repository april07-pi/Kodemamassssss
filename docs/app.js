(function () {
  "use strict";

  var languages = [
    {
      code: "en",
      name: "English",
      badge: "Coded in English",
      offline: "Offline mode active: all 36 lessons, simulator exercises, and multilingual guides work without data.",
      replies: {
        python: "Python makes budgets, stokvel payouts, and stock math simple: 'income = 5000; expenses = 3200; print(\"Savings: R\", income - expenses)'.",
        html: "HTML builds the structure of every web page and invoice. Use <h1> for main titles, <p> for text, <table> for receipts, and <button> for actions.",
        ai: "For productive AI results, include 4 parts: Role, Task, Context (South African business/study details), and Format (list, table, or message).",
        security: "Protect your accounts: use long unique passphrases, turn on 2FA, check links before clicking, and never share OTPs or bank PINs."
      }
    },
    {
      code: "zu",
      name: "isiZulu",
      badge: "Kufundwe ngesiZulu",
      offline: "Imodi engaxhunyiwe ku-inthanethi iyasebenza: zonke izifundo ezingama-36 ne-simulator zisebenza ngaphandle kwedatha.",
      replies: {
        python: "Yebo Mama! I-Python ilula kakhulu ezibalweni zesabelomali ne-stokvel: 'mali = 5000; izindleko = 3200; print(\"Okusele: R\", mali - izindleko)'.",
        html: "Yebo Mama! I-HTML yakha uhlaka lwewebhusayithi ne-invoyisi. Sebenzisa u-<h1> ngesihloko, u-<p> ngombhalo, u-<table> ngerisithi, no-<button> ngezinkinobho.",
        ai: "Yebo Mama! Uma usebenzisa i-AI, bhala izinto ezi-4: Indima (Role), Umsebenzi (Task), Isimo sebhizinisi lakho (Context), nefomu lempendulo (Format).",
        security: "Yebo Mama! Zivikele ku-inthanethi: sebenzisa amaphasiwedi amade ahlukile, vula i-2FA, hlola izixhumanisi, futhi unganikezi muntu i-OTP noma i-PIN."
      }
    },
    {
      code: "xh",
      name: "isiXhosa",
      badge: "Kufundwe ngesiXhosa",
      offline: "Imodi engekhoyo kwi-intanethi iyasebenza: zonke izifundo ezingama-36 ne-simulator zisebenza ngaphandle kwedatha.",
      replies: {
        python: "Ewe Mama! I-Python yenza uhlahlo-lwabiwo-mali kunye ne-stokvel zibe lula: 'ingeniso = 5000; iindleko = 3200; print(\"Okuqokelelweyo: R\", ingeniso - iindleko)'.",
        html: "Ewe Mama! I-HTML yakha isakhelo sewebhusayithi ne-invoyisi. Sebenzisa u-<h1> ngesihloko, u-<p> ngeteksti, u-<table> ngerisithi, no-<button> ngamaqhosha.",
        ai: "Ewe Mama! Ukufumana iimpendulo ezingcono kwi-AI, chaza i-Role, i-Task, i-Context yeshishini lakho, kunye ne-Format oyifunayo.",
        security: "Ewe Mama! Zikhusele kwi-intanethi: sebenzisa amagama okugqitha amade, vula i-2FA, uze ungaze wabelane nge-OTP okanye i-PIN yakho."
      }
    },
    {
      code: "af",
      name: "Afrikaans",
      badge: "Gekodeer in Afrikaans",
      offline: "Vanlyn-modus is aktief: al 36 lesse en die simulator werk sonder data.",
      replies: {
        python: "Goeie vraag, Mama! Python maak begrotings en stokvel-berekeninge eenvoudig: 'inkomste = 5000; uitgawes = 3200; print(\"Spaargeld: R\", inkomste - uitgawes)'.",
        html: "Goeie vraag, Mama! HTML bou die struktuur van elke webblad en faktuur. Gebruik <h1> vir opskrifte, <p> vir teks, <table> vir kwitansies, en <button> vir knoppies.",
        ai: "Goeie vraag, Mama! Sluit 4 dele in jou AI-opdrag in: Rol, Taak, Konteks (jou besigheid/studie), en Formaat (lys, tabel of e-pos).",
        security: "Goeie vraag, Mama! Bly veilig aanlyn: gebruik lang unieke wagwoorde, aktiveer 2FA, kyk eers na skakels, en deel nooit jou OTP of bank-PIN nie."
      }
    },
    {
      code: "nso",
      name: "Sepedi",
      badge: "Go ngwadilwe ka Sepedi",
      offline: "Mokgwa wa ka ntle ga inthanete o a šoma: dithuto ka moka tše 36 le simulator di šoma ntle le data.",
      replies: {
        python: "Dumela Mme! Python e dira dipalo tša tekanyetšo le stokvel go ba bonolo: 'letseno = 5000; ditshenyegelo = 3200; print(\"Poloko: R\", letseno - ditshenyegelo)'.",
        html: "Dumela Mme! HTML e aga sebopego sa wepsaete le invoice. Diriša <h1> go dihlogo, <p> go mongwalo, <table> go risithi, le <button> go dikgobo.",
        ai: "Dumela Mme! Gore o hwetše dikarabo tše kaone go AI, bolela Tema (Role), Mošomo (Task), Maemo (Context), le Sebopego (Format).",
        security: "Dumela Mme! Itšhireletše inthaneteng: diriša mantšu a sephiri a matelele, bula 2FA, gomme o se ke wa fa motho OTP goba PIN ya panka."
      }
    },
    {
      code: "tn",
      name: "Setswana",
      badge: "Go kwadilwe ka Setswana",
      offline: "Mokgwa wa kwa ntle ga inthanete o a dira: dithuto tsotlhe tse 36 le simulator di dira kwa ntle ga data.",
      replies: {
        python: "Dumela Mme! Python e dira dipalo tsa tekanyetso le stokvel go nna bonolo: 'lotseno = 5000; ditshenyegelo = 3200; print(\"Poloko: R\", lotseno - ditshenyegelo)'.",
        html: "Dumela Mme! HTML e aga sebopego sa tsebe ya webo le invoisiti. Dirisa <h1> go ditlhogo, <p> go mokwalo, <table> go risithi, le <button> go dikonopo.",
        ai: "Dumela Mme! Go bona dikarabo tse di molemo mo AI, tlhalosa Role, Task, Context ya kgwebo ya gago, le Format e o e batlang.",
        security: "Dumela Mme! Itshireletse mo inthaneteng: dirisa diphasiwete tse ditelele, bula 2FA, mme o se neye ope OTP kgotsa PIN ya banka."
      }
    },
    {
      code: "st",
      name: "Sesotho",
      badge: "Ho ngotswe ka Sesotho",
      offline: "Mokgwa wa offline o a sebetsa: dithuto kaofela tse 36 le simulator di sebetsa ntle le data.",
      replies: {
        python: "Dumela Mme! Python e nolofatsa dipalo tsa tekanyetso le stokvel: 'keno = 5000; ditshenyehelo = 3200; print(\"Polokelo: R\", keno - ditshenyehelo)'.",
        html: "Dumela Mme! HTML e haha sebopeho sa wepsaete le invoice. Sebedisa <h1> bakeng sa dihlooho, <p> bakeng sa mongolo, <table> bakeng sa risithi, le <button> bakeng sa dikonopo.",
        ai: "Dumela Mme! Ho fumana dikarabo tse matla ho AI, bolela Role, Task, Context ya kgwebo ya hao, le Format eo o e batlang.",
        security: "Dumela Mme! Itshireletse marang-rang: sebedisa diphasiwete tse telele, bulela 2FA, mme o se ke wa arolelana ka OTP kapa PIN."
      }
    },
    {
      code: "ts",
      name: "Xitsonga",
      badge: "Swi tsariwe hi Xitsonga",
      offline: "Ndlela ya offline ya tirha: tidyondzo hinkwato ta 36 na simulator swi tirha handle ka data.",
      replies: {
        python: "Avuxeni Manana! Python yi olovisa tinhlayo ta bajete na stokvel: 'mali = 5000; swikoloto = 3200; print(\"Le'yi seleke: R\", mali - swikoloto)'.",
        html: "Avuxeni Manana! HTML yi aka xivumbeko xa website na invoice. Tirhisa <h1> eka nhlokomhaka, <p> eka marito, <table> eka risithi, na <button> eka swibathini.",
        ai: "Avuxeni Manana! Eka AI vula Role, Task, Context ya bindzu ra wena, na Format leyi u yi lavaka leswaku u kuma nhlamulo yo tlhariha.",
        security: "Avuxeni Manana! Tisirhelele eka inthanete: tirhisa maphasiwedi yo leha, pfula 2FA, u nga nyiki munhu OTP kumbe PIN ya banki."
      }
    },
    {
      code: "ss",
      name: "siSwati",
      badge: "Kufundzwe ngesiSwati",
      offline: "Imodi lengakaxhunywa iyasebenta: tonkhe tifundvo letingu-36 ne-simulator tisebenta ngaphandle kwedatha.",
      replies: {
        python: "Yebo Make! I-Python yenta tibalo tesabelomali ne-stokvel tibe melula: 'mali = 5000; tindleko = 3200; print(\"Lokusala: R\", mali - tindleko)'.",
        html: "Yebo Make! I-HTML yakha luhlaka lwewebhusayithi ne-invoice. Sebentisa u-<h1> ngesihloko, u-<p> ngembhalo, u-<table> ngerisithi, na-<button> ngetinkinobho.",
        ai: "Yebo Make! Kute utfole imphendvulo lenhle ku-AI, faka i-Role, i-Task, i-Context yebhizinisi lakho, ne-Format loyifunako.",
        security: "Yebo Make! Tivikele ku-inthanethi: sebentisa emaphasiwedi lamadze, vula i-2FA, unganiki muntfu i-OTP nome i-PIN."
      }
    },
    {
      code: "ve",
      name: "Tshivenda",
      badge: "Ho ṅwaliwa nga Tshivenda",
      offline: "Maitele a offline a khou shuma: ngudo dzothe dza 36 na simulator zwi shuma hu si na data.",
      replies: {
        python: "Aa Vho-Mama! Python i leludza mbalo dza bajete na stokvel: 'mbuelo = 5000; ndozwo = 3200; print(\"Zwo salaho: R\", mbuelo - ndozwo)'.",
        html: "Aa Vho-Mama! HTML i fhaṱa tshivhumbeo tsha webusaiti na invoice. Shumisani <h1> kha thoho, <p> kha maipfi, <table> kha risithi, na <button> kha zwibathini.",
        ai: "Aa Vho-Mama! Kha AI ṱalutshedzani Role, Task, Context ya bindu ḽaṋu, na Format ine na i ṱoḓa.",
        security: "Aa Vho-Mama! Ḓitsireledzeni kha inthanethe: shumisani phasiwede ndapfu, vulani 2FA, ni songo ṋea muthu OTP kana PIN."
      }
    },
    {
      code: "nr",
      name: "isiNdebele",
      badge: "Kufundwe ngesiNdebele",
      offline: "Imodi engakaxhunywa iyasebenza: zoke iimfundo ezima-36 ne-simulator zisebenza ngaphandle kwedatha.",
      replies: {
        python: "Lotjhani Mama! I-Python yenza iimbalo zesabelomali ne-stokvel zibe lula: 'imali = 5000; iindleko = 3200; print(\"Okuseleko: R\", imali - iindleko)'.",
        html: "Lotjhani Mama! I-HTML yakha isakhiwo sewebhusayithi ne-invoice. Sebenzisa u-<h1> ngesihloko, u-<p> ngomtlolo, u-<table> ngerisithi, no-<button> ngeenbhadini.",
        ai: "Lotjhani Mama! Bona uthole iimpendulo ezihle ku-AI, faka i-Role, i-Task, i-Context yebhizinisi lakho, ne-Format oyifunako.",
        security: "Lotjhani Mama! Zivikele ku-inthanethi: sebenzisa amaphasiwedi amade, vula i-2FA, ungatjeli muntu i-OTP namkha i-PIN."
      }
    },
    {
      code: "sasl",
      name: "SASL",
      badge: "[SASL] Visual Guide",
      offline: "[OFFLINE] All 36 lessons + simulator work without data.",
      replies: {
        python: "[SASL VISUAL GUIDE]\n1. Python = Simple Math & Budget.\n2. income = 5000 | expenses = 3200 | savings = income - expenses.\n3. Output: R1800 saved!",
        html: "[SASL VISUAL GUIDE]\n1. HTML = Page bones / structure.\n2. <h1> = Big Title | <p> = Text | <table> = Invoice | <button> = Tap button.",
        ai: "[SASL VISUAL GUIDE]\n4 Prompt Blocks:\n1. ROLE -> 2. TASK -> 3. CONTEXT -> 4. FORMAT.",
        security: "[SASL VISUAL GUIDE]\nSTOP Scams:\n1. Long password | 2. Turn ON 2FA | 3. Check link | 4. NEVER share OTP or PIN."
      }
    }
  ];

  var topics = [
    { key: "python", label: "Python & Budget" },
    { key: "html", label: "HTML & Invoices" },
    { key: "ai", label: "AI Prompts" },
    { key: "security", label: "Digital Safety" }
  ];

  var activeLang = "zu";
  var activeTopic = "python";

  var langPillsEl = document.getElementById("lang-pills");
  var topicPillsEl = document.getElementById("topic-pills");
  var selectedLangBadge = document.getElementById("selected-lang-badge");
  var selectedTopicLabel = document.getElementById("selected-topic-label");
  var selectedReplyText = document.getElementById("selected-reply-text");
  var selectedOfflineNote = document.getElementById("selected-offline-note");
  var heroLangLabel = document.getElementById("hero-lang-label");
  var heroAiReply = document.getElementById("hero-ai-reply");

  var nameInput = document.getElementById("learner-name-input");
  var conceptSelect = document.getElementById("learner-concept-select");
  var cardLangSelect = document.getElementById("learner-lang-select");
  var cardBadge = document.getElementById("card-badge");
  var cardHeadline = document.getElementById("card-headline");
  var yearEl = document.getElementById("current-year");

  function findLanguage(code) {
    for (var i = 0; i < languages.length; i += 1) {
      if (languages[i].code === code) {
        return languages[i];
      }
    }
    return languages[0];
  }

  function findTopic(key) {
    for (var i = 0; i < topics.length; i += 1) {
      if (topics[i].key === key) {
        return topics[i];
      }
    }
    return topics[0];
  }

  function renderInteractivePanel() {
    var lang = findLanguage(activeLang);
    var topic = findTopic(activeTopic);

    selectedLangBadge.textContent = lang.name + " (" + lang.code + ")";
    selectedTopicLabel.textContent = topic.label;
    selectedReplyText.textContent = lang.replies[topic.key];
    selectedOfflineNote.textContent = lang.offline;

    heroLangLabel.textContent = lang.name;
    heroAiReply.textContent = lang.replies.python;

    var langButtons = langPillsEl.querySelectorAll("button");
    for (var i = 0; i < langButtons.length; i += 1) {
      var isCurrent = langButtons[i].getAttribute("data-lang") === activeLang;
      langButtons[i].classList.toggle("active", isCurrent);
      langButtons[i].setAttribute("aria-selected", isCurrent ? "true" : "false");
    }

    var topicButtons = topicPillsEl.querySelectorAll("button");
    for (var j = 0; j < topicButtons.length; j += 1) {
      var isTopic = topicButtons[j].getAttribute("data-topic") === activeTopic;
      topicButtons[j].classList.toggle("topic-active", isTopic);
    }
  }

  function renderMilestoneCard() {
    var rawName = nameInput.value.trim();
    var learnerName = rawName.length > 0 ? rawName : "Thandi";
    var concept = conceptSelect.value;
    var lang = findLanguage(cardLangSelect.value);

    cardBadge.textContent = lang.badge;
    cardHeadline.textContent = learnerName + " finished " + concept + " in " + lang.name;
  }

  for (var i = 0; i < languages.length; i += 1) {
    var lang = languages[i];
    var btn = document.createElement("button");
    btn.type = "button";
    btn.className = "pill-btn";
    btn.setAttribute("role", "tab");
    btn.setAttribute("data-lang", lang.code);
    btn.textContent = lang.name;
    btn.addEventListener("click", (function (code) {
      return function () {
        activeLang = code;
        renderInteractivePanel();
      };
    })(lang.code));
    langPillsEl.appendChild(btn);

    var opt = document.createElement("option");
    opt.value = lang.code;
    opt.textContent = lang.name;
    if (lang.code === "zu") {
      opt.selected = true;
    }
    cardLangSelect.appendChild(opt);
  }

  for (var t = 0; t < topics.length; t += 1) {
    var topic = topics[t];
    var tBtn = document.createElement("button");
    tBtn.type = "button";
    tBtn.className = "pill-btn";
    tBtn.setAttribute("data-topic", topic.key);
    tBtn.textContent = topic.label;
    tBtn.addEventListener("click", (function (key) {
      return function () {
        activeTopic = key;
        renderInteractivePanel();
      };
    })(topic.key));
    topicPillsEl.appendChild(tBtn);
  }

  nameInput.addEventListener("input", renderMilestoneCard);
  conceptSelect.addEventListener("change", renderMilestoneCard);
  cardLangSelect.addEventListener("change", renderMilestoneCard);

  if (yearEl) {
    yearEl.textContent = String(new Date().getFullYear());
  }

  renderInteractivePanel();
  renderMilestoneCard();
})();
