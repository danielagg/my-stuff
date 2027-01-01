package com.tracker2027.features.milestones

import com.tracker2027.core.storage.JsonFileStore
import com.tracker2027.core.storage.WidgetRefreshNotifier
import com.tracker2027.features.milestones.data.JsonMilestoneRepository
import com.tracker2027.features.milestones.data.MilestoneStoreDto
import com.tracker2027.features.milestones.domain.MilestoneProgress
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class MilestoneRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createRepo(
        file: File = File(tempFolder.root, "milestones.json"),
        onRefresh: () -> Unit = {}
    ): JsonMilestoneRepository {
        val store = JsonFileStore(
            file = file,
            serializer = MilestoneStoreDto.serializer(),
            defaultValue = { MilestoneStoreDto() }
        )
        return JsonMilestoneRepository(store, WidgetRefreshNotifier { onRefresh() })
    }

    @Test
    fun `count and percent fraction and display labels`() {
        val countWithUnit = MilestoneProgress.Count(current = 6, target = 12, unit = "books")
        assertEquals(0.5f, countWithUnit.fraction, 0.0001f)
        assertEquals("6 / 12 books", countWithUnit.displayLabel)

        val countNoUnit = MilestoneProgress.Count(current = 15, target = 10, unit = " ")
        assertEquals(1f, countNoUnit.fraction, 0.0001f)
        assertEquals("15 / 10", countNoUnit.displayLabel)

        val countZeroTarget = MilestoneProgress.Count(current = 3, target = 0)
        assertEquals(0f, countZeroTarget.fraction, 0.0001f)

        val percentNormal = MilestoneProgress.Percent(45)
        assertEquals(0.45f, percentNormal.fraction, 0.0001f)
        assertEquals("45%", percentNormal.displayLabel)

        assertEquals(0f, MilestoneProgress.Percent(-10).fraction, 0.0001f)
        assertEquals("0%", MilestoneProgress.Percent(-10).displayLabel)
        assertEquals(1f, MilestoneProgress.Percent(150).fraction, 0.0001f)
        assertEquals("100%", MilestoneProgress.Percent(150).displayLabel)
    }

    @Test
    fun `stepProgress updates count and percent with clamping`() = runTest {
        val repo = createRepo()
        val books = repo.addMilestone("Read", "By Dec", MilestoneProgress.Count(1, 20, "books"))
        val spanish = repo.addMilestone("Spanish", "", MilestoneProgress.Percent(95))

        repo.stepProgress(books.id, -5)
        assertEquals(MilestoneProgress.Count(0, 20, "books"), repo.getMilestones().first { it.id == books.id }.progress)

        repo.stepProgress(books.id, 3)
        assertEquals(MilestoneProgress.Count(3, 20, "books"), repo.getMilestones().first { it.id == books.id }.progress)

        repo.stepProgress(spanish.id, 2)
        assertEquals(MilestoneProgress.Percent(100), repo.getMilestones().first { it.id == spanish.id }.progress)

        repo.stepProgress(spanish.id, -25)
        assertEquals(MilestoneProgress.Percent(0), repo.getMilestones().first { it.id == spanish.id }.progress)
    }

    @Test
    fun `update delete and reorder persist and notify widget refresh`() = runTest {
        var refreshes = 0
        val repo = createRepo(onRefresh = { refreshes++ })

        val a = repo.addMilestone("Alpha", "Q1", MilestoneProgress.Count(0, 5))
        val b = repo.addMilestone("Beta", "Q2", MilestoneProgress.Percent(20))
        val c = repo.addMilestone("Gamma", "Q3", MilestoneProgress.Count(2, 10, "km"))

        repo.updateMilestone(b.copy(title = "Beta Updated", targetLabel = "Summer", progress = MilestoneProgress.Percent(50)))
        val updatedB = repo.getMilestones().first { it.id == b.id }
        assertEquals("Beta Updated", updatedB.title)
        assertEquals("Summer", updatedB.targetLabel)
        assertEquals(MilestoneProgress.Percent(50), updatedB.progress)

        repo.reorder(listOf(c.id, a.id, b.id))
        assertEquals(listOf(c.id, a.id, b.id), repo.observeMilestones().first().map { it.id })
        assertEquals(listOf(0, 1, 2), repo.getMilestones().map { it.sortOrder })

        repo.deleteMilestone(a.id)
        assertEquals(listOf(c.id, b.id), repo.getMilestones().map { it.id })
        assertEquals(listOf(0, 1), repo.getMilestones().map { it.sortOrder })
        assertEquals(6, refreshes)
    }

    @Test
    fun `json persistence round trip across repository instances`() = runTest {
        val file = File(tempFolder.root, "roundtrip.json")
        val firstRepo = createRepo(file)

        val m1 = firstRepo.addMilestone("Run", "Fall marathon", MilestoneProgress.Count(42, 500, "km"))
        val m2 = firstRepo.addMilestone("Launch app", "By summer", MilestoneProgress.Percent(65))
        firstRepo.reorder(listOf(m2.id, m1.id))

        val reloadedRepo = createRepo(file)
        val loaded = reloadedRepo.observeMilestones().first()

        assertEquals(2, loaded.size)
        assertEquals(m2.id, loaded[0].id)
        assertEquals("Launch app", loaded[0].title)
        assertEquals("By summer", loaded[0].targetLabel)
        assertEquals(MilestoneProgress.Percent(65), loaded[0].progress)
        assertEquals(0, loaded[0].sortOrder)

        assertEquals(m1.id, loaded[1].id)
        assertEquals("Run", loaded[1].title)
        assertEquals("Fall marathon", loaded[1].targetLabel)
        assertEquals(MilestoneProgress.Count(42, 500, "km"), loaded[1].progress)
        assertEquals(1, loaded[1].sortOrder)
    }
}
