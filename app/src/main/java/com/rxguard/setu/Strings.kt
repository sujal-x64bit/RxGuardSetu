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
  "cabinet" to listOf("Cabinet", "कैबिनेट", "कॅबिनेट"),
  "cabinet_title" to listOf("Medicine Cabinet", "दवा कैबिनेट", "औषध कॅबिनेट"),
  "add_med" to listOf("Add medicine", "दवा जोड़ें", "औषध जोडा"),
  "edit_med" to listOf("Edit medicine", "दवा संपादित करें", "औषध संपादित करा"),
  "save_to_cabinet" to listOf("Save to cabinet", "कैबिनेट में सहेजें", "कॅबिनेटमध्ये जतन करा"),
  "med_details" to listOf("Medicine details", "दवा विवरण", "औषधाचा तपशील"),
  "empty_cabinet" to listOf(
    "No medicines saved yet. Add one manually or from a scan.",
    "अभी कोई दवा सहेजी नहीं गई। मैन्युअल रूप से या स्कैन से जोड़ें।",
    "अजून कोणतेही औषध जतन केलेले नाही. स्वतः किंवा स्कॅनमधून जोडा.",
  ),
  "no_med_match" to listOf(
    "No medicines match your search or filter.",
    "आपकी खोज या फ़िल्टर से कोई दवा नहीं मिली।",
    "तुमच्या शोध किंवा फिल्टरशी जुळणारे औषध नाही.",
  ),
  "search_med" to listOf("Search name, manufacturer, batch", "नाम, निर्माता, बैच से खोजें", "नाव, निर्माता, बॅचने शोधा"),
  "generic_name" to listOf("Generic name (optional)", "जेनेरिक नाम (वैकल्पिक)", "जेनेरिक नाव (ऐच्छिक)"),
  "manufacturer" to listOf("Manufacturer", "निर्माता", "निर्माता"),
  "strength" to listOf("Strength (optional)", "शक्ति / मात्रा (वैकल्पिक)", "क्षमता (ऐच्छिक)"),
  "dosage_form" to listOf("Dosage form (optional)", "खुराक रूप (वैकल्पिक)", "औषधाचा प्रकार (ऐच्छिक)"),
  "purchase_date" to listOf("Purchase date (optional)", "खरीद तिथि (वैकल्पिक)", "खरेदीची तारीख (ऐच्छिक)"),
  "quantity" to listOf("Quantity", "मात्रा", "प्रमाण"),
  "notes" to listOf("Notes (optional)", "नोट्स (वैकल्पिक)", "नोंदी (ऐच्छिक)"),
  "save" to listOf("Save", "सहेजें", "जतन करा"),
  "cancel" to listOf("Cancel", "रद्द करें", "रद्द करा"),
  "back" to listOf("Back", "वापस", "मागे"),
  "delete" to listOf("Delete", "हटाएँ", "हटवा"),
  "archive" to listOf("Archive", "आर्काइव करें", "संग्रहित करा"),
  "unarchive" to listOf("Unarchive", "आर्काइव हटाएँ", "संग्रहातून काढा"),
  "delete_confirm" to listOf(
    "Delete this medicine permanently?",
    "क्या इस दवा को स्थायी रूप से हटाएँ?",
    "हे औषध कायमचे हटवायचे का?",
  ),
  "status_ACTIVE" to listOf("Active", "सक्रिय", "सक्रिय"),
  "status_EXPIRING_SOON" to listOf("Expiring soon", "जल्द समाप्त", "लवकरच मुदत संपेल"),
  "status_EXPIRED" to listOf("Expired", "समाप्त", "मुदत संपली"),
  "status_ARCHIVED" to listOf("Archived", "आर्काइव्ड", "संग्रहित"),
  "filter_ALL" to listOf("All", "सभी", "सर्व"),
  "sort_EXPIRY_SOONEST" to listOf("Expiry soonest", "शीघ्र समाप्ति", "लवकरच संपणारे"),
  "sort_NAME_ASC" to listOf("Name A–Z", "नाम A–Z", "नाव A–Z"),
  "sort_RECENTLY_UPDATED" to listOf("Recently updated", "हाल ही में अपडेट", "अलीकडे अद्यतनित"),
  "warn_window" to listOf("Expiry warning", "समाप्ति चेतावनी", "मुदत चेतावणी"),
  "days_unit" to listOf("%d days", "%d दिन", "%d दिवस"),
  "ocr_banner" to listOf(
    "Pre-filled from OCR scan. Review and confirm details before saving.",
    "OCR स्कैन से भरा गया। सहेजने से पहले विवरण जांचें और पुष्टि करें।",
    "OCR स्कॅनमधून भरलेले. जतन करण्यापूर्वी तपशील तपासा आणि खात्री करा.",
  ),
  "ocr_source" to listOf("OCR-extracted (review)", "OCR से प्राप्त", "OCR मधून घेतलेले"),
  "user_confirmed" to listOf("User-confirmed", "उपयोगकर्ता द्वारा पुष्ट", "वापरकर्त्याने पुष्ट केलेले"),
  "confirm_details" to listOf("I have verified these details", "मैंने इन विवरणों की पुष्टि की है", "मी या तपशिलांची खात्री केली आहे"),
  "duplicate_msg" to listOf(
    "A similar active medicine already exists. Save anyway?",
    "ऐसी ही एक सक्रिय दवा पहले से मौजूद है। फिर भी सहेजें?",
    "असेच एक सक्रिय औषध आधीच अस्तित्वात आहे. तरीही जतन करायचे का?",
  ),
  "save_anyway" to listOf("Save anyway", "फिर भी सहेजें", "तरीही जतन करा"),
  "err_med_name" to listOf("Enter a medicine name.", "दवा का नाम लिखें।", "औषधाचे नाव लिहा."),
  "err_med_mfg" to listOf("Enter the manufacturer.", "निर्माता का नाम लिखें।", "निर्मात्याचे नाव लिहा."),
  "err_med_exp" to listOf("Enter a valid expiry date (e.g. 12/2026 or 2026-12-31).", "मान्य समाप्ति तिथि लिखें (उदा. 12/2026)।", "वैध मुदत तारीख लिहा (उदा. 12/2026)."),
  "err_med_qty" to listOf("Enter a valid quantity (0 or more).", "मान्य मात्रा लिखें (0 या अधिक)।", "वैध प्रमाण लिहा (0 किंवा अधिक)."),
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
