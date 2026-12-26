package com.example.util

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import com.example.model.LanguagePreference
import java.util.Locale

object LocaleHelper {
    private val PRIMARY_SPANISH = Locale.forLanguageTag("es")

    fun resolveLocale(pref: LanguagePreference): Locale {
        return when (pref) {
            LanguagePreference.SPANISH -> PRIMARY_SPANISH
            LanguagePreference.SYSTEM_DEFAULT -> {
                val sysLocales = Resources.getSystem().configuration.locales
                if (!sysLocales.isEmpty) sysLocales[0] else Locale.getDefault()
            }
        }
    }

    fun localizedConfiguration(base: Configuration, locale: Locale): Configuration {
        return Configuration(base).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    fun createLocalizedContext(base: Context, locale: Locale): Context {
        val config = localizedConfiguration(base.resources.configuration, locale)
        return base.createConfigurationContext(config)
    }

    fun syncSystemPerAppLocale(context: Context, pref: LanguagePreference) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java) ?: return
            val targetList = when (pref) {
                LanguagePreference.SPANISH -> LocaleList.forLanguageTags("es")
                LanguagePreference.SYSTEM_DEFAULT -> LocaleList.getEmptyLocaleList()
            }
            runCatching {
                localeManager.applicationLocales = targetList
            }
        }
    }
}
