package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TemplatePreferencesRepository
import com.example.generator.FlutterProjectGenerator
import com.example.model.ArchitectureStyle
import com.example.model.BrandSwatch
import com.example.model.GeneratedFile
import com.example.model.PreviewNotification
import com.example.model.PreviewRecord
import com.example.model.RoutingStrategy
import com.example.model.StateManagement
import com.example.model.StudioTab
import com.example.model.SystemDomainPreset
import com.example.model.TemplateConfig
import com.example.model.TemplateModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PreviewScreenRoute(val titleAr: String, val module: TemplateModule) {
    ONBOARDING("الترحيب", TemplateModule.ONBOARDING),
    AUTH("الدخول", TemplateModule.AUTH),
    DASHBOARD("لوحة التحكم", TemplateModule.DASHBOARD),
    RECORDS("السجلات", TemplateModule.CRUD_ITEMS),
    NOTIFICATIONS("الإشعارات", TemplateModule.NOTIFICATIONS),
    SETTINGS("الإعدادات", TemplateModule.SETTINGS)
}

data class StudioUiState(
    val activeTab: StudioTab = StudioTab.BUILDER,
    val studioDarkMode: Boolean = true,
    val config: TemplateConfig = TemplateConfig(),
    val generatedFiles: List<GeneratedFile> = FlutterProjectGenerator.generateProject(TemplateConfig()),
    val selectedFilePath: String = "lib/main.dart",
    val codeSearchQuery: String = "",
    // Live Preview Interactive State
    val previewRoute: PreviewScreenRoute = PreviewScreenRoute.DASHBOARD,
    val previewRecords: List<PreviewRecord> = SystemDomainPreset.BUSINESS_GENERAL.sampleRecords,
    val previewNotifications: List<PreviewNotification> = SystemDomainPreset.BUSINESS_GENERAL.sampleNotifications,
    val previewSearchQuery: String = "",
    val previewOnlyCompleted: Boolean? = null,
    val previewSelectedRecord: PreviewRecord? = null,
    val previewFullscreen: Boolean = false,
    val guideCheckedSteps: Set<Int> = setOf(0, 1)
) {
    val selectedFile: GeneratedFile
        get() = generatedFiles.firstOrNull { it.path == selectedFilePath }
            ?: generatedFiles.first()

    val availablePreviewRoutes: List<PreviewScreenRoute>
        get() = PreviewScreenRoute.entries.filter { it.module in config.enabledModules }
}

class TemplateStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TemplatePreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = repository.stateFlow.first()
            applyLoadedState(saved.config, saved.studioDarkMode)
        }
    }

    private fun applyLoadedState(config: TemplateConfig, studioDark: Boolean) {
        val files = FlutterProjectGenerator.generateProject(config)
        _uiState.update { state ->
            state.copy(
                studioDarkMode = studioDark,
                config = config,
                generatedFiles = files,
                selectedFilePath = files.firstOrNull { it.path == state.selectedFilePath }?.path
                    ?: files.first().path,
                previewRecords = config.preset.sampleRecords,
                previewNotifications = config.preset.sampleNotifications,
                previewRoute = if (state.previewRoute.module in config.enabledModules) {
                    state.previewRoute
                } else {
                    PreviewScreenRoute.DASHBOARD
                }
            )
        }
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab, previewFullscreen = false) }
    }

    fun toggleStudioDarkMode() {
        val next = !_uiState.value.studioDarkMode
        _uiState.update { it.copy(studioDarkMode = next) }
        viewModelScope.launch { repository.saveStudioDarkMode(next) }
    }

    fun selectPreset(preset: SystemDomainPreset) {
        updateConfig(
            resetPreviewData = true
        ) { current ->
            current.copy(
                preset = preset,
                appNameAr = preset.defaultAppNameAr,
                appNameEn = preset.defaultAppNameEn,
                packageName = preset.defaultPackage,
                brandSwatch = preset.suggestedSwatch
            )
        }
    }

    fun updateAppNameAr(value: String) = updateConfig { it.copy(appNameAr = value) }
    fun updateAppNameEn(value: String) = updateConfig { it.copy(appNameEn = value) }
    fun updatePackageName(value: String) = updateConfig { it.copy(packageName = value) }
    fun updateApiBaseUrl(value: String) = updateConfig { it.copy(apiBaseUrl = value) }
    fun selectArchitecture(style: ArchitectureStyle) = updateConfig { it.copy(architecture = style) }
    fun selectStateManagement(mgmt: StateManagement) = updateConfig { it.copy(stateManagement = mgmt) }
    fun selectRouting(routing: RoutingStrategy) = updateConfig { it.copy(routing = routing) }
    fun selectBrandSwatch(swatch: BrandSwatch) = updateConfig { it.copy(brandSwatch = swatch) }
    fun setDarkThemeDefault(enabled: Boolean) = updateConfig { it.copy(darkThemeDefault = enabled) }
    fun setRtlArabicDefault(enabled: Boolean) = updateConfig { it.copy(rtlArabicDefault = enabled) }
    fun setMaterial3(enabled: Boolean) = updateConfig { it.copy(useMaterial3 = enabled) }

    fun toggleModule(module: TemplateModule) {
        if (module.required) return
        updateConfig { current ->
            val updated = if (module in current.enabledModules) {
                current.enabledModules - module
            } else {
                current.enabledModules + module
            }
            current.copy(enabledModules = updated)
        }
    }

    fun resetDefaults() {
        val defaultConfig = TemplateConfig()
        applyLoadedState(defaultConfig, _uiState.value.studioDarkMode)
        viewModelScope.launch { repository.saveConfig(defaultConfig) }
    }

    // Code Explorer Actions
    fun selectFile(path: String) {
        _uiState.update { it.copy(selectedFilePath = path) }
    }

    fun updateCodeSearch(query: String) {
        _uiState.update { it.copy(codeSearchQuery = query) }
    }

    // Live Interactive Preview Actions
    fun selectPreviewRoute(route: PreviewScreenRoute) {
        _uiState.update { it.copy(previewRoute = route, previewSelectedRecord = null) }
    }

    fun setPreviewFullscreen(fullscreen: Boolean) {
        _uiState.update { it.copy(previewFullscreen = fullscreen) }
    }

    fun updatePreviewSearch(query: String) {
        _uiState.update { it.copy(previewSearchQuery = query) }
    }

    fun setPreviewFilterCompleted(onlyCompleted: Boolean?) {
        _uiState.update { it.copy(previewOnlyCompleted = onlyCompleted) }
    }

    fun openPreviewRecordDetail(record: PreviewRecord?) {
        _uiState.update { it.copy(previewSelectedRecord = record) }
    }

    fun addPreviewRecord(title: String, category: String, metaValue: String, details: String) {
        if (title.isBlank()) return
        val newRecord = PreviewRecord(
            id = System.currentTimeMillis().toString(),
            title = title.trim(),
            category = category.ifBlank { _uiState.value.config.preset.titleAr },
            status = "جديد",
            metaValue = metaValue.ifBlank { "مباشر" },
            details = details.ifBlank { "تمت إضافته مباشرة داخل المعاينة الحية للقالب." },
            isCompleted = false
        )
        _uiState.update { it.copy(previewRecords = listOf(newRecord) + it.previewRecords) }
    }

    fun togglePreviewRecordCompleted(id: String) {
        _uiState.update { state ->
            val updated = state.previewRecords.map { rec ->
                if (rec.id == id) {
                    val nextCompleted = !rec.isCompleted
                    rec.copy(
                        isCompleted = nextCompleted,
                        status = if (nextCompleted) "مكتمل" else "قيد التنفيذ"
                    )
                } else {
                    rec
                }
            }
            val selected = state.previewSelectedRecord?.let { sel ->
                updated.firstOrNull { it.id == sel.id }
            }
            state.copy(previewRecords = updated, previewSelectedRecord = selected)
        }
    }

    fun deletePreviewRecord(id: String) {
        _uiState.update { state ->
            state.copy(
                previewRecords = state.previewRecords.filterNot { it.id == id },
                previewSelectedRecord = if (state.previewSelectedRecord?.id == id) null else state.previewSelectedRecord
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(previewNotifications = state.previewNotifications.map { it.copy(isRead = true) })
        }
    }

    fun toggleGuideChecklist(stepIndex: Int) {
        _uiState.update { state ->
            val next = if (stepIndex in state.guideCheckedSteps) {
                state.guideCheckedSteps - stepIndex
            } else {
                state.guideCheckedSteps + stepIndex
            }
            state.copy(guideCheckedSteps = next)
        }
    }

    private fun updateConfig(
        resetPreviewData: Boolean = false,
        transform: (TemplateConfig) -> TemplateConfig
    ) {
        val nextConfig = transform(_uiState.value.config)
        val nextFiles = FlutterProjectGenerator.generateProject(nextConfig)
        _uiState.update { state ->
            val validSelectedFile = nextFiles.firstOrNull { it.path == state.selectedFilePath }?.path
                ?: nextFiles.first().path
            val validRoute = if (state.previewRoute.module in nextConfig.enabledModules) {
                state.previewRoute
            } else {
                PreviewScreenRoute.DASHBOARD
            }
            state.copy(
                config = nextConfig,
                generatedFiles = nextFiles,
                selectedFilePath = validSelectedFile,
                previewRoute = validRoute,
                previewRecords = if (resetPreviewData) nextConfig.preset.sampleRecords else state.previewRecords,
                previewNotifications = if (resetPreviewData) nextConfig.preset.sampleNotifications else state.previewNotifications,
                previewSelectedRecord = if (resetPreviewData) null else state.previewSelectedRecord
            )
        }
        viewModelScope.launch { repository.saveConfig(nextConfig) }
    }
}
