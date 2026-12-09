package com.example.core

/**
 * Modular Feature Registry with individual screens for every approved feature.
 * Math Formula Book and Mathematical Constants are permanently removed per Section 3 & 10.
 */
enum class FeatureCategory(val titleEn: String, val titleBn: String) {
    MATH("Mathematics Tools", "গণিত টুলস"),
    STUDY("Study Management", "পড়াশোনা ব্যবস্থাপনা"),
    RESULTS("Results & Attendance", "ফলাফল ও উপস্থিতি"),
    PRODUCTIVITY("Productivity & Reports", "উৎপাদনশীলতা ও রিপোর্ট"),
    HABITS("Smart Habits & Routines", "অভ্যাস ও রুটিন সিস্টেম"),
    WORKSPACE("Smart Workspace", "স্মার্ট ওয়ার্কস্পেস"),
    GAMES("Educational Games", "শিক্ষামূলক গেমস")
}

data class StudyMasterFeature(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val category: FeatureCategory,
    val supportedZones: Set<StudentZone> = StudentZone.entries.toSet()
)

object FeatureRegistry {
    private val coreFeatures: List<StudyMasterFeature> = listOf(
        // MATHEMATICS TOOLS (7 individual screens — Formula Book & Constants permanently removed)
        StudyMasterFeature("math_basic_calc", "Basic Calculator", "বেসিক ক্যালকুলেটর", "Everyday arithmetic with history", "দৈনন্দিন হিসাব ও ইতিহাস", FeatureCategory.MATH),
        StudyMasterFeature("math_scientific_calc", "Scientific Calculator", "সায়েন্টিফিক ক্যালকুলেটর", "Trig, log, powers & roots", "ত্রিকোণমিতি, লগ ও বর্গমূল", FeatureCategory.MATH),
        StudyMasterFeature("math_percentage", "Percentage Calculator", "শতাংশ ক্যালকুলেটর", "Percent of, ratios & change", "শতাংশ, পরিবর্তন ও অনুপাত", FeatureCategory.MATH),
        StudyMasterFeature("math_fraction", "Fraction Calculator", "ভগ্নাংশ ক্যালকুলেটর", "Add, subtract & simplify fractions", "ভগ্নাংশ যোগ, বিয়োগ ও সরল", FeatureCategory.MATH),
        StudyMasterFeature("math_geometry", "Geometry Tools", "জ্যামিতি টুলস", "Area, perimeter & volume", "ক্ষেত্রফল, পরিসীমা ও আয়তন", FeatureCategory.MATH),
        StudyMasterFeature("math_unit_converter", "Unit Converter", "একক রূপান্তরক", "Length, mass, temp, time & area", "দৈর্ঘ্য, ভর, তাপমাত্রা ও সময়", FeatureCategory.MATH),
        StudyMasterFeature("math_multiplication", "Multiplication Table", "নামতা টেবিল", "Interactive 1–100 tables", "ইন্টারেক্টিভ ১–১০০ নামতা", FeatureCategory.MATH),

        // STUDY MANAGEMENT (9 individual screens — Homework Manager permanently removed)
        StudyMasterFeature("study_routine_maker", "Routine Maker", "রুটিন মেকার", "Build & edit custom daily routines", "কাস্টম দৈনিক রুটিন তৈরি ও সম্পাদনা", FeatureCategory.STUDY),
        StudyMasterFeature("study_daily_planner", "Daily Study Planner", "দৈনিক স্টাডি প্ল্যানার", "Organize today's study sessions", "আজকের পড়াশোনার পরিকল্পনা", FeatureCategory.STUDY),
        StudyMasterFeature("study_weekly_planner", "Weekly Planner", "সাপ্তাহিক প্ল্যানার", "7-day Mon–Sun study roadmap", "৭ দিনের সাপ্তাহিক পরিকল্পনা", FeatureCategory.STUDY),
        StudyMasterFeature("study_timer", "Study Timer", "স্টাডি টাইমার", "Focus sessions & Pomodoro log", "মনোযোগ সেশন ও সময় লগ", FeatureCategory.STUDY),
        StudyMasterFeature("study_revision", "Revision Planner", "রিভিশন প্ল্যানার", "Spaced topic revision tracker", "অধ্যায়ভিত্তিক রিভিশন ট্র্যাকার", FeatureCategory.STUDY),
        StudyMasterFeature("study_notes_shortcut", "Digital Notes", "ডিজিটাল নোটস", "Folders, pins, search & photos", "ফোল্ডার, পিন, সার্চ ও ছবি", FeatureCategory.STUDY),
        StudyMasterFeature("study_todo", "To-Do List", "কাজের তালিকা", "Quick tasks with priorities", "অগ্রাধিকারসহ কাজের তালিকা", FeatureCategory.STUDY),
        StudyMasterFeature("study_diary", "Study Diary", "স্টাডি ডায়েরি", "Private study reflection journal", "ব্যক্তিগত পড়াশোনার ডায়েরি", FeatureCategory.STUDY),
        StudyMasterFeature("study_reminders", "Reminder Manager", "রিমাইন্ডার ম্যানেজার", "Custom local study alerts", "কাস্টম পড়াশোনার রিমাইন্ডার", FeatureCategory.STUDY),

        // RESULT & ATTENDANCE (8 individual screens)
        StudyMasterFeature("result_gpa", "GPA Calculator", "জিপিএ ক্যালকুলেটর", "BD 5.0 & University 4.0 GPA", "জিপিএ ৫.০ ও সিজিপিএ ৪.০ হিসাব", FeatureCategory.RESULTS),
        StudyMasterFeature("result_marks", "Marks Calculator", "নম্বর ক্যালকুলেটর", "Total marks, average & grades", "মোট নম্বর, গড় ও গ্রেড হিসাব", FeatureCategory.RESULTS),
        StudyMasterFeature("result_percentage", "Result Percentage", "ফলাফল শতাংশ", "Score percentage & target check", "নম্বরের শতাংশ ও লক্ষ্য হিসাব", FeatureCategory.RESULTS),
        StudyMasterFeature("result_attendance", "Attendance Calculator", "উপস্থিতি ক্যালকুলেটর", "Track presence & target margin", "উপস্থিতির হার ও লক্ষ্য হিসাব", FeatureCategory.RESULTS),
        StudyMasterFeature("result_exam_countdown", "Exam Countdown", "পরীক্ষার কাউন্টডাউন", "Live days-left exam cards", "পরীক্ষার বাকি দিনের কাউন্টডাউন", FeatureCategory.RESULTS),
        StudyMasterFeature("result_exam_routine", "Exam Routine Organizer", "পরীক্ষার রুটিন", "Exam timetable, time & hall", "পরীক্ষার তারিখ, সময় ও কক্ষ", FeatureCategory.RESULTS),
        StudyMasterFeature("result_history", "Result History", "ফলাফল ইতিহাস", "Term-by-term saved records", "টার্মভিত্তিক সংরক্ষিত ফলাফল", FeatureCategory.RESULTS),
        StudyMasterFeature("result_subject_progress", "Subject Progress Tracker", "বিষয় অগ্রগতি ট্র্যাকার", "Subject-wise grade & study growth", "বিষয়ভিত্তিক ফলাফল ও অগ্রগতি", FeatureCategory.RESULTS),

        // PRODUCTIVITY & REPORTS (9 individual screens)
        StudyMasterFeature("prod_daily_goals", "Daily Goals", "দৈনিক লক্ষ্য", "Today's target milestones", "আজকের গুরুত্বপূর্ণ লক্ষ্যসমূহ", FeatureCategory.PRODUCTIVITY),
        StudyMasterFeature("prod_weekly_goals", "Weekly Goals", "সাপ্তাহিক লক্ষ্য", "This week's key milestones", "এই সপ্তাহের লক্ষ্যসমূহ", FeatureCategory.PRODUCTIVITY),
        StudyMasterFeature("prod_monthly_goals", "Monthly Goals", "মাসিক লক্ষ্য", "Long-term monthly targets", "মাসিক দীর্ঘমেয়াদী লক্ষ্য", FeatureCategory.PRODUCTIVITY),
        StudyMasterFeature("prod_bookmarks", "Bookmarks", "বুকমার্ক", "Saved study links & references", "সংরক্ষিত পড়ার লিংক ও তথ্য", FeatureCategory.PRODUCTIVITY),
        StudyMasterFeature("prod_calendar_shortcut", "Calendar", "ক্যালেন্ডার", "Month, week & day schedule view", "মাসিক, সাপ্তাহিক ও দৈনিক ক্যালেন্ডার", FeatureCategory.PRODUCTIVITY),
        StudyMasterFeature("prod_achievements", "Achievement Badges", "অর্জন ও ব্যাজ", "Earned stars, streaks & badges", "অর্জিত তারকা ও ব্যাজসমূহ", FeatureCategory.PRODUCTIVITY),
        StudyMasterFeature("prod_weekly_reports", "Weekly Reports", "সাপ্তাহিক রিপোর্ট", "7-day study & task report", "৭ দিনের পড়াশোনা ও কাজের রিপোর্ট", FeatureCategory.PRODUCTIVITY),
        StudyMasterFeature("prod_monthly_reports", "Monthly Reports", "মাসিক রিপোর্ট", "30-day goals & habit overview", "৩০ দিনের লক্ষ্য ও অভ্যাসের রিপোর্ট", FeatureCategory.PRODUCTIVITY),
        StudyMasterFeature("prod_stats", "Study-Time Statistics", "পড়াশোনার পরিসংখ্যান", "Daily, weekly & monthly charts", "দৈনিক, সাপ্তাহিক ও মাসিক চার্ট", FeatureCategory.PRODUCTIVITY),

        // SMART HABIT, ROUTINE, PLANNING & WELLBEING (13 individual screens)
        StudyMasterFeature("habit_tracker", "Habit Tracker", "অভ্যাস ট্র্যাকার", "Custom habits & daily check-ins", "কাস্টম অভ্যাস ও দৈনিক টিক", FeatureCategory.HABITS),
        StudyMasterFeature("habit_routine_timer", "Smart Routine Timer", "স্মার্ট রুটিন টাইমার", "Step-by-step guided auto timer", "ধাপে ধাপে অটো রুটিন টাইমার", FeatureCategory.HABITS),
        StudyMasterFeature("habit_calendar", "Habit Calendar", "অভ্যাস ক্যালেন্ডার", "Visual monthly habit check-in grid", "মাসিক অভ্যাস ক্যালেন্ডার গ্রিড", FeatureCategory.HABITS),
        StudyMasterFeature("habit_streaks", "Streak Tracking", "স্ট্রিক ট্র্যাকিং", "Current streaks & personal bests", "বর্তমান ও সেরা ধারাবাহিকতা", FeatureCategory.HABITS),
        StudyMasterFeature("habit_progress_charts", "Habit Progress Charts", "অভ্যাস অগ্রগতি চার্ট", "Weekly & monthly habit rate charts", "সাপ্তাহিক ও মাসিক অভ্যাস চার্ট", FeatureCategory.HABITS),
        StudyMasterFeature("habit_custom_creator", "Custom Habit Creator", "কাস্টম অভ্যাস তৈরি", "Guided creator with live preview", "লাইভ প্রিভিউসহ নতুন অভ্যাস তৈরি", FeatureCategory.HABITS),
        StudyMasterFeature("habit_daily_goals", "Daily Habit Goals", "দৈনিক অভ্যাস লক্ষ্য", "Today's linked habit goal ring", "আজকের অভ্যাসের লক্ষ্য ও অগ্রগতি", FeatureCategory.HABITS),
        StudyMasterFeature("habit_weekly_goals", "Weekly Habit Goals", "সাপ্তাহিক অভ্যাস লক্ষ্য", "7-day habit target dots & summary", "৭ দিনের অভ্যাস লক্ষ্য ও সারাংশ", FeatureCategory.HABITS),
        StudyMasterFeature("habit_monthly_reports", "Monthly Habit Reports", "মাসিক অভ্যাস রিপোর্ট", "Monthly consistency & trend report", "মাসিক ধারাবাহিকতা ও ট্রেন্ড রিপোর্ট", FeatureCategory.HABITS),
        StudyMasterFeature("habit_routine_templates", "Routine Templates", "রুটিন টেমপ্লেট", "Morning, night & study templates", "সকাল, রাত ও পড়াশোনার টেমপ্লেট", FeatureCategory.HABITS),
        StudyMasterFeature("habit_time_blocking", "Time Blocking Planner", "টাইম ব্লকিং প্ল্যানার", "24-hour conflict-checked timeline", "২৪ ঘণ্টার টাইম ব্লক ও সতর্কতা", FeatureCategory.HABITS),
        StudyMasterFeature("habit_journey", "Guided Habit Journey", "গাইডেড হ্যাবিট জার্নি", "Milestone plans for consistency", "ধাপে ধাপে অভ্যাস গঠনের যাত্রা", FeatureCategory.HABITS),
        StudyMasterFeature("habit_companion", "Self-Care Companion", "সেলফ-কেয়ার সঙ্গী", "Check-in, calm breaks & reflection", "চেক-ইন, বিশ্রাম ও প্রতিফলন", FeatureCategory.HABITS),

        // SMART WORKSPACE (1 individual screen)
        StudyMasterFeature("workspace_hub", "Smart Workspace", "স্মার্ট ওয়ার্কস্পেস", "Pages, boards, tables & templates", "পেইজ, বোর্ড, টেবিল ও টেমপ্লেট", FeatureCategory.WORKSPACE),

        // EDUCATIONAL GAMES (8 individual playable games — NO quizzes/MCQs/exams)
        StudyMasterFeature("game_math_challenge", "Math Challenge", "গণিত চ্যালেঞ্জ", "Fun mental math practice", "মজার মানসিক গণিত চর্চা", FeatureCategory.GAMES),
        StudyMasterFeature("game_memory", "Memory Matching", "মেমরি ম্যাচিং", "Card pairs memory trainer", "কার্ড মিলিয়ে স্মৃতিশক্তি চর্চা", FeatureCategory.GAMES),
        StudyMasterFeature("game_word_puzzle", "Word Puzzle", "শব্দ পাজল", "Unscramble academic vocabulary", "অক্ষর সাজিয়ে শব্দ গঠন", FeatureCategory.GAMES),
        StudyMasterFeature("game_spelling", "Spelling Game", "বানান গেম", "Letter-by-letter spelling builder", "বর্ণ দিয়ে সঠিক বানান শেখা", FeatureCategory.GAMES),
        StudyMasterFeature("game_picture_learning", "Picture Learning", "ছবি দেখে শেখা", "Visual icon & concept discovery", "ছবি ও প্রতীক দেখে শেখা", FeatureCategory.GAMES),
        StudyMasterFeature("game_number", "Number Games", "সংখ্যা গেমস", "Sequences & pattern puzzles", "সংখ্যার ধারা ও প্যাটার্ন পাজল", FeatureCategory.GAMES),
        StudyMasterFeature("game_logic", "Logic Puzzle", "লজিক পাজল", "Pattern & deduction challenges", "প্যাটার্ন ও যুক্তিভিত্তিক পাজল", FeatureCategory.GAMES),
        StudyMasterFeature("game_brain_training", "Brain Training", "ব্রেইন ট্রেনিং", "Stroop focus & visual recall", "মনোযোগ ও দৃশ্যমান স্মৃতি চর্চা", FeatureCategory.GAMES)
    )

    fun allFeatures(): List<StudyMasterFeature> = coreFeatures
}
