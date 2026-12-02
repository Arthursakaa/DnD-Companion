package com.dndcompanion.core.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class PrivateNoteCategory(val label: String, val shortLabel: String) {
    GENERAL("General", "General"),
    CLUE("Clues & Secrets", "Clues"),
    NPC("NPCs", "NPCs"),
    QUEST("Quests & Goals", "Quests"),
    LOOT("Loot & Wishes", "Loot"),
    COMBAT("Combat Tactics", "Combat"),
    SESSION("Session Log", "Session"),
    ;

    companion object {
        fun fromKey(key: String?): PrivateNoteCategory =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: GENERAL
    }
}

@Serializable
data class PrivateNoteRevision(
    val savedAtMs: Long,
    val title: String,
    val body: String,
    val categoryKey: String = PrivateNoteCategory.GENERAL.name,
)

@Serializable
data class PrivateNoteEntry(
    val id: String,
    val title: String,
    val body: String,
    val categoryKey: String = PrivateNoteCategory.GENERAL.name,
    val isPinned: Boolean = false,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val history: List<PrivateNoteRevision> = emptyList(),
) {
    val category: PrivateNoteCategory
        get() = PrivateNoteCategory.fromKey(categoryKey)
}

@Serializable
data class PrivateJournalDocument(
    val version: Int = 1,
    val entries: List<PrivateNoteEntry> = emptyList(),
)

/**
 * Encodes and decodes structured multi-entry player private journals inside the
 * existing RLS-protected `campaign_character_private_notes.content` TEXT column.
 * Fully backward-compatible with legacy plain-text notes.
 */
object PrivateJournalCodec {
    private const val PREFIX = "__DND_JOURNAL_V1__:"
    private const val MAX_REVISIONS_PER_NOTE = 10

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun decode(raw: String, fallbackTimestampMs: Long = System.currentTimeMillis()): PrivateJournalDocument {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return PrivateJournalDocument()
        if (trimmed.startsWith(PREFIX)) {
            val payload = trimmed.removePrefix(PREFIX)
            val parsed = runCatching { json.decodeFromString<PrivateJournalDocument>(payload) }.getOrNull()
            if (parsed != null) return parsed
        }
        // Backward compatibility: wrap legacy plain-text note as a single General entry
        return PrivateJournalDocument(
            version = 1,
            entries = listOf(
                PrivateNoteEntry(
                    id = "legacy-note-1",
                    title = deriveTitleFromBody(trimmed),
                    body = trimmed,
                    categoryKey = PrivateNoteCategory.GENERAL.name,
                    isPinned = false,
                    createdAtMs = fallbackTimestampMs,
                    updatedAtMs = fallbackTimestampMs,
                ),
            ),
        )
    }

    fun encode(document: PrivateJournalDocument): String {
        if (document.entries.isEmpty()) return ""
        return PREFIX + json.encodeToString(document)
    }

    fun upsertEntry(
        document: PrivateJournalDocument,
        existingId: String?,
        title: String,
        body: String,
        category: PrivateNoteCategory,
        isPinned: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): PrivateJournalDocument {
        val cleanBody = body.trim()
        val cleanTitle = title.trim().ifBlank { deriveTitleFromBody(cleanBody) }
        val existing = existingId?.let { id -> document.entries.firstOrNull { it.id == id } }

        val updatedEntry = if (existing == null) {
            PrivateNoteEntry(
                id = "note-$nowMs-${(1000..9999).random()}",
                title = cleanTitle,
                body = cleanBody,
                categoryKey = category.name,
                isPinned = isPinned,
                createdAtMs = nowMs,
                updatedAtMs = nowMs,
            )
        } else {
            val contentChanged = existing.title != cleanTitle ||
                existing.body != cleanBody ||
                existing.categoryKey != category.name
            val nextHistory = if (contentChanged) {
                (listOf(
                    PrivateNoteRevision(
                        savedAtMs = existing.updatedAtMs,
                        title = existing.title,
                        body = existing.body,
                        categoryKey = existing.categoryKey,
                    ),
                ) + existing.history).take(MAX_REVISIONS_PER_NOTE)
            } else {
                existing.history
            }
            existing.copy(
                title = cleanTitle,
                body = cleanBody,
                categoryKey = category.name,
                isPinned = isPinned,
                updatedAtMs = if (contentChanged) nowMs else existing.updatedAtMs,
                history = nextHistory,
            )
        }

        val others = document.entries.filterNot { it.id == updatedEntry.id }
        return document.copy(entries = listOf(updatedEntry) + others)
    }

    fun restoreRevision(
        document: PrivateJournalDocument,
        entryId: String,
        revision: PrivateNoteRevision,
        nowMs: Long = System.currentTimeMillis(),
    ): PrivateJournalDocument {
        val existing = document.entries.firstOrNull { it.id == entryId } ?: return document
        return upsertEntry(
            document = document,
            existingId = existing.id,
            title = revision.title,
            body = revision.body,
            category = PrivateNoteCategory.fromKey(revision.categoryKey),
            isPinned = existing.isPinned,
            nowMs = nowMs,
        )
    }

    fun togglePin(document: PrivateJournalDocument, entryId: String): PrivateJournalDocument {
        return document.copy(
            entries = document.entries.map { entry ->
                if (entry.id == entryId) entry.copy(isPinned = !entry.isPinned) else entry
            },
        )
    }

    fun deleteEntry(document: PrivateJournalDocument, entryId: String): PrivateJournalDocument {
        return document.copy(entries = document.entries.filterNot { it.id == entryId })
    }

    private fun deriveTitleFromBody(body: String): String {
        val firstLine = body.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
        return when {
            firstLine.isBlank() -> "Untitled Note"
            firstLine.length <= 36 -> firstLine
            else -> firstLine.take(33).trimEnd() + "..."
        }
    }
}
