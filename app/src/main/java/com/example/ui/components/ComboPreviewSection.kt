package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.ComboVisualPreview
import com.example.ui.theme.LocalBibliotecaExtras

/**
 * Seção "EXEMPLO DO RESULTADO ESPERADO" exibida dentro de "Ver detalhes"
 * para combos que possuem prévia visual ilustrativa associada.
 */
@Composable
fun ComboPreviewSection(
    preview: ComboVisualPreview,
    onOpenZoom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalBibliotecaExtras.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(extras.promptBoxColor)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.card_expected_result_label),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (extras.isGlassBlue) Color(0xFFD6E9FF) else MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (extras.isGlassBlue) Color(0x6B09327A) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                border = if (extras.isGlassBlue) BorderStroke(0.8.dp, Color(0x4DFFFFFF)) else null,
            ) {
                Text(
                    text = preview.kindLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (extras.isGlassBlue) Color.White else MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .clickable(
                    onClickLabel = stringResource(R.string.card_zoom_image),
                    onClick = onOpenZoom,
                )
                .testTag("combo_preview_image"),
        ) {
            if (LocalInspectionMode.current) {
                Image(
                    painter = painterResource(id = preview.drawableResId),
                    contentDescription = preview.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                val context = LocalContext.current
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(preview.drawableResId)
                        .crossfade(true)
                        .build(),
                    contentDescription = preview.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Discreet zoom affordance badge (tapping anywhere on the image enlarges)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xCC0A224E),
                border = BorderStroke(0.8.dp, Color(0x66FFFFFF)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = stringResource(R.string.card_zoom_image),
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.card_zoom_image),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = preview.title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = extras.whiteText,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = preview.caption,
            style = MaterialTheme.typography.bodySmall,
            color = extras.whiteText.copy(alpha = 0.9f),
        )
    }
}
