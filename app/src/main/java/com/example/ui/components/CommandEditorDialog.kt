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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CatalogCategory
import com.example.data.CommandDraft
import com.example.data.CommandRecord
import com.example.data.TextSearch
import com.example.ui.theme.CommandCodeStyle
import com.example.ui.theme.PromptMonoStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CommandEditorDialog(
    categories: List<CatalogCategory>,
    availableObjectives: List<String>,
    editingRecord: CommandRecord?,
    onSave: (CommandDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    val isEditing = editingRecord != null
    var cmd by remember(editingRecord) { mutableStateOf(editingRecord?.cmd ?: "/") }
    var selectedCatKey by remember(editingRecord) {
        mutableStateOf(editingRecord?.cat ?: categories.firstOrNull()?.k ?: "prompts")
    }
    var catMenuExpanded by remember { mutableStateOf(false) }
    var sub by remember(editingRecord) { mutableStateOf(editingRecord?.sub ?: "") }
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
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Text(
                    text = if (isEditing) {
                        stringResource(R.string.editor_title_edit)
                    } else {
                        stringResource(R.string.editor_title_new)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = cmd,
                        onValueChange = {
                            cmd = it
                            cmdError = null
                        },
                        label = { Text(stringResource(R.string.editor_field_cmd)) },
                        placeholder = { Text(stringResource(R.string.editor_field_cmd_hint)) },
                        isError = cmdError != null,
                        supportingText = cmdError?.let { { Text(it) } },
                        singleLine = true,
                        textStyle = CommandCodeStyle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_cmd_input"),
                    )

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
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(
                            expanded = catMenuExpanded,
                            onDismissRequest = { catMenuExpanded = false },
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text("${cat.e} ${cat.n}") },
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_desc_input"),
                    )

                    OutlinedTextField(
                        value = exemplo,
                        onValueChange = { exemplo = it },
                        label = { Text(stringResource(R.string.editor_field_example)) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_example_input"),
                    )

                    OutlinedTextField(
                        value = prompt,
                        onValueChange = {
                            prompt = it
                            promptError = null
                        },
                        label = { Text(stringResource(R.string.editor_field_prompt)) },
                        isError = promptError != null,
                        supportingText = promptError?.let { { Text(it) } },
                        textStyle = PromptMonoStyle,
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_prompt_input"),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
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
                                onSave(
                                    CommandDraft(
                                        originalKey = editingRecord?.key,
                                        cmd = TextSearch.ensureLeadingSlash(cmd),
                                        cat = selectedCatKey,
                                        sub = sub.trim().ifBlank { "Geral" },
                                        objetivos = parsedObjectives,
                                        desc = desc.trim(),
                                        exemplo = exemplo.trim(),
                                        prompt = prompt.trim(),
                                        uso = editingRecord?.uso.orEmpty(),
                                    ),
                                )
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("editor_save_button"),
                    ) {
                        Text(stringResource(R.string.editor_save))
                    }
                }
            }
        }
    }
}
