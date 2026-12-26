package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.generator.FlutterProjectGenerator
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeString
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.StudioUiState

@Composable
fun GuideScreen(
    uiState: StudioUiState,
    onToggleChecklistItem: (Int) -> Unit,
    onCopyText: (String) -> Unit,
    onExportZip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.config
    val safePkg = FlutterProjectGenerator.sanitizePackageName(config.packageName)
    val cliCommands = """
# 1. فك ضغط ملف ${safePkg}_flutter_template.zip ثم ادخل للمجلد
cd $safePkg

# 2. إنشاء ملفات منصات Android و iOS و Web تلقائياً
flutter create . --org com.example --project-name $safePkg

# 3. تثبيت الحزم وتشغيل التطبيق
flutter pub get
flutter run
    """.trimIndent()

    val newFeatureSnippet = """
// إضافة وحدة جديدة (مثال: invoices) في 3 خطوات:
// 1) أنشئ مجلد lib/features/invoices/
// 2) أضف model + repository + screen بنفس نمط ${config.preset.entityDartFile}
// 3) سجّل المسار في lib/core/router/app_router.dart:
GoRoute(
  path: '/invoices',
  builder: (_, __) => const InvoicesScreen(),
),
    """.trimIndent()

    val checklistItems = listOf(
        "تصدير المشروع بصيغة ZIP وتوليد ملفات المنصات عبر flutter create .",
        "تحديث رابط الخادم apiBaseUrl في lib/core/constants/app_constants.dart",
        "استبدال InMemory${config.preset.entityDartClass}Repository بـ ApiClient أو Firebase",
        "إضافة شعار وهوية نظامك في مجلد assets/ وتحديث أيقونة التطبيق",
        "اختبار الشاشات في الوضع الداكن والفاتح وباتجاه RTL و LTR",
        "بناء نسخة الإصدار عبر flutter build appbundle --release"
    )
    val progress = uiState.guideCheckedSteps.size.toFloat() / checklistItems.size.toFloat()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Summary
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.RocketLaunch,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.guide_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = stringResource(R.string.guide_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onExportZip,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("guide_export_zip_button")
                        ) {
                            Icon(Icons.Outlined.Archive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("تصدير قالب ${config.appNameAr} (ZIP)")
                        }
                    }
                }
            }

            // Quick Start CLI Commands
            item {
                GuideCard(
                    icon = Icons.Outlined.Terminal,
                    title = stringResource(R.string.guide_quick_start),
                    onCopy = { onCopyText(cliCommands) }
                ) {
                    CodeSnippetBox(code = cliCommands)
                }
            }

            // How to Extend to Any System
            item {
                GuideCard(
                    icon = Icons.Outlined.Extension,
                    title = stringResource(R.string.guide_extend_title),
                    onCopy = { onCopyText(newFeatureSnippet) }
                ) {
                    Text(
                        text = "تم تصميم القالب بفصل واضح بين النواة (core) والوحدات (features)، مما يتيح تحويله إلى أي نظام (متجر، عيادة، مطعم، ERP، حجوزات) دون كسر البنية:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    CodeSnippetBox(code = newFeatureSnippet)
                }
            }

            // Interactive Production Checklist
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Checklist,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.guide_checklist_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${uiState.guideCheckedSteps.size}/${checklistItems.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )

                        checklistItems.forEachIndexed { idx, label ->
                            val checked = idx in uiState.guideCheckedSteps
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleChecklistItem(idx) },
                                    modifier = Modifier.testTag("guide_check_$idx")
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (idx < checklistItems.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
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
private fun GuideCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onCopy: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onCopy) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("نسخ")
                }
            }
            content()
        }
    }
}

@Composable
private fun CodeSnippetBox(code: String) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CodeBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = code,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                lineHeight = 20.sp,
                color = CodeString,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}
