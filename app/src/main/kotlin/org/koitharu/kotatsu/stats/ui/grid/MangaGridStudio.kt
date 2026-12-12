package org.koitharu.kotatsu.stats.ui.grid

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.ImageLoader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.parsers.model.Manga
import java.io.IOException

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun MangaGridStudio(candidates: List<Manga>, imageLoader: ImageLoader, onDismiss: () -> Unit) {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	val scroll = rememberScrollState()
	val controller = rememberHighResExportController()
	val mangaById = remember(candidates) { candidates.associateBy { it.id.toString() } }
	var slotIds by rememberSaveable {
		mutableStateOf(ArrayList(seedGridSlots(candidates, Manga::id).map { it?.id?.toString().orEmpty() }))
	}
	val slots = remember(slotIds, mangaById) { slotIds.map(mangaById::get) }
	var layout by rememberSaveable { mutableStateOf(GridLayoutMode.CLASSIC_3X3) }
	var ratio by rememberSaveable { mutableStateOf(GridAspectRatio.SQUARE_1_1) }
	val effectiveRatio = resolveEffectiveRatioForLayout(layout, ratio)
	var finish by rememberSaveable { mutableStateOf(GridFinish.INK_DARK) }
	var showRanks by rememberSaveable { mutableStateOf(true) }
	val defaultTitle = stringResource(R.string.grid_default_title)
	var title by rememberSaveable { mutableStateOf(defaultTitle) }
	val posterTitle = title.ifBlank { defaultTitle }
	var editIndex by rememberSaveable { mutableStateOf<Int?>(null) }
	var swapMode by rememberSaveable { mutableStateOf(false) }
	var swapIndex by rememberSaveable { mutableStateOf<Int?>(null) }
	var isSaving by remember { mutableStateOf(false) }

	val createPng = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
		if (uri != null && !isSaving) scope.launch {
			isSaving = true
			try {
				scroll.scrollTo(0)
				val bitmap = controller.captureBitmap(effectiveRatio.widthPx, effectiveRatio.heightPx)
				try {
					withContext(Dispatchers.IO) {
						val stream = context.contentResolver.openOutputStream(uri) ?: throw IOException("No output stream")
						stream.use { if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) throw IOException("PNG write failed") }
					}
				} finally {
					bitmap.recycle()
				}
				Toast.makeText(context, R.string.grid_saved, Toast.LENGTH_SHORT).show()
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				Toast.makeText(context, R.string.grid_error, Toast.LENGTH_LONG).show()
			} finally {
				isSaving = false
			}
		}
	}

	Dialog(onDismissRequest = { if (!isSaving) onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
		Surface(modifier = Modifier.fillMaxSize()) {
			Column {
				Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
					TextButton(onClick = onDismiss, enabled = !isSaving) { Text(stringResource(R.string.scan_back)) }
					Text(stringResource(R.string.grid_studio), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
					Button(
						enabled = !isSaving && !swapMode && slots.any { it != null },
						onClick = { createPng.launch(buildGridFilename(posterTitle, System.currentTimeMillis()) + ".png") },
					) { Text(stringResource(if (isSaving) R.string.grid_saving else R.string.scan_save_crop)) }
				}
				Column(
					Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 8.dp),
					verticalArrangement = Arrangement.spacedBy(8.dp),
				) {
					Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
						MangaGridPoster(
							slots, imageLoader, layout, finish, effectiveRatio, posterTitle, showRanks, swapIndex,
							onTileTap = { index ->
								if (!isSaving) {
									if (!swapMode) editIndex = index else {
										val first = swapIndex
										if (first == null) swapIndex = index else {
											slotIds = ArrayList(swapGridSlots(slotIds, first, index))
											swapIndex = null
										}
									}
								}
							},
							modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth().aspectRatio(effectiveRatio.ratio)
								.recordHighResExport(controller),
						)
					}
					Text(stringResource(when {
						candidates.isEmpty() -> R.string.grid_empty
						swapMode -> R.string.grid_swap_hint
						else -> R.string.grid_hint
					}), style = MaterialTheme.typography.bodyMedium)
					OutlinedTextField(
						value = title, onValueChange = { title = it.take(48) }, singleLine = true,
						enabled = !isSaving, label = { Text(stringResource(R.string.grid_title_label)) },
						modifier = Modifier.fillMaxWidth(),
					)
					FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
						for (entry in GridLayoutMode.entries) {
							FilterChip(layout == entry, { layout = entry }, enabled = !isSaving, label = {
								Text(stringResource(when (entry) {
									GridLayoutMode.CLASSIC_3X3 -> R.string.grid_classic
									GridLayoutMode.ARCHIVIST_INDEX -> R.string.grid_index
									GridLayoutMode.HERO_1_PLUS_8 -> R.string.grid_hero_eight
								}))
							})
						}
						for (entry in GridAspectRatio.entries) {
							FilterChip(effectiveRatio == entry, { ratio = entry }, label = { Text(entry.label) },
								enabled = !isSaving && resolveEffectiveRatioForLayout(layout, entry) == entry)
						}
					}
					FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
						for (entry in GridFinish.entries) {
							FilterChip(finish == entry, { finish = entry }, enabled = !isSaving, label = {
								Text(stringResource(if (entry == GridFinish.INK_DARK) R.string.grid_dark else R.string.grid_paper))
							})
						}
						FilterChip(showRanks, { showRanks = !showRanks }, enabled = !isSaving,
							label = { Text(stringResource(R.string.grid_ranks)) })
						FilterChip(swapMode, { swapMode = !swapMode; swapIndex = null }, enabled = !isSaving,
							label = { Text(stringResource(R.string.grid_swap)) })
					}
				}
			}
		}
	}

	editIndex?.let { index ->
		val pool = remember(candidates, slotIds, index) {
			val chosen = slotIds.filterIndexed { i, _ -> i != index }.toHashSet()
			candidates.filterNot { it.id.toString() in chosen }
		}
		GridCoverPicker(index, pool, onClose = { editIndex = null }, onPick = { manga ->
			slotIds = ArrayList(replaceGridSlot(slotIds, index, manga?.id?.toString().orEmpty()))
			editIndex = null
		})
	}
}

@Composable
private fun GridCoverPicker(index: Int, candidates: List<Manga>, onClose: () -> Unit, onPick: (Manga?) -> Unit) {
	var filter by rememberSaveable(index) { mutableStateOf("") }
	val matches = remember(filter, candidates) { candidates.filter { it.title.contains(filter.trim(), ignoreCase = true) } }
	AlertDialog(
		onDismissRequest = onClose,
		title = { Text(stringResource(R.string.grid_slot, index + 1)) },
		text = {
			Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
				OutlinedTextField(filter, { filter = it }, singleLine = true,
					label = { Text(stringResource(R.string.grid_search)) }, modifier = Modifier.fillMaxWidth())
				LazyColumn(Modifier.heightIn(max = 320.dp)) {
					if (matches.isEmpty()) item { Text(stringResource(R.string.grid_no_results)) }
					items(matches, key = Manga::id) { manga ->
						TextButton(onClick = { onPick(manga) }, modifier = Modifier.fillMaxWidth()) {
							Text(manga.title, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
						}
					}
				}
			}
		},
		confirmButton = { TextButton(onClick = { onPick(null) }) { Text(stringResource(R.string.grid_remove)) } },
		dismissButton = { TextButton(onClick = onClose) { Text(stringResource(android.R.string.cancel)) } },
	)
}
