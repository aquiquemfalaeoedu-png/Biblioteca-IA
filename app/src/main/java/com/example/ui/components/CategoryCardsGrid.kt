package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogCategory
import com.example.ui.theme.LocalBibliotecaExtras

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryCardsGrid(
    categories: List<CatalogCategory>,
    categoryCounts: Map<String, Int>,
    selectedCategoryKey: String?,
    onSelectCategory: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 680.dp) 3 else 2
        val rows = categories.chunked(columns)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { cat ->
                        val isSelected = selectedCategoryKey == cat.k
                        val count = categoryCounts[cat.k] ?: 0
                        CategoryCardTile(
                            emoji = cat.e,
                            name = cat.n,
                            count = count,
                            isSelected = isSelected,
                            outlineDeep = extras.outlineDeep,
                            whiteText = extras.whiteText,
                            onClick = { onSelectCategory(cat.k) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("category_card_${cat.k}"),
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCardTile(
    emoji: String,
    name: String,
    count: Int,
    isSelected: Boolean,
    outlineDeep: Color,
    whiteText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) outlineDeep else outlineDeep.copy(alpha = 0.22f),
        ),
        shadowElevation = if (isSelected) 3.dp else 0.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isSelected) extras.brandGradient else extras.softBlueGradient)
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) {
                                whiteText.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emoji,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (isSelected) whiteText else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$count comandos",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            whiteText.copy(alpha = 0.9f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubcategoryCardsWrap(
    subcategories: List<String>,
    subcategoryCounts: Map<String, Int>,
    selectedSubcategory: String?,
    allLabel: String,
    onSelectSubcategory: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SubcategoryPillCard(
            label = allLabel,
            count = null,
            isSelected = selectedSubcategory == null,
            outlineDeep = extras.outlineDeep,
            whiteText = extras.whiteText,
            onClick = { onSelectSubcategory(null) },
        )
        subcategories.forEach { sub ->
            SubcategoryPillCard(
                label = sub,
                count = subcategoryCounts[sub],
                isSelected = selectedSubcategory == sub,
                outlineDeep = extras.outlineDeep,
                whiteText = extras.whiteText,
                onClick = { onSelectSubcategory(sub) },
            )
        }
    }
}

@Composable
private fun SubcategoryPillCard(
    label: String,
    count: Int?,
    isSelected: Boolean,
    outlineDeep: Color,
    whiteText: Color,
    onClick: () -> Unit,
) {
    val extras = LocalBibliotecaExtras.current
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.dp,
                color = if (isSelected) outlineDeep else outlineDeep.copy(alpha = 0.25f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .background(if (isSelected) extras.brandGradient else extras.softBlueGradient)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = if (isSelected) whiteText else MaterialTheme.colorScheme.onSurface,
                )
                if (count != null) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) {
                            whiteText.copy(alpha = 0.9f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                }
            }
        }
    }
}
