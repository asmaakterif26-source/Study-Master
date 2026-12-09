package com.example.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalSoundEnabled = staticCompositionLocalOf { true }

/**
 * Bilingual English & Bangla localization helper (Part 1 Core Locked System).
 */
@Composable
fun tr(en: String, bn: String): String =
    if (LocalAppLanguage.current == AppLanguage.BANGLA) bn else en

fun tr(lang: AppLanguage, en: String, bn: String): String =
    if (lang == AppLanguage.BANGLA) bn else en
