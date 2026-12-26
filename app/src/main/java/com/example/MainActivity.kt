package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.generator.FlutterProjectGenerator
import com.example.generator.ProjectZipExporter
import com.example.model.StudioTab
import com.example.ui.screens.BuilderScreen
import com.example.ui.screens.CodeExplorerScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.LivePreviewScreen
import com.example.ui.theme.FlutterKitStudioTheme
import com.example.viewmodel.TemplateStudioViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlutterTemplateStudioApp()
        }
    }
}

private data class NavDestinationItem(
    val tab: StudioTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val studioDestinations = listOf(
    NavDestinationItem(StudioTab.BUILDER, R.string.nav_builder, Icons.Filled.Tune, Icons.Outlined.Tune),
    NavDestinationItem(StudioTab.PREVIEW, R.string.nav_preview, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    NavDestinationItem(StudioTab.CODE, R.string.nav_code, Icons.Filled.Code, Icons.Outlined.Code),
    NavDestinationItem(StudioTab.GUIDE, R.string.nav_guide, Icons.Filled.MenuBook, Icons.Outlined.MenuBook)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlutterTemplateStudioApp(
    viewModel: TemplateStudioViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val copiedMessage = stringResource(R.string.action_copied_snackbar)
    val exportErrorMessage = stringResource(R.string.action_export_error)

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        scope.launch { snackbarHostState.showSnackbar(copiedMessage) }
    }

    fun exportProjectZip() {
        val result = ProjectZipExporter.exportAndShareProject(
            context = context,
            packageName = uiState.config.packageName,
            files = uiState.generatedFiles
        )
        if (result.isFailure) {
            scope.launch { snackbarHostState.showSnackbar(exportErrorMessage) }
        }
    }

    // Return to Builder tab on system back when in a secondary tab
    if (uiState.activeTab != StudioTab.BUILDER && !uiState.previewFullscreen) {
        BackHandler { viewModel.selectTab(StudioTab.BUILDER) }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlutterKitStudioTheme(darkTheme = uiState.studioDarkMode) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 680.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (!uiState.previewFullscreen) {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                actions = {
                                    IconButton(
                                        onClick = { viewModel.toggleStudioDarkMode() },
                                        modifier = Modifier.testTag("toggle_studio_theme_button")
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.studioDarkMode) {
                                                Icons.Outlined.LightMode
                                            } else {
                                                Icons.Outlined.DarkMode
                                            },
                                            contentDescription = stringResource(R.string.action_toggle_studio_theme)
                                        )
                                    }
                                    IconButton(
                                        onClick = { exportProjectZip() },
                                        modifier = Modifier.testTag("top_export_zip_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Archive,
                                            contentDescription = stringResource(R.string.action_export_zip)
                                        )
                                    }
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavigationRail && !uiState.previewFullscreen) {
                            NavigationBar {
                                studioDestinations.forEach { dest ->
                                    val selected = uiState.activeTab == dest.tab
                                    val label = stringResource(dest.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail && !uiState.previewFullscreen) {
                            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                studioDestinations.forEach { dest ->
                                    val selected = uiState.activeTab == dest.tab
                                    val label = stringResource(dest.labelRes)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (uiState.activeTab) {
                                StudioTab.BUILDER -> BuilderScreen(
                                    uiState = uiState,
                                    onSelectPreset = viewModel::selectPreset,
                                    onAppNameArChange = viewModel::updateAppNameAr,
                                    onAppNameEnChange = viewModel::updateAppNameEn,
                                    onPackageNameChange = viewModel::updatePackageName,
                                    onApiBaseUrlChange = viewModel::updateApiBaseUrl,
                                    onSelectArchitecture = viewModel::selectArchitecture,
                                    onSelectStateManagement = viewModel::selectStateManagement,
                                    onSelectRouting = viewModel::selectRouting,
                                    onSelectSwatch = viewModel::selectBrandSwatch,
                                    onDarkDefaultChange = viewModel::setDarkThemeDefault,
                                    onRtlDefaultChange = viewModel::setRtlArabicDefault,
                                    onMaterial3Change = viewModel::setMaterial3,
                                    onToggleModule = viewModel::toggleModule,
                                    onResetDefaults = viewModel::resetDefaults,
                                    onOpenPreview = { viewModel.selectTab(StudioTab.PREVIEW) },
                                    onExportZip = ::exportProjectZip
                                )

                                StudioTab.PREVIEW -> LivePreviewScreen(
                                    uiState = uiState,
                                    onSelectRoute = viewModel::selectPreviewRoute,
                                    onToggleFullscreen = viewModel::setPreviewFullscreen,
                                    onPreviewSearchChange = viewModel::updatePreviewSearch,
                                    onPreviewFilterChange = viewModel::setPreviewFilterCompleted,
                                    onSelectRecord = viewModel::openPreviewRecordDetail,
                                    onAddRecord = viewModel::addPreviewRecord,
                                    onToggleRecordComplete = viewModel::togglePreviewRecordCompleted,
                                    onDeleteRecord = viewModel::deletePreviewRecord,
                                    onMarkAllNotificationsRead = viewModel::markAllNotificationsRead,
                                    onDarkDefaultChange = viewModel::setDarkThemeDefault,
                                    onRtlDefaultChange = viewModel::setRtlArabicDefault
                                )

                                StudioTab.CODE -> CodeExplorerScreen(
                                    uiState = uiState,
                                    onSelectFile = viewModel::selectFile,
                                    onSearchChange = viewModel::updateCodeSearch,
                                    onCopyFile = { file -> copyToClipboard(file.fileName, file.content) },
                                    onCopyTree = {
                                        val tree = FlutterProjectGenerator.buildAsciiTree(
                                            uiState.generatedFiles,
                                            uiState.config.packageName
                                        )
                                        copyToClipboard("project_tree", tree)
                                    },
                                    onExportZip = ::exportProjectZip
                                )

                                StudioTab.GUIDE -> GuideScreen(
                                    uiState = uiState,
                                    onToggleChecklistItem = viewModel::toggleGuideChecklist,
                                    onCopyText = { text -> copyToClipboard("flutter_guide", text) },
                                    onExportZip = ::exportProjectZip
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
