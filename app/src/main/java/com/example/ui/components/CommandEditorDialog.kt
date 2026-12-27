package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CatalogCategory
import com.example.data.CommandDraft
import com.example.data.CommandRecord
import com.example.data.TextSearch
import com.example.ui.EditorMode
import com.example.ui.theme.CommandCodeStyle
import com.example.ui.theme.LocalBibliotecaExtras
import com.example.ui.theme.PromptMonoStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CommandEditorDialog(
    categories: List<CatalogCategory>,
    availableObjectives: List<String>,
    editingRecord: CommandRecord?,
    initialMode: EditorMode,
    onSave: (CommandDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    val extras = LocalBibliotecaExtras.current
    val isEditing = editingRecord != null

    var selectedMode by remember(editingRecord, initialMode) {
        mutableStateOf(
            when {
                editingRecord?.isCombo == true -> EditorMode.COMBO
                editingRecord?.cat == "prompts" -> EditorMode.PROMPT
                editingRecord != null -> EditorMode.COMMAND
                else -> initialMode
            },
        )
    }

    var cmd by remember(editingRecord) { mutableStateOf(editingRecord?.cmd ?: "/") }
    var selectedCatKey by remember(editingRecord, initialMode) {
        mutableStateOf(
            editingRecord?.cat ?: when (initialMode) {
                EditorMode.COMBO -> "combos"
                EditorMode.PROMPT -> "prompts"
                EditorMode.COMMAND -> categories.firstOrNull { it.k != "combos" }?.k ?: "prompts"
            },
        )
    }
    var catMenuExpanded by remember { mutableStateOf(false) }
    var sub by remember(editingRecord, initialMode) {
        mutableStateOf(
            editingRecord?.sub ?: when (initialMode) {
                EditorMode.COMBO -> "Combos"
                EditorMode.PROMPT -> "Prompts personalizados"
                EditorMode.COMMAND -> ""
            },
        )
    }
    var objetivosText by remember(editingRecord) {
        mutableStateOf(editingRecord?.objetivos?.joinToString(", ") ?: "Criar")
    }
    var desc by remember(editingRecord) { mutableStateOf(editingRecord?.desc ?: "") }
    var exemplo by remember(editingRecord) { mutableStateOf(editingRecord?.exemplo ?: "") }
    var prompt by remember(editingRecord) { mutableStateOf(editingRecord?.prompt ?: "") }

    var cmdError by remember { mutableStateOf<String?>(null) }
    var descError by remember { mutableStateOf<String?>(null) }
    var promptError by remember { mutableStateOf<String?>(null) }

    val errCmdRequired = stringResource(R.string.editor_error_cmd_required)
    val errDescRequired = stringResource(R.string.editor_error_desc_required)
    val errPromptRequired = stringResource(R.string.editor_error_prompt_required)

    val selectedCat = categories.find { it.k == selectedCatKey }
    val parsedObjectives = remember(objetivosText) {
        objetivosText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    val fieldColors = if (extras.isGlassBlue) {
        OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0x47072866),
            unfocusedContainerColor = Color(0x36072866),
            focusedBorderColor = Color.White,
            unfocusedBorderColor = Color(0x73FFFFFF),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = Color.White,
            unfocusedLabelColor = Color(0xE0F0F6FF),
            focusedPlaceholderColor = Color(0xBFD6E9FF),
            unfocusedPlaceholderColor = Color(0xBFD6E9FF),
            cursorColor = Color.White,
            errorBorderColor = Color(0xFFFFB4B4),
            errorLabelColor = Color(0xFFFFD0D0),
            errorSupportingTextColor = Color(0xFFFFD0D0),
        )
    } else {
        OutlinedTextFieldDefaults.colors()
    }

    val chipColors = if (extras.isGlassBlue) {
        FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF09327A),
            selectedLabelColor = Color.White,
            containerColor = Color(0x36072866),
            labelColor = Color(0xFFEAF2FF),
        )
    } else {
        FilterChipDefaults.filterChipColors()
    }

    val cmdLabel = when (selectedMode) {
        EditorMode.COMBO -> stringResource(R.string.editor_field_combo_cmd)
        EditorMode.PROMPT -> stringResource(R.string.editor_field_prompt_cmd)
        EditorMode.COMMAND -> stringResource(R.string.editor_field_cmd)
    }
    val cmdHint = when (selectedMode) {
        EditorMode.COMBO -> stringResource(R.string.editor_field_combo_hint)
        EditorMode.PROMPT -> stringResource(R.string.editor_field_prompt_cmd_hint)
        EditorMode.COMMAND -> stringResource(R.string.editor_field_cmd_hint)
    }
    val dialogTitle = when {
        isEditing -> stringResource(R.string.editor_title_edit)
        selectedMode == EditorMode.COMBO -> stringResource(R.string.editor_title_new_combo)
        selectedMode == EditorMode.PROMPT -> stringResource(R.string.editor_title_new_prompt)
        else -> stringResource(R.string.editor_title_new)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 600.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = extras.modalSurface,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Text(
                    text = dialogTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = extras.whiteText,
                )

                // Type selector when creating a new card (Comando / Combo / Prompt)
                if (!isEditing) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            EditorMode.COMMAND to stringResource(R.string.editor_mode_command),
                            EditorMode.COMBO to stringResource(R.string.editor_mode_combo),
                            EditorMode.PROMPT to stringResource(R.string.editor_mode_prompt),
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = {
                                    selectedMode = mode
                                    when (mode) {
                                        EditorMode.COMBO -> {
                                            selectedCatKey = "combos"
                                            if (sub.isBlank() || sub == "Prompts personalizados") sub = "Combos"
                                        }
                                        EditorMode.PROMPT -> {
                                            selectedCatKey = "prompts"
                                            if (sub.isBlank() || sub == "Combos") sub = "Prompts personalizados"
                                        }
                                        EditorMode.COMMAND -> {
                                            if (selectedCatKey == "combos" || selectedCatKey == "prompts") {
                                                selectedCatKey = categories.firstOrNull { it.k != "combos" && it.k != "prompts" }?.k ?: "prompts"
                                            }
                                            if (sub == "Combos" || sub == "Prompts personalizados") sub = ""
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selectedMode == mode) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                    )
                                },
                                colors = chipColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("editor_mode_${mode.name.lowercase()}"),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // 1. Comando / Combinação / Identificador (exact card order)
                    OutlinedTextField(
                        value = cmd,
                        onValueChange = {
                            cmd = it
                            cmdError = null
                        },
                        label = { Text(cmdLabel) },
                        placeholder = { Text(cmdHint) },
                        isError = cmdError != null,
                        supportingText = cmdError?.let { { Text(it) } },
                        singleLine = true,
                        textStyle = CommandCodeStyle.copy(color = extras.whiteText),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_cmd_input"),
                    )

                    // 2. Descrição
                    OutlinedTextField(
                        value = desc,
                        onValueChange = {
                            desc = it
                            descError = null
                        },
                        label = { Text(stringResource(R.string.editor_field_desc)) },
                        isError = descError != null,
                        supportingText = descError?.let { { Text(it) } },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_desc_input"),
                    )

                    // 3. Exemplo
                    OutlinedTextField(
                        value = exemplo,
                        onValueChange = { exemplo = it },
                        label = { Text(stringResource(R.string.editor_field_example)) },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_example_input"),
                    )

                    // 4. Prompt completo
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = {
                            prompt = it
                            promptError = null
                        },
                        label = { Text(stringResource(R.string.editor_field_prompt)) },
                        isError = promptError != null,
                        supportingText = promptError?.let { { Text(it) } },
                        textStyle = PromptMonoStyle.copy(color = extras.whiteText),
                        minLines = 4,
                        maxLines = 8,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_prompt_input"),
                    )

                    // Metadata matching the card standard (Categoria, Subcategoria, Objetivos)
                    ExposedDropdownMenuBox(
                        expanded = catMenuExpanded,
                        onExpandedChange = { catMenuExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = selectedCat?.let { "${it.e} ${it.n}" } ?: selectedCatKey,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.editor_field_cat)) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = catMenuExpanded)
                            },
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(
                            expanded = catMenuExpanded,
                            onDismissRequest = { catMenuExpanded = false },
                            containerColor = extras.modalSurface,
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text("${cat.e} ${cat.n}", color = extras.whiteText) },
                                    onClick = {
                                        selectedCatKey = cat.k
                                        catMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sub,
                        onValueChange = { sub = it },
                        label = { Text(stringResource(R.string.editor_field_sub)) },
                        placeholder = { Text(stringResource(R.string.editor_field_sub_hint)) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_sub_input"),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = objetivosText,
                            onValueChange = { objetivosText = it },
                            label = { Text(stringResource(R.string.editor_field_objectives)) },
                            placeholder = { Text(stringResource(R.string.editor_field_objectives_hint)) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_objectives_input"),
                        )
                        val quickObjs = availableObjectives.take(8)
                        if (quickObjs.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                quickObjs.forEach { obj ->
                                    val selected = parsedObjectives.any {
                                        TextSearch.normalize(it) == TextSearch.normalize(obj)
                                    }
                                    FilterChip(
                                        selected = selected,
                                        colors = chipColors,
                                        onClick = {
                                            val mutable = parsedObjectives.toMutableList()
                                            val idx = mutable.indexOfFirst {
                                                TextSearch.normalize(it) == TextSearch.normalize(obj)
                                            }
                                            if (idx >= 0) mutable.removeAt(idx) else mutable.add(obj)
                                            objetivosText = mutable.joinToString(", ")
                                        },
                                        label = { Text(obj, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = extras.whiteText),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.editor_cancel))
                    }
                    Button(
                        onClick = {
                            val cleanCmd = cmd.trim().removePrefix("/").trim()
                            var valid = true
                            if (cleanCmd.isEmpty()) {
                                cmdError = errCmdRequired
                                valid = false
                            }
                            if (desc.trim().isEmpty()) {
                                descError = errDescRequired
                                valid = false
                            }
                            if (prompt.trim().isEmpty()) {
                                promptError = errPromptRequired
                                valid = false
                            }
                            if (valid) {
                                val resolvedCat = when {
                                    selectedMode == EditorMode.COMBO && selectedCatKey.isBlank() -> "combos"
                                    selectedMode == EditorMode.PROMPT && selectedCatKey.isBlank() -> "prompts"
                                    else -> selectedCatKey
                                }
                                val defaultSub = when (selectedMode) {
                                    EditorMode.COMBO -> "Combos"
                                    EditorMode.PROMPT -> "Prompts personalizados"
                                    EditorMode.COMMAND -> "Geral"
                                }
                                onSave(
                                    CommandDraft(
                                        originalKey = editingRecord?.key,
                                        cmd = TextSearch.ensureLeadingSlash(cmd),
                                        cat = resolvedCat,
                                        sub = sub.trim().ifBlank { defaultSub },
                                        objetivos = parsedObjectives,
                                        desc = desc.trim(),
                                        exemplo = exemplo.trim(),
                                        prompt = prompt.trim(),
                                        uso = editingRecord?.uso.orEmpty(),
                                        isCombo = selectedMode == EditorMode.COMBO || cmd.contains(" + "),
                                    ),
                                )
                            }
                        },
                        colors = if (extras.isGlassBlue) {
                            ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF09327A),
                                contentColor = Color.White,
                            )
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("editor_save_button"),
                    ) {
                        Text(stringResource(R.string.editor_save), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
