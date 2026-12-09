package com.example.core

import java.security.MessageDigest

/**
 * PART 1 — PERMANENT CORE LOCK
 *
 * Defines the immutable approved Core architecture baseline for STUDY MASTER.
 * Ordinary feature settings or future modules cannot alter these constants at runtime.
 */
enum class StudentZone(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val classRangeLabelEn: String,
    val classRangeLabelBn: String,
    val classOptions: List<String>
) {
    KIDS(
        id = "KIDS_ZONE",
        titleEn = "Kids Zone",
        titleBn = "কিডস জোন",
        subtitleEn = "Class 1–5 • Playful Pastel & 3D World",
        subtitleBn = "শ্রেণি ১–৫ • রঙিন ও বন্ধুত্বপূর্ণ জগৎ",
        classRangeLabelEn = "Class 1–5",
        classRangeLabelBn = "শ্রেণি ১–৫",
        classOptions = listOf("Class 1", "Class 2", "Class 3", "Class 4", "Class 5")
    ),
    JUNIOR(
        id = "JUNIOR_ZONE",
        titleEn = "Junior Zone",
        titleBn = "জুনিয়র জোন",
        subtitleEn = "Class 6–8 • Mature Indigo, Purple & Cyan",
        subtitleBn = "শ্রেণি ৬–৮ • আধুনিক ইন্ডিগো ও সায়ান ডিজাইন",
        classRangeLabelEn = "Class 6–8",
        classRangeLabelBn = "শ্রেণি ৬–৮",
        classOptions = listOf("Class 6", "Class 7", "Class 8")
    ),
    SENIOR(
        id = "SENIOR_ZONE",
        titleEn = "Senior Zone",
        titleBn = "সিনিয়র জোন",
        subtitleEn = "Class 9–10 • Navy, Indigo & Gold Focus",
        subtitleBn = "শ্রেণি ৯–১০ • পেশাদার মনোযোগ জোন",
        classRangeLabelEn = "Class 9–10",
        classRangeLabelBn = "শ্রেণি ৯–১০",
        classOptions = listOf("Class 9", "Class 10")
    ),
    ADVANCED(
        id = "ADVANCED_ZONE",
        titleEn = "Advanced Zone",
        titleBn = "অ্যাডভান্সড জোন",
        subtitleEn = "College, University, Job & Learners",
        subtitleBn = "কলেজ, বিশ্ববিদ্যালয় ও পেশাদার",
        classRangeLabelEn = "College & Beyond",
        classRangeLabelBn = "উচ্চশিক্ষা ও ক্যারিয়ার",
        classOptions = listOf("College (HSC)", "University", "Job Seeker", "General Learner")
    );

    companion object {
        fun fromId(id: String): StudentZone = entries.firstOrNull { it.id == id } ?: JUNIOR
        fun defaultForClass(className: String): StudentZone =
            entries.firstOrNull { className in it.classOptions } ?: JUNIOR
    }
}

/**
 * PERMANENT MAIN NAVIGATION (EXACTLY 7 APPROVED DESTINATIONS IN FIXED ORDER)
 */
