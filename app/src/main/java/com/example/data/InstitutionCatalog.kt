package com.example.data

import java.net.URLEncoder
import java.util.Calendar
import java.util.TimeZone

object InstitutionInfo {
    const val BRAND_NAME = "ALOR DISHARI"
    const val INSTITUTION_NAME = "JAMTORA ALOR DISHARI ENGLISH TUITION"
    const val INSTITUTION_NAME_BN = "জামতোড়া আলোর দিশারী ইংলিশ টিউশন"
    const val TAGLINE = "Start with a Dream, Finish with a Future."
    const val TAGLINE_BN = "স্বপ্ন দিয়ে শুরু, উজ্জ্বল ভবিষ্যতে সমাপ্তি।"
    const val TEACHER_NAME = "Bhajahari Gorai"
    const val TEACHER_QUALIFICATION = "M.A., B.Ed."
    const val TEACHING_SUBJECT = "English, Classes V–XII"
    const val TEACHING_SUBJECT_BN = "ইংরেজি, পঞ্চম থেকে দ্বাদশ শ্রেণি"
    const val LOCATION = "Jamtora, Kamalpur"
    const val LOCATION_BN = "জামতোড়া, কমলপুর"
    const val PHONE_PRIMARY = "8145614076"
    const val PHONE_SECONDARY = "7908523487"
    const val MAPS_URL = "https://maps.app.goo.gl/ySxSMN26ySBZPNnK6"
    const val WHATSAPP_URL = "https://wa.me/918145614076"
    const val UPI_ID = "bhajaharigorai8@okhdfcbank"
    const val BOOTSTRAP_ADMIN_EMAIL = "creatwithdeb08@gmail.com"
    const val CLASS_XI_XII_ENQUIRY_MESSAGE =
        "Hello Sir, I am interested in joining the Class XI–XII course at ALOR DISHARI English Tuition. Please share the batch details, fees, schedule and admission information."

    fun buildClassXiXiiWhatsAppUrl(): String {
        val encoded = URLEncoder.encode(CLASS_XI_XII_ENQUIRY_MESSAGE, "UTF-8").replace("+", "%20")
        return "$WHATSAPP_URL?text=$encoded"
    }
}

enum class AdmissionMode {
    OPEN_JOIN,
    DIRECT_ENQUIRY,
    SCHEDULED_DEC_5,
    SHAKTIMAN_ADDON
}

data class CountdownRemaining(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isOpen: Boolean
) {
    fun formatted(): String =
        if (isOpen) "Admissions Open"
        else "${days}d : ${hours.toString().padStart(2, '0')}h : ${minutes.toString().padStart(2, '0')}m : ${seconds.toString().padStart(2, '0')}s (IST)"
}

object AdmissionScheduleHelper {
    const val TIME_ZONE_ID = "Asia/Kolkata"
    const val CLASS_V_TO_IX_ANNOUNCEMENT =
        "Admissions for Classes V–IX will begin on 5 December 2026."
    const val CLASS_V_TO_IX_ANNOUNCEMENT_BN =
        "পঞ্চম থেকে নবম শ্রেণির ভর্তি শুরু হবে ৫ ডিসেম্বর ২০২৬।"

