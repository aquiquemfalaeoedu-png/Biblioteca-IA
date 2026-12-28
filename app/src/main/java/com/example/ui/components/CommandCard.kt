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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ComboVisualPreviews
import com.example.data.CommandEmojiMapper
import com.example.data.CommandRecord
import com.example.ui.theme.CommandCodeStyle
import com.example.ui.theme.LocalBibliotecaExtras
import com.example.ui.theme.PromptMonoStyle
import kotlinx.coroutines.delay

private enum class CopiedTarget {
    NONE,
    COMMAND,
    PROMPT,
}

private enum class DetailTab {
    STEPS,
    EXAMPLE,
}

private val PlaceholderRegex = Regex("""\[(?:SEU TEMA|TEMA|[A-ZÀ-Ú0-9 _/+-]{2,28})\]""", RegexOption.IGNORE_CASE)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommandCard(
    record: CommandRecord,
    onCopy: (label: String, text: String) -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onSavePrompt: (resolvedPrompt: String) -> Unit,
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
    var activeTab by remember(record.key) {
        mutableStateOf(if (record.passos.isNotEmpty()) DetailTab.STEPS else DetailTab.EXAMPLE)
    }

    val commandEmoji = remember(record.key, record.cmd, record.sub, record.desc, record.cat) {
        CommandEmojiMapper.emojiFor(record)
    }
    val visualPreview = remember(record.key, record.isCombo, record.cmd) {
        ComboVisualPreviews.forRecord(record)
    }

    val extras = LocalBibliotecaExtras.current

    // Green checkmark feedback for exactly 1 second
    LaunchedEffect(copiedTarget) {
        if (copiedTarget != CopiedTarget.NONE) {
            delay(1_000L)
            copiedTarget = CopiedTarget.NONE
        }
    }

    val effectivePrompt = remember(record.prompt, customTopic) {
        record.resolvedPrompt(customTopic)
    }

    val highlightedPrompt = remember(record.prompt, customTopic, extras.varHighlight) {
        buildHighlightedPrompt(
            basePrompt = record.prompt,
            customTopic = customTopic,
            accentColor = extras.varHighlight,
        )
    }

    val collapseInteractionSource = remember(record.key) { MutableInteractionSource() }
    val cardShape = RoundedCornerShape(12.dp)
    val accentBarColor = if (record.isFavorite) extras.starColor else extras.cardAccentBorder
    val cardBorderStroke = if (expanded) {
        BorderStroke(1.5.dp, extras.cardAccentBorder)
    } else {
        BorderStroke(1.dp, extras.cardBorder)
    }

    val metaLabel = remember(record.catName, record.sub) {
        if (record.sub.isNotBlank() && !record.sub.equals(record.catName, ignoreCase = true)) {
            "${record.catName} › ${record.sub}"
        } else {
            record.catName
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Category and subcategory OUTSIDE and ABOVE the card — small, thin, discreet
        Text(
            text = metaLabel,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.1.sp,
            color = extras.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 3.dp),
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(durationMillis = 190))
                .testTag("command_card_${record.key.replace(" ", "_").removePrefix("/")}"),
            shape = cardShape,
            color = extras.cardBg,
            border = cardBorderStroke,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .clip(cardShape)
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            color = accentBarColor,
                            topLeft = Offset.Zero,
                            size = Size(width = 4.dp.toPx(), height = size.height),
                        )
                    }
                    .clickable(
                        enabled = expanded,
                        interactionSource = collapseInteractionSource,
                        indication = null,
                        onClickLabel = stringResource(R.string.card_show_less),
                        onClick = { expanded = false },
                    )
                    .padding(
                        start = if (expanded) 18.dp else 14.dp,
                        end = if (expanded) 14.dp else 6.dp,
                        top = if (expanded) 12.dp else 8.dp,
                        bottom = if (expanded) 14.dp else 2.dp,
                    ),
            ) {
                // 1. /comando pill + discreet badges + clean favorite star in top-right corner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    FlowRow(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = extras.pillBg,
                            border = BorderStroke(1.dp, extras.pillBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = commandEmoji,
                                    fontSize = 11.sp,
                                )
                                Text(
                                    text = record.cmd,
                                    style = CommandCodeStyle.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = extras.pillText,
                                )
                            }
                        }

                        if (visualPreview != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(extras.imageBadgeBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "🖼️ ${stringResource(R.string.badge_with_image)}",
                                    fontSize = 9.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extras.imageBadgeText,
                                    maxLines = 1,
                                )
                            }
                        }

                        if (record.isCombo) {
                            StatusBadge(
                                label = stringResource(R.string.badge_combo),
                                containerColor = extras.secondaryBtnBg,
                                contentColor = extras.secondaryBtnText,
                            )
                        } else if (record.isCustom) {
                            StatusBadge(
                                label = stringResource(R.string.badge_custom),
                                containerColor = extras.secondaryBtnBg,
                                contentColor = extras.secondaryBtnText,
                            )
                        } else if (record.isModified) {
                            StatusBadge(
                                label = stringResource(R.string.badge_modified),
                                containerColor = extras.secondaryBtnBg,
                                contentColor = extras.secondaryBtnText,
                            )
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
                            tint = if (record.isFavorite) extras.starColor else extras.starInactiveColor,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                // 2. Description gets PRIMARY highlight (larger, bolder, crisp high-contrast color)
                Text(
                    text = record.desc,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.5.sp,
                        lineHeight = 21.5.sp,
                    ),
                    color = extras.textPrimary,
                    modifier = Modifier.padding(
                        end = if (expanded) 4.dp else 10.dp,
                        top = 2.dp,
                        bottom = 4.dp,
                    ),
                )

                // 3. Bottom action row:
                //    - LEFT: Detalhes ▾ (or Ocultar ▴)
                //    - RIGHT (ONLY when collapsed): two small square buttons C (command) & P (prompt)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = extras.textMuted,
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
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    if (!expanded) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            SquareCopyButton(
                                letter = "C",
                                contentDesc = stringResource(R.string.card_copy_command),
                                isCopied = copiedTarget == CopiedTarget.COMMAND,
                                isPrimary = false,
                                onClick = {
                                    copiedTarget = CopiedTarget.COMMAND
                                    onCopy("Comando", record.cmd)
                                },
                                modifier = Modifier.testTag("copy_command_button"),
                            )
                            SquareCopyButton(
                                letter = "P",
                                contentDesc = stringResource(R.string.card_copy_prompt),
                                isCopied = copiedTarget == CopiedTarget.PROMPT,
                                isPrimary = true,
                                onClick = {
                                    copiedTarget = CopiedTarget.PROMPT
                                    onCopy("Prompt", effectivePrompt)
                                },
                                modifier = Modifier.testTag("copy_prompt_button"),
                            )
                        }
                    }
                }

                // Expanded details — clean, roomy, NO heavy inner boxes (subtle dividers only!)
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically(tween(190)) + fadeIn(tween(170)),
                    exit = shrinkVertically(tween(160)) + fadeOut(tween(130)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        val dividerColor = extras.cardBorder.copy(alpha = 0.72f)

                        if (visualPreview != null) {
                            HorizontalDivider(color = dividerColor)
                            ComboPreviewSection(
                                preview = visualPreview,
                                onOpenZoom = { showZoomPreview = true },
                            )
                        }

                        // Como usar / Exemplo prático (switchable tabs, directly on card surface)
                        val hasSteps = record.passos.isNotEmpty()
                        val hasExample = record.exemplo.isNotBlank()
                        if (hasSteps || hasExample) {
                            val effectiveTab = when {
                                activeTab == DetailTab.STEPS && !hasSteps -> DetailTab.EXAMPLE
                                activeTab == DetailTab.EXAMPLE && !hasExample -> DetailTab.STEPS
                                else -> activeTab
                            }
                            HorizontalDivider(color = dividerColor)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (hasSteps) {
                                        DetailTabPill(
                                            label = stringResource(R.string.card_tab_steps),
                                            selected = effectiveTab == DetailTab.STEPS,
                                            onClick = { activeTab = DetailTab.STEPS },
                                            modifier = Modifier.testTag("card_tab_steps"),
                                        )
                                    }
                                    if (hasExample) {
                                        DetailTabPill(
                                            label = stringResource(R.string.card_tab_example),
                                            selected = effectiveTab == DetailTab.EXAMPLE,
                                            onClick = { activeTab = DetailTab.EXAMPLE },
                                            modifier = Modifier.testTag("card_tab_example"),
                                        )
                                    }
                                }

                                if (effectiveTab == DetailTab.STEPS && hasSteps) {
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        record.passos.forEachIndexed { index, step ->
                                            Text(
                                                text = "${index + 1}. $step",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 13.sp,
                                                    lineHeight = 19.sp,
                                                ),
                                                color = extras.textSecondary,
                                            )
                                        }
                                    }
                                } else if (hasExample) {
                                    Text(
                                        text = record.exemplo,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                        ),
                                        color = extras.textSecondary,
                                    )
                                }
                            }
                        }

                        // Prompt Completo — clean, borderless, generous spacing + tiny action buttons below
                        HorizontalDivider(color = dividerColor)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.card_prompt_label).uppercase(),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = extras.textMuted,
                            )

                            OutlinedTextField(
                                value = customTopic,
                                onValueChange = { customTopic = it },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.card_topic_placeholder),
                                        fontSize = 12.5.sp,
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    color = extras.textPrimary,
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = extras.inputBg,
                                    unfocusedContainerColor = extras.inputBg,
                                    focusedBorderColor = extras.cardAccentBorder,
                                    unfocusedBorderColor = extras.cardBorder,
                                    focusedTextColor = extras.textPrimary,
                                    unfocusedTextColor = extras.textPrimary,
                                    focusedPlaceholderColor = extras.textMuted,
                                    unfocusedPlaceholderColor = extras.textMuted,
                                    cursorColor = extras.cardAccentBorder,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_topic_input"),
                            )

                            Text(
                                text = highlightedPrompt,
                                style = PromptMonoStyle.copy(fontSize = 12.6.sp, lineHeight = 19.5.sp),
                                color = extras.textPrimary,
                            )

                            // Very small consolidated action buttons below the full prompt
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(0.dp),
                            ) {
                                MiniActionButton(
                                    label = stringResource(R.string.card_copy_prompt),
                                    copiedLabel = stringResource(R.string.card_copied),
                                    isCopied = copiedTarget == CopiedTarget.PROMPT,
                                    isPrimary = true,
                                    onClick = {
                                        copiedTarget = CopiedTarget.PROMPT
                                        onCopy("Prompt", effectivePrompt)
                                    },
                                    modifier = Modifier.testTag("detail_copy_prompt_button"),
                                )
                                MiniActionButton(
                                    label = stringResource(R.string.card_copy_command),
                                    copiedLabel = stringResource(R.string.card_copied),
                                    isCopied = copiedTarget == CopiedTarget.COMMAND,
                                    isPrimary = false,
                                    onClick = {
                                        copiedTarget = CopiedTarget.COMMAND
                                        onCopy("Comando", record.cmd)
                                    },
                                    modifier = Modifier.testTag("detail_copy_command_button"),
                                )
                                MiniIconButton(
                                    label = stringResource(R.string.card_save),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Outlined.BookmarkBorder,
                                            contentDescription = null,
                                            modifier = Modifier.size(11.dp),
                                        )
                                    },
                                    onClick = { onSavePrompt(effectivePrompt) },
                                    modifier = Modifier.testTag("save_prompt_button"),
                                )
                                MiniIconButton(
                                    label = stringResource(R.string.card_run_gemini),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(11.dp),
                                        )
                                    },
                                    onClick = { onRunWithGemini(effectivePrompt) },
                                    modifier = Modifier.testTag("run_with_gemini_button"),
                                )
                            }
                        }

                        // Difference / tips (no box — subtle divider only)
                        if (record.dif.isNotBlank()) {
                            HorizontalDivider(color = dividerColor)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.card_diff_label).uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = extras.textMuted,
                                )
                                Text(
                                    text = record.dif,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.6.sp,
                                        lineHeight = 18.sp,
                                    ),
                                    color = extras.textSecondary,
                                )
                            }
                        }

                        // Objectives & related commands
                        val relatedCmds = remember(record.sim) {
                            record.sim.flatMap { it.c }.distinct().take(8)
                        }
                        if (record.objetivos.isNotEmpty() || relatedCmds.isNotEmpty()) {
                            HorizontalDivider(color = dividerColor)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (record.objetivos.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        record.objetivos.forEach { obj ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = extras.secondaryBtnBg,
                                                border = BorderStroke(1.dp, extras.secondaryBtnBorder),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { onObjectiveClick(obj) },
                                            ) {
                                                Text(
                                                    text = obj,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = extras.secondaryBtnText,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                if (relatedCmds.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = stringResource(R.string.card_similar_label).uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp,
                                            color = extras.textMuted,
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            relatedCmds.forEach { rel ->
                                                val relEmoji = remember(rel) {
                                                    CommandEmojiMapper.emojiForCommandName(rel)
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = extras.pillBg,
                                                    border = BorderStroke(1.dp, extras.pillBorder),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .clickable { onJumpToCommand(rel) },
                                                ) {
                                                    Text(
                                                        text = "$relEmoji $rel",
                                                        style = CommandCodeStyle.copy(fontSize = 10.8.sp),
                                                        color = extras.pillText,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Management actions separated by subtle divider
                        HorizontalDivider(color = dividerColor)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            MiniIconButton(
                                label = stringResource(R.string.card_edit),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(11.dp),
                                    )
                                },
                                onClick = onEdit,
                                modifier = Modifier.testTag("edit_command_button"),
                            )
                            MiniIconButton(
                                label = stringResource(R.string.card_delete),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(11.dp),
                                    )
                                },
                                contentColor = MaterialTheme.colorScheme.error,
                                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                                onClick = onDelete,
                                modifier = Modifier.testTag("delete_command_button"),
                            )
                            if (record.isModified) {
                                MiniIconButton(
                                    label = stringResource(R.string.card_restore),
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Restore,
                                            contentDescription = null,
                                            modifier = Modifier.size(11.dp),
                                        )
                                    },
                                    onClick = onRestoreOriginal,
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

private fun buildHighlightedPrompt(
    basePrompt: String,
    customTopic: String,
    accentColor: Color,
): AnnotatedString {
    val trimmed = customTopic.trim().trimEnd('.')
    val varBg = accentColor.copy(alpha = 0.14f)

    if (trimmed.isEmpty()) {
        return buildAnnotatedString {
            append(basePrompt)
            PlaceholderRegex.findAll(basePrompt).forEach { match ->
                addStyle(
                    style = SpanStyle(
                        color = accentColor,
                        background = varBg,
                        fontWeight = FontWeight.Bold,
                    ),
                    start = match.range.first,
                    end = match.range.last + 1,
                )
            }
        }
    }

    val targetRegex = when {
        basePrompt.contains("[SEU TEMA]", ignoreCase = true) ->
            Regex("""\[SEU TEMA\]""", RegexOption.IGNORE_CASE)
        basePrompt.contains("[tema]", ignoreCase = true) ->
            Regex("""\[tema\]""", RegexOption.IGNORE_CASE)
        else -> null
    }

    return buildAnnotatedString {
        if (targetRegex != null) {
            var cursor = 0
            targetRegex.findAll(basePrompt).forEach { match ->
                append(basePrompt.substring(cursor, match.range.first))
                val start = length
                append(trimmed)
                addStyle(
                    style = SpanStyle(
                        color = accentColor,
                        background = varBg,
                        fontWeight = FontWeight.Bold,
                    ),
                    start = start,
                    end = length,
                )
                cursor = match.range.last + 1
            }
            append(basePrompt.substring(cursor))
        } else {
            append(basePrompt)
            append("\nTema: ")
            val start = length
            append(trimmed)
            addStyle(
                style = SpanStyle(
                    color = accentColor,
                    background = varBg,
                    fontWeight = FontWeight.Bold,
                ),
                start = start,
                end = length,
            )
            append(".")
        }
    }
}

@Composable
private fun SquareCopyButton(
    letter: String,
    contentDesc: String,
    isCopied: Boolean,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current
    val bg by animateColorAsState(
        targetValue = when {
            isCopied -> extras.successColor
            isPrimary -> extras.primaryBtnBg
            else -> extras.secondaryBtnBg
        },
        label = "sq_bg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            isCopied -> Color(0xFFF8FAFC)
            isPrimary -> extras.primaryBtnText
            else -> extras.secondaryBtnText
        },
        label = "sq_fg",
    )
    val border by animateColorAsState(
        targetValue = when {
            isCopied -> extras.successColor
            isPrimary -> extras.primaryBtnBg
            else -> extras.secondaryBtnBorder
        },
        label = "sq_border",
    )

    // Compact 30dp visual square inside accessible 48dp touch area
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClickLabel = contentDesc, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(30.dp),
            shape = RoundedCornerShape(7.dp),
            color = bg,
            contentColor = fg,
            border = BorderStroke(1.dp, border),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isCopied) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = contentDesc,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Text(
                        text = letter,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current
    val shape = RoundedCornerShape(7.dp)

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = shape,
            color = if (selected) extras.primaryBtnBg else extras.secondaryBtnBg,
            border = BorderStroke(
                width = 1.dp,
                color = if (selected) extras.primaryBtnBg else extras.secondaryBtnBorder,
            ),
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) extras.primaryBtnText else extras.secondaryBtnText,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MiniActionButton(
    label: String,
    copiedLabel: String,
    isCopied: Boolean,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current
    val bg by animateColorAsState(
        targetValue = when {
            isCopied -> extras.successColor
            isPrimary -> extras.primaryBtnBg
            else -> extras.secondaryBtnBg
        },
        label = "mini_bg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            isCopied -> Color(0xFFF8FAFC)
            isPrimary -> extras.primaryBtnText
            else -> extras.secondaryBtnText
        },
        label = "mini_fg",
    )
    val border by animateColorAsState(
        targetValue = when {
            isCopied -> extras.successColor
            isPrimary -> extras.primaryBtnBg
            else -> extras.secondaryBtnBorder
        },
        label = "mini_border",
    )

    // Very small visual button inside accessible 48dp touch height
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = bg,
            contentColor = fg,
            border = BorderStroke(1.dp, border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (isCopied) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(11.dp),
                    )
                }
                Text(
                    text = if (isCopied) copiedLabel else label,
                    fontSize = 10.5.sp,
                    fontWeight = if (isPrimary || isCopied) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MiniIconButton(
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color? = null,
    borderColor: Color? = null,
) {
    val extras = LocalBibliotecaExtras.current
    val fg = contentColor ?: extras.secondaryBtnText
    val border = borderColor ?: extras.secondaryBtnBorder

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = extras.secondaryBtnBg,
            contentColor = fg,
            border = BorderStroke(1.dp, border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                icon()
                Text(
                    text = label,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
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
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = label,
            fontSize = 9.8.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
        )
    }
}
