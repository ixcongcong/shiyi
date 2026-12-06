package cn.shiyi.reminder.ui

import cn.shiyi.reminder.data.OccurrenceEntity
import cn.shiyi.reminder.data.OccurrenceState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.Instant

class OccurrenceLabelsTest {
    private fun occurrence(planned: String = "2026-12-04T16:15:00Z") = OccurrenceEntity(
        occurrenceKey = "test:1:2026-12-06:0", reminderId = "test", revision = 1,
        anchorDate = "2026-12-06", slot = 0, title = "自建事项", note = "",
        plannedAt = Instant.parse(planned).toEpochMilli(),
        ringAt = Instant.parse("2026-12-07T01:00:00Z").toEpochMilli(),
        zone = "Asia/Shanghai", state = OccurrenceState.ALERTING,
    )

    @Test fun confirmationUsesPlannedMonthAndDayWithoutYear() {
        // Planned day can differ from both the anchor day and the snoozed day.
        assertEquals("12月05日 · 待确认", occurrence().statusLabel())
        assertEquals("00:15", occurrence().plannedTimeLabel("HH:mm"))
    }

    @Test fun accumulatedInstancesWithTheSameClockTimeHaveDistinctDates() {
        val first = occurrence()
        val second = occurrence("2026-12-05T16:15:00Z")
        assertEquals("12月06日 · 待确认", second.statusLabel())
        assertNotEquals(first.statusLabel(), second.statusLabel())
    }

    @Test fun missedItemsAlsoKeepTheirOriginalDate() {
        assertEquals("12月05日 · 待处理", occurrence().copy(state = OccurrenceState.MISSED).statusLabel())
    }

    @Test fun laterActionsDoNotChangeDateAttributionOrFinalLabels() {
        val item = occurrence().copy(actionAt = Instant.parse("2027-01-02T12:00:00Z").toEpochMilli())
        assertEquals("12月05日 · 待确认", item.statusLabel())
        assertEquals("已完成", item.copy(state = OccurrenceState.DONE).statusLabel())
        assertEquals("已跳过", item.copy(state = OccurrenceState.SKIPPED).statusLabel())
    }
}
