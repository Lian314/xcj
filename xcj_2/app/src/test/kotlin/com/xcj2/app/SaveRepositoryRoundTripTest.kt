package com.xcj2.app

import com.xcj2.app.data.MetaProfileEntity
import com.xcj2.app.data.SaveDao
import com.xcj2.app.data.SaveRepository
import com.xcj2.app.data.SaveSlotEntity
import com.xcj2.model.WorldState
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SaveRepositoryRoundTripTest {

    private class FakeSaveDao : SaveDao {
        private val slots = linkedMapOf<String, SaveSlotEntity>()
        private var meta: MetaProfileEntity? = null

        override suspend fun getAllSlots(): List<SaveSlotEntity> =
            slots.values.sortedByDescending { it.savedAtEpochMs }

        override suspend fun getSlot(slotId: String): SaveSlotEntity? = slots[slotId]

        override suspend fun upsertSlot(entity: SaveSlotEntity) {
            slots[entity.slotId] = entity
        }

        override suspend fun getMetaProfile(): MetaProfileEntity? = meta

        override suspend fun upsertMetaProfile(entity: MetaProfileEntity) {
            meta = entity
        }
    }

    @Test
    fun `SaveRepository JSON export and import round-trip preserves full WorldState and rejects tampered or malformed JSON`() = runBlocking {
        val repo = SaveRepository(FakeSaveDao())
        val original = WorldState(
            currentRoomId = "S08:R04",
            playerX = 11,
            playerY = 9,
            currentChapter = "M08",
            gold = 12345L,
            starStone = 42,
            workshopLevel = 5,
            completedQuests = setOf("M00", "M01", "SQ13"),
            flags = mapOf("m01_done" to true, "lingshuanghua_alive" to true)
        )

        repo.saveWorld("SLOT_1", original, "M08 跨界信号满格", "跨界星门祭坛滩", 3600L)

        // Export from SLOT_1
        val exported = repo.exportSlotJson("SLOT_1")
        assertNotNull(exported, "Exported JSON must not be null for populated slot")
        assertNull(repo.exportSlotJson("SLOT_9"), "Exporting an empty slot must return null")

        // Import into SLOT_2
        val importOk = repo.importSlotJson("SLOT_2", exported!!)
        assertTrue(importOk, "Importing valid SHA-256 JSON must succeed")

        val loadedWithSummary = repo.loadWorldWithSummary("SLOT_2")
        assertNotNull(loadedWithSummary)
        assertEquals(original, loadedWithSummary!!.worldState)
        assertEquals(3600L, loadedWithSummary.playTimeSeconds, "Loaded save must preserve accumulated playTimeSeconds")
        assertFalse(loadedWithSummary.usedBackup, "Freshly imported intact slot should not need backup fallback")

        val loaded = repo.loadWorld("SLOT_2")
        assertNotNull(loaded)
        assertEquals(original, loaded!!.first)
        assertFalse(loaded.second, "Freshly imported intact slot should not need backup fallback")

        // Tampered JSON must be rejected by SHA-256 check
        val tampered = exported.replace("12345", "99999")
        assertFalse(repo.importSlotJson("SLOT_3", tampered), "Tampered JSON must fail SHA-256 verification")
        assertNull(repo.loadWorld("SLOT_3"))

        // Malformed / empty JSON must be rejected cleanly
        assertFalse(repo.importSlotJson("SLOT_4", "{not-valid-json"))
        assertFalse(repo.importSlotJson("SLOT_4", ""))
    }
}