    val classVToIxOpenMillis: Long by lazy {
        Calendar.getInstance(TimeZone.getTimeZone(TIME_ZONE_ID)).apply {
            clear()
            set(2026, Calendar.DECEMBER, 5, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun isClassVToIxAdmissionOpen(nowMillis: Long = System.currentTimeMillis()): Boolean =
        nowMillis >= classVToIxOpenMillis

    fun getClassVToIxCountdown(nowMillis: Long = System.currentTimeMillis()): CountdownRemaining {
        val diff = classVToIxOpenMillis - nowMillis
        if (diff <= 0L) {
            return CountdownRemaining(0L, 0L, 0L, 0L, isOpen = true)
        }
        val totalSeconds = diff / 1000L
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L
        return CountdownRemaining(days, hours, minutes, seconds, isOpen = false)
    }
}

data class CourseOffering(
    val id: String,
    val title: String,
    val titleBn: String,
    val classLevel: String,
    val session: String,
    val priceInr: Long,
    val availabilityStatus: String,
    val availabilityNote: String,
    val availabilityNoteBn: String,
    val description: String,
    val descriptionBn: String,
    val learningMode: String,
    val masterCourse: Boolean = false,
    val batchName: String = "",
    val batchStatus: String = "",
    val admissionMode: AdmissionMode = AdmissionMode.OPEN_JOIN,
    val ctaLabel: String = "Enroll & Pay"
)

data class SyllabusSection(
    val category: String,
    val categoryBn: String,
    val items: List<SyllabusTopic>
)

data class SyllabusTopic(
    val title: String,
    val titleBn: String,
    val summaryEn: String,
    val summaryBn: String,
    val vocabulary: String,
    val subtopics: List<String> = emptyList()
)

data class PracticeQuestion(
    val id: String,
    val category: String,
    val promptEn: String,
    val promptBn: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationBn: String
)

data class MotivationalQuote(
    val en: String,
    val bn: String,
    val hi: String
)

object InstitutionCatalog {

    val courseInclusionsEn = listOf(
        "Handwritten notes",
        "Chapter-wise tests",
        "Mock tests",
        "Study materials",
        "Assignments",
        "Test examination preparation",
        "Online learning support",
        "Offline learning support",
        "English explanations",
        "Bengali explanations",
        "Practice questions",
        "Revision materials"
    )

    val courseInclusionsBn = listOf(
        "হাতে লেখা নোটস",
        "অধ্যায়ভিত্তিক পরীক্ষা",
        "মক টেস্ট",
        "স্টাডি মেটেরিয়াল",
        "অ্যাসাইনমেন্ট",
        "টেস্ট পরীক্ষার প্রস্তুতি",
        "অনলাইন ক্লাস সাপোর্ট",
        "অফলাইন ক্লাস সাপোর্ট",
        "ইংরেজি ব্যাখ্যা",
        "বাংলা ব্যাখ্যা",
        "অনুশীলন প্রশ্ন",
        "রিভিশন নোটস"
    )

    val officialCourses = listOf(
        CourseOffering(
            id = "class_x_madhyamik_2026_27",
            title = "BRAMHASTRA BATCH — Class X",
            titleBn = "ব্রহ্মাস্ত্র ব্যাচ — দশম শ্রেণি মাধ্যমিক",
            classLevel = "Class X",
            session = "2026–27",
            priceInr = 999L,
            availabilityStatus = "OPEN",
            availabilityNote = "Admissions Open",
            availabilityNoteBn = "ভর্তি চলছে",
            description = "ONGOING Madhyamik 2026–27 final revision & exam mastery batch covering Prose, Poem, Grammar, and Writing Skills.",
            descriptionBn = "চলমান মাধ্যমিক ২০২৬–২৭ চূড়ান্ত রিভিশন ব্যাচ — গদ্য, পদ্য, গ্রামার ও রাইটিং স্কিল।",
            learningMode = "Online + Offline (Jamtora)",
            batchName = "BRAMHASTRA BATCH",
            batchStatus = "ONGOING",
            admissionMode = AdmissionMode.OPEN_JOIN,
            ctaLabel = "Join Bramhāstra Batch"
        ),
        CourseOffering(
            id = "class_x_madhyamik_2027_28",
            title = "Class X Madhyamik",
            titleBn = "দশম শ্রেণি মাধ্যমিক",
            classLevel = "Class X",
            session = "2027–28",
            priceInr = 4900L,
            availabilityStatus = "OPEN",
            availabilityNote = "Admissions Open",
            availabilityNoteBn = "ভর্তি চলছে",
            description = "Complete year-long Class X Madhyamik 2027 English Master Preparation with bilingual notes and mock tests.",
            descriptionBn = "সারা বছরের মাধ্যমিক ইংরেজি প্রস্তুতি — বাংলা ও ইংরেজি ব্যাখ্যা, হাতে লেখা নোটস ও মক টেস্ট।",
            learningMode = "Online + Offline (Jamtora)",
            admissionMode = AdmissionMode.OPEN_JOIN,
            ctaLabel = "Enroll & Pay"
        ),
        CourseOffering(
            id = "class_xi_xii_english_batch",
            title = "Class XI–XII English Batch",
            titleBn = "একাদশ ও দ্বাদশ শ্রেণি ইংরেজি ব্যাচ",
            classLevel = "Classes XI–XII",
            session = "2026–27",
            priceInr = 0L,
            availabilityStatus = "OPEN",
            availabilityNote = "Direct Enquiry",
            availabilityNoteBn = "সরাসরি অনুসন্ধান",
            description = "Higher Secondary English Literature, Grammar & Writing Skills coaching for Classes XI & XII. Admission Mode: Direct Enquiry Only.",
            descriptionBn = "একাদশ ও দ্বাদশ শ্রেণির উচ্চমাধ্যমিক ইংরেজি সাহিত্য, গ্রামার ও রাইটিং কোচিং। ভর্তি পদ্ধতি: শুধুমাত্র সরাসরি অনুসন্ধান।",
            learningMode = "Online + Offline (Jamtora)",
            batchStatus = "DIRECT ENQUIRY ONLY",
            admissionMode = AdmissionMode.DIRECT_ENQUIRY,
            ctaLabel = "Enquire Now"
        ),
        CourseOffering(
            id = "class_ix_2027_28",
            title = "Class IX English Batch",
            titleBn = "নবম শ্রেণি ইংরেজি ব্যাচ",
            classLevel = "Class IX",
            session = "2027–28",
            priceInr = 2399L,
            availabilityStatus = "OPEN",
            availabilityNote = "Coming Soon",
            availabilityNoteBn = "শীঘ্রই আসছে",
            description = "Strong grammar foundation, unseen comprehension, and writing skills tailored for Class IX.",
            descriptionBn = "নবম শ্রেণির জন্য শক্তিশালী গ্রামার, আনসিন প্যাসেজ ও রাইটিং অনুশীলন।",
            learningMode = "Online + Offline (Jamtora)",
            admissionMode = AdmissionMode.SCHEDULED_DEC_5
        ),
        CourseOffering(
            id = "class_viii_2027_28",
            title = "Class VIII English Batch",
            titleBn = "অষ্টম শ্রেণি ইংরেজি ব্যাচ",
            classLevel = "Class VIII",
            session = "2027–28",
            priceInr = 2399L,
            availabilityStatus = "OPEN",
            availabilityNote = "Coming Soon",
            availabilityNoteBn = "শীঘ্রই আসছে",
            description = "Structured Class VIII English literature, sentence transformation, and bilingual vocabulary building.",
            descriptionBn = "অষ্টম শ্রেণির টেক্সট, সেন্টেন্স ট্রান্সফরমেশন এবং দ্বিভাষিক শব্দভাণ্ডার।",
            learningMode = "Online + Offline (Jamtora)",
            admissionMode = AdmissionMode.SCHEDULED_DEC_5
        ),
        CourseOffering(
            id = "class_vii_2027_28",
            title = "Class VII English Batch",
            titleBn = "সপ্তম শ্রেণি ইংরেজি ব্যাচ",
            classLevel = "Class VII",
            session = "2027–28",
            priceInr = 1799L,
            availabilityStatus = "OPEN",
            availabilityNote = "Coming Soon",
            availabilityNoteBn = "শীঘ্রই আসছে",
            description = "Independent Class VII batch focusing on tense mastery, reading fluency, and guided paragraph writing.",
            descriptionBn = "সপ্তম শ্রেণির পৃথক ব্যাচ — টেন্স, রিডিং দক্ষতা ও অনুচ্ছেদ রচনা।",
            learningMode = "Online + Offline (Jamtora)",
            admissionMode = AdmissionMode.SCHEDULED_DEC_5
        ),
        CourseOffering(
            id = "class_vi_2027_28",
            title = "Class VI English Batch",
            titleBn = "ষষ্ঠ শ্রেণি ইংরেজি ব্যাচ",
            classLevel = "Class VI",
            session = "2027–28",
            priceInr = 1799L,
            availabilityStatus = "OPEN",
            availabilityNote = "Coming Soon",
            availabilityNoteBn = "শীঘ্রই আসছে",
            description = "Independent Class VI batch building core parts of speech, articles, prepositions, and Bengali-to-English clarity.",
            descriptionBn = "ষষ্ঠ শ্রেণির পৃথক ব্যাচ — পার্টস অফ স্পিচ, আর্টিকেল, প্রিপোজিশন ও অনুবাদ।",
            learningMode = "Online + Offline (Jamtora)",
            admissionMode = AdmissionMode.SCHEDULED_DEC_5
        ),
        CourseOffering(
            id = "class_v_2027_28",
            title = "Class V English Batch",
            titleBn = "পঞ্চম শ্রেণি ইংরেজি ব্যাচ",
            classLevel = "Class V",
            session = "2027–28",
            priceInr = 1799L,
            availabilityStatus = "OPEN",
            availabilityNote = "Coming Soon",
            availabilityNoteBn = "শীঘ্রই আসছে",
            description = "Independent Class V beginner-friendly English batch with gentle Bengali explanations and daily practice.",
            descriptionBn = "পঞ্চম শ্রেণির পৃথক ব্যাচ — সহজ বাংলা ব্যাখ্যাসহ ইংরেজি শিক্ষার ভিত্তি।",
            learningMode = "Online + Offline (Jamtora)",
            admissionMode = AdmissionMode.SCHEDULED_DEC_5
        ),
        CourseOffering(
            id = "alor_dishari_master_course",
            title = "SHAKTIMAN COURSE",
            titleBn = "শক্তিমান কোর্স (SHAKTIMAN COURSE)",
            classLevel = "Classes V–XII",
            session = "2027–28",
            priceInr = 1L,
            availabilityStatus = "OPEN",
            availabilityNote = "Unlocks for ₹1 only after an active eligible batch enrollment",
            availabilityNoteBn = "যেকোনো একটি মূল ব্যাচে সক্রিয় ভর্তি থাকলে মাত্র ₹১-এ আনলক হবে",
            description = "Premium flagship add-on — SHAKTIMAN COURSE with extra revision resources, completion tracking, and eligible certificate workflow.",
            descriptionBn = "প্রিমিয়াম ফ্ল্যাগশিপ সংযোজন — শক্তিমান কোর্স (SHAKTIMAN COURSE): অতিরিক্ত নোটস, অগ্রগতি ট্র্যাকিং ও সার্টিফিকেট আবেদন।",
            learningMode = "Digital Flagship Add-on",
            masterCourse = true,
            batchName = "SHAKTIMAN COURSE",
            batchStatus = "FLAGSHIP ADD-ON",
            admissionMode = AdmissionMode.SHAKTIMAN_ADDON,
            ctaLabel = "Join SHAKTIMAN COURSE"
        )
    )

    val madhyamikSyllabus = listOf(
        SyllabusSection(
            category = "PROSE",
            categoryBn = "গদ্য (Prose)",
            items = listOf(
                SyllabusTopic(
                    title = "1. Father's Help",
                    titleBn = "১. ফাদার্স হেল্প (R. K. Narayan)",
                    summaryEn = "Swaminathan tries to avoid school on Monday morning, prompting his father to send a strict letter to the headmaster, Samuel.",
                    summaryBn = "সোমবার সকালে স্কুল এড়াতে স্বামীনাথন অজুহাত দেখায়; বাবা তার শিক্ষক স্যামুয়েলের বিরুদ্ধে প্রধানশিক্ষকের কাছে চিঠি দেন।",
                    vocabulary = "Wail (বিলাপ করা), Conscience (বিবেক), Scold (বকা দেওয়া)"
                ),
                SyllabusTopic(
                    title = "2. The Passing Away of Bapu",
                    titleBn = "২. দ্য পাসিং অ্যাওয়ে অফ বাপু (Nayantara Sehgal)",
                    summaryEn = "A moving account of Mahatma Gandhi's final journey, public grief, and the enduring strength of his ideals.",
                    summaryBn = "মহাত্মা গান্ধীর শেষ বিদায়, মানুষের গভীর শোক এবং তাঁর আদর্শের চিরন্তন শক্তির মর্মস্পর্শী বর্ণনা।",
                    vocabulary = "Broadcast (সম্প্রচার), Mourning (শোকপালন), Banner (পতাকা/আদর্শ)"
                ),
                SyllabusTopic(
                    title = "3. Our Runaway Kite",
                    titleBn = "৩. আওয়ার রানঅ্যাওয়ে কাইট (Lucy Maud Montgomery)",
                    summaryEn = "A red kite patched with an old letter unexpectedly reunites a separated family across Big Half Moon island.",
                    summaryBn = "পুরনো চিঠি দিয়ে তালি দেওয়া একটি লাল ঘুড়ি বিগ হাফ মুন দ্বীপের বিচ্ছিন্ন পরিবারকে পুনরায় মিলিয়ে দেয়।",
                    vocabulary = "Harbour (বন্দর), Patch (তালি দেওয়া), Kin (আত্মীয়স্বজন)"
                ),
                SyllabusTopic(
                    title = "4. The Cat",
                    titleBn = "৪. দ্য ক্যাট (Andrew Barton Paterson)",
                    summaryEn = "A humorous look at the double life of a household cat—gentle by the hearth by day, fierce hunter by night.",
                    summaryBn = "গৃহপালিত বিড়ালের দ্বৈত জীবনের মজার বিবরণ — দিনে শান্ত, রাতে স্বাধীন শিকারি।",
                    vocabulary = "Purr (গড়গড় শব্দ করা), Grim (ভয়ঙ্কর/কঠোর), Kinsmen (আত্মীয়)"
                )
            )
        ),
        SyllabusSection(
            category = "POEM",
            categoryBn = "পদ্য (Poem)",
            items = listOf(
                SyllabusTopic(
                    title = "1. Fable",
                    titleBn = "১. ফেবল (Ralph Waldo Emerson)",
                    summaryEn = "The mountain and the squirrel quarrel, teaching that every creature has unique talents and importance.",
                    summaryBn = "পর্বত ও কাঠবিড়ালির কথোপকথনের মাধ্যমে শেখানো হয়েছে যে পৃথিবীতে প্রতিটি প্রাণীর নিজস্ব গুরুত্ব আছে।",
                    vocabulary = "Spry (চটপটে), Prig (আত্মম্ভরী), Disgrace (অপমান)"
                ),
                SyllabusTopic(
                    title = "2. My Own True Family",
                    titleBn = "২. মাই ওন ট্রু ফ্যামিলি (Ted Hughes)",
                    summaryEn = "A child dreams of oakwoods where trees remind humanity of our duty to protect nature.",
                    summaryBn = "একটি শিশুর স্বপ্নে ওক গাছেরা মানুষকে প্রকৃতি ও বৃক্ষ রক্ষার অঙ্গীকার স্মরণ করিয়ে দেয়।",
                    vocabulary = "Stag (পুরুষ হরিণ), Stake (খুঁটি), Quake (কাঁপা)"
                ),
                SyllabusTopic(
                    title = "3. Sea Fever",
                    titleBn = "৩. সি ফিভার (John Masefield)",
                    summaryEn = "The poet expresses an irresistible longing to return to the wild sea, tall ships, and star-guided voyages.",
                    summaryBn = "কবি উত্তাল সমুদ্র, পালতোলা জাহাজ ও তারার আলোয় সমুদ্রযাত্রায় ফিরে যাওয়ার অদম্য আকাঙ্ক্ষা প্রকাশ করেছেন।",
                    vocabulary = "Yarn (সমুদ্রযাত্রার গল্প), Vagrant (ভবঘুরে), Trick (হাল ধরার পালা)"
                ),
                SyllabusTopic(
                    title = "4. The Snail",
                    titleBn = "৪. দ্য স্নেল (William Cowper)",
                    summaryEn = "The snail lives self-reliant and secure inside its shell, shrinking inward at the slightest danger.",
                    summaryBn = "শামুক তার খোলসের মধ্যে আত্মনির্ভরশীল ও সুরক্ষিতভাবে বসবাস করে।",
                    vocabulary = "Chattel (সম্পত্তি), Hermit (সন্ন্যাসী), Hazard (বিপদ)"
                )
            )
        ),
        SyllabusSection(
            category = "GRAMMAR",
            categoryBn = "ব্যাকরণ (Grammar)",
            items = listOf(
                SyllabusTopic(
                    title = "1. Voice Change",
                    titleBn = "১. বাচ্য পরিবর্তন (Active ↔ Passive)",
                    summaryEn = "Convert transitive statements, interrogatives, and imperatives between Active and Passive Voice.",
                    summaryBn = "Subject ও Object-এর স্থান পরিবর্তন এবং Tense অনুযায়ী Auxiliary Verb ব্যবহার করে বাচ্য পরিবর্তন।",
                    vocabulary = "Agent (কর্তা), Transitive Verb (সকর্মক ক্রিয়া)"
                ),
                SyllabusTopic(
                    title = "2. Narration Change",
                    titleBn = "২. উক্তি পরিবর্তন (Direct ↔ Indirect)",
                    summaryEn = "Transform Assertive, Interrogative, Imperative, Optative, and Exclamatory speeches accurately.",
                    summaryBn = "Reporting Verb ও Tense-এর নিয়ম মেনে প্রত্যক্ষ উক্তি থেকে পরোক্ষ উক্তিতে রূপান্তর।",
                    vocabulary = "Reporting Verb, Reported Speech"
                ),
                SyllabusTopic(
                    title = "3. Phrasal Verbs / Group Verbs",
                    titleBn = "৩. ফ্রেজাল ভার্ব / গ্রুপ ভার্ব",
                    summaryEn = "Master high-frequency Madhyamik verb-preposition pairs with tense agreement.",
                    summaryBn = "বাক্যের কাল (Tense) বজায় রেখে সঠিক ফ্রেজাল ভার্ব প্রতিস্থাপন।",
                    vocabulary = "Give up (ত্যাগ করা), Call off (স্থগিত করা), Look into (তদন্ত করা)"
                ),
                SyllabusTopic(
                    title = "4. Articles & Prepositions",
                    titleBn = "৪. আর্টিকেল ও প্রিপোজিশন",
                    summaryEn = "Contextual usage of a, an, the and spatial/temporal prepositions.",
                    summaryBn = "শব্দের ধ্বনি ও অর্থ অনুযায়ী আর্টিকেল এবং স্থান/কাল বোঝাতে প্রিপোজিশনের ব্যবহার।",
                    vocabulary = "Definite Article, Prepositional Phrase"
                ),
                SyllabusTopic(
                    title = "5. Tense",
                    titleBn = "৫. ক্রিয়ার কাল (Tense)",
                    summaryEn = "All 12 tense forms, sequence of tenses, and proper verb completion in passages.",
                    summaryBn = "বারোটি টেন্সের গঠন, ব্যবহার এবং অনুচ্ছেদে সঠিক ক্রিয়াপদ বসানো।",
                    vocabulary = "Aspect, Auxiliary, Participle"
                ),
                SyllabusTopic(
                    title = "6. Transformation of Sentences",
                    titleBn = "৬. বাক্য পরিবর্তন (Transformation)",
                    summaryEn = "Structural and meaning-preserving transformations across degree, clauses, and sentence types.",
                    summaryBn = "অর্থ অপরিবর্তিত রেখে বিভিন্ন গঠনে বাক্য রূপান্তর ও সংযোজন/বিয়োজন।",
                    vocabulary = "Synthesis, Clause, Interchange",
                    subtopics = listOf(
                        "Degree (Positive, Comparative, Superlative)",
                        "Change in parts of speech",
                        "Negative to Affirmative / Affirmative to Negative",
                        "Simple, Complex and Compound sentences with joining",
                        "Clause (Noun, Adjective, Adverbial)",
                        "Splitting of sentences"
                    )
                )
            )
        ),
        SyllabusSection(
            category = "WRITINGS",
            categoryBn = "রাইটিং স্কিল (Writings)",
            items = listOf(
                SyllabusTopic("1. Notice", "১. নোটিশ (Notice)", "School/club notice format with date, heading, and undersigned authority.", "তারিখ, শিরোনাম ও স্বাক্ষরসহ আনুষ্ঠানিক নোটিশ লেখার নিয়ম।", "Undersigned, Hereby notified"),
                SyllabusTopic("2. Report", "২. প্রতিবেদন (Report)", "Newspaper & event report with headline, byline, place, date, and objective facts.", "শিরোনাম, স্থান ও তারিখসহ সংবাদ বা অনুষ্ঠানের প্রতিবেদন।", "Eye-witness, Promptly"),
                SyllabusTopic("3. Processing", "৩. প্রক্রিয়া বর্ণনা (Processing)", "Passive-voice sequential description using linkers like First, Next, Then, Finally.", "ধারাবাহিক লিংকার ও প্যাসিভ ভয়েস ব্যবহার করে প্রস্তুত প্রণালী।", "Initially, Subsequently"),
                SyllabusTopic("4. Story", "৪. গল্প লিখন (Story)", "Plot building from hints in past tense with title and moral.", "সংকেত অনুযায়ী অতীত কালে গল্প রচনা, শিরোনাম ও নীতিবাক্য।", "Climax, Moral"),
                SyllabusTopic("5. Biography", "৫. জীবনী (Biography)", "Chronological life sketch from given points using clear formal English.", "প্রদত্ত তথ্যের ভিত্তিতে কালানুক্রমিক জীবনী রচনা।", "Renowned, Legacy"),
                SyllabusTopic("6. Paragraph", "৬. অনুচ্ছেদ (Paragraph)", "Cohesive single-paragraph composition with topic sentence and conclusion.", "মূল বাক্য ও উপসংহারসহ সুসংগঠিত অনুচ্ছেদ রচনা।", "Cohesion, Topic sentence"),
                SyllabusTopic("7. Letter", "৭. পত্র রচনা (Personal & Editorial)", "Personal letters and formal letters to Editors/Headmasters.", "ব্যক্তিগত চিঠি এবং সম্পাদক/প্রধানশিক্ষকের নিকট আনুষ্ঠানিক চিঠি।", "Salutation, Subscription")
            )
        )
    )

    val practiceTests: Map<String, List<PracticeQuestion>> = mapOf(
        "Madhyamik 2027 — Prose & Poem" to listOf(
            PracticeQuestion(
                id = "q_prose_1",
                category = "Father's Help",
                promptEn = "Why did Swami want to skip school on Monday morning?",
                promptBn = "সোমবার সকালে স্বামীনাথন কেন স্কুলে যেতে চায়নি?",
                options = listOf(
                    "He pretended to have a headache",
                    "It was a school holiday",
                    "He lost his textbook",
                    "His father asked him to stay home"
                ),
                correctIndex = 0,
                explanationEn = "Swaminathan shuddered at the thought of Monday school and complained of a headache.",
                explanationBn = "সোমবার স্কুলে যাওয়ার ভয়ে স্বামীনাথন মাথা ব্যথার অজুহাত দেখিয়েছিল।"
            ),
            PracticeQuestion(
                id = "q_poem_1",
                category = "Fable",
                promptEn = "In 'Fable', what did the mountain call the squirrel?",
                promptBn = "'Fable' কবিতায় পর্বত কাঠবিড়ালিকে কী বলে ডেকেছিল?",
                options = listOf(
                    "Little Prig",
                    "Tiny Hermit",
                    "Gentle Guest",
                    "Brave Sailor"
                ),
                correctIndex = 0,
                explanationEn = "The mountain called the squirrel 'Little Prig', meaning a self-righteous little creature.",
                explanationBn = "পর্বত কাঠবিড়ালিকে 'Little Prig' বা আত্মম্ভরী বলেছিল।"
            ),
            PracticeQuestion(
                id = "q_poem_2",
                category = "Sea Fever",
                promptEn = "Who wrote the poem 'Sea Fever'?",
                promptBn = "'Sea Fever' কবিতাটির কবি কে?",
                options = listOf(
                    "John Masefield",
                    "Ted Hughes",
                    "William Cowper",
                    "R. K. Narayan"
                ),
                correctIndex = 0,
                explanationEn = "John Masefield (1878–1967), the English Poet Laureate, wrote 'Sea Fever'.",
                explanationBn = "ইংরেজ কবি জন মেসফিল্ড 'Sea Fever' কবিতাটি রচনা করেছেন।"
            )
        ),
        "Madhyamik Grammar Drill" to listOf(
            PracticeQuestion(
                id = "q_gram_1",
                category = "Voice Change",
                promptEn = "Change the voice: 'The teacher praised the diligent student.'",
                promptBn = "বাচ্য পরিবর্তন করো: 'The teacher praised the diligent student.'",
                options = listOf(
                    "The diligent student was praised by the teacher.",
                    "The diligent student is praised by the teacher.",
                    "The diligent student had praised by the teacher.",
                    "The teacher was praised by the diligent student."
                ),
                correctIndex = 0,
                explanationEn = "Simple past 'praised' converts to 'was praised' in passive voice.",
                explanationBn = "Simple Past Tense হওয়ায় Passive-এ 'was praised' হবে।"
            ),
            PracticeQuestion(
                id = "q_gram_2",
                category = "Phrasal Verbs",
                promptEn = "Choose the phrasal verb for 'extinguish': 'Please ____ the lamp before sleeping.'",
                promptBn = "'নেভানো' অর্থে সঠিক ফ্রেজাল ভার্ব বসাও: 'Please ____ the lamp before sleeping.'",
                options = listOf(
                    "put out",
                    "put on",
                    "put up with",
                    "put off"
                ),
                correctIndex = 0,
                explanationEn = "'Put out' means to extinguish a fire or light; 'put off' means postpone.",
                explanationBn = "'Put out' মানে আলো বা আগুন নেভানো।"
            ),
            PracticeQuestion(
                id = "q_gram_3",
                category = "Narration",
                promptEn = "Indirect speech of: He said to me, 'Where are you going?'",
                promptBn = "পরোক্ষ উক্তিতে রূপান্তর করো: He said to me, 'Where are you going?'",
                options = listOf(
                    "He asked me where I was going.",
                    "He asked me where was I going.",
                    "He told me where am I going.",
                    "He asked me that where I was going."
                ),
                correctIndex = 0,
                explanationEn = "Wh-questions use 'asked' and assertive word order ('where I was going').",
                explanationBn = "Wh-প্রশ্নে 'asked' বসে এবং ক্রিয়ার আগে কর্তা ('where I was going') বসে।"
            )
        ),
        "Competitive Foundation (Reasoning & English)" to listOf(
            PracticeQuestion(
                id = "q_comp_1",
                category = "Reasoning & Vocabulary",
                promptEn = "What is the synonym of 'Diligent'?",
                promptBn = "'Diligent' শব্দটির সমার্থক শব্দ কোনটি?",
                options = listOf(
                    "Hardworking",
                    "Careless",
                    "Hesitant",
                    "Temporary"
                ),
                correctIndex = 0,
                explanationEn = "Diligent means showing steady, earnest, and energetic effort (hardworking).",
                explanationBn = "'Diligent' শব্দের অর্থ পরিশ্রমী বা অধ্যবসায়ী।"
            ),
            PracticeQuestion(
                id = "q_comp_2",
                category = "Mental Ability",
                promptEn = "Find the next number in the sequence: 3, 9, 27, 81, ?",
                promptBn = "ধারাটির পরবর্তী সংখ্যা কত: ৩, ৯, ২৭, ৮১, ?",
                options = listOf("243", "162", "216", "324"),
                correctIndex = 0,
                explanationEn = "Each term is multiplied by 3: 81 × 3 = 243.",
                explanationBn = "প্রতিটি পদকে ৩ দিয়ে গুণ করা হয়েছে: ৮১ × ৩ = ২৪৩।"
            )
        )
    )

    val motivationalQuotes = listOf(
        MotivationalQuote(
            en = "Start with a Dream, Finish with a Future. Consistent daily reading builds lifelong mastery.",
            bn = "স্বপ্ন দিয়ে শুরু, উজ্জ্বল ভবিষ্যতে সমাপ্তি। প্রতিদিন নিয়মিত অনুশীলনই সাফল্যের চাবিকাঠি।",
            hi = "सपने से शुरुआत करें, उज्ज्वल भविष्य के साथ पूरा करें। निरंतर अभ्यास ही सफलता की कुंजी है।"
        ),
        MotivationalQuote(
            en = "Every sentence you master today strengthens your voice for tomorrow.",
            bn = "আজ শেখা প্রতিটি ইংরেজি বাক্য আগামী দিনের আত্মবিশ্বাস গড়ে তোলে।",
            hi = "आज सीखा गया हर वाक्य आपके कल के आत्मविश्वास को मजबूत करता है।"
        )
    )
}
