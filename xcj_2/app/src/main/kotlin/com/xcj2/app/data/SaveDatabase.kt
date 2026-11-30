package com.xcj2.app.data

import android.content.Context
import androidx.room.*
import com.xcj2.data.SaveCodec
import com.xcj2.model.MetaProfile
import com.xcj2.model.SaveSlotSummary
import com.xcj2.model.WorldState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey val slotId: String,
    val envelopeJson: String,
    val backupEnvelopeJson: String?,
    val savedAtEpochMs: Long
)

@Entity(tableName = "meta_profile")
data class MetaProfileEntity(
    @PrimaryKey val id: Int = 1,
    val profileJson: String
)

@Dao
interface SaveDao {
    @Query("SELECT * FROM save_slots ORDER BY savedAtEpochMs DESC")
    suspend fun getAllSlots(): List<SaveSlotEntity>

    @Query("SELECT * FROM save_slots WHERE slotId = :slotId LIMIT 1")
    suspend fun getSlot(slotId: String): SaveSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlot(entity: SaveSlotEntity)

    @Query("SELECT * FROM meta_profile WHERE id = 1 LIMIT 1")
    suspend fun getMetaProfile(): MetaProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMetaProfile(entity: MetaProfileEntity)
}

@Database(
    entities = [SaveSlotEntity::class, MetaProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class Xcj2Database : RoomDatabase() {
    abstract fun saveDao(): SaveDao

    companion object {
        @Volatile
        private var INSTANCE: Xcj2Database? = null

        fun getInstance(context: Context): Xcj2Database =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    Xcj2Database::class.java,
                    "xcj2_saves.db"
                ).build().also { INSTANCE = it }
            }
    }
}

data class LoadedSave(
    val worldState: WorldState,
    val usedBackup: Boolean,
    val playTimeSeconds: Long
)

class SaveRepository(private val dao: SaveDao) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    /**
     * Dual-copy atomic save: previous verified primary becomes backupEnvelopeJson before replacing primary.
     */
    suspend fun saveWorld(
        slotId: String,
        worldState: WorldState,
        chapterTitle: String,
        roomName: String,
        playTimeSeconds: Long
    ): SaveSlotSummary {
        val existing = dao.getSlot(slotId)
        val env = SaveCodec.encodeEnvelope(slotId, worldState, chapterTitle, roomName, playTimeSeconds)
        val serialized = SaveCodec.serializeEnvelope(env)
        dao.upsertSlot(
            SaveSlotEntity(
                slotId = slotId,
                envelopeJson = serialized,
                backupEnvelopeJson = existing?.envelopeJson ?: serialized,
                savedAtEpochMs = env.savedAtEpochMs
            )
        )
        return env.summary
    }

    suspend fun loadWorldWithSummary(slotId: String): LoadedSave? {
        val entity = dao.getSlot(slotId) ?: return null
        return when (val decoded = SaveCodec.decodeWithBackupFallback(entity.envelopeJson, entity.backupEnvelopeJson)) {
            is SaveCodec.DecodeOutcome.Success -> LoadedSave(
                worldState = decoded.payload.worldState,
                usedBackup = decoded.usedBackup,
                playTimeSeconds = decoded.envelope.summary.playTimeSeconds
            )
            is SaveCodec.DecodeOutcome.Corrupted -> null
        }
    }

    suspend fun loadWorld(slotId: String): Pair<WorldState, Boolean>? =
        loadWorldWithSummary(slotId)?.let { it.worldState to it.usedBackup }

    suspend fun listSlotSummaries(): Map<String, SaveSlotSummary> {
        val out = linkedMapOf<String, SaveSlotSummary>()
        for (entity in dao.getAllSlots()) {
            val decoded = SaveCodec.decodeWithBackupFallback(entity.envelopeJson, entity.backupEnvelopeJson)
            if (decoded is SaveCodec.DecodeOutcome.Success) {
                out[entity.slotId] = decoded.envelope.summary
            }
        }
        return out
    }

    suspend fun exportSlotJson(slotId: String): String? = dao.getSlot(slotId)?.envelopeJson

    suspend fun importSlotJson(slotId: String, rawEnvelopeJson: String): Boolean {
        val verified = SaveCodec.decodePayloadVerified(rawEnvelopeJson)
        if (verified.isFailure) return false
        val (env, _) = verified.getOrThrow()
        dao.upsertSlot(
            SaveSlotEntity(
                slotId = slotId,
                envelopeJson = rawEnvelopeJson,
                backupEnvelopeJson = rawEnvelopeJson,
                savedAtEpochMs = env.savedAtEpochMs
            )
        )
        return true
    }

    suspend fun loadMetaProfile(): MetaProfile {
        val raw = dao.getMetaProfile()?.profileJson ?: return MetaProfile()
        return runCatching { json.decodeFromString<MetaProfile>(raw) }.getOrDefault(MetaProfile())
    }

    suspend fun saveMetaProfile(profile: MetaProfile) {
        dao.upsertMetaProfile(MetaProfileEntity(1, json.encodeToString(profile)))
    }
}
