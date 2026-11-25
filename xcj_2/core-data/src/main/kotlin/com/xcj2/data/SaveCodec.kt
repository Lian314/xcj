package com.xcj2.data

import com.xcj2.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest

/**
 * SHA-256 verified JSON save codec with automatic rollback to backup payload on corruption.
 */
object SaveCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sha256Hex(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun encodeEnvelope(
        slotId: String,
        worldState: WorldState,
        chapterTitle: String,
        roomName: String,
        playTimeSeconds: Long,
        savedAtEpochMs: Long = System.currentTimeMillis()
    ): SaveGameEnvelope {
        val payload = SaveGamePayload(worldState = worldState, playTimeSeconds = playTimeSeconds)
        val payloadJson = json.encodeToString(payload)
        val checksum = sha256Hex(payloadJson)
        val leadLv = worldState.activePartyIds.firstOrNull()?.let { worldState.heroes[it]?.level } ?: 1
        val summary = SaveSlotSummary(
            slotId = slotId,
            chapterTitle = chapterTitle,
            roomName = roomName,
            leadHeroLevel = leadLv,
            xingXiuCount = worldState.xingXiuCount,
            activeHeroIds = worldState.activePartyIds,
            playTimeSeconds = playTimeSeconds,
            savedAtEpochMs = savedAtEpochMs
        )
        return SaveGameEnvelope(
            schemaVersion = 1,
            savedAtEpochMs = savedAtEpochMs,
            playTimeSeconds = playTimeSeconds,
            checksumSha256 = checksum,
            summary = summary,
            payloadJson = payloadJson
        )
    }

    fun serializeEnvelope(envelope: SaveGameEnvelope): String = json.encodeToString(envelope)

    fun decodePayloadVerified(envelopeJson: String): Result<Pair<SaveGameEnvelope, SaveGamePayload>> = runCatching {
        val env = json.decodeFromString<SaveGameEnvelope>(envelopeJson)
        val actualHash = sha256Hex(env.payloadJson)
        require(actualHash.equals(env.checksumSha256, ignoreCase = true)) {
            "Save checksum mismatch: expected=${env.checksumSha256}, actual=$actualHash"
        }
        val payload = json.decodeFromString<SaveGamePayload>(env.payloadJson)
        env to payload
    }

    /**
     * Attempts primary JSON; if corrupted or tampered, transparently rolls back to backup JSON.
     */
    fun decodeWithBackupFallback(
        primaryEnvelopeJson: String,
        backupEnvelopeJson: String?
    ): DecodeOutcome {
        val primary = decodePayloadVerified(primaryEnvelopeJson)
        if (primary.isSuccess) {
            val (env, payload) = primary.getOrThrow()
            return DecodeOutcome.Success(env, payload, usedBackup = false)
        }
        if (!backupEnvelopeJson.isNullOrBlank()) {
            val backup = decodePayloadVerified(backupEnvelopeJson)
            if (backup.isSuccess) {
                val (env, payload) = backup.getOrThrow()
                return DecodeOutcome.Success(env, payload, usedBackup = true)
            }
        }
        return DecodeOutcome.Corrupted(primary.exceptionOrNull()?.message ?: "Unknown save corruption")
    }

    sealed interface DecodeOutcome {
        data class Success(
            val envelope: SaveGameEnvelope,
            val payload: SaveGamePayload,
            val usedBackup: Boolean
        ) : DecodeOutcome

        data class Corrupted(val reason: String) : DecodeOutcome
    }
}
