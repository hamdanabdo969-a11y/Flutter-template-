package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ArchitectureStyle
import com.example.model.BrandSwatch
import com.example.model.RoutingStrategy
import com.example.model.StateManagement
import com.example.model.SystemDomainPreset
import com.example.model.TemplateModule
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.StudioUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuilderScreen(
    uiState: StudioUiState,
    onSelectPreset: (SystemDomainPreset) -> Unit,
    onAppNameArChange: (String) -> Unit,
    onAppNameEnChange: (String) -> Unit,
    onPackageNameChange: (String) -> Unit,
    onApiBaseUrlChange: (String) -> Unit,
    onSelectArchitecture: (ArchitectureStyle) -> Unit,
    onSelectStateManagement: (StateManagement) -> Unit,
    onSelectRouting: (RoutingStrategy) -> Unit,
    onSelectSwatch: (BrandSwatch) -> Unit,
    onDarkDefaultChange: (Boolean) -> Unit,
    onRtlDefaultChange: (Boolean) -> Unit,
    onMaterial3Change: (Boolean) -> Unit,
    onToggleModule: (TemplateModule) -> Unit,
    onResetDefaults: () -> Unit,
    onOpenPreview: () -> Unit,
    onExportZip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.config

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Studio Banner Card
            item {
                StudioHeroCard(
                    appNameAr = config.appNameAr,
                    packageName = config.packageName,
                    fileCount = uiState.generatedFiles.size,
                    moduleCount = config.enabledModules.size,
                    architectureName = config.architecture.titleEn,
                    stateName = config.stateManagement.titleAr,
                    brandColor = config.brandSwatch.color,
                    onOpenPreview = onOpenPreview,
                    onExportZip = onExportZip
                )
            }

            // Section 1: Ready Domain Presets
            item {
                SectionHeader(
                    icon = Icons.Outlined.Widgets,
                    title = stringResource(R.string.section_presets),
                    trailing = {
                        TextButton(
                            onClick = onResetDefaults,
                            modifier = Modifier.testTag("reset_defaults_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = stringResource(R.string.action_reset_defaults),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_reset_defaults))
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(SystemDomainPreset.entries, key = { it.id }) { preset ->
                        PresetCard(
                            preset = preset,
                            selected = config.preset == preset,
                            onClick = { onSelectPreset(preset) }
                        )
                    }
                }
            }

            // Section 2: App Identity & Core Config
            item {
                SectionHeader(
                    icon = Icons.Outlined.Tune,
                    title = stringResource(R.string.section_identity)
                )
                Spacer(Modifier.height(10.dp))
                StudioSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = config.appNameAr,
                            onValueChange = onAppNameArChange,
                            label = { Text(stringResource(R.string.label_app_name_ar)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_app_name_ar")
                        )
                        OutlinedTextField(
                            value = config.appNameEn,
                            onValueChange = onAppNameEnChange,
                            label = { Text(stringResource(R.string.label_app_name_en)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_app_name_en")
                        )
                        OutlinedTextField(
                            value = config.packageName,
                            onValueChange = onPackageNameChange,
                            label = { Text(stringResource(R.string.label_package_name)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_package_name")
                        )
                        OutlinedTextField(
                            value = config.apiBaseUrl,
                            onValueChange = onApiBaseUrlChange,
                            label = { Text(stringResource(R.string.label_api_base_url)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_api_base_url")
                        )
                    }
                }
            }

            // Section 3: Architecture & State Management
            item {
                SectionHeader(
                    icon = Icons.Outlined.Code,
                    title = stringResource(R.string.section_architecture)
                )
                Spacer(Modifier.height(10.dp))
                StudioSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = stringResource(R.string.label_architecture),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ArchitectureStyle.entries.forEach { arch ->
                                val selected = config.architecture == arch
                                Surface(
                                    onClick = { onSelectArchitecture(arch) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("arch_${arch.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = arch.titleAr,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = arch.descriptionAr,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = stringResource(R.string.label_state_mgmt),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StateManagement.entries.forEach { mgmt ->
                                FilterChip(
                                    selected = config.stateManagement == mgmt,
                                    onClick = { onSelectStateManagement(mgmt) },
                                    label = { Text(mgmt.titleAr) },
                                    modifier = Modifier.testTag("state_${mgmt.name.lowercase()}")
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = stringResource(R.string.label_routing),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RoutingStrategy.entries.forEach { route ->
                                FilterChip(
                                    selected = config.routing == route,
                                    onClick = { onSelectRouting(route) },
                                    label = { Text(route.titleAr) },
                                    modifier = Modifier.testTag("routing_${route.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Section 4: Brand Swatch & Theme Toggles
            item {
                SectionHeader(
                    icon = Icons.Outlined.Palette,
                    title = stringResource(R.string.section_branding)
                )
                Spacer(Modifier.height(10.dp))
                StudioSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = stringResource(R.string.label_brand_color),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BrandSwatch.entries.forEach { swatch ->
                                val selected = config.brandSwatch == swatch
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onSelectSwatch(swatch) }
                                        .testTag("swatch_${swatch.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (selected) 40.dp else 34.dp)
                                            .clip(CircleShape)
                                            .background(swatch.color)
                                            .then(
                                                if (selected) {
                                                    Modifier.border(
                                                        width = 3.dp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        shape = CircleShape
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = swatch.nameAr,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${config.brandSwatch.nameAr}  •  ${config.brandSwatch.hex}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        StudioToggleRow(
                            title = stringResource(R.string.label_dark_mode_default),
                            subtitle = "ThemeMode.dark افتراضياً عند فتح التطبيق",
                            checked = config.darkThemeDefault,
                            onCheckedChange = onDarkDefaultChange,
                            testTag = "toggle_dark_default"
                        )
                        StudioToggleRow(
                            title = stringResource(R.string.label_rtl_default),
                            subtitle = "تضمين flutter_localizations والاتجاه من اليمين لليسار",
                            checked = config.rtlArabicDefault,
                            onCheckedChange = onRtlDefaultChange,
                            testTag = "toggle_rtl_default"
                        )
                        StudioToggleRow(
                            title = stringResource(R.string.label_material3),
                            subtitle = "استخدام ColorScheme.fromSeed ومكوّنات M3 الحديثة",
                            checked = config.useMaterial3,
                            onCheckedChange = onMaterial3Change,
                            testTag = "toggle_material3"
                        )
                    }
                }
            }

            // Section 5: Modules Switchboard
            item {
                SectionHeader(
                    icon = Icons.Outlined.Widgets,
                    title = stringResource(R.string.section_modules)
                )
                Spacer(Modifier.height(10.dp))
                StudioSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TemplateModule.entries.forEachIndexed { idx, module ->
                            val enabled = module in config.enabledModules
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = module.titleAr,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        if (module.required) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "أساسي",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = module.descriptionAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Switch(
                                    checked = enabled,
                                    enabled = !module.required,
                                    onCheckedChange = { onToggleModule(module) },
                                    modifier = Modifier.testTag("module_switch_${module.id}")
                                )
                            }
                            if (idx < TemplateModule.entries.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StudioHeroCard(
    appNameAr: String,
    packageName: String,
    fileCount: Int,
    moduleCount: Int,
    architectureName: String,
    stateName: String,
    brandColor: Color,
    onOpenPreview: () -> Unit,
    onExportZip: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_hero_1798298087785)
    } else {
        null
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_studio_hero_1798298087785,
                contentDescription = "خلفية استوديو قوالب فلتر",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC070D17),
                                Color(0xE60B1220),
                                Color(0xF50B1220)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(brandColor)
                    )
                    Text(
                        text = "FLUTTER 3.24+ • DART 3.5 • MATERIAL 3",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = Color(0xFF93C5FD)
                    )
                }

                Column {
                    Text(
                        text = appNameAr.ifBlank { "مشروع فلتر الجديد" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$packageName • $architectureName • $stateName",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HeroStatPill(label = "$fileCount ملف Dart/YAML")
                    HeroStatPill(label = "$moduleCount وحدات مفعّلة")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenPreview,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brandColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_open_preview_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("معاينة حية", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onExportZip,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_export_zip_button")
                    ) {
                        Icon(Icons.Outlined.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تصدير ZIP", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(label: String) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun PresetCard(
    preset: SystemDomainPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = animateColorAsState(
        targetValue = if (selected) preset.suggestedSwatch.color else MaterialTheme.colorScheme.outlineVariant,
        label = "presetBorder"
    )
    val bgColor = animateColorAsState(
        targetValue = if (selected) {
            preset.suggestedSwatch.color.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        label = "presetBg"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = bgColor.value,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor.value),
        modifier = Modifier
            .width(142.dp)
            .testTag("preset_${preset.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(preset.suggestedSwatch.color.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = presetIcon(preset),
                    contentDescription = null,
                    tint = preset.suggestedSwatch.color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = preset.titleAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "وحدة: ${preset.entityPluralAr}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

private fun presetIcon(preset: SystemDomainPreset): ImageVector = when (preset) {
    SystemDomainPreset.BUSINESS_GENERAL -> Icons.Outlined.BusinessCenter
    SystemDomainPreset.ECOMMERCE -> Icons.Outlined.ShoppingBag
    SystemDomainPreset.CLINIC -> Icons.Outlined.LocalHospital
    SystemDomainPreset.RESTAURANT -> Icons.Outlined.Restaurant
    SystemDomainPreset.TASKS -> Icons.Outlined.TaskAlt
    SystemDomainPreset.REAL_ESTATE -> Icons.Outlined.Apartment
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

@Composable
private fun StudioSectionCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
