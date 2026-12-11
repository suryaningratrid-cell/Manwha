package org.koitharu.kotatsu.stats.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.app.ShareCompat
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.stats.domain.ReadingStats

/** A shareable version of the currently displayed stats, with titles hidden unless opted in. */
@Composable
internal fun ReadingRecapDialog(stats: ReadingStats, onDismiss: () -> Unit) {
	val context = LocalContext.current
	val topTitles = remember(stats) {
		(stats.records.asSequence() + stats.otherRecords.asSequence())
			.mapNotNull { it.manga?.title }
			.distinct()
			.take(5)
			.toList()
	}
	var showTitles by remember(stats) { mutableStateOf(false) }
	val title = stringResource(R.string.reading_recap)
	val period = stringResource(stats.period.titleResId)
	val duration = formatDurationShort(context.resources, stats.totalDuration)
	val totals = stringResource(R.string.reading_recap_totals, duration, stats.chapters, stats.pages, stats.activeDays)
	val topLabel = stringResource(R.string.reading_recap_top)
	val message = buildString {
		appendLine(period)
		append(totals)
		if (showTitles && topTitles.isNotEmpty()) {
			append("\n\n")
			appendLine(topLabel)
			append(topTitles.joinToString("\n") { "• $it" })
		}
	}
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(title) },
		text = {
			Column(Modifier.verticalScroll(rememberScrollState())) {
				Text(message)
				if (topTitles.isNotEmpty()) {
					Row(
						modifier = Modifier.padding(top = 16.dp).toggleable(showTitles, role = Role.Checkbox) { showTitles = it },
						verticalAlignment = Alignment.CenterVertically,
					) {
						Checkbox(checked = showTitles, onCheckedChange = null, modifier = Modifier.padding(8.dp))
						Text(stringResource(R.string.reading_recap_include_titles))
					}
				}
			}
		},
		confirmButton = {
			TextButton(onClick = {
				ShareCompat.IntentBuilder(context).setType("text/plain").setText("$title\n$message").startChooser()
				onDismiss()
			}) { Text(stringResource(R.string.share)) }
		},
		dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) } },
	)
}
