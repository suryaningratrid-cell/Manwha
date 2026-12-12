package org.koitharu.kotatsu.widget.continuereading

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import org.koitharu.kotatsu.R
import org.koitharu.kotatsu.core.nav.AppRouter
import org.koitharu.kotatsu.history.domain.model.MangaWithHistory
import org.koitharu.kotatsu.widget.common.WidgetCoverLoader
import org.koitharu.kotatsu.widget.common.WidgetIntents
import org.koitharu.kotatsu.widget.common.WidgetSizes
import org.koitharu.kotatsu.widget.common.WidgetTheme
import org.koitharu.kotatsu.widget.common.nudgeWidgets
import org.koitharu.kotatsu.widget.common.runAsync
import org.koitharu.kotatsu.widget.common.widgetEntryPoint

/** Responsive cover row adapted from Moon Reader (MIT; see licenses/MoonReader-MIT). */
class ContinueReadingWidget : AppWidgetProvider() {

	override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
		runAsync(context, TAG) { appContext ->
			val entryPoint = appContext.widgetEntryPoint()
			val settings = entryPoint.settings
			val reading = if (settings.isAppProtectionEnabled) emptyList()
			else entryPoint.historyRepository.getForResumeWidget(MOON_MAX_SLOTS)
			val rows = appWidgetIds.associateWith { widgetId ->
				val (width, height) = WidgetSizes.currentSizeDp(appContext, appWidgetManager, widgetId, 180, 110)
				reading.take(moonWidgetSlotCount(width, height))
			}
			fun render(covers: Map<Long, Bitmap?>) {
				for ((widgetId, row) in rows) {
					val locked = settings.isAppProtectionEnabled
					val views = if (locked || row.isEmpty()) buildEmpty(appContext, locked)
					else buildRow(appContext, row, covers)
					appWidgetManager.updateAppWidget(widgetId, views)
				}
			}
			render(emptyMap())
			if (reading.isEmpty() || settings.isAppProtectionEnabled) return@runAsync
			val covers = withTimeoutOrNull(3_000) {
				coroutineScope {
					rows.values.flatten().distinctBy { it.manga.id }.map { (manga, _) ->
						async {
							manga.id to WidgetCoverLoader.load(appContext, entryPoint.imageLoader, manga, 96, 144, 10f)
						}
					}.awaitAll().toMap()
				}
			}
			if (covers != null) render(covers)
		}
	}

	override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle?) {
		onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
	}

	private fun buildRow(context: Context, reading: List<MangaWithHistory>, covers: Map<Long, Bitmap?>): RemoteViews {
		return RemoteViews(context.packageName, R.layout.widget_moon_resume).apply {
			removeAllViews(R.id.moon_slots)
			for ((manga, history) in reading) {
				val slot = RemoteViews(context.packageName, R.layout.widget_moon_resume_slot)
				val cover = covers[manga.id]
				if (cover == null) slot.setImageViewResource(R.id.moon_cover, R.drawable.ic_widget_cover_placeholder)
				else slot.setImageViewBitmap(R.id.moon_cover, cover)
				slot.setTextViewText(R.id.moon_title, manga.title)
				slot.setOnClickPendingIntent(R.id.moon_slot, WidgetIntents.continueReading(context, manga, history))
				addView(R.id.moon_slots, slot)
			}
		}
	}

	private fun buildEmpty(context: Context, locked: Boolean): RemoteViews {
		val views = RemoteViews(context.packageName, R.layout.widget_moon_resume)
		views.setViewVisibility(R.id.moon_slots, View.GONE)
		views.setViewVisibility(R.id.moon_placeholder, View.VISIBLE)
		views.setTextViewText(R.id.moon_placeholder, context.getString(if (locked) R.string.moon_widget_locked else R.string.moon_widget_empty))
		views.setOnClickPendingIntent(R.id.moon_placeholder, WidgetIntents.openActivity(context, AppRouter.homeIntent(context), 0))
		return views
	}

	override fun onReceive(context: Context, intent: Intent) {
		super.onReceive(context, intent)
		when (intent.action) {
			ACTION_REFRESH,
			Intent.ACTION_BOOT_COMPLETED,
			Intent.ACTION_CONFIGURATION_CHANGED,
			Intent.ACTION_MY_PACKAGE_REPLACED -> nudgeAll(context)
		}
	}

	companion object {
		private const val TAG = "ContinueReadingWidget"
		const val ACTION_REFRESH = "org.koitharu.kotatsu.widget.continuereading.REFRESH"

		fun nudgeAll(context: Context) = nudgeWidgets(context, ContinueReadingWidget::class.java)
	}
}
