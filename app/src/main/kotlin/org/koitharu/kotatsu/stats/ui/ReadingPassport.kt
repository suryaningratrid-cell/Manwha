package org.koitharu.kotatsu.stats.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.stats.domain.PassportStamp
import org.koitharu.kotatsu.stats.domain.StampState
import java.time.ZoneId

@Composable
internal fun ReadingPassport(stamps: List<StampState>, onDismiss: () -> Unit) {
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(stringResource(R.string.passport_title)) },
		text = {
			LazyColumn(Modifier.heightIn(max = 465.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
				item {
					Text(stringResource(R.string.passport_summary, stamps.count { it.isUnlocked }, stamps.size))
					Text(stringResource(R.string.passport_hint), style = MaterialTheme.typography.bodySmall)
				}
				items(stamps, key = { it.stamp.id }) { stamp -> PassportStampRow(stamp) }
			}
		},
		confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.ok)) } },
	)
}

@Composable
private fun PassportStampRow(stamp: StampState) {
	val title = when (stamp.stamp) {
		PassportStamp.FIRST_PAGE -> R.string.passport_first_page
		PassportStamp.BOOKWORM_100 -> R.string.passport_bookworm_100
		PassportStamp.BOOKWORM_1000 -> R.string.passport_bookworm_1000
		PassportStamp.STREAK_7 -> R.string.passport_streak_7
		PassportStamp.STREAK_30 -> R.string.passport_streak_30
		PassportStamp.NIGHT_OWL -> R.string.passport_night_owl
		PassportStamp.MARATHON -> R.string.passport_marathon
		PassportStamp.FINISHER -> R.string.passport_finisher
	}
	Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
		Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
			Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
				Text(stringResource(title), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
				if (stamp.isUnlocked) {
					Text(stringResource(R.string.passport_earned), Modifier.rotate(stamp.stamp.angleDegrees),
						color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
				}
			}
			val description = when (stamp.stamp) {
				PassportStamp.NIGHT_OWL -> R.string.passport_night_hint
				PassportStamp.MARATHON -> R.string.passport_marathon_hint
				PassportStamp.FINISHER -> R.string.passport_finisher_hint
				else -> null
			}
			if (description != null) Text(stringResource(description), style = MaterialTheme.typography.bodySmall)
			val earned = stamp.unlockedAt
			if (earned == null) {
				Text(stringResource(R.string.passport_progress, stamp.progress, stamp.goal), style = MaterialTheme.typography.bodySmall)
				LinearProgressIndicator(progress = { stamp.progress.toFloat() / stamp.goal }, modifier = Modifier.fillMaxWidth())
			} else {
				Text(formatDate(earned, ZoneId.systemDefault()), style = MaterialTheme.typography.bodySmall)
			}
		}
	}
}
