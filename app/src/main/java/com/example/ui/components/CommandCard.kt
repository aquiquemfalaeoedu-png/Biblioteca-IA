package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.R
import com.example.data.ComboVisualPreviews
import com.example.data.CommandEmojiMapper
import com.example.data.CommandRecord
import com.example.ui.theme.CardDescriptionStyle
import com.example.ui.theme.CommandCodeStyle
import com.example.ui.theme.LocalBibliotecaExtras
import com.example.ui.theme.PromptMonoStyle
import kotlinx.coroutines.delay

private enum class CopiedTarget {
    NONE,
    COMMAND,
    PROMPT,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommandCard(
    record: CommandRecord,
    onCopy: (label: String, text: String) -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRestoreOriginal: () -> Unit,
    onJumpToCommand: (String) -> Unit,
    onObjectiveClick: (String) -> Unit,
    onRunWithGemini: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var expanded by remember(record.key) { mutableStateOf(false) }
    var customTopic by remember(record.key) { mutableStateOf("") }
    var copiedTarget by remember(record.key) { mutableStateOf(CopiedTarget.NONE) }
    var showZoomPreview by remember(record.key) { mutableStateOf(false) }

    val commandEmoji = remember(record.key, record.cmd, record.sub, record.desc, record.cat) {
        CommandEmojiMapper.emojiFor(record)
    }
    val visualPreview = remember(record.key, record.isCombo, record.cmd) {
        ComboVisualPreviews.forRecord(record)
    }

    val extras = LocalBibliotecaExtras.current

    LaunchedEffect(copiedTarget) {
        if (copiedTarget != CopiedTarget.NONE) {
            delay(1_800L)
            copiedTarget = CopiedTarget.NONE
        }
    }

    val effectivePrompt = remember(record.prompt, customTopic) {
        record.resolvedPrompt(customTopic)
    }

    val collapseInteractionSource = remember(record.key) { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = 200))
            .testTag("command_card_${record.key.replace(" ", "_").removePrefix("/")}"),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (record.isFavorite) 1.5.dp else 1.dp,
            color = if (record.isFavorite) extras.starColor.copy(alpha = 0.85f) else extras.cardBorder,
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .background(extras.commandCardGradient)
                .clickable(
                    enabled = expanded,
                    interactionSource = collapseInteractionSource,
                    indication = null,
                    onClickLabel = stringResource(R.string.card_show_less),
                    onClick = { expanded = false },
                )
                .padding(
                    start = 15.dp,
                    end = 6.dp,
                    top = 7.dp,
                    bottom = 2.dp,
                ),
        ) {
            // 1. Strong royal-blue /comando tag (white bold mono 15.5sp) + discreet Favorite star
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color(0x66FFFFFF)),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    Box(
                        modifier = Modifier
                            .background(extras.commandTagGradient)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = commandEmoji,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.align(Alignment.CenterVertically),
                            )
                            Text(
                                text = record.cmd,
                                style = CommandCodeStyle,
                                color = Color.White,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("favorite_button"),
                ) {
                    Icon(
                        imageVector = if (record.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (record.isFavorite) {
                            stringResource(R.string.card_favorite_remove)
                        } else {
                            stringResource(R.string.card_favorite_add)
                        },
                        tint = if (record.isFavorite) {
                            extras.starColor
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                        },
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // 2. Full description — ALWAYS bold (700), 15.5sp, #263238 high contrast, lineHeight ~1.52
            Text(
                text = record.desc,
                style = CardDescriptionStyle,
                color = extras.descriptionText,
                modifier = Modifier.padding(end = 10.dp, top = 2.dp, bottom = 2.dp),
            )

            // 3. Ultra-compact "Copiar Prompt" (26dp visual pill) + 4. discreet "Ver detalhes"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CompactOutlinedCopyButton(
                    label = stringResource(R.string.card_copy_prompt),
                    copiedLabel = stringResource(R.string.card_copied),
                    isCopied = copiedTarget == CopiedTarget.PROMPT,
                    isAccent = true,
                    onClick = {
                        copiedTarget = CopiedTarget.PROMPT
                        onCopy("Prompt", effectivePrompt)
                    },
                    modifier = Modifier.testTag("copy_prompt_button"),
                )

                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = extras.whiteText.copy(alpha = 0.9f),
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("expand_details_button"),
                ) {
                    Text(
                        text = if (expanded) {
                            stringResource(R.string.card_show_less)
                        } else {
                            stringResource(R.string.card_show_more)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Expanded Details (no internal scroll — scrolls with page)
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp, bottom = 12.dp),
                ) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )

                    // Category, subcategory & status badges
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${record.catEmoji} ${record.catName} › ${record.sub}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically),
                        )
                        if (record.isCombo) {
                            StatusBadge(
                                label = stringResource(R.string.badge_combo),
                                containerColor = if (extras.isGlassBlue) Color(0x5E09327A) else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (extras.isGlassBlue) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        } else if (record.isCustom) {
                            StatusBadge(
                                label = stringResource(R.string.badge_custom),
                                containerColor = if (extras.isGlassBlue) Color(0x5E09327A) else MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = if (extras.isGlassBlue) Color.White else MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        } else if (record.isModified) {
                            StatusBadge(
                                label = stringResource(R.string.badge_modified),
                                containerColor = if (extras.isGlassBlue) Color(0x5E09327A) else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (extras.isGlassBlue) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    // Objective tags
                    if (record.objetivos.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            record.objetivos.forEach { obj ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (extras.isGlassBlue) Color(0x3B09327A) else Color(0x28FFFFFF),
                                    border = BorderStroke(0.8.dp, Color(0x52FFFFFF)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onObjectiveClick(obj) },
                                ) {
                                    Text(
                                        text = obj,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = extras.whiteText,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Example — dark translucent cobalt box so white text is crystal clear
                    if (record.exemplo.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(extras.promptBoxColor)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.card_example_label).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (extras.isGlassBlue) Color(0xFFD6E9FF) else MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = record.exemplo,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = CardDescriptionStyle.lineHeight,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = extras.whiteText,
                            )
                        }
                    }

                    // Visual expected-result preview section (matching commands & combos)
                    if (visualPreview != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        ComboPreviewSection(
                            preview = visualPreview,
                            onOpenZoom = { showZoomPreview = true },
                        )
                    }

                    // Full prompt
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(extras.promptBoxColor)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.card_prompt_label).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (extras.isGlassBlue) Color(0xFFD6E9FF) else MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = effectivePrompt,
                            style = PromptMonoStyle,
                            color = extras.whiteText,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (record.isCombo || visualPreview != null) {
                                CompactOutlinedCopyButton(
                                    label = stringResource(R.string.card_copy_prompt),
                                    copiedLabel = stringResource(R.string.card_copied),
                                    isCopied = copiedTarget == CopiedTarget.PROMPT,
                                    isAccent = true,
                                    onClick = {
                                        copiedTarget = CopiedTarget.PROMPT
                                        onCopy("Prompt", effectivePrompt)
                                    },
                                    modifier = Modifier.testTag("combo_detail_copy_prompt_button"),
                                )
                            }
                            CompactGeminiActionButton(
                                label = stringResource(R.string.card_run_gemini),
                                onClick = { onRunWithGemini(effectivePrompt) },
                                modifier = Modifier.testTag("run_with_gemini_button"),
                            )
                        }
                    }

                    // Optional topic customization
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customTopic,
                        onValueChange = { customTopic = it },
                        label = { Text(stringResource(R.string.card_topic_label)) },
                        placeholder = { Text(stringResource(R.string.card_topic_placeholder)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = if (extras.isGlassBlue) {
                            OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0x3D072866),
                                unfocusedContainerColor = Color(0x2E072866),
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color(0x73FFFFFF),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color(0xE0F0F6FF),
                                focusedPlaceholderColor = Color(0xBFD6E9FF),
                                unfocusedPlaceholderColor = Color(0xBFD6E9FF),
                                cursorColor = Color.White,
                            )
                        } else {
                            OutlinedTextFieldDefaults.colors()
                        },
                    )

                    if (record.passos.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.card_steps_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        record.passos.forEachIndexed { index, step ->
                            Text(
                                text = "${index + 1}. $step",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                    }

                    if (record.dif.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.card_diff_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = record.dif,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    val relatedCmds = remember(record.sim) {
                        record.sim.flatMap { it.c }.distinct().take(8)
                    }
                    if (relatedCmds.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.card_similar_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            relatedCmds.forEach { rel ->
                                val relEmoji = remember(rel) {
                                    CommandEmojiMapper.emojiForCommandName(rel)
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (extras.isGlassBlue) Color(0x5209327A) else MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (extras.isGlassBlue) Color(0x66FFFFFF) else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onJumpToCommand(rel) },
                                ) {
                                    Text(
                                        text = "$relEmoji $rel",
                                        style = CommandCodeStyle.copy(
                                            fontSize = MaterialTheme.typography.labelMedium.fontSize,
                                        ),
                                        color = if (extras.isGlassBlue) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Detail actions: Copiar comando, Editar, Excluir
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CompactOutlinedCopyButton(
                            label = stringResource(R.string.card_copy_command),
                            copiedLabel = stringResource(R.string.card_copied),
                            isCopied = copiedTarget == CopiedTarget.COMMAND,
                            isAccent = false,
                            onClick = {
                                copiedTarget = CopiedTarget.COMMAND
                                onCopy("Comando", record.cmd)
                            },
                            modifier = Modifier.testTag("copy_command_button"),
                        )

                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onEdit)
                                .testTag("edit_command_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .height(26.dp)
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = null,
                                        tint = extras.whiteText,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.card_edit),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = extras.whiteText,
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onDelete)
                                .testTag("delete_command_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .height(26.dp)
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.card_delete),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }

                        if (record.isModified) {
                            TextButton(
                                onClick = onRestoreOriginal,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Restore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = stringResource(R.string.card_restore),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showZoomPreview && visualPreview != null) {
        PreviewImageDialog(
            preview = visualPreview,
            commandName = "$commandEmoji ${record.cmd}",
            onDismiss = { showZoomPreview = false },
        )
    }
}

@Composable
private fun CompactOutlinedCopyButton(
    label: String,
    copiedLabel: String,
    isCopied: Boolean,
    isAccent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current
    val borderColor by animateColorAsState(
        targetValue = when {
            isCopied -> extras.successColor
            isAccent -> Color(0x99FFFFFF)
            else -> Color(0x66FFFFFF)
        },
        label = "copy_border",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isCopied -> extras.successColor
            else -> extras.whiteText
        },
        label = "copy_fg",
    )
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isCopied -> Color(0x33059669)
            isAccent -> Color(0x22FFFFFF)
            else -> Color(0x14FFFFFF)
        },
        label = "copy_bg",
    )

    // Ultra-compact 26dp visual pill with invisible 48dp touch area
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = backgroundColor,
            contentColor = contentColor,
            border = BorderStroke(
                width = 1.dp,
                color = borderColor,
            ),
        ) {
            Row(
                modifier = Modifier
                    .height(26.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.5.dp),
            ) {
                Icon(
                    imageVector = if (isCopied) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = if (isCopied) copiedLabel else label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CompactGeminiActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (extras.isGlassBlue) Color.White else MaterialTheme.colorScheme.primary,
            contentColor = if (extras.isGlassBlue) Color(0xFF06347A) else MaterialTheme.colorScheme.onPrimary,
            border = BorderStroke(
                width = 1.dp,
                color = if (extras.isGlassBlue) Color.White else MaterialTheme.colorScheme.primary,
            ),
        ) {
            Row(
                modifier = Modifier
                    .height(26.dp)
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(
    label: String,
    containerColor: Color,
    contentColor: Color,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
        )
    }
}
