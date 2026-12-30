package com.appsfolder.livebridge.liveupdate

import android.service.notification.StatusBarNotification
import java.util.concurrent.ConcurrentHashMap

internal object ReplySessionRegistry {
    data class Entry(
        val mirrorKey: String,
        val notificationId: Int,
        val sbn: StatusBarNotification,
        val updatedAtMs: Long
    )

    private val entries = ConcurrentHashMap<String, Entry>()

    fun record(mirrorKey: String, notificationId: Int, sbn: StatusBarNotification) {
        if (mirrorKey.isBlank()) return
        val hasReplyAction = sbn.notification.actions?.any { action ->
            !action.remoteInputs.isNullOrEmpty() && action.actionIntent != null
        } == true
        if (!hasReplyAction) {
            entries.remove(mirrorKey)
            return
        }
        entries[mirrorKey] = Entry(
            mirrorKey = mirrorKey,
            notificationId = notificationId,
            sbn = sbn,
            updatedAtMs = System.currentTimeMillis()
        )
    }

    fun get(mirrorKey: String): Entry? = entries[mirrorKey]

    fun remove(mirrorKey: String) {
        entries.remove(mirrorKey)
    }

    fun allNewestFirst(): List<Entry> =
        entries.values.sortedByDescending { it.updatedAtMs }
}
