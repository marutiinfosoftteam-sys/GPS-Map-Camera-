package com.example.gpsmapcamera.ui.localization

import java.util.Locale

/**
 * The language chosen in the app, for code that runs outside of composables: the photo stamp,
 * the address lookup and date texts. Set by MainActivity whenever the language changes.
 */
object AppLanguage {
    @Volatile
    var code: String = "en"

    /** Weekday and month names in the chosen language; digits stay Latin like the coordinates. */
    val dateLocale: Locale
        get() = Locale.forLanguageTag("$code-u-nu-latn")

    /** Language of the looked-up address. */
    val addressLocale: Locale
        get() = Locale.forLanguageTag(code)
}

/** A fixed stamp label in the chosen language; anything without a translation stays unchanged. */
fun stampText(text: String): String = UiTranslations.translate(AppLanguage.code, text)
