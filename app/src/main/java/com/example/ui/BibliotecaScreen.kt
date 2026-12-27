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
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.CommandRecord
import com.example.ui.components.CategoryCardsGrid
import com.example.ui.components.CommandCard
import com.example.ui.components.CommandEditorDialog
import com.example.ui.components.FilterSheet
import com.example.ui.components.SubcategoryCardsWrap
import com.example.ui.theme.LocalBibliotecaExtras
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BibliotecaScreen(
    viewModel: CatalogViewModel,
    isDarkTheme: Boolean,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isEditorOpen by viewModel.isEditorOpen.collectAsStateWithLifecycle()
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
    var showChrome by remember { mutableStateOf(true) }
    var scrollAccumulator by remember { mutableFloatStateOf(0f) }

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

    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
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

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (uiState is CatalogUiState.Ready) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, extras.outlineDeep),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.openCreateEditor() }
                        .testTag("new_command_fab"),
                ) {
                    Row(
                        modifier = Modifier
                            .background(extras.brandGradient)
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = extras.whiteText,
                        )
                        Text(
                            text = stringResource(R.string.action_new_command),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = extras.whiteText,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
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
                        // Top pinned container: vivid blue gradient header + sticky search + wrapped filters (ZERO horizontal scroll!)
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Collapsible Blue Gradient TopAppBar (#0070E0 -> #0070D8 -> #0060C0, #F0F0F0 white text, #002060 edge)
                                AnimatedVisibility(
                                    visible = effectiveShowChrome,
                                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(extras.headerGradient),
                                        ) {
                                            TopAppBar(
                                                windowInsets = WindowInsets(0, 0, 0, 0),
                                                colors = TopAppBarDefaults.topAppBarColors(
                                                    containerColor = Color.Transparent,
                                                    titleContentColor = extras.whiteText,
                                                    actionIconContentColor = extras.whiteText,
                                                ),
                                                title = {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = extras.whiteText.copy(alpha = 0.18f),
                                                            border = BorderStroke(
                                                                1.dp,
                                                                extras.outlineDeep.copy(alpha = 0.55f),
                                                            ),
                                                        ) {
                                                            Box(
                                                                modifier = Modifier.size(36.dp),
                                                                contentAlignment = Alignment.Center,
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.AutoAwesome,
                                                                    contentDescription = null,
                                                                    tint = extras.whiteText,
                                                                    modifier = Modifier.size(20.dp),
                                                                )
                                                            }
                                                        }
                                                        Column {
                                                            Text(
                                                                text = stringResource(R.string.app_name),
                                                                style = MaterialTheme.typography.titleLarge.copy(
                                                                    fontWeight = FontWeight.Bold,
                                                                ),
                                                                color = extras.whiteText,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                            )
                                                            Text(
                                                                text = stringResource(
                                                                    R.string.app_subtitle,
                                                                    state.totalActiveCommands,
                                                                ),
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = extras.whiteText.copy(alpha = 0.9f),
                                                                maxLines = 1,
                                                            )
                                                        }
                                                    }
                                                },
                                                actions = {
                                                    IconButton(
                                                        onClick = { viewModel.toggleDarkTheme(isDarkTheme) },
                                                        modifier = Modifier.testTag("theme_toggle_button"),
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isDarkTheme) {
                                                                Icons.Outlined.LightMode
                                                            } else {
                                                                Icons.Outlined.DarkMode
                                                            },
                                                            contentDescription = stringResource(R.string.action_theme_toggle),
                                                            tint = extras.whiteText,
                                                        )
                                                    }
                                                    Box {
                                                        IconButton(
                                                            onClick = { showOverflowMenu = true },
                                                            modifier = Modifier.testTag("overflow_menu_button"),
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.MoreVert,
                                                                contentDescription = stringResource(R.string.action_more_options),
                                                                tint = extras.whiteText,
                                                            )
                                                        }
                                                        DropdownMenu(
                                                            expanded = showOverflowMenu,
                                                            onDismissRequest = { showOverflowMenu = false },
                                                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                        ) {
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
                                                },
                                            )
                                        }
                                        HorizontalDivider(
                                            thickness = 1.5.dp,
                                            color = extras.outlineDeep.copy(alpha = 0.7f),
                                        )
                                    }
                                }

                                // Pinned Search Bar ("Buscar comando") — ALWAYS visible!
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = 14.dp,
                                            vertical = if (effectiveShowChrome) 8.dp else 8.dp,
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
                                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = extras.outlineDeep.copy(alpha = 0.28f),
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
                                                    .size(54.dp)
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
                                                        .size(54.dp)
                                                        .testTag("open_filters_button"),
                                                ) {
                                                    BadgedBox(
                                                        badge = {
                                                            if (activeSheetFilters > 0) {
                                                                Badge(
                                                                    containerColor = extras.whiteText,
                                                                    contentColor = extras.outlineDeep,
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

                                // Wrapped quick tabs (ZERO horizontal scroll!) + Categorias toggle — collapsible on scroll down
                                AnimatedVisibility(
                                    visible = effectiveShowChrome,
                                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        FlowRow(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            QuickTabPill(
                                                label = "${stringResource(R.string.tab_all)} (${state.totalActiveCommands})",
                                                selected = state.filters.quickTab == QuickTab.ALL && !showCategoriesPanel,
                                                onClick = {
                                                    showCategoriesPanel = false
                                                    viewModel.selectQuickTab(QuickTab.ALL)
                                                },
                                                tag = "tab_all",
                                            )
                                            QuickTabPill(
                                                label = "${stringResource(R.string.tab_favorites)} (${state.totalFavorites})",
                                                selected = state.filters.quickTab == QuickTab.FAVORITES,
                                                onClick = { viewModel.selectQuickTab(QuickTab.FAVORITES) },
                                                tag = "tab_favorites",
                                            )
                                            QuickTabPill(
                                                label = stringResource(R.string.tab_recents),
                                                selected = state.filters.quickTab == QuickTab.RECENTS,
                                                onClick = { viewModel.selectQuickTab(QuickTab.RECENTS) },
                                                tag = "tab_recents",
                                            )
                                            QuickTabPill(
                                                label = "${stringResource(R.string.tab_combos)} (${state.totalCombos})",
                                                selected = state.filters.quickTab == QuickTab.COMBOS,
                                                onClick = { viewModel.selectQuickTab(QuickTab.COMBOS) },
                                                tag = "tab_combos",
                                            )
                                            QuickTabPill(
                                                label = "${stringResource(R.string.tab_custom)} (${state.totalCustom})",
                                                selected = state.filters.quickTab == QuickTab.CUSTOM,
                                                onClick = { viewModel.selectQuickTab(QuickTab.CUSTOM) },
                                                tag = "tab_custom",
                                            )
                                            // Toggle vertical 2-column Categories & Subcategories cards!
                                            CategoryTogglePill(
                                                expanded = showCategoriesPanel,
                                                hasActiveCategory = state.filters.categoryKey != null,
                                                onClick = {
                                                    showCategoriesPanel = !showCategoriesPanel
                                                    if (showCategoriesPanel) {
                                                        scope.launch { listState.animateScrollToItem(0) }
                                                    }
                                                },
                                            )
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp),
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
                                                    .padding(vertical = 8.dp)
                                                    .testTag("results_count_text"),
                                            )
                                            if (state.filters.hasAnyFilter) {
                                                TextButton(
                                                    onClick = {
                                                        showCategoriesPanel = false
                                                        viewModel.clearFilters()
                                                    },
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("clear_all_filters_button"),
                                                ) {
                                                    Text(stringResource(R.string.action_clear_filters))
                                                }
                                            }
                                        }

                                        if (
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
                                top = 10.dp,
                                bottom = 96.dp,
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
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, extras.outlineDeep.copy(alpha = 0.22f)),
                                        modifier = Modifier.fillMaxWidth(),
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
                                    )
                                }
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

                    // Command create / edit dialog
                    if (isEditorOpen) {
                        CommandEditorDialog(
                            categories = state.categories,
                            availableObjectives = state.objectives,
                            editingRecord = editingRecord,
                            onSave = { viewModel.saveCommand(it) },
                            onDismiss = { viewModel.closeEditor() },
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

@Composable
private fun QuickTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    val extras = LocalBibliotecaExtras.current
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.dp,
                color = if (selected) extras.outlineDeep else extras.outlineDeep.copy(alpha = 0.2f),
            ),
        ) {
            Box(
                modifier = Modifier
                    .background(if (selected) extras.brandGradient else extras.softBlueGradient)
                    .padding(horizontal = 11.dp, vertical = 7.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = if (selected) extras.whiteText else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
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
) {
    val extras = LocalBibliotecaExtras.current
    val active = expanded || hasActiveCategory
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("toggle_categories_button"),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.dp,
                color = if (active) extras.outlineDeep else extras.outlineDeep.copy(alpha = 0.28f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .background(if (active) extras.brandGradient else extras.softBlueGradient)
                    .padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.GridView,
                    contentDescription = null,
                    tint = if (active) extras.whiteText else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Categorias",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (active) extras.whiteText else MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = if (active) extras.whiteText else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}
