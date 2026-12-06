package cn.shiyi.reminder.ui

import cn.shiyi.reminder.data.OccurrenceEntity
import cn.shiyi.reminder.data.OccurrenceState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The original planned time stays stable when an instance is snoozed or confirmed later. */
internal fun OccurrenceEntity.plannedTimeLabel(pattern: String): String = Instant.ofEpochMilli(plannedAt)
    .atZone(ZoneId.of(zone)).format(DateTimeFormatter.ofPattern(pattern, Locale.CHINA))

internal fun OccurrenceEntity.statusLabel(): String = when (state) {
    OccurrenceState.ALERTING -> "${plannedTimeLabel("MM月dd日")} · 待确认"
    OccurrenceState.MISSED -> "${plannedTimeLabel("MM月dd日")} · 待处理"
    OccurrenceState.DONE -> "已完成"
    OccurrenceState.SKIPPED -> "已跳过"
    else -> if (actionAt != null) "已延后" else "待提醒"
}
