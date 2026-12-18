package org.elnix.dragonlauncher.services.island

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

/**
 * Pengaturan Manwha Island — UI programmatic tanpa dependensi tambahan.
 * Dibuka dari app drawer ("Manwha Island") atau long-press pada pil.
 */
class IslandSettingsActivity : Activity() {

	private lateinit var overlayStatus: TextView
	private lateinit var notifStatus: TextView
	private lateinit var postStatus: TextView

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		title = getString(R.string.island_settings_title)

		val scroll = ScrollView(this)
		val root =
			LinearLayout(this).apply {
				orientation = LinearLayout.VERTICAL
				val pad = dp(20)
				setPadding(pad, pad, pad, dp(48))
			}
		scroll.addView(
			root,
			ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
		)
		setContentView(scroll)

		// ── Izin ──────────────────────────────────────────────
		root.addSection(getString(R.string.island_section_permissions))

		overlayStatus =
			root.addStatusRow(getString(R.string.island_permission_overlay)) {
				startActivity(
					Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
				)
			}
		notifStatus =
			root.addStatusRow(getString(R.string.island_permission_notifications)) {
				startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
			}
		postStatus =
			root.addStatusRow(getString(R.string.island_permission_post)) {
				requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
			}

		// ── Island ────────────────────────────────────────────
		root.addSection(getString(R.string.island_section_island))

		root.addSwitch(
			getString(R.string.island_enable),
			IslandPrefs.isEnabled(this),
		) { checked ->
			IslandPrefs.setEnabled(this, checked)
			if (checked) IslandController.ensureStarted(this)
			IslandController.notifyPrefsChanged()
		}

		root.addSwitch(
			getString(R.string.island_idle_pill),
			IslandPrefs.showIdlePill(this),
		) { checked ->
			IslandPrefs.setShowIdlePill(this, checked)
			IslandController.notifyPrefsChanged()
		}

		root.addSwitch(
			getString(R.string.island_ongoing_only),
			IslandPrefs.ongoingOnly(this),
		) { checked ->
			IslandPrefs.setOngoingOnly(this, checked)
			IslandController.notifyPrefsChanged()
		}

		root.addSeekBar(
			getString(R.string.island_y_offset),
			max = 80,
			value = IslandPrefs.yOffsetDp(this),
			unit = " dp",
		) { value ->
			IslandPrefs.setYOffsetDp(this, value)
			IslandController.notifyPrefsChanged()
		}

		root.addSeekBar(
			getString(R.string.island_scale),
			max = 60,
			value = IslandPrefs.scalePercent(this) - 80,
			unit = "%",
		) { value ->
			IslandPrefs.setScalePercent(this, value + 80)
			IslandController.notifyPrefsChanged()
		}

		root.addSeekBar(
			getString(R.string.island_auto_collapse),
			max = 15,
			value = IslandPrefs.autoCollapseSec(this),
			unit = " s",
		) { value ->
			IslandPrefs.setAutoCollapseSec(this, value)
			IslandController.notifyPrefsChanged()
		}

		root.addButton(getString(R.string.island_test)) {
			IslandController.ensureStarted(this)
			IslandController.upsert(
				IslandCard(
					id = "test",
					kind = IslandCardKind.TEST,
					appName = "Manwha",
					title = getString(R.string.island_card_test_title),
					subtitle = getString(R.string.island_card_test_subtitle),
					buttons =
						listOf(
							IslandButton("OK") {
								IslandController.removeCard("test")
								IslandController.collapse()
							},
						),
				),
			)
			IslandController.expand()
		}

