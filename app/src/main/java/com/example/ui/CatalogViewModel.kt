package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BackupImportPreview
import com.example.data.CatalogCategory
import com.example.data.CatalogSnapshot
import com.example.data.ComboVisualPreviews
import com.example.data.CommandDraft
import com.example.data.CommandRecord
import com.example.data.CommandRepository
import com.example.data.TextSearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class QuickTab {
    ALL,
    FAVORITES,
    RECENTS,
    COMBOS,
    CUSTOM,
    WITH_PREVIEW,
}

enum class EditorMode {
    COMMAND,
    COMBO,
    PROMPT,
}

data class FilterState(
    val query: String = "",
    val quickTab: QuickTab = QuickTab.ALL,
    val categoryKey: String? = null,
    val subcategory: String? = null,
    val objective: String? = null,
) {
    val activeFilterCount: Int
        get() = listOfNotNull(categoryKey, subcategory, objective).size +
            if (quickTab != QuickTab.ALL) 1 else 0

    val hasAnyFilter: Boolean
        get() = query.isNotBlank() || activeFilterCount > 0
}

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Error(val message: String) : CatalogUiState
    data class Ready(
        val categories: List<CatalogCategory>,
        val categoryCounts: Map<String, Int>,
        val subcategories: List<String>,
        val subcategoryCounts: Map<String, Int>,
        val objectives: List<String>,
        val filteredCommands: List<CommandRecord>,
        val allCommandKeys: Set<String>,
        val totalActiveCommands: Int,
        val totalCombos: Int,
        val totalFavorites: Int,
        val totalCustom: Int,
        val totalWithPreview: Int,
        val filters: FilterState,
    ) : CatalogUiState
}

sealed interface UiEvent {
    data class Toast(val message: String) : UiEvent
    data class DeletedWithUndo(val cmd: String) : UiEvent
    data class BackupReadyToShare(val json: String, val count: Int) : UiEvent
}

