package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ArchitectureStyle
import com.example.model.BrandSwatch
import com.example.model.RoutingStrategy
import com.example.model.StateManagement
import com.example.model.SystemDomainPreset
import com.example.model.TemplateConfig
import com.example.model.TemplateModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.templateDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flutter_template_studio_prefs"
)

data class PersistedStudioState(
    val config: TemplateConfig = TemplateConfig(),
    val studioDarkMode: Boolean = true
)

class TemplatePreferencesRepository(private val context: Context) {

    private object Keys {
        val PRESET = stringPreferencesKey("preset_id")
        val APP_NAME_AR = stringPreferencesKey("app_name_ar")
        val APP_NAME_EN = stringPreferencesKey("app_name_en")
        val PACKAGE_NAME = stringPreferencesKey("package_name")
        val API_BASE_URL = stringPreferencesKey("api_base_url")
        val ARCHITECTURE = stringPreferencesKey("architecture")
        val STATE_MGMT = stringPreferencesKey("state_mgmt")
        val ROUTING = stringPreferencesKey("routing")
        val SWATCH = stringPreferencesKey("swatch")
        val DARK_DEFAULT = booleanPreferencesKey("dark_default")
        val RTL_DEFAULT = booleanPreferencesKey("rtl_default")
        val MATERIAL3 = booleanPreferencesKey("material3")
        val ENABLED_MODULES = stringSetPreferencesKey("enabled_modules")
        val STUDIO_DARK = booleanPreferencesKey("studio_dark")
    }

    val stateFlow: Flow<PersistedStudioState> = context.templateDataStore.data.map { prefs ->
        val preset = SystemDomainPreset.entries.firstOrNull { it.id == prefs[Keys.PRESET] }
            ?: SystemDomainPreset.BUSINESS_GENERAL
        val modules = prefs[Keys.ENABLED_MODULES]
            ?.mapNotNull { id -> TemplateModule.entries.firstOrNull { it.id == id } }
            ?.toSet()
            ?.plus(TemplateModule.DASHBOARD)
            ?.plus(TemplateModule.CRUD_ITEMS)
            ?: TemplateModule.entries.toSet()

        PersistedStudioState(
            config = TemplateConfig(
                preset = preset,
                appNameAr = prefs[Keys.APP_NAME_AR] ?: preset.defaultAppNameAr,
                appNameEn = prefs[Keys.APP_NAME_EN] ?: preset.defaultAppNameEn,
                packageName = prefs[Keys.PACKAGE_NAME] ?: preset.defaultPackage,
                apiBaseUrl = prefs[Keys.API_BASE_URL] ?: "https://api.example.com/v1",
                architecture = ArchitectureStyle.entries.firstOrNull { it.name == prefs[Keys.ARCHITECTURE] }
                    ?: ArchitectureStyle.FEATURE_FIRST,
                stateManagement = StateManagement.entries.firstOrNull { it.name == prefs[Keys.STATE_MGMT] }
                    ?: StateManagement.RIVERPOD,
                routing = RoutingStrategy.entries.firstOrNull { it.name == prefs[Keys.ROUTING] }
                    ?: RoutingStrategy.GO_ROUTER,
                brandSwatch = BrandSwatch.entries.firstOrNull { it.id == prefs[Keys.SWATCH] }
                    ?: preset.suggestedSwatch,
                darkThemeDefault = prefs[Keys.DARK_DEFAULT] ?: true,
                rtlArabicDefault = prefs[Keys.RTL_DEFAULT] ?: true,
                useMaterial3 = prefs[Keys.MATERIAL3] ?: true,
                enabledModules = modules
            ),
            studioDarkMode = prefs[Keys.STUDIO_DARK] ?: true
        )
    }

    suspend fun saveConfig(config: TemplateConfig) {
        context.templateDataStore.edit { prefs ->
            prefs[Keys.PRESET] = config.preset.id
            prefs[Keys.APP_NAME_AR] = config.appNameAr
            prefs[Keys.APP_NAME_EN] = config.appNameEn
            prefs[Keys.PACKAGE_NAME] = config.packageName
            prefs[Keys.API_BASE_URL] = config.apiBaseUrl
            prefs[Keys.ARCHITECTURE] = config.architecture.name
            prefs[Keys.STATE_MGMT] = config.stateManagement.name
            prefs[Keys.ROUTING] = config.routing.name
            prefs[Keys.SWATCH] = config.brandSwatch.id
            prefs[Keys.DARK_DEFAULT] = config.darkThemeDefault
            prefs[Keys.RTL_DEFAULT] = config.rtlArabicDefault
            prefs[Keys.MATERIAL3] = config.useMaterial3
            prefs[Keys.ENABLED_MODULES] = config.enabledModules.map { it.id }.toSet()
        }
    }

    suspend fun saveStudioDarkMode(isDark: Boolean) {
        context.templateDataStore.edit { prefs ->
            prefs[Keys.STUDIO_DARK] = isDark
        }
    }
}
