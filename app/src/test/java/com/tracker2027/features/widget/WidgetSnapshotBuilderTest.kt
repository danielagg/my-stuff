package com.tracker2027.features.widget

import com.tracker2027.features.daily.domain.DailyTask
import com.tracker2027.features.milestones.domain.Milestone
import com.tracker2027.features.milestones.domain.MilestoneProgress
import com.tracker2027.features.monthly.domain.Deadline
import com.tracker2027.features.monthly.domain.MonthlyTask
import com.tracker2027.features.widget.domain.WidgetSnapshotBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class WidgetSnapshotBuilderTest {

    private val today = LocalDate.of(2027, 3, 15)
    private val feb = YearMonth.of(2027, 2)
    private val mar = YearMonth.of(2027, 3)
    private val apr = YearMonth.of(2027, 4)
    private val may = YearMonth.of(2027, 5)

    @Test
    fun overdueTasksBubbleFirstAndAreOrderedByMonthThenSortOrder() {
        val monthly = listOf(
            MonthlyTask(id = "cur", title = "Current", month = mar, deadline = Deadline.Vague, sortOrder = 0),
            MonthlyTask(id = "mar-late", title = "Mar Late", month = mar, deadline = Deadline.Exact(LocalDate.of(2027, 3, 10)), sortOrder = 2),
            MonthlyTask(id = "feb-b", title = "Feb B", month = feb, deadline = Deadline.Vague, sortOrder = 1),
            MonthlyTask(id = "feb-a", title = "Feb A", month = feb, deadline = Deadline.Exact(LocalDate.of(2027, 2, 20)), sortOrder = 0)
        )

        val snapshot = WidgetSnapshotBuilder.build(today, emptyList(), monthly, emptyList())

        assertEquals(listOf("feb-a", "feb-b", "mar-late", "cur"), snapshot.upcomingTasks.map { it.id })
        assertTrue(snapshot.upcomingTasks[0].isOverdue)
        assertEquals("20 Feb · Overdue", snapshot.upcomingTasks[0].subtitle)
        assertTrue(snapshot.upcomingTasks[1].isOverdue)
        assertEquals("Feb · Overdue", snapshot.upcomingTasks[1].subtitle)
        assertTrue(snapshot.upcomingTasks[2].isOverdue)
        assertEquals("10 Mar · Overdue", snapshot.upcomingTasks[2].subtitle)
        assertFalse(snapshot.upcomingTasks[3].isOverdue)
        assertEquals("Mar", snapshot.upcomingTasks[3].subtitle)
    }

    @Test
    fun currentMonthPreservesSortOrderAndFormatsDeadlines() {
        val monthly = listOf(
            MonthlyTask(id = "m2", title = "Second", month = mar, deadline = Deadline.Exact(LocalDate.of(2027, 3, 15)), sortOrder = 2),
            MonthlyTask(id = "m0", title = "First", month = mar, deadline = Deadline.Vague, sortOrder = 0),
            MonthlyTask(id = "m1", title = "Middle", month = mar, deadline = Deadline.Exact(LocalDate.of(2027, 3, 28)), sortOrder = 1)
        )

        val snapshot = WidgetSnapshotBuilder.build(today, emptyList(), monthly, emptyList())

        assertEquals(listOf("m0", "m1", "m2"), snapshot.upcomingTasks.map { it.id })
        assertEquals(listOf("Mar", "28 Mar", "15 Mar"), snapshot.upcomingTasks.map { it.subtitle })
        assertTrue(snapshot.upcomingTasks.none { it.isOverdue })
    }

    @Test
    fun peeksIntoFutureMonthsWhenCurrentMonthHasFewOrZeroTasks() {
        val monthly = listOf(
            MonthlyTask(id = "may-0", title = "May Task", month = may, sortOrder = 0),
            MonthlyTask(id = "apr-1", title = "Apr 1", month = apr, sortOrder = 1),
            MonthlyTask(id = "apr-0", title = "Apr 0", month = apr, deadline = Deadline.Exact(LocalDate.of(2027, 4, 5)), sortOrder = 0),
            MonthlyTask(id = "mar-0", title = "Mar 0", month = mar, sortOrder = 0)
        )

        val snapshot = WidgetSnapshotBuilder.build(today, emptyList(), monthly, emptyList(), maxUpcoming = 3)
        assertEquals(listOf("mar-0", "apr-0", "apr-1"), snapshot.upcomingTasks.map { it.id })
        assertEquals("5 Apr", snapshot.upcomingTasks[1].subtitle)

        val emptyCurrentMonth = WidgetSnapshotBuilder.build(
            today = today,
            dailyTasks = emptyList(),
            monthlyTasks = monthly.filterNot { it.month == mar },
            milestones = emptyList(),
            maxUpcoming = 3
        )
        assertEquals(listOf("apr-0", "apr-1", "may-0"), emptyCurrentMonth.upcomingTasks.map { it.id })
    }

    @Test
    fun skipsCompletedMonthlyTasks() {
        val monthly = listOf(
            MonthlyTask(id = "done-feb", title = "Done Feb", month = feb, isCompleted = true, sortOrder = 0),
            MonthlyTask(id = "done-mar", title = "Done Mar", month = mar, isCompleted = true, sortOrder = 0),
            MonthlyTask(id = "open-mar", title = "Open Mar", month = mar, isCompleted = false, sortOrder = 1)
        )

        val snapshot = WidgetSnapshotBuilder.build(today, emptyList(), monthly, emptyList())
        assertEquals(listOf("open-mar"), snapshot.upcomingTasks.map { it.id })
    }

    @Test
    fun dailyTasksReflectTodayCompletionAndRespectOrderAndCap() {
        val daily = listOf(
            DailyTask(id = "d2", title = "Read", sortOrder = 2, completedOnDate = today.minusDays(1)),
            DailyTask(id = "d0", title = "Stretch", sortOrder = 0, completedOnDate = today),
            DailyTask(id = "d1", title = "Walk", sortOrder = 1, completedOnDate = null)
        )

        val snapshot = WidgetSnapshotBuilder.build(today, daily, emptyList(), emptyList(), maxDaily = 2)

        assertEquals(listOf("d0", "d1"), snapshot.dailyTasks.map { it.id })
        assertTrue(snapshot.dailyTasks[0].isCompletedToday)
        assertFalse(snapshot.dailyTasks[1].isCompletedToday)

        val allDaily = WidgetSnapshotBuilder.build(today, daily, emptyList(), emptyList(), maxDaily = 8)
        assertFalse(allDaily.dailyTasks[2].isCompletedToday)
    }

    @Test
    fun milestonesRespectSortOrderMappingAndCap() {
        val milestones = listOf(
            Milestone(id = "ms2", title = "Books", progress = MilestoneProgress.Count(12, 24, "books"), sortOrder = 2),
            Milestone(id = "ms0", title = "Run", progress = MilestoneProgress.Percent(65), sortOrder = 0),
            Milestone(id = "ms1", title = "Save", progress = MilestoneProgress.Count(3, 10), sortOrder = 1)
        )

        val snapshot = WidgetSnapshotBuilder.build(today, emptyList(), emptyList(), milestones, maxMilestones = 2)

        assertEquals(listOf("ms0", "ms1"), snapshot.milestones.map { it.id })
        assertEquals("65%", snapshot.milestones[0].label)
        assertEquals(0.65f, snapshot.milestones[0].fraction, 0.0001f)
        assertEquals("3 / 10", snapshot.milestones[1].label)
        assertEquals(0.3f, snapshot.milestones[1].fraction, 0.0001f)
    }
}