		// ── Layar mati palsu ──────────────────────────────────
		root.addSection(getString(R.string.island_section_screenoff))
		root.addInfo(getString(R.string.island_screenoff_desc))
		root.addButton(getString(R.string.island_screenoff_activate)) {
			ScreenOffController.show(this)
		}
	}

	override fun onResume() {
		super.onResume()
		refreshPermissionStatuses()
	}

	private fun refreshPermissionStatuses() {
		overlayStatus.text =
			getString(
				if (Settings.canDrawOverlays(this)) {
					R.string.island_permission_overlay_on
				} else {
					R.string.island_permission_overlay_off
				},
			)
		notifStatus.text =
			getString(
				if (isNotificationAccessGranted()) {
					R.string.island_permission_notifications_on
				} else {
					R.string.island_permission_notifications_off
				},
			)
		val postGranted =
			checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
		postStatus.text =
			getString(
				if (postGranted) R.string.island_permission_post_on else R.string.island_permission_post_off,
			)
	}

	private fun isNotificationAccessGranted(): Boolean {
		val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
		return flat.split(":").any { ComponentName.unflattenFromString(it)?.packageName == packageName }
	}

	// ── Helper UI ─────────────────────────────────────────────

	private fun LinearLayout.addSection(title: String) {
		val view =
			TextView(this@IslandSettingsActivity).apply {
				text = title
				textSize = 13f
				setTextColor(Color.rgb(120, 120, 255))
				typeface = Typeface.DEFAULT_BOLD
				setPadding(0, dp(22), 0, dp(6))
			}
		addView(view)
	}

	private fun LinearLayout.addStatusRow(label: String, onClick: () -> Unit): TextView {
		val container =
			LinearLayout(this@IslandSettingsActivity).apply {
				orientation = LinearLayout.VERTICAL
				setPadding(0, dp(6), 0, dp(6))
			}
		val title =
			TextView(this@IslandSettingsActivity).apply {
				text = label
				textSize = 15f
			}
		val status =
			TextView(this@IslandSettingsActivity).apply {
				textSize = 12.5f
				setTextColor(Color.rgb(140, 140, 140))
			}
		container.addView(title)
		container.addView(status)
		container.setOnClickListener { onClick() }
		addView(container)
		return status
	}

	private fun LinearLayout.addSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
		val switch =
			Switch(this@IslandSettingsActivity).apply {
				text = label
				textSize = 15f
				isChecked = checked
				setPadding(0, dp(8), 0, dp(8))
				setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
			}
		addView(switch)
	}

	private fun LinearLayout.addSeekBar(
		label: String,
		max: Int,
		value: Int,
		unit: String,
		onChange: (Int) -> Unit,
	) {
		val container =
			LinearLayout(this@IslandSettingsActivity).apply {
				orientation = LinearLayout.VERTICAL
				setPadding(0, dp(8), 0, dp(4))
			}
		val title =
			TextView(this@IslandSettingsActivity).apply {
				text = "$label: $value$unit"
				textSize = 14f
			}
		val seek =
			SeekBar(this@IslandSettingsActivity).apply {
				this.max = max
				progress = value.coerceIn(0, max)
				setOnSeekBarChangeListener(
					object : SeekBar.OnSeekBarChangeListener {
						override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
							title.text = "$label: $progress$unit"
						}

						override fun onStartTrackingTouch(seekBar: SeekBar?) {}

						override fun onStopTrackingTouch(seekBar: SeekBar?) {
							onChange(seekBar?.progress ?: value)
						}
					},
				)
			}
		container.addView(title)
		container.addView(seek)
		addView(container)
	}

	private fun LinearLayout.addButton(label: String, onClick: () -> Unit) {
		val button =
			Button(this@IslandSettingsActivity).apply {
				text = label
				gravity = Gravity.CENTER
				setOnClickListener { onClick() }
			}
		addView(
			button,
			LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
				.apply { topMargin = dp(10) },
		)
	}

	private fun LinearLayout.addInfo(text: String) {
		val view =
			TextView(this@IslandSettingsActivity).apply {
				this.text = text
				textSize = 12.5f
				setTextColor(Color.rgb(140, 140, 140))
				setPadding(0, dp(4), 0, dp(4))
			}
		addView(view)
	}
}
