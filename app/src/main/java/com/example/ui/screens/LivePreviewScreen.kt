package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PreviewRecord
import com.example.model.TemplateModule
import com.example.ui.theme.buildPreviewColorScheme
import com.example.viewmodel.PreviewScreenRoute
import com.example.viewmodel.StudioUiState

@Composable
fun LivePreviewScreen(
    uiState: StudioUiState,
    onSelectRoute: (PreviewScreenRoute) -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
    onPreviewSearchChange: (String) -> Unit,
    onPreviewFilterChange: (Boolean?) -> Unit,
    onSelectRecord: (PreviewRecord?) -> Unit,
    onAddRecord: (String, String, String, String) -> Unit,
    onToggleRecordComplete: (String) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onMarkAllNotificationsRead: () -> Unit,
    onDarkDefaultChange: (Boolean) -> Unit,
    onRtlDefaultChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.config
    val previewColorScheme = remember(config.brandSwatch, config.darkThemeDefault) {
        buildPreviewColorScheme(config.brandSwatch.color, config.darkThemeDefault)
    }

    if (uiState.previewFullscreen) {
        BackHandler { onToggleFullscreen(false) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = if (uiState.previewFullscreen) 0.dp else 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!uiState.previewFullscreen) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.preview_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.preview_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onToggleFullscreen(true) },
                    modifier = Modifier.testTag("preview_fullscreen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fullscreen,
                        contentDescription = stringResource(R.string.preview_fullscreen_enter)
                    )
                }
            }
        }

        // Screen Jump Strip
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = if (uiState.previewFullscreen) 12.dp else 0.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (uiState.previewFullscreen) {
                item {
                    IconButton(onClick = { onToggleFullscreen(false) }) {
                        Icon(
                            imageVector = Icons.Outlined.FullscreenExit,
                            contentDescription = stringResource(R.string.preview_fullscreen_exit)
                        )
                    }
                }
            }
            items(uiState.availablePreviewRoutes, key = { it.name }) { route ->
                val label = if (route == PreviewScreenRoute.RECORDS) {
                    config.preset.entityPluralAr
                } else {
                    route.titleAr
                }
                FilterChip(
                    selected = uiState.previewRoute == route,
                    onClick = { onSelectRoute(route) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("preview_route_${route.name.lowercase()}")
                )
            }
        }

        // Interactive Template Phone Frame
        val frameShape = if (uiState.previewFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(28.dp)
        Surface(
            shape = frameShape,
            border = if (uiState.previewFullscreen) null else BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = if (uiState.previewFullscreen) 900.dp else 440.dp)
                .weight(1f)
                .padding(bottom = if (uiState.previewFullscreen) 0.dp else 12.dp)
        ) {
            val previewDirection = if (config.rtlArabicDefault) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides previewDirection) {
                MaterialTheme(
                    colorScheme = previewColorScheme,
                    typography = MaterialTheme.typography
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        // Simulated Flutter App Top Bar
                        if (uiState.previewRoute != PreviewScreenRoute.ONBOARDING &&
                            uiState.previewRoute != PreviewScreenRoute.AUTH
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = if (config.rtlArabicDefault) config.appNameAr else config.appNameEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = if (config.rtlArabicDefault) "RTL" else "LTR",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Active Template Screen Content
                        Box(modifier = Modifier.weight(1f)) {
                            when (uiState.previewRoute) {
                                PreviewScreenRoute.ONBOARDING -> PreviewOnboardingPane(
                                    config = config,
                                    onContinue = {
                                        val next = if (TemplateModule.AUTH in config.enabledModules) {
                                            PreviewScreenRoute.AUTH
                                        } else {
                                            PreviewScreenRoute.DASHBOARD
                                        }
                                        onSelectRoute(next)
                                    }
                                )

                                PreviewScreenRoute.AUTH -> PreviewAuthPane(
                                    config = config,
                                    onAuthenticated = { onSelectRoute(PreviewScreenRoute.DASHBOARD) }
                                )

                                PreviewScreenRoute.DASHBOARD -> PreviewDashboardPane(
                                    config = config,
                                    records = uiState.previewRecords,
                                    onNavigate = onSelectRoute
                                )

                                PreviewScreenRoute.RECORDS -> PreviewRecordsPane(
                                    config = config,
                                    records = uiState.previewRecords,
                                    searchQuery = uiState.previewSearchQuery,
                                    onlyCompleted = uiState.previewOnlyCompleted,
                                    selectedRecord = uiState.previewSelectedRecord,
                                    onSearchChange = onPreviewSearchChange,
                                    onFilterChange = onPreviewFilterChange,
                                    onSelectRecord = onSelectRecord,
                                    onAddRecord = onAddRecord,
                                    onToggleComplete = onToggleRecordComplete,
                                    onDeleteRecord = onDeleteRecord
                                )

                                PreviewScreenRoute.NOTIFICATIONS -> PreviewNotificationsPane(
                                    notifications = uiState.previewNotifications,
                                    onMarkAllRead = onMarkAllNotificationsRead
                                )

                                PreviewScreenRoute.SETTINGS -> PreviewSettingsPane(
                                    config = config,
                                    onDarkModeChange = onDarkDefaultChange,
                                    onRtlChange = onRtlDefaultChange,
                                    onLogout = { onSelectRoute(PreviewScreenRoute.AUTH) }
                                )
                            }
                        }

                        // Simulated Flutter Template Bottom NavigationBar
                        val shellRoutes = uiState.availablePreviewRoutes.filter {
                            it != PreviewScreenRoute.ONBOARDING && it != PreviewScreenRoute.AUTH
                        }
                        if (uiState.previewRoute in shellRoutes) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 3.dp
                            ) {
                                shellRoutes.forEach { dest ->
                                    val destLabel = if (dest == PreviewScreenRoute.RECORDS) {
                                        config.preset.entityPluralAr
                                    } else {
                                        dest.titleAr
                                    }
                                    val destIcon = when (dest) {
                                        PreviewScreenRoute.DASHBOARD -> Icons.Outlined.Dashboard
                                        PreviewScreenRoute.RECORDS -> Icons.Outlined.Inventory2
                                        PreviewScreenRoute.NOTIFICATIONS -> Icons.Outlined.Notifications
                                        PreviewScreenRoute.SETTINGS -> Icons.Outlined.Settings
                                        else -> Icons.Outlined.Dashboard
                                    }
                                    NavigationBarItem(
                                        selected = uiState.previewRoute == dest,
                                        onClick = { onSelectRoute(dest) },
                                        icon = { Icon(destIcon, contentDescription = destLabel) },
                                        label = { Text(destLabel, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
