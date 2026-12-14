package com.manwha.launcher.island

import kotlinx.coroutines.flow.MutableStateFlow

data class IslandNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

/**
 * In-memory bridge between the NotificationListenerService and the Compose UI.
 * Nothing is written to disk — notification contents never leave the device.
 */
object IslandStore {
    val notifications = MutableStateFlow<List<IslandNotification>>(emptyList())
    val badges = MutableStateFlow<Map<String, Int>>(emptyMap())
    val lastUpdateMillis = MutableStateFlow(0L)

    fun update(items: List<IslandNotification>) {
        notifications.value = items
        badges.value = items.groupBy { it.packageName }.mapValues { it.value.size }
        lastUpdateMillis.value = System.currentTimeMillis()
    }
}
