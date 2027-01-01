package by.sss.shouhunxiaogui

import android.content.Context

object KeyboardPrefs {
    private const val NAME = "ios_keyboard_settings"
    private const val SOUND = "sound"
    private const val HAPTIC = "haptic"
    private const val AUTO_CAPITALIZE = "auto_capitalize"
    private const val AUTOCORRECT = "autocorrect"
    private const val SMART_PUNCTUATION = "smart_punctuation"
    private const val PREDICTION = "prediction"
    private const val PREVIEW = "preview"

    private fun prefs(context: Context) = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun sound(context: Context) = prefs(context).getBoolean(SOUND, true)

    fun haptic(context: Context) = prefs(context).getBoolean(HAPTIC, true)

    fun autoCapitalize(context: Context) = prefs(context).getBoolean(AUTO_CAPITALIZE, true)

    fun autocorrect(context: Context) = prefs(context).getBoolean(AUTOCORRECT, true)

    fun smartPunctuation(context: Context) = prefs(context).getBoolean(SMART_PUNCTUATION, true)

    fun prediction(context: Context) = prefs(context).getBoolean(PREDICTION, true)

    fun preview(context: Context) = prefs(context).getBoolean(PREVIEW, true)

    fun setSound(context: Context, value: Boolean) = prefs(context).edit().putBoolean(SOUND, value).apply()

    fun setHaptic(context: Context, value: Boolean) = prefs(context).edit().putBoolean(HAPTIC, value).apply()

    fun setAutoCapitalize(context: Context, value: Boolean) = prefs(context).edit().putBoolean(AUTO_CAPITALIZE, value).apply()

    fun setAutocorrect(context: Context, value: Boolean) = prefs(context).edit().putBoolean(AUTOCORRECT, value).apply()

    fun setSmartPunctuation(context: Context, value: Boolean) = prefs(context).edit().putBoolean(SMART_PUNCTUATION, value).apply()

    fun setPrediction(context: Context, value: Boolean) = prefs(context).edit().putBoolean(PREDICTION, value).apply()

    fun setPreview(context: Context, value: Boolean) = prefs(context).edit().putBoolean(PREVIEW, value).apply()
}

internal val Context.options get() = getSharedPreferences("ios_keyboard_settings", Context.MODE_PRIVATE).also { prefs ->
    if(!prefs.contains(ThemeKey) && prefs.contains("ios26Glass")) {
        prefs.edit().putBoolean(ThemeKey,prefs.getBoolean("ios26Glass",true)).remove("ios26Glass").apply()
    }
}
