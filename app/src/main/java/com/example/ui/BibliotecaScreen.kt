package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.GeminiAssistantViewModel
import com.example.data.CommandRecord
import com.example.ui.components.CategoryCardsGrid
import com.example.ui.components.CommandCard
import com.example.ui.components.CommandEditorDialog
import com.example.ui.components.FilterSheet
import com.example.ui.components.GeminiAssistantDialog
import com.example.ui.components.SubcategoryCardsWrap
import com.example.ui.theme.BrandBlueStrongDark
import com.example.ui.theme.LocalBibliotecaExtras
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class GeminiLaunchRequest(
    val commandLabel: String? = null,
    val initialPrompt: String = "",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BibliotecaScreen(
    viewModel: CatalogViewModel,
    geminiViewModel: GeminiAssistantViewModel,
    isDarkTheme: Boolean,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val geminiUiState by geminiViewModel.uiState.collectAsStateWithLifecycle()
    val isEditorOpen by viewModel.isEditorOpen.collectAsStateWithLifecycle()
    val editorMode by viewModel.editorMode.collectAsStateWithLifecycle()
    val editingRecord by viewModel.editingRecord.collectAsStateWithLifecycle()
    val deletingRecord by viewModel.deletingRecord.collectAsStateWithLifecycle()
    val importPreview by viewModel.importPreview.collectAsStateWithLifecycle()

    val extras = LocalBibliotecaExtras.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showCategoriesPanel by remember { mutableStateOf(false) }
    var geminiRequest by remember { mutableStateOf<GeminiLaunchRequest?>(null) }
    var showChrome by remember { mutableStateOf(true) }
    var scrollAccumulator by remember { mutableFloatStateOf(0f) }
    val showScrollToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }

    var pendingBackupJson by remember { mutableStateOf<String?>(null) }
    var pendingBackupCount by remember { mutableIntStateOf(0) }

    val scrollThresholdPx = with(density) { 20.dp.toPx() }
    val nestedScrollConnection = remember(scrollThresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                if (dy < 0f) {
                    if (scrollAccumulator > 0f) scrollAccumulator = 0f
                    scrollAccumulator += dy
                    if (scrollAccumulator <= -scrollThresholdPx && showChrome) {
                        showChrome = false
                        scrollAccumulator = 0f
                    }
                } else if (dy > 0f) {
                    if (scrollAccumulator < 0f) scrollAccumulator = 0f
                    scrollAccumulator += dy
                    if (scrollAccumulator >= scrollThresholdPx && !showChrome) {
                        showChrome = true
                        scrollAccumulator = 0f
                    }
                }
                return Offset.Zero
            }
        }
    }

    val isAtTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }

    LaunchedEffect(isAtTop) {
        if (isAtTop) {
            showChrome = true
            scrollAccumulator = 0f
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        val json = pendingBackupJson
        val count = pendingBackupCount
        pendingBackupJson = null
        if (uri != null && json != null) {
            scope.launch {
                val writeResult = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                            it.write(json)
                        } ?: error("Não foi possível abrir o destino.")
                    }
                }
                writeResult
                    .onSuccess { viewModel.notifyBackupExported(count) }
                    .onFailure { viewModel.notifyError("Erro ao salvar o arquivo de backup.") }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val readResult = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        } ?: error("Arquivo vazio.")
                    }
                }
                readResult
                    .onSuccess { viewModel.onImportFileRead(it) }
                    .onFailure { viewModel.notifyError("Erro ao ler o arquivo selecionado.") }
            }
        }
    }

    val undoLabel = stringResource(R.string.action_undo)
    val deletedMsgTemplate = stringResource(R.string.msg_command_deleted_undo)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Toast -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short,
                    )
                }
                is UiEvent.DeletedWithUndo -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = deletedMsgTemplate.format(event.cmd),
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoLastDelete()
                    }
                }
                is UiEvent.BackupReadyToShare -> {
                    pendingBackupJson = event.json
                    pendingBackupCount = event.count
                    val dateStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    exportLauncher.launch("biblioteca-ia-backup-$dateStamp.json")
                }
            }
        }
    }

    val copyToClipboard: (CommandRecord, String, String) -> Unit = { record, label, text ->
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        viewModel.markUsed(record)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = "$label copiado!",
                duration = SnackbarDuration.Short,
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extras.pageBackgroundGradient),
    ) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(nestedScrollConnection),
        ) {
            val contentModifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.TopCenter)

            when (val state = uiState) {
                is CatalogUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.loading_catalog),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                is CatalogUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.error_catalog),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = { viewModel.loadCatalog() },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }

                is CatalogUiState.Ready -> {
                    val effectiveShowChrome = showChrome || state.filteredCommands.isEmpty()

                    Column(modifier = contentModifier) {
                        // Top pinned container: frosted blue gradient header + sticky search + wrapped filters (ZERO white background!)
                        Surface(
                            color = Color.Transparent,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(extras.headerGradient),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Ultra-compact collapsible header bar
                                AnimatedVisibility(
                                    visible = effectiveShowChrome,
                                    enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                                    exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(38.dp)
                                                .background(extras.headerGradient)
                                                .padding(start = 12.dp, end = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = extras.whiteText.copy(alpha = 0.18f),
                                                    border = BorderStroke(
                                                        0.8.dp,
                                                        extras.outlineDeep.copy(alpha = 0.45f),
                                                    ),
                                                ) {
                                                    Box(
                                                        modifier = Modifier.size(22.dp),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = extras.whiteText,
                                                            modifier = Modifier.size(13.dp),
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = stringResource(R.string.app_name),
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = extras.whiteText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(5.dp),
                                                    color = Color(0x3D09327A),
                                                ) {
                                                    Text(
                                                        text = state.totalActiveCommands.toString(),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                        color = extras.whiteText.copy(alpha = 0.94f),
                                                        maxLines = 1,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .widthIn(min = 44.dp)
                                                        .height(38.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { viewModel.toggleDarkTheme(isDarkTheme) }
                                                        .testTag("theme_toggle_button"),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = if (isDarkTheme) {
                                                            Icons.Outlined.LightMode
                                                        } else {
                                                            Icons.Outlined.DarkMode
                                                        },
                                                        contentDescription = stringResource(R.string.action_theme_toggle),
                                                        tint = extras.whiteText,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                                Box {
                                                    Box(
                                                        modifier = Modifier
                                                            .widthIn(min = 44.dp)
                                                            .height(38.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable { showOverflowMenu = true }
                                                            .testTag("overflow_menu_button"),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.MoreVert,
                                                            contentDescription = stringResource(R.string.action_more_options),
                                                            tint = extras.whiteText,
                                                            modifier = Modifier.size(19.dp),
                                                        )
                                                    }
                                                    DropdownMenu(
                                                        expanded = showOverflowMenu,
                                                        onDismissRequest = { showOverflowMenu = false },
                                                        containerColor = extras.modalSurface,
                                                    ) {
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    text = stringResource(R.string.action_gemini_assistant),
                                                                    fontWeight = FontWeight.Bold,
                                                                )
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.AutoAwesome,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                )
                                                            },
                                                            onClick = {
                                                                showOverflowMenu = false
                                                                geminiViewModel.reset()
                                                                geminiRequest = GeminiLaunchRequest()
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("menu_gemini_assistant"),
                                                        )
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    text = stringResource(R.string.action_new_command),
                                                                    fontWeight = FontWeight.SemiBold,
                                                                )
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Add,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                )
                                                            },
                                                            onClick = {
                                                                showOverflowMenu = false
                                                                viewModel.openCreateEditor(EditorMode.COMMAND)
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("menu_new_command"),
                                                        )
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    text = stringResource(R.string.action_new_prompt),
                                                                    fontWeight = FontWeight.SemiBold,
                                                                )
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.EditNote,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                )
                                                            },
                                                            onClick = {
                                                                showOverflowMenu = false
                                                                viewModel.openCreateEditor(EditorMode.PROMPT)
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("menu_new_prompt"),
                                                        )
                                                        HorizontalDivider(
                                                            color = MaterialTheme.colorScheme.outlineVariant,
                                                            modifier = Modifier.padding(vertical = 4.dp),
                                                        )
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    text = "${stringResource(R.string.tab_with_preview)} (${state.totalWithPreview})",
                                                                    fontWeight = if (state.filters.quickTab == QuickTab.WITH_PREVIEW) {
                                                                        FontWeight.Bold
                                                                    } else {
                                                                        FontWeight.Normal
                                                                    },
                                                                )
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.Image,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                )
                                                            },
                                                            trailingIcon = if (state.filters.quickTab == QuickTab.WITH_PREVIEW) {
                                                                {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.Check,
                                                                        contentDescription = null,
                                                                        tint = MaterialTheme.colorScheme.primary,
                                                                        modifier = Modifier.size(18.dp),
                                                                    )
                                                                }
                                                            } else {
                                                                null
                                                            },
                                                            onClick = {
                                                                showOverflowMenu = false
                                                                showCategoriesPanel = false
                                                                viewModel.selectQuickTab(QuickTab.WITH_PREVIEW)
                                                                scope.launch { listState.animateScrollToItem(0) }
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("menu_with_preview"),
                                                        )
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    text = stringResource(R.string.tab_recents),
                                                                    fontWeight = if (state.filters.quickTab == QuickTab.RECENTS) {
                                                                        FontWeight.Bold
                                                                    } else {
                                                                        FontWeight.Normal
                                                                    },
                                                                )
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.History,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                )
                                                            },
                                                            trailingIcon = if (state.filters.quickTab == QuickTab.RECENTS) {
                                                                {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.Check,
                                                                        contentDescription = null,
                                                                        tint = MaterialTheme.colorScheme.primary,
                                                                        modifier = Modifier.size(18.dp),
                                                                    )
                                                                }
                                                            } else {
                                                                null
                                                            },
                                                            onClick = {
                                                                showOverflowMenu = false
                                                                showCategoriesPanel = false
                                                                viewModel.selectQuickTab(QuickTab.RECENTS)
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("menu_recents"),
                                                        )
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    text = "${stringResource(R.string.tab_custom)} (${state.totalCustom})",
                                                                    fontWeight = if (state.filters.quickTab == QuickTab.CUSTOM) {
                                                                        FontWeight.Bold
                                                                    } else {
                                                                        FontWeight.Normal
                                                                    },
                                                                )
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.PersonOutline,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                )
                                                            },
                                                            trailingIcon = if (state.filters.quickTab == QuickTab.CUSTOM) {
                                                                {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.Check,
                                                                        contentDescription = null,
                                                                        tint = MaterialTheme.colorScheme.primary,
                                                                        modifier = Modifier.size(18.dp),
                                                                    )
                                                                }
                                                            } else {
                                                                null
                                                            },
                                                            onClick = {
                                                                showOverflowMenu = false
                                                                showCategoriesPanel = false
                                                                viewModel.selectQuickTab(QuickTab.CUSTOM)
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("menu_custom"),
                                                        )
                                                        HorizontalDivider(
                                                            color = MaterialTheme.colorScheme.outlineVariant,
                                                            modifier = Modifier.padding(vertical = 4.dp),
                                                        )
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(stringResource(R.string.action_export_backup))
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.FileDownload,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                )
                                                            },
                                                            onClick = {
                                                                showOverflowMenu = false
                                                                viewModel.prepareExportBackup()
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("menu_export_backup"),
                                                        )
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(stringResource(R.string.action_import_backup))
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.FileUpload,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                )
                                                            },
                                                            onClick = {
                                                                showOverflowMenu = false
                                                                importLauncher.launch(
                                                                    arrayOf("application/json", "text/plain", "*/*"),
                                                                )
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("menu_import_backup"),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = extras.outlineDeep.copy(alpha = 0.5f),
                                        )
                                    }
                                }

                                // Pinned Search Bar ("Buscar comando") — ALWAYS visible!
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            start = 12.dp,
                                            end = 12.dp,
                                            top = 4.dp,
                                            bottom = if (effectiveShowChrome) 1.dp else 5.dp,
                                        ),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedTextField(
                                        value = state.filters.query,
                                        onValueChange = { viewModel.updateQuery(it) },
                                        placeholder = {
                                            Text(
                                                text = stringResource(R.string.search_placeholder),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Search,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        },
                                        trailingIcon = {
                                            if (state.filters.query.isNotEmpty()) {
                                                IconButton(
                                                    onClick = { viewModel.updateQuery("") },
                                                    modifier = Modifier.testTag("clear_search_button"),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Close,
                                                        contentDescription = stringResource(R.string.search_clear),
                                                    )
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color(0x36FFFFFF),
                                            unfocusedContainerColor = Color(0x26FFFFFF),
                                            focusedBorderColor = extras.whiteText,
                                            unfocusedBorderColor = extras.cardBorder,
                                            focusedTextColor = extras.whiteText,
                                            unfocusedTextColor = extras.whiteText,
                                            focusedPlaceholderColor = extras.whiteText.copy(alpha = 0.78f),
                                            unfocusedPlaceholderColor = extras.whiteText.copy(alpha = 0.78f),
                                            cursorColor = extras.whiteText,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("search_input"),
                                    )

                                    AnimatedVisibility(
                                        visible = effectiveShowChrome,
                                        enter = fadeIn(tween(180)),
                                        exit = fadeOut(tween(120)),
                                    ) {
                                        val activeSheetFilters = listOfNotNull(
                                            state.filters.categoryKey,
                                            state.filters.subcategory,
                                            state.filters.objective,
                                        ).size
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color.Transparent,
                                            border = BorderStroke(
                                                1.dp,
                                                if (activeSheetFilters > 0) {
                                                    extras.outlineDeep
                                                } else {
                                                    extras.outlineDeep.copy(alpha = 0.28f)
                                                },
                                            ),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .background(
                                                        if (activeSheetFilters > 0) {
                                                            extras.brandGradient
                                                        } else {
                                                            extras.softBlueGradient
                                                        },
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                IconButton(
                                                    onClick = { showFilterSheet = true },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("open_filters_button"),
                                                ) {
                                                    BadgedBox(
                                                        badge = {
                                                            if (activeSheetFilters > 0) {
                                                                Badge(
                                                                    containerColor = extras.whiteText,
                                                                    contentColor = BrandBlueStrongDark,
                                                                ) {
                                                                    Text(activeSheetFilters.toString())
                                                                }
                                                            }
                                                        },
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.FilterList,
                                                            contentDescription = stringResource(R.string.action_filters),
                                                            tint = if (activeSheetFilters > 0) {
                                                                extras.whiteText
                                                            } else {
                                                                MaterialTheme.colorScheme.primary
                                                            },
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Single aligned row of 4 core buttons (Recentes & Meus moved to ⋮ menu)
                                AnimatedVisibility(
                                    visible = effectiveShowChrome,
                                    enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                                    exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            QuickTabPill(
                                                label = stringResource(R.string.tab_all),
                                                selected = state.filters.quickTab == QuickTab.ALL && !showCategoriesPanel,
                                                onClick = {
                                                    showCategoriesPanel = false
                                                    viewModel.selectQuickTab(QuickTab.ALL)
                                                },
                                                tag = "tab_all",
                                                modifier = Modifier.weight(0.78f),
                                            )
                                            QuickTabPill(
                                                label = stringResource(R.string.tab_favorites),
                                                selected = state.filters.quickTab == QuickTab.FAVORITES,
                                                onClick = { viewModel.selectQuickTab(QuickTab.FAVORITES) },
                                                tag = "tab_favorites",
                                                modifier = Modifier.weight(0.96f),
                                            )
                                            QuickTabPill(
                                                label = stringResource(R.string.tab_combos),
                                                selected = state.filters.quickTab == QuickTab.COMBOS,
                                                onClick = { viewModel.selectQuickTab(QuickTab.COMBOS) },
                                                tag = "tab_combos",
                                                modifier = Modifier.weight(0.90f),
                                            )
                                            CategoryTogglePill(
                                                expanded = showCategoriesPanel,
                                                hasActiveCategory = state.filters.categoryKey != null,
                                                onClick = {
                                                    showCategoriesPanel = !showCategoriesPanel
                                                    if (showCategoriesPanel) {
                                                        scope.launch { listState.animateScrollToItem(0) }
                                                    }
                                                },
                                                modifier = Modifier.weight(1.36f),
                                            )
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = if (state.filteredCommands.size == 1) {
                                                    stringResource(R.string.results_count_one)
                                                } else {
                                                    stringResource(R.string.results_count_many, state.filteredCommands.size)
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .padding(vertical = 4.dp)
                                                    .testTag("results_count_text"),
                                            )
                                            if (state.filters.hasAnyFilter) {
                                                TextButton(
                                                    onClick = {
                                                        showCategoriesPanel = false
                                                        viewModel.clearFilters()
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("clear_all_filters_button"),
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.action_clear_filters),
                                                        style = MaterialTheme.typography.labelMedium,
                                                    )
                                                }
                                            }
                                        }

                                        if (
                                            state.filters.quickTab == QuickTab.WITH_PREVIEW ||
                                            state.filters.quickTab == QuickTab.RECENTS ||
                                            state.filters.quickTab == QuickTab.CUSTOM ||
                                            state.filters.categoryKey != null ||
                                            state.filters.subcategory != null ||
                                            state.filters.objective != null
                                        ) {
                                            FlowRow(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 14.dp, end = 14.dp, bottom = 6.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                if (state.filters.quickTab == QuickTab.WITH_PREVIEW) {
                                                    InputChip(
                                                        selected = true,
                                                        onClick = { viewModel.selectQuickTab(QuickTab.ALL) },
                                                        label = {
                                                            Text("${stringResource(R.string.tab_with_preview)} (${state.totalWithPreview})")
                                                        },
                                                        trailingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Close,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        },
                                                    )
                                                }
                                                if (state.filters.quickTab == QuickTab.RECENTS) {
                                                    InputChip(
                                                        selected = true,
                                                        onClick = { viewModel.selectQuickTab(QuickTab.ALL) },
                                                        label = { Text(stringResource(R.string.tab_recents)) },
                                                        trailingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Close,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        },
                                                    )
                                                }
                                                if (state.filters.quickTab == QuickTab.CUSTOM) {
                                                    InputChip(
                                                        selected = true,
                                                        onClick = { viewModel.selectQuickTab(QuickTab.ALL) },
                                                        label = {
                                                            Text("${stringResource(R.string.tab_custom)} (${state.totalCustom})")
                                                        },
                                                        trailingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Close,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        },
                                                    )
                                                }
                                                state.filters.categoryKey?.let { catKey ->
                                                    val cat = state.categories.find { it.k == catKey }
                                                    InputChip(
                                                        selected = true,
                                                        onClick = { viewModel.selectCategory(null) },
                                                        label = { Text(cat?.let { "${it.e} ${it.n}" } ?: catKey) },
                                                        trailingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Close,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        },
                                                    )
                                                }
                                                state.filters.subcategory?.let { sub ->
                                                    InputChip(
                                                        selected = true,
                                                        onClick = { viewModel.selectSubcategory(null) },
                                                        label = { Text(sub) },
                                                        trailingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Close,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        },
                                                    )
                                                }
                                                state.filters.objective?.let { obj ->
                                                    InputChip(
                                                        selected = true,
                                                        onClick = { viewModel.selectObjective(null) },
                                                        label = { Text(obj) },
                                                        trailingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Close,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = extras.outlineDeep.copy(alpha = 0.16f))
                            }
                        }

                        // Single full-page vertical LazyColumn (includes vertical Category & Subcategory cards when toggled!)
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(
                                start = 14.dp,
                                end = 14.dp,
                                top = 8.dp,
                                bottom = 76.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("commands_list"),
                        ) {
                            if (showCategoriesPanel) {
                                item(key = "categories_cards_panel") {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.Transparent,
                                        border = BorderStroke(1.dp, extras.cardBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                brush = extras.softBlueGradient,
                                                shape = RoundedCornerShape(16.dp),
                                            ),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.filter_category_label),
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                TextButton(
                                                    onClick = { showCategoriesPanel = false },
                                                    modifier = Modifier.heightIn(min = 48.dp),
                                                ) {
                                                    Text("Fechar")
                                                }
                                            }

                                            CategoryCardsGrid(
                                                categories = state.categories,
                                                categoryCounts = state.categoryCounts,
                                                selectedCategoryKey = state.filters.categoryKey,
                                                onSelectCategory = { viewModel.selectCategory(it) },
                                            )

                                            if (state.filters.categoryKey != null && state.subcategories.isNotEmpty()) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant,
                                                )
                                                Text(
                                                    text = stringResource(R.string.filter_subcategory_label),
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                SubcategoryCardsWrap(
                                                    subcategories = state.subcategories,
                                                    subcategoryCounts = state.subcategoryCounts,
                                                    selectedSubcategory = state.filters.subcategory,
                                                    allLabel = stringResource(R.string.filter_subcategory_all),
                                                    onSelectSubcategory = { viewModel.selectSubcategory(it) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (state.filteredCommands.isEmpty()) {
                                item(key = "empty_state") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 48.dp, horizontal = 24.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.SearchOff,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(48.dp),
                                            )
                                            Text(
                                                text = stringResource(R.string.empty_title),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                            )
                                            Text(
                                                text = stringResource(R.string.empty_subtitle),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedButton(
                                                onClick = { viewModel.clearFilters() },
                                                modifier = Modifier.heightIn(min = 48.dp),
                                            ) {
                                                Text(stringResource(R.string.action_clear_filters))
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(
                                    items = state.filteredCommands,
                                    key = { it.key },
                                    contentType = { if (it.isCombo) "combo" else "command" },
                                ) { record ->
                                    CommandCard(
                                        record = record,
                                        onCopy = { label, text -> copyToClipboard(record, label, text) },
                                        onToggleFavorite = { viewModel.toggleFavorite(record) },
                                        onEdit = { viewModel.openEditEditor(record) },
                                        onDelete = { viewModel.requestDelete(record) },
                                        onRestoreOriginal = { viewModel.restoreOriginal(record) },
                                        onJumpToCommand = { cmd ->
                                            viewModel.jumpToCommand(cmd)
                                            showChrome = true
                                            scope.launch { listState.animateScrollToItem(0) }
                                        },
                                        onObjectiveClick = { obj ->
                                            viewModel.selectObjective(obj)
                                            showChrome = true
                                            scope.launch { listState.animateScrollToItem(0) }
                                        },
                                        onRunWithGemini = { resolvedPrompt ->
                                            geminiViewModel.reset()
                                            geminiRequest = GeminiLaunchRequest(
                                                commandLabel = record.cmd,
                                                initialPrompt = resolvedPrompt,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // Discreet scroll-to-top arrow button when scrolled down
                    AnimatedVisibility(
                        visible = showScrollToTop,
                        enter = fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.85f),
                        exit = fadeOut(tween(140)) + scaleOut(tween(140), targetScale = 0.85f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 14.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (extras.isGlassBlue) Color(0xB809327A) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, Color(0x73FFFFFF)),
                            shadowElevation = 3.dp,
                        ) {
                            IconButton(
                                onClick = {
                                    showChrome = true
                                    scope.launch { listState.animateScrollToItem(0) }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("scroll_to_top_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = stringResource(R.string.scroll_to_top),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    // Filter bottom sheet (objectives + 2-column vertical categories + wrapped subcategories)
                    if (showFilterSheet) {
                        FilterSheet(
                            categories = state.categories,
                            categoryCounts = state.categoryCounts,
                            subcategories = state.subcategories,
                            subcategoryCounts = state.subcategoryCounts,
                            objectives = state.objectives,
                            filters = state.filters,
                            resultCount = state.filteredCommands.size,
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onSelectSubcategory = { viewModel.selectSubcategory(it) },
                            onSelectObjective = { viewModel.selectObjective(it) },
                            onClearAll = { viewModel.clearModalFiltersOnly() },
                            onDismiss = { showFilterSheet = false },
                        )
                    }

                    // Command / Combo / Prompt create & edit dialog
                    if (isEditorOpen) {
                        CommandEditorDialog(
                            categories = state.categories,
                            availableObjectives = state.objectives,
                            editingRecord = editingRecord,
                            initialMode = editorMode,
                            onSave = { viewModel.saveCommand(it) },
                            onDismiss = { viewModel.closeEditor() },
                        )
                    }

                    // Gemini AI assistant / prompt runner dialog
                    geminiRequest?.let { req ->
                        GeminiAssistantDialog(
                            commandLabel = req.commandLabel,
                            initialPrompt = req.initialPrompt,
                            uiState = geminiUiState,
                            onRunPrompt = { geminiViewModel.generateStream(it) },
                            onStop = { geminiViewModel.cancelGeneration() },
                            onCopyResponse = { responseText ->
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(
                                    ClipData.newPlainText("Resposta Gemini", responseText),
                                )
                                scope.launch {
                                    snackbarHostState.showSnackbar("Resposta copiada!")
                                }
                            },
                            onClearResponse = { geminiViewModel.reset() },
                            onDismiss = {
                                geminiViewModel.cancelGeneration()
                                geminiViewModel.reset()
                                geminiRequest = null
                            },
                        )
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    deletingRecord?.let { target ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelDelete() },
            containerColor = extras.modalSurface,
            title = { Text(stringResource(R.string.delete_title)) },
            text = {
                Text(
                    if (target.isCustom) {
                        stringResource(R.string.delete_message_custom, target.cmd)
                    } else {
                        stringResource(R.string.delete_message_base, target.cmd)
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmDelete() },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_button"),
                ) {
                    Text(stringResource(R.string.delete_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.cancelDelete() },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    // Import Backup confirmation dialog
    importPreview?.let { preview ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissImportPreview() },
            containerColor = extras.modalSurface,
            title = { Text(stringResource(R.string.import_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.import_message,
                        preview.customOrModifiedCount,
                        preview.favoriteCount,
                    ),
                )
            },
            confirmButton = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = { viewModel.applyImport(replaceAll = false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("import_merge_button"),
                    ) {
                        Text(stringResource(R.string.import_merge))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextButton(
                            onClick = { viewModel.dismissImportPreview() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                        OutlinedButton(
                            onClick = { viewModel.applyImport(replaceAll = true) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("import_replace_button"),
                        ) {
                            Text(stringResource(R.string.import_replace))
                        }
                    }
                }
            },
        )
    }
    }
}

@Composable
private fun QuickTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.dp,
                color = if (selected) extras.outlineDeep else extras.outlineDeep.copy(alpha = 0.25f),
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (selected) extras.brandGradient else extras.softBlueGradient)
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = if (selected) extras.whiteText else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CategoryTogglePill(
    expanded: Boolean,
    hasActiveCategory: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current
    val active = expanded || hasActiveCategory
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("toggle_categories_button"),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.dp,
                color = if (active) extras.outlineDeep else extras.outlineDeep.copy(alpha = 0.28f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (active) extras.brandGradient else extras.softBlueGradient)
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
            ) {
                Icon(
                    imageVector = Icons.Outlined.GridView,
                    contentDescription = null,
                    tint = if (active) extras.whiteText else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Categorias",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (active) extras.whiteText else MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = if (active) extras.whiteText else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
