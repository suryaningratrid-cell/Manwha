// Adapted from Mochiku (Apache-2.0); see docs/mochiku-port.md for attribution.
package org.koitharu.kotatsu.stats.ui.grid

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.util.ext.mangaSourceExtra
import org.koitharu.kotatsu.core.util.ext.stableMangaCoverKey
import org.koitharu.kotatsu.parsers.model.Manga

@Composable
internal fun MangaGridPoster(
    slots: List<Manga?>,
    imageLoader: ImageLoader,
    layout: GridLayoutMode,
    finish: GridFinish,
    ratio: GridAspectRatio,
    title: String,
    showRanks: Boolean,
    selectedSwapIndex: Int?,
    onTileTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val paper = finish == GridFinish.PAPER_CREAM
    val bg = if (paper) Color(0xFFF4EFE4) else Color(0xFF111216)
    val ink = if (paper) Color(0xFF17181B) else Color(0xFFF3F5F8)
    val muted = if (paper) Color(0xFF5D6068) else Color(0xFFA0A6B4)
    Column(modifier.background(bg).padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(title.uppercase(), color = ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (layout == GridLayoutMode.HERO_1_PLUS_8) {
            HeroOnePlusEightSection(
                slots, showRanks, selectedSwapIndex, ink, muted, imageLoader, onTileTap,
                Modifier.weight(1f).fillMaxWidth(),
            )
        } else {
            Matrix3x3Section(
                slots = slots, showRanks = showRanks, roundedCorners = true, selectedSwapIndex = selectedSwapIndex,
                inkColor = ink, imageLoader = imageLoader, onTileTap = onTileTap,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
        if (layout == GridLayoutMode.ARCHIVIST_INDEX) ArchivistIndexLegend(slots, ink, muted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("MANWHA", color = muted, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
            Text(ratio.label, color = muted, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
        }
    }
}

/** Mochiku's Hero 1+8 composition, adapted to nullable DropSauce manga slots. */
@Composable
private fun HeroOnePlusEightSection(
    slots: List<Manga?>,
    showRanks: Boolean,
    selectedSwapIndex: Int?,
    inkColor: Color,
    mutedColor: Color,
    imageLoader: ImageLoader,
    onTileTap: (Int) -> Unit,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(9.dp)
    val hero = slots.firstOrNull()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.weight(1.1f).fillMaxWidth()
                .clip(shape)
                .background(inkColor.copy(alpha = 0.06f))
                .border(if (selectedSwapIndex == 0) 2.dp else 1.dp,
                    if (selectedSwapIndex == 0) MaterialTheme.colorScheme.primary else inkColor.copy(alpha = 0.16f), shape)
                .clickable(onClickLabel = stringResource(R.string.grid_slot, 1)) { onTileTap(0) }
                .padding(7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GridTileCell(
                hero, 0, showRanks, true, false, inkColor, imageLoader, { onTileTap(0) },
                Modifier.fillMaxHeight().aspectRatio(2f / 3f, matchHeightConstraintsFirst = true),
                tileClickable = false,
            )
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.grid_hero_pick), fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp, fontWeight = FontWeight.Bold, color = mutedColor, maxLines = 1)
                Text(hero?.title ?: stringResource(R.string.grid_slot, 1), fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = inkColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                hero?.author?.takeIf { it.isNotBlank() }?.let {
                    Text(it, fontSize = 10.sp, color = mutedColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        repeat(2) { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(4) { col ->
                    val index = 1 + row * 4 + col
                    GridTileCell(
                        slots.getOrNull(index), index, showRanks, true, selectedSwapIndex == index,
                        inkColor, imageLoader, { onTileTap(index) }, Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun Matrix3x3Section(
    slots: List<Manga?>,
    showRanks: Boolean,
    roundedCorners: Boolean,
    selectedSwapIndex: Int?,
    inkColor: Color,
    imageLoader: ImageLoader,
    onTileTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                for (col in 0 until 3) {
                    val index = row * 3 + col
                    GridTileCell(
                        slot = slots.getOrNull(index),
                        index = index,
                        showRank = showRanks,
                        roundedCorners = roundedCorners,
                        isSelectedForSwap = selectedSwapIndex == index,
                        inkColor = inkColor,
                        imageLoader = imageLoader,
                        onClick = { onTileTap(index) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun GridTileCell(
    slot: Manga?,
    index: Int,
    showRank: Boolean,
    roundedCorners: Boolean,
    isSelectedForSwap: Boolean,
    inkColor: Color,
    imageLoader: ImageLoader,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tileClickable: Boolean = true,
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(if (roundedCorners) 7.dp else 2.dp)
    val borderColor = if (isSelectedForSwap) {
        MaterialTheme.colorScheme.primary
    } else {
        inkColor.copy(alpha = 0.16f)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(inkColor.copy(alpha = 0.08f))
            .border(if (isSelectedForSwap) 2.dp else 1.dp, borderColor, shape)
            .then(if (tileClickable) {
                Modifier.clickable(onClickLabel = stringResource(R.string.grid_slot, index + 1), onClick = onClick)
            } else Modifier),
    ) {
        if (slot != null) {
            Text(
                text = slot.title,
                fontSize = 10.sp,
                color = inkColor,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center).padding(6.dp).clearAndSetSemantics {},
            )
            val request = remember(slot, context) {
                ImageRequest.Builder(context)
                    .data(slot.coverUrl)
                    .mangaSourceExtra(slot.source)
                    .stableMangaCoverKey(slot, slot.coverUrl)
                    .size(720, 1080)
                    .allowHardware(false)
                    .build()
            }
            AsyncImage(
                model = request,
                imageLoader = imageLoader,
                contentDescription = slot.title,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                modifier = Modifier.fillMaxSize(),
            )
            if (showRank) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = "${index + 1}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        } else {
            Text(
                text = "+",
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                color = inkColor.copy(alpha = 0.35f),
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun ArchivistIndexLegend(
    slots: List<Manga?>,
    inkColor: Color,
    mutedColor: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val pairs = slots.withIndex().filter { it.value != null }.chunked(2)
        pairs.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEachIndexed { offset, (index, slot) ->
                    val rank = index + 1
                    Text(
                        text = "0$rank ${slot?.title.orEmpty()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        lineHeight = 10.sp,
                        color = if (offset == 0) inkColor else mutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