class CatalogViewModel(
    private val repository: CommandRepository,
) : ViewModel() {

    private val filtersFlow = MutableStateFlow(FilterState())
    private val loadErrorFlow = MutableStateFlow<String?>(null)
    private val snapshotFlow = MutableStateFlow<CatalogSnapshot?>(null)

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val _darkThemeOverride = MutableStateFlow<Boolean?>(false)
    val darkThemeOverride: StateFlow<Boolean?> = _darkThemeOverride.asStateFlow()

    private val _importPreview = MutableStateFlow<BackupImportPreview?>(null)
    val importPreview: StateFlow<BackupImportPreview?> = _importPreview.asStateFlow()

    private val _editingRecord = MutableStateFlow<CommandRecord?>(null)
    val editingRecord: StateFlow<CommandRecord?> = _editingRecord.asStateFlow()

    private val _isEditorOpen = MutableStateFlow(false)
    val isEditorOpen: StateFlow<Boolean> = _isEditorOpen.asStateFlow()

    private val _editorMode = MutableStateFlow(EditorMode.COMMAND)
    val editorMode: StateFlow<EditorMode> = _editorMode.asStateFlow()

    private val _deletingRecord = MutableStateFlow<CommandRecord?>(null)
    val deletingRecord: StateFlow<CommandRecord?> = _deletingRecord.asStateFlow()

    private var lastDeletedSnapshot: CommandRepository.DeletedSnapshot? = null

    val uiState: StateFlow<CatalogUiState> = combine(
        snapshotFlow,
        filtersFlow,
        loadErrorFlow,
    ) { snapshot, filters, error ->
        when {
            error != null -> CatalogUiState.Error(error)
            snapshot == null -> CatalogUiState.Loading
            else -> buildReadyState(snapshot, filters)
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CatalogUiState.Loading,
        )

    init {
        loadCatalog()
        viewModelScope.launch {
            repository.observeCatalog().collect { snap ->
                snapshotFlow.value = snap
            }
        }
    }

    fun loadCatalog() {
        loadErrorFlow.value = null
        viewModelScope.launch {
            val result = repository.loadCatalogIfNeeded()
            result.onFailure { err ->
                loadErrorFlow.value = err.message ?: "Erro ao carregar comandos.json"
            }
        }
    }

    fun toggleDarkTheme(currentlyDark: Boolean) {
        _darkThemeOverride.value = !currentlyDark
    }

    fun updateQuery(query: String) {
        filtersFlow.update { it.copy(query = query) }
    }

    fun selectQuickTab(tab: QuickTab) {
        filtersFlow.update { it.copy(quickTab = tab) }
    }

    fun selectCategory(categoryKey: String?) {
        filtersFlow.update {
            if (it.categoryKey == categoryKey) it.copy(categoryKey = null, subcategory = null)
            else it.copy(categoryKey = categoryKey, subcategory = null)
        }
    }

    fun selectSubcategory(subcategory: String?) {
        filtersFlow.update {
            if (it.subcategory == subcategory) it.copy(subcategory = null)
            else it.copy(subcategory = subcategory)
        }
    }

    fun selectObjective(objective: String?) {
        filtersFlow.update {
            if (it.objective == objective) it.copy(objective = null)
            else it.copy(objective = objective)
        }
    }

    fun jumpToCommand(rawCmd: String) {
        filtersFlow.value = FilterState(query = rawCmd.trim())
    }

    fun clearFilters() {
        filtersFlow.value = FilterState()
    }

    fun clearModalFiltersOnly() {
        filtersFlow.update {
            it.copy(categoryKey = null, subcategory = null, objective = null)
        }
    }

    fun toggleFavorite(record: CommandRecord) {
        viewModelScope.launch {
            repository.toggleFavorite(record.key)
        }
    }

    fun markUsed(record: CommandRecord) {
        viewModelScope.launch {
            repository.recordUsage(record.key)
        }
    }

    fun openCreateEditor(mode: EditorMode = EditorMode.COMMAND) {
        _editingRecord.value = null
        _editorMode.value = mode
        _isEditorOpen.value = true
    }

    fun openEditEditor(record: CommandRecord) {
        _editingRecord.value = record
        _editorMode.value = when {
            record.isCombo -> EditorMode.COMBO
            record.cat == "prompts" -> EditorMode.PROMPT
            else -> EditorMode.COMMAND
        }
        _isEditorOpen.value = true
    }

    fun closeEditor() {
        _isEditorOpen.value = false
        _editingRecord.value = null
    }

    fun saveCommand(draft: CommandDraft) {
        viewModelScope.launch {
            runCatching {
                repository.saveCommand(draft)
            }.onSuccess {
                closeEditor()
                _events.emit(UiEvent.Toast("Comando salvo na biblioteca."))
            }.onFailure { err ->
                _events.emit(UiEvent.Toast(err.message ?: "Erro ao salvar comando."))
            }
        }
    }

    fun savePromptCopy(record: CommandRecord, resolvedPrompt: String) {
        val baseSlug = record.cmd
            .removePrefix("/")
            .replace(Regex("[^a-zA-Z0-9]+"), "-")
            .trim('-')
            .lowercase()
            .ifBlank { "prompt" }
            .take(28)
        val suffix = (System.currentTimeMillis() % 10000).toString()
        val draft = CommandDraft(
            originalKey = null,
            cmd = "/$baseSlug-$suffix",
            cat = "prompts",
            sub = "Prompts salvos",
            objetivos = record.objetivos.ifEmpty { listOf("Criar") },
            desc = record.desc,
            exemplo = record.exemplo,
            prompt = resolvedPrompt,
            uso = record.uso,
            isCombo = false,
        )
        viewModelScope.launch {
            runCatching {
                repository.saveCommand(draft)
            }.onSuccess {
                _events.emit(UiEvent.Toast("Prompt salvo em Meus!"))
            }.onFailure { err ->
                _events.emit(UiEvent.Toast(err.message ?: "Erro ao salvar prompt."))
            }
        }
    }

    fun requestDelete(record: CommandRecord) {
        _deletingRecord.value = record
    }

    fun cancelDelete() {
        _deletingRecord.value = null
    }

    fun confirmDelete() {
        val target = _deletingRecord.value ?: return
        _deletingRecord.value = null
        viewModelScope.launch {
            lastDeletedSnapshot = repository.deleteCommand(target)
            _events.emit(UiEvent.DeletedWithUndo(target.cmd))
        }
    }

    fun undoLastDelete() {
        val snapshot = lastDeletedSnapshot ?: return
        lastDeletedSnapshot = null
        viewModelScope.launch {
            repository.undoDelete(snapshot)
            _events.emit(UiEvent.Toast("Exclusão desfeita."))
        }
    }

    fun restoreOriginal(record: CommandRecord) {
        viewModelScope.launch {
            repository.restoreCommand(record.key)
            _events.emit(UiEvent.Toast("Comando restaurado ao original."))
        }
    }

    fun prepareExportBackup() {
        viewModelScope.launch {
            runCatching {
                repository.buildBackupJson()
            }.onSuccess { (json, count) ->
                _events.emit(UiEvent.BackupReadyToShare(json, count))
            }.onFailure { err ->
                _events.emit(UiEvent.Toast(err.message ?: "Erro ao gerar backup."))
            }
        }
    }

    fun notifyBackupExported(count: Int) {
        viewModelScope.launch {
            _events.emit(UiEvent.Toast("Backup salvo com sucesso ($count comandos)."))
        }
    }

    fun onImportFileRead(rawJson: String) {
        viewModelScope.launch {
            val result = repository.parseBackupJson(rawJson)
            result.onSuccess { preview ->
                _importPreview.value = preview
            }.onFailure {
                _events.emit(UiEvent.Toast("Erro ao processar o arquivo de backup."))
            }
        }
    }

    fun dismissImportPreview() {
        _importPreview.value = null
    }

    fun applyImport(replaceAll: Boolean) {
        val preview = _importPreview.value ?: return
        _importPreview.value = null
        viewModelScope.launch {
            runCatching {
                repository.applyBackup(preview, replaceAll)
            }.onSuccess {
                _events.emit(UiEvent.Toast("Backup importado com sucesso!"))
            }.onFailure {
                _events.emit(UiEvent.Toast("Erro ao importar o arquivo de backup."))
            }
        }
    }

    fun notifyError(message: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.Toast(message))
        }
    }

    private fun buildReadyState(
        snapshot: CatalogSnapshot,
        filters: FilterState,
    ): CatalogUiState.Ready {
        val tokens = TextSearch.tokenize(filters.query)
        val catFilter = filters.categoryKey
        val subFilter = filters.subcategory
        val objFilter = filters.objective

        val categoryCounts = snapshot.commands.groupingBy { it.cat }.eachCount()

        val subcategories = if (catFilter != null) {
            snapshot.commands
                .filter { it.cat == catFilter }
                .map { it.sub }
                .distinct()
                .sorted()
        } else {
            emptyList()
        }

        val subcategoryCounts = if (catFilter != null) {
            snapshot.commands
                .filter { it.cat == catFilter }
                .groupingBy { it.sub }
                .eachCount()
        } else {
            emptyMap()
        }

        val filtered = snapshot.commands.filter { item ->
            val matchesTab = when (filters.quickTab) {
                QuickTab.ALL -> true
                QuickTab.FAVORITES -> item.isFavorite
                QuickTab.RECENTS -> item.lastUsedAt > 0L
                QuickTab.COMBOS -> item.isCombo
                QuickTab.CUSTOM -> item.isCustom || item.isModified
                QuickTab.WITH_PREVIEW -> ComboVisualPreviews.forRecord(item) != null
            }
            if (!matchesTab) return@filter false
            if (catFilter != null && item.cat != catFilter) return@filter false
            if (subFilter != null && item.sub != subFilter) return@filter false
            if (objFilter != null && !item.objetivos.contains(objFilter)) return@filter false
            TextSearch.matches(tokens, item, snapshot.sinonimos)
        }

        val sorted = if (filters.quickTab == QuickTab.RECENTS) {
            filtered.sortedByDescending { it.lastUsedAt }
        } else if (tokens.isNotEmpty()) {
            val normQ = TextSearch.normalize(filters.query)
            filtered.sortedBy { item ->
                when {
                    item.key == normQ -> 0
                    item.key.startsWith(normQ) -> 1
                    item.key.contains(normQ) -> 2
                    TextSearch.normalize(item.desc).contains(normQ) -> 3
                    else -> 4
                }
            }
        } else {
            filtered
        }

        return CatalogUiState.Ready(
            categories = snapshot.categories,
            categoryCounts = categoryCounts,
            subcategories = subcategories,
            subcategoryCounts = subcategoryCounts,
            objectives = snapshot.allObjectives,
            filteredCommands = sorted,
            allCommandKeys = snapshot.commands.mapTo(HashSet(snapshot.commands.size)) { it.key },
            totalActiveCommands = snapshot.totalActiveCommands,
            totalCombos = snapshot.totalCombos,
            totalFavorites = snapshot.commands.count { it.isFavorite },
            totalCustom = snapshot.commands.count { it.isCustom || it.isModified },
            totalWithPreview = snapshot.commands.count { ComboVisualPreviews.forRecord(it) != null },
            filters = filters,
        )
    }

    class Factory(private val repository: CommandRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CatalogViewModel(repository) as T
        }
    }
}
