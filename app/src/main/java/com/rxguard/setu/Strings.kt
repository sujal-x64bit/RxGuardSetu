package com.rxguard.setu

// Order of every list: English, Hindi, Marathi.
val words = mapOf(
  "offline" to listOf("Offline database", "ऑफ़लाइन डेटाबेस", "ऑफलाइन डेटाबेस"),
  "sample" to listOf("SAMPLE DATA only", "केवल नमूना डेटा", "फक्त नमुना डेटा"),
  "imported" to listOf("Includes imported records (not verified)", "आयातित रिकॉर्ड शामिल (सत्यापित नहीं)", "आयात केलेल्या नोंदी आहेत (पडताळणी नाही)"),
  "checks" to listOf("Checks", "जाँच", "तपासण्या"),
  "hits" to listOf("Matches", "मिलान", "जुळणी"),
  "near" to listOf("Near", "आंशिक", "अंशतः"),
  "database" to listOf("Database", "डेटाबेस", "डेटाबेस"),
  "latest" to listOf("Newest record date", "नवीनतम रिकॉर्ड तिथि", "नवीनतम नोंदीची तारीख"),
  "incomplete" to listOf("Not an official or complete list.", "यह आधिकारिक या पूर्ण सूची नहीं है।", "ही अधिकृत किंवा पूर्ण यादी नाही."),
  "import" to listOf("Import recall CSV", "रिकॉल CSV जोड़ें", "रिकॉल CSV आयात करा"),
  "how" to listOf("How to check", "कैसे जाँचें", "कसे तपासावे"),
  "steps" to listOf(
    "1. Scan the pack\n2. Correct any mistakes\n3. Tap Verify",
    "1. पैक स्कैन करें\n2. गलतियाँ सुधारें\n3. जाँचें दबाएँ",
    "1. पाकीट स्कॅन करा\n2. चुका दुरुस्त करा\n3. तपासा दाबा",
  ),
  "EXPIRED" to listOf("EXPIRED: do not use this medicine.", "समाप्ति तिथि बीत चुकी है: इस दवा का उपयोग न करें।", "मुदत संपली आहे: हे औषध वापरू नका."),
  "UNREAD" to listOf("Expiry not checked. Read the date on the pack.", "समाप्ति तिथि जाँची नहीं गई। पैक पर तारीख देखें।", "मुदत तपासली नाही. पाकिटावरील तारीख पाहा."),
  "home" to listOf("Home", "होम", "मुख्य"),
  "scan" to listOf("Scan", "स्कैन", "स्कॅन"),
  "db" to listOf("Recalls", "रिकॉल", "रिकॉल"),
  "log" to listOf("History", "इतिहास", "इतिहास"),
  "capture" to listOf("Capture label", "फ़ोटो लें", "फोटो घ्या"),
  "name" to listOf("Medicine name", "दवा का नाम", "औषधाचे नाव"),
  "batch" to listOf("Batch number", "बैच नंबर", "बॅच क्रमांक"),
  "exp" to listOf("Expiry", "समाप्ति तिथि", "कालबाह्यता"),
  "verify" to listOf("Verify", "जाँचें", "तपासा"),
  "speak" to listOf("Read aloud", "सुनें", "ऐका"),
  "MATCH" to listOf(
    "MATCH: listed in the recall data. Do not use; consult a pharmacist.",
    "मिलान: रिकॉल सूची में है। उपयोग न करें; फार्मासिस्ट से पूछें।",
    "जुळले: रिकॉल यादीत आहे. वापरू नका; फार्मासिस्टला विचारा.",
  ),
  "NEAR_MATCH" to listOf(
    "NEAR MATCH: not confirmed. Check the label and ask a pharmacist.",
    "आंशिक मिलान: पुष्टि नहीं। लेबल जाँचें और फार्मासिस्ट से पूछें।",
    "अंशतः जुळले: खात्री नाही. लेबल तपासा आणि फार्मासिस्टला विचारा.",
  ),
  "NOT_LISTED" to listOf(
    "NOT LISTED: this does NOT mean the medicine is safe.",
    "सूची में नहीं: इसका अर्थ यह नहीं कि दवा सुरक्षित है।",
    "यादीत नाही: याचा अर्थ औषध सुरक्षित आहे असा नाही.",
  ),
  "tagline" to listOf(
    "Compare a pack with recall records",
    "पैक की तुलना रिकॉल रिकॉर्ड से करें",
    "पाकिटाची तुलना रिकॉल नोंदींशी करा",
  ),
  "scan_pack" to listOf("Scan a pack", "पैक स्कैन करें", "पाकीट स्कॅन करा"),
  "recent" to listOf("Recent checks", "हाल की जाँच", "अलीकडील तपासण्या"),
  "see_all" to listOf("See history", "पूरा इतिहास", "संपूर्ण इतिहास"),
  "no_history" to listOf(
    "No checks yet. Scan a pack to start.",
    "अभी कोई जाँच नहीं। शुरू करने के लिए पैक स्कैन करें।",
    "अजून तपासणी नाही. सुरू करण्यासाठी पाकीट स्कॅन करा.",
  ),
  "no_results" to listOf(
    "No recalls match this search.",
    "इस खोज से कोई रिकॉल नहीं मिला।",
    "या शोधाशी जुळणारा रिकॉल नाही.",
  ),
  "empty_db" to listOf(
    "No recall records are loaded yet.",
    "अभी कोई रिकॉल रिकॉर्ड लोड नहीं है।",
    "अजून रिकॉल नोंदी लोड झालेल्या नाहीत.",
  ),
  "ocr" to listOf(
    "Text read from the photo. Compare it with the pack.",
    "फोटो से पढ़ा गया पाठ। इसे पैक से मिलाएँ।",
    "फोटोतून वाचलेला मजकूर. तो पाकिटाशी जुळवा.",
  ),
  "batch_hint" to listOf(
    "Type the batch number exactly as printed on the pack.",
    "पैक पर छपा बैच नंबर ज्यों का त्यों लिखें।",
    "पाकिटावर छापलेला बॅच क्रमांक तसाच लिहा.",
  ),
  "exp_hint" to listOf(
    "Optional. Example: 12/2026 or 2026-12-31.",
    "वैकल्पिक। उदाहरण: 12/2026 या 2026-12-31।",
    "ऐच्छिक. उदाहरण: 12/2026 किंवा 2026-12-31.",
  ),
  "need_batch" to listOf(
    "Enter a batch number to verify.",
    "जाँच के लिए बैच नंबर लिखें।",
    "तपासण्यासाठी बॅच क्रमांक लिहा.",
  ),
  "need_records" to listOf(
    "Recall records are still loading.",
    "रिकॉल रिकॉर्ड अभी लोड हो रहे हैं।",
    "रिकॉल नोंदी अजून लोड होत आहेत.",
  ),
  "checked_n" to listOf("records checked", "रिकॉर्ड जाँचे गए", "नोंदी तपासल्या"),
  "voice_missing" to listOf(
    "Voice for this language is not installed on this phone.",
    "इस भाषा की आवाज़ इस फ़ोन पर इंस्टॉल नहीं है।",
    "या भाषेचा आवाज या फोनवर स्थापित नाही.",
  ),
  "import_ok" to listOf(
    "Imported %d rows. Sample records are still included.",
    "%d पंक्तियाँ जोड़ी गईं। नमूना रिकॉर्ड अभी भी शामिल हैं।",
    "%d ओळी आयात केल्या. नमुना नोंदी अजून समाविष्ट आहेत.",
  ),
  "import_bad" to listOf(
    "Import rejected: check the header, empty fields and dates (YYYY-MM-DD).",
    "आयात अस्वीकृत: शीर्षक, खाली फ़ील्ड और तिथियाँ (YYYY-MM-DD) जाँचें।",
    "आयात नाकारला: शीर्षक, रिकामी क्षेत्रे आणि तारखा (YYYY-MM-DD) तपासा.",
  ),
  "import_fail" to listOf("Could not read the file.", "फ़ाइल पढ़ी नहीं जा सकी।", "फाईल वाचता आली नाही."),
  "camera_denied" to listOf(
    "Camera permission is needed to photograph the label.",
    "लेबल की फ़ोटो के लिए कैमरा अनुमति ज़रूरी है।",
    "लेबलचा फोटो घेण्यासाठी कॅमेरा परवानगी आवश्यक आहे.",
  ),
  "settings" to listOf("Open app settings", "ऐप सेटिंग खोलें", "अॅप सेटिंग्ज उघडा"),
  "reading" to listOf("Reading label…", "लेबल पढ़ा जा रहा है…", "लेबल वाचले जात आहे…"),
  "no_text" to listOf(
    "No text found. Try again in better light.",
    "कोई पाठ नहीं मिला। बेहतर रोशनी में फिर कोशिश करें।",
    "मजकूर सापडला नाही. अधिक प्रकाशात पुन्हा प्रयत्न करा.",
  ),
  "ocr_fail" to listOf(
    "The photo could not be read. Try again.",
    "फ़ोटो पढ़ी नहीं जा सकी। फिर कोशिश करें।",
    "फोटो वाचता आला नाही. पुन्हा प्रयत्न करा.",
  ),
  "capture_fail" to listOf(
    "The photo could not be taken. Try again.",
    "फ़ोटो नहीं ली जा सकी। फिर कोशिश करें।",
    "फोटो घेता आला नाही. पुन्हा प्रयत्न करा.",
  ),
  "short_MATCH" to listOf("Match", "मिलान", "जुळले"),
  "short_NEAR" to listOf("Near match", "आंशिक मिलान", "अंशतः जुळले"),
  "short_NONE" to listOf("Not listed", "सूची में नहीं", "यादीत नाही"),
  "expired_short" to listOf("Expired", "समाप्त", "मुदत संपली"),
  "search" to listOf("Search by name or batch", "नाम या बैच से खोजें", "नाव किंवा बॅचने शोधा"),
  "results" to listOf("%d shown", "%d दिखाए गए", "%d दाखवले"),
  "safety" to listOf(
    "A result of “not listed” does not mean the medicine is safe.",
    "“सूची में नहीं” का अर्थ यह नहीं कि दवा सुरक्षित है।",
    "“यादीत नाही” म्हणजे औषध सुरक्षित आहे असे नाही.",
  ),
  "clear" to listOf("Clear", "साफ़ करें", "साफ करा"),
)

fun tr(lang: Int, key: String) = words.getValue(key)[lang.coerceIn(0, 2)]

fun fillCount(template: String, count: Int) = template.replace("%d", count.toString())

fun shortKey(outcome: Outcome) = when (outcome) {
  Outcome.MATCH -> "short_MATCH"
  Outcome.NEAR_MATCH -> "short_NEAR"
  Outcome.NOT_LISTED -> "short_NONE"
}

fun noticeText(lang: Int, notice: Notice): String? = when (notice) {
  Notice.None -> null
  is Notice.Imported -> fillCount(tr(lang, "import_ok"), notice.count)
  Notice.Rejected -> tr(lang, "import_bad")
  Notice.Unreadable -> tr(lang, "import_fail")
}
