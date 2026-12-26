package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GeneratedFile
import com.example.ui.theme.BuildEmerald400
import com.example.ui.theme.CodeAnnotation
import com.example.ui.theme.CodeBg
import com.example.ui.theme.CodeComment
import com.example.ui.theme.CodeDefault
import com.example.ui.theme.CodeGutterBg
import com.example.ui.theme.CodeKeyword
import com.example.ui.theme.CodeNumber
import com.example.ui.theme.CodeString
import com.example.ui.theme.CodeType
import com.example.ui.theme.FlutterSky400
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.StudioUiState

@Composable
fun CodeExplorerScreen(
    uiState: StudioUiState,
    onSelectFile: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onCopyFile: (GeneratedFile) -> Unit,
    onCopyTree: () -> Unit,
    onExportZip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredFiles = remember(uiState.generatedFiles, uiState.codeSearchQuery) {
        val q = uiState.codeSearchQuery.trim()
        if (q.isEmpty()) uiState.generatedFiles
        else uiState.generatedFiles.filter {
            it.path.contains(q, ignoreCase = true) ||
                it.descriptionAr.contains(q, ignoreCase = true)
        }
    }
    val selectedFile = uiState.selectedFile

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
            // Canonical List-Detail split view on tablets/foldables
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(300.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CodeExplorerHeader(
                        fileCount = uiState.generatedFiles.size,
                        searchQuery = uiState.codeSearchQuery,
                        onSearchChange = onSearchChange,
                        onCopyTree = onCopyTree,
                        onExportZip = onExportZip
                    )
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredFiles, key = { it.path }) { file ->
                            FileListRow(
                                file = file,
                                selected = file.path == selectedFile.path,
                                onClick = { onSelectFile(file.path) }
                            )
                        }
                    }
                }

                CodeViewerCard(
                    file = selectedFile,
                    onCopyFile = { onCopyFile(selectedFile) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            // Compact vertical layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CodeExplorerHeader(
                    fileCount = uiState.generatedFiles.size,
                    searchQuery = uiState.codeSearchQuery,
                    onSearchChange = onSearchChange,
                    onCopyTree = onCopyTree,
                    onExportZip = onExportZip
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(filteredFiles, key = { it.path }) { file ->
                        FileChipItem(
                            file = file,
                            selected = file.path == selectedFile.path,
                            onClick = { onSelectFile(file.path) }
                        )
                    }
                }

                CodeViewerCard(
                    file = selectedFile,
                    onCopyFile = { onCopyFile(selectedFile) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CodeExplorerHeader(
    fileCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onCopyTree: () -> Unit,
    onExportZip: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.code_explorer_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.code_files_count, fileCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(
                onClick = onCopyTree,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("copy_tree_button")
            ) {
                Icon(Icons.Outlined.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_copy_tree))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(stringResource(R.string.code_search_hint)) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("code_search_input")
            )
            Button(
                onClick = onExportZip,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("code_export_zip_button")
            ) {
                Icon(Icons.Outlined.Archive, contentDescription = stringResource(R.string.action_export_zip))
            }
        }
    }
}

@Composable
private fun FileChipItem(
    file: GeneratedFile,
    selected: Boolean,
    onClick: () -> Unit
) {
    val badgeColor = languageBadgeColor(file.language)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.testTag("file_chip_${file.fileName}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = badgeColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = file.language.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Column {
                Text(
                    text = file.fileName,
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = JetBrainsMonoFontFamily,
                    maxLines = 1
                )
                Text(
                    text = file.folder,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FileListRow(
    file: GeneratedFile,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (file.folder == ".") Icons.Outlined.Description else Icons.Outlined.Folder,
                contentDescription = null,
                tint = languageBadgeColor(file.language),
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.fileName,
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = JetBrainsMonoFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = file.path,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CodeViewerCard(
    file: GeneratedFile,
    onCopyFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lines = remember(file.content) { file.content.lines() }
    val highlightedLines = remember(file.content, file.language) {
        lines.map { line -> highlightCodeLine(line, file.language) }
    }
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = CodeBg),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Editor Top Bar (Arabic metadata + Copy CTA)
            Surface(color = CodeGutterBg) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = file.path,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = FlutterSky400,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${file.descriptionAr}  •  ${stringResource(R.string.code_lines_count, file.lineCount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8),
                                maxLines = 2
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onCopyFile,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("copy_current_code_button")
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_copy_code))
                        }
                    }
                }
            }

            // Strictly LTR Monospace Code Canvas with Line Numbers
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(verticalScroll)
                        .background(CodeBg)
                ) {
                    // Line Numbers Gutter
                    Column(
                        modifier = Modifier
                            .background(CodeGutterBg)
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        lines.indices.forEach { idx ->
                            Text(
                                text = "${idx + 1}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 20.sp,
                                color = CodeComment
                            )
                        }
                    }

                    // Syntax-highlighted Dart / YAML source
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(horizontalScroll)
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        highlightedLines.forEach { annotatedLine ->
                            Text(
                                text = annotatedLine,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 20.sp,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun languageBadgeColor(language: String): Color = when (language.lowercase()) {
    "dart" -> FlutterSky400
    "yaml" -> BuildEmerald400
    else -> CodeAnnotation
}

private val dartKeywords = setOf(
    "import", "class", "extends", "implements", "abstract", "interface", "final",
    "const", "static", "return", "void", "async", "await", "if", "else", "for",
    "in", "true", "false", "null", "required", "super", "this", "new", "factory",
    "get", "set", "var", "late", "override"
)

private val tokenRegex = Regex("""(//.*|#.*|'[^']*'|"[^"]*"|@\w+|\b\d+(?:\.\d+)?\b|\b[A-Z][A-Za-z0-9_]*\b|\b[a-z_][A-Za-z0-9_]*\b)""")

private fun highlightCodeLine(line: String, language: String): AnnotatedString {
    return buildAnnotatedString {
        append(line)
        addStyle(SpanStyle(color = CodeDefault), 0, line.length)

        tokenRegex.findAll(line).forEach { match ->
            val token = match.value
            val start = match.range.first
            val end = match.range.last + 1
            val color = when {
                token.startsWith("//") || (language == "yaml" && token.startsWith("#")) -> CodeComment
                token.startsWith("'") || token.startsWith("\"") -> CodeString
                token.startsWith("@") -> CodeAnnotation
                token.first().isDigit() -> CodeNumber
                language == "dart" && token in dartKeywords -> CodeKeyword
                language == "dart" && token.first().isUpperCase() -> CodeType
                language == "yaml" && line.trimStart().startsWith("$token:") -> CodeKeyword
                else -> null
            }
            if (color != null) {
                addStyle(SpanStyle(color = color), start, end)
            }
        }
    }
}
