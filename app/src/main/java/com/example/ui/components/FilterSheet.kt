package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogCategory
import com.example.ui.FilterState
import com.example.ui.theme.BrandBlueStrong
import com.example.ui.theme.LocalBibliotecaExtras

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    categories: List<CatalogCategory>,
    categoryCounts: Map<String, Int>,
    subcategories: List<String>,
    subcategoryCounts: Map<String, Int>,
    objectives: List<String>,
    filters: FilterState,
    resultCount: Int,
    onSelectCategory: (String?) -> Unit,
    onSelectSubcategory: (String?) -> Unit,
    onSelectObjective: (String?) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extras = LocalBibliotecaExtras.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.modalSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.filter_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                    onClick = onClearAll,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("filter_sheet_reset_button"),
                ) {
                    Text(stringResource(R.string.filter_reset))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                // Objectives / Purpose (wrapped grid, zero horizontal scroll)
                Text(
                    text = stringResource(R.string.filter_objective_label),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val filterChipColors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandBlueStrong,
                        selectedLabelColor = extras.whiteText,
                        containerColor = if (extras.isGlassBlue) Color(0x36072866) else MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = extras.whiteText,
                    )
                    FilterChip(
                        selected = filters.objective == null,
                        onClick = { onSelectObjective(null) },
                        label = { Text(stringResource(R.string.filter_objective_all)) },
                        colors = filterChipColors,
                    )
                    objectives.forEach { obj ->
                        FilterChip(
                            selected = filters.objective == obj,
                            onClick = { onSelectObjective(obj) },
                            label = { Text(obj) },
                            colors = filterChipColors,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(16.dp))

                // Categories (2-column vertical cards!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.filter_category_label),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (filters.categoryKey != null) {
                        TextButton(
                            onClick = { onSelectCategory(null) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.filter_category_all))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                CategoryCardsGrid(
                    categories = categories,
                    categoryCounts = categoryCounts,
                    selectedCategoryKey = filters.categoryKey,
                    onSelectCategory = onSelectCategory,
                )

                // Cascading Subcategories (wrapped vertical cards!)
                if (filters.categoryKey != null && subcategories.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.filter_subcategory_label),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SubcategoryCardsWrap(
                        subcategories = subcategories,
                        subcategoryCounts = subcategoryCounts,
                        selectedSubcategory = filters.subcategory,
                        allLabel = stringResource(R.string.filter_subcategory_all),
                        onSelectSubcategory = onSelectSubcategory,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gradient Apply CTA
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, extras.outlineDeep),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismiss)
                    .testTag("filter_sheet_apply_button"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(extras.brandGradient)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.filter_apply, resultCount),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = extras.whiteText,
                    )
                }
            }
        }
    }
}
