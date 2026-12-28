package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ai.GeminiUiState
import com.example.ui.theme.CommandCodeStyle
import com.example.ui.theme.LocalBibliotecaExtras
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiAssistantDialog(
    commandLabel: String?,
    initialPrompt: String,
    uiState: GeminiUiState,
    onRunPrompt: (String) -> Unit,
    onStop: () -> Unit,
    onCopyResponse: (String) -> Unit,
    onClearResponse: () -> Unit,
    onDismiss: () -> Unit,
) {
    val extras = LocalBibliotecaExtras.current
    var promptText by remember(initialPrompt, commandLabel) { mutableStateOf(initialPrompt) }
    var copiedResponse by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(copiedResponse) {
        if (copiedResponse) {
            delay(1_800L)
            copiedResponse = false
        }
    }

    val isBusy = uiState is GeminiUiState.Loading || uiState is GeminiUiState.Streaming
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = extras.inputBg,
        unfocusedContainerColor = extras.inputBg,
        focusedBorderColor = extras.cardAccentBorder,
        unfocusedBorderColor = extras.cardBorder,
        focusedTextColor = extras.textPrimary,
        unfocusedTextColor = extras.textPrimary,
        focusedLabelColor = extras.cardAccentBorder,
        unfocusedLabelColor = extras.textMuted,
        focusedPlaceholderColor = extras.textMuted,
        unfocusedPlaceholderColor = extras.textMuted,
        cursorColor = extras.cardAccentBorder,
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .testTag("gemini_assistant_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = extras.modalSurface,
            border = BorderStroke(1.dp, extras.cardBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(extras.secondaryBtnBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = extras.cardAccentBorder,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = if (commandLabel != null) {
                                stringResource(R.string.gemini_title_run)
                            } else {
                                stringResource(R.string.gemini_title_assistant)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = extras.textPrimary,
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("gemini_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.gemini_close),
                            tint = extras.textSecondary,
                        )
                    }
                }

                // Command context badge
                if (!commandLabel.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extras.pillBg,
                        border = BorderStroke(1.dp, extras.pillBorder),
                    ) {
                        Text(
                            text = commandLabel,
                            style = CommandCodeStyle.copy(
                                fontSize = MaterialTheme.typography.labelMedium.fontSize,
                            ),
                            color = extras.pillText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Editable prompt input
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    label = { Text(stringResource(R.string.gemini_prompt_label)) },
                    placeholder = { Text(stringResource(R.string.gemini_prompt_placeholder)) },
                    minLines = 3,
                    maxLines = 7,
                    colors = textFieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gemini_prompt_input"),
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Quick mode helpers
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val chipColors = FilterChipDefaults.filterChipColors(
                        containerColor = extras.secondaryBtnBg,
                        labelColor = extras.secondaryBtnText,
                        selectedContainerColor = extras.primaryBtnBg,
                        selectedLabelColor = extras.primaryBtnText,
                    )
                    val chipBorder = BorderStroke(1.dp, extras.secondaryBtnBorder)

                    FilterChip(
                        selected = false,
                        enabled = promptText.isNotBlank() && !isBusy,
                        onClick = {
                            onRunPrompt(
                                "Melhore e deixe mais claro e eficaz este prompt (mantenha o objetivo e retorne apenas o prompt melhorado):\n\n$promptText",
                            )
                        },
                        label = { Text(stringResource(R.string.gemini_chip_improve)) },
                        colors = chipColors,
                        border = chipBorder,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gemini_chip_improve"),
                    )

                    FilterChip(
                        selected = false,
                        enabled = promptText.isNotBlank() && !isBusy,
                        onClick = {
                            onRunPrompt(
                                "Explique de forma simples e direta, com um exemplo prático, o que este comando ou prompt pede:\n\n$promptText",
                            )
                        },
                        label = { Text(stringResource(R.string.gemini_chip_explain)) },
                        colors = chipColors,
                        border = chipBorder,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gemini_chip_explain"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isBusy) {
                        OutlinedButton(
                            onClick = onStop,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("gemini_stop_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.gemini_stop))
                        }
                    } else {
                        Button(
                            onClick = { onRunPrompt(promptText) },
                            enabled = promptText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.primaryBtnBg,
                                contentColor = extras.primaryBtnText,
                                disabledContainerColor = extras.secondaryBtnBg,
                                disabledContentColor = extras.textMuted,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("gemini_run_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.gemini_run_action))
                        }
                    }
                }

                // Response area
                Spacer(modifier = Modifier.height(12.dp))
                when (uiState) {
                    GeminiUiState.Idle -> Unit

                    GeminiUiState.Loading -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = extras.subBlockBg,
                            border = BorderStroke(1.dp, extras.cardBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.2.dp,
                                    color = extras.cardAccentBorder,
                                )
                                Text(
                                    text = stringResource(R.string.gemini_loading),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extras.textPrimary,
                                )
                            }
                        }
                    }

                    is GeminiUiState.Streaming,
                    is GeminiUiState.Success,
                    -> {
                        val responseText = when (uiState) {
                            is GeminiUiState.Streaming -> uiState.text
                            is GeminiUiState.Success -> uiState.text
                        }
                        val isStreamingNow = uiState is GeminiUiState.Streaming

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_response_box"),
                            shape = RoundedCornerShape(12.dp),
                            color = extras.subBlockBg,
                            border = BorderStroke(1.dp, extras.cardBorder),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = if (isStreamingNow) {
                                            stringResource(R.string.gemini_response_streaming)
                                        } else {
                                            stringResource(R.string.gemini_response_label)
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = extras.cardAccentBorder,
                                    )
                                    if (isStreamingNow) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 1.8.dp,
                                            color = extras.cardAccentBorder,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = responseText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                                    ),
                                    color = extras.textPrimary,
                                )
                                if (!isStreamingNow) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                copiedResponse = true
                                                onCopyResponse(responseText)
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = if (copiedResponse) extras.successColor else extras.secondaryBtnText,
                                            ),
                                            border = BorderStroke(
                                                1.dp,
                                                if (copiedResponse) extras.successColor else extras.secondaryBtnBorder,
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("gemini_copy_response_button"),
                                        ) {
                                            Icon(
                                                imageVector = if (copiedResponse) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (copiedResponse) {
                                                    stringResource(R.string.card_copied)
                                                } else {
                                                    stringResource(R.string.gemini_copy_response)
                                                },
                                            )
                                        }

                                        TextButton(
                                            onClick = onClearResponse,
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = extras.textMuted,
                                            ),
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Text(stringResource(R.string.gemini_clear))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is GeminiUiState.Error -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_error_box"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = uiState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(
                                    onClick = { onRunPrompt(promptText) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.retry))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
