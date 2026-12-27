package com.alifba.alifba.presenation.garden

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.alifba.alifba.utils.QaMode
import com.google.firebase.auth.FirebaseAuth

/**
 * "Amina's garden is thirsty" 2 days after the last new task, and "Amina's plants are dying" the day after that. Each
 * takes the place of that day's lesson reminder, at the family's own reminder time (LessonReminderReceiver). So there is
 * never a second notification in a day, and a family without reminders doesn't get these either. iOS: MyGardenReminder.swift.
 */
object MyGardenReminder {
    /** What a garden's notification is about; [type] goes with the tap */
    enum class Message(val type: String) {
        Thirsty("garden_thirsty"), Dying("garden_dying");

        fun title(name: String): String {
            val whose = if (name.isEmpty()) "Your" else name.replaceFirstChar { it.uppercase() } + "’s"
            return if (this == Thirsty) "$whose garden is thirsty 💧" else "$whose plants are dying 🥀"
        }

        val body get() = if (this == Thirsty) "One new task will water it before the plants dry up." else "One new task will save them and bring the guests back."
    }

    const val NOTIFICATION_ID = 2100
    private const val DAY = "last_task_day"
    private const val NAME = "name"

    private fun prefs(context: Context) = context.getSharedPreferences("garden_reminder", Context.MODE_PRIVATE)

    /** Keeps the garden's last day with a new task on the device, for when the reminder is due */
    fun update(context: Context, record: MyGardenRecord, name: String, table: MyGardenTable) {
        prefs(context).edit().apply { if (record.lastDay != null) putInt(DAY, record.lastDay) else remove(DAY) }.putString(NAME, name).apply()
        // Watered again: an old message would only worry the child
        if (messageOn(MyGardenState.today(), record.lastDay, table) == null) NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    /** What the reminder is about on [day], or null for the usual lesson reminder */
    fun messageOn(day: Int, lastDay: Int?, table: MyGardenTable): Message? = when (lastDay?.let { day - it }) {
        table.thirstyDays -> Message.Thirsty
        table.dyingDays -> Message.Dying
        else -> null
    }

    /** Today's message and the child's name, or null for the usual lesson reminder */
    fun messageForToday(context: Context): Pair<Message, String>? {
        val p = prefs(context)
        if (!QaMode.enabled && FirebaseAuth.getInstance().currentUser == null) return null
        val last = if (p.contains(DAY)) p.getInt(DAY, 0) else null
        return messageOn(MyGardenState.today(), last, MyGardenKeeper.table)?.let { it to p.getString(NAME, null).orEmpty() }
    }

    fun isGarden(type: String?) = Message.values().any { it.type == type }
}