enum class MainDestination(
    val routeId: String,
    val labelEn: String,
    val labelBn: String
) {
    HOME("home", "Home", "হোম"),
    TOOLS("tools", "Tools", "টুলস"),
    ROUTINE("routine", "Routine", "রুটিন"),
    NOTES("notes", "Notes", "নোটস"),
    CALENDAR("calendar", "Calendar", "ক্যালেন্ডার"),
    PROFILE("profile", "Profile", "প্রোফাইল"),
    SETTINGS("settings", "Settings", "সেটিংস");
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    BANGLA("bn", "বাংলা");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class ThemeMode(val id: String) {
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromId(id: String): ThemeMode = entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

data class CoreIntegrityReport(
    val isValid: Boolean,
    val baselineHash: String,
    val computedHash: String,
    val violations: List<String>,
    val lockedElementsCount: Int
)

object CoreLockBaseline {
    const val APP_BRAND_NAME = "STUDY MASTER"
    const val APP_DISPLAY_NAME = "Study Master"
    const val APP_TAGLINE_EN = "Your Complete Student Companion"
    const val APP_TAGLINE_BN = "আপনার সম্পূর্ণ শিক্ষার্থী সঙ্গী"
    const val CORE_SCHEMA_VERSION = 1
    const val PERMANENT_APPLICATION_ID = "com.aistudio.studymaster.xkqmvz"

    val APPROVED_ZONES: List<String> = listOf(
        "KIDS_ZONE",
        "JUNIOR_ZONE",
        "SENIOR_ZONE",
        "ADVANCED_ZONE"
    )

    val APPROVED_NAVIGATION: List<String> = listOf(
        "home",
        "tools",
        "routine",
        "notes",
        "calendar",
        "profile",
        "settings"
    )

    val APPROVED_LANGUAGES: List<String> = listOf("en", "bn")

    /**
     * Strictly excluded & permanently removed features.
     * Includes Homework Manager, Math Formula Book and Mathematical Constants so they can never return.
     */
    val EXCLUDED_FEATURES_BLOCKLIST: Set<String> = setOf(
        "homework_manager",
        "study_homework_shortcut",
        "learning_center",
        "academic_reference_tools",
        "english_language_tools",
        "ai_tutor",
        "external_ai_api",
        "online_classes",
        "online_courses",
        "youtube_learning_feeds",
        "quiz_system",
        "mcq_system",
        "model_test_system",
        "online_examination",
        "live_quiz",
        "quiz_leaderboard",
        "math_formulas",
        "math_constants"
    )

    val LOCKED_CORE_ELEMENTS: List<String> = listOf(
        "1. App Name: STUDY MASTER",
        "2. App Logo and Branding",
        "3. App Tagline: Your Complete Student Companion",
        "4. Four Permanent Student Zones (Kids, Junior, Senior, Advanced)",
        "5. Four Distinct Zone-Specific Visual Identities & Layouts",
        "6. Main Navigation Structure (7 Locked Destinations)",
        "7. Student Profile Isolation Architecture",
        "8. PIN-Protected 6-Section Parent Dashboard",
        "9. Bangla & English Language System",
        "10. Dark Mode & Light Mode",
        "11. Main Responsive Layout",
        "12. Opening Animation & Approved Motion System"
    )

    private val canonicalBaselineSignature: String = buildSignature(
        brandName = APP_BRAND_NAME,
        tagline = APP_TAGLINE_EN,
        zones = APPROVED_ZONES,
        nav = APPROVED_NAVIGATION,
        languages = APPROVED_LANGUAGES
    )

    val APPROVED_BASELINE_HASH: String = sha256(canonicalBaselineSignature)

    fun verifyCoreIntegrity(registeredFeatureIds: Set<String> = emptySet()): CoreIntegrityReport {
        val violations = mutableListOf<String>()
        val actualZones = StudentZone.entries.map { it.id }
        val actualNav = MainDestination.entries.map { it.routeId }
        val actualLangs = AppLanguage.entries.map { it.code }

        if (actualZones != APPROVED_ZONES) {
            violations.add("Approved zones mismatch: expected $APPROVED_ZONES, found $actualZones")
        }
        if (actualNav != APPROVED_NAVIGATION) {
            violations.add("Approved navigation mismatch: expected $APPROVED_NAVIGATION, found $actualNav")
        }
        if (actualLangs != APPROVED_LANGUAGES) {
            violations.add("Approved languages mismatch: expected $APPROVED_LANGUAGES, found $actualLangs")
        }
        val forbiddenMatches = registeredFeatureIds.map { it.lowercase() }.filter { it in EXCLUDED_FEATURES_BLOCKLIST }
        if (forbiddenMatches.isNotEmpty()) {
            violations.add("Excluded features detected: $forbiddenMatches")
        }

        val currentSig = buildSignature(
            brandName = APP_BRAND_NAME,
            tagline = APP_TAGLINE_EN,
            zones = actualZones,
            nav = actualNav,
            languages = actualLangs
        )
        val computedHash = sha256(currentSig)
        if (computedHash != APPROVED_BASELINE_HASH) {
            violations.add("Core baseline hash mismatch")
        }

        return CoreIntegrityReport(
            isValid = violations.isEmpty(),
            baselineHash = APPROVED_BASELINE_HASH.take(16),
            computedHash = computedHash.take(16),
            violations = violations,
            lockedElementsCount = LOCKED_CORE_ELEMENTS.size
        )
    }

    private fun buildSignature(
        brandName: String,
        tagline: String,
        zones: List<String>,
        nav: List<String>,
        languages: List<String>
    ): String = listOf(
        brandName,
        tagline,
        zones.joinToString(","),
        nav.joinToString(","),
        languages.joinToString(",")
    ).joinToString("|")

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
