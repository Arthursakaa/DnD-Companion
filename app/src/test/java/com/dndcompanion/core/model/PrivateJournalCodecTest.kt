package com.dndcompanion.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivateJournalCodecTest {

    @Test
    fun legacyPlainTextDecodesIntoSingleGeneralEntry() {
        val doc = PrivateJournalCodec.decode("I'm lester", fallbackTimestampMs = 1000L)
        assertEquals(1, doc.entries.size)
        val entry = doc.entries.first()
        assertEquals("I'm lester", entry.title)
        assertEquals("I'm lester", entry.body)
        assertEquals(PrivateNoteCategory.GENERAL, entry.category)
        assertTrue(entry.history.isEmpty())
    }

    @Test
    fun editRecordsHistoryAndRestoreRollsBackSafely() {
        val doc0 = PrivateJournalDocument()
        val doc1 = PrivateJournalCodec.upsertEntry(
            document = doc0,
            existingId = null,
            title = "Tavern Clue",
            body = "The barkeep knows the hooded elf.",
            category = PrivateNoteCategory.CLUE,
            isPinned = false,
            nowMs = 1000L,
        )
        val entryId = doc1.entries.first().id

        val doc2 = PrivateJournalCodec.upsertEntry(
            document = doc1,
            existingId = entryId,
            title = "Tavern Clue (Updated)",
            body = "The barkeep IS the hooded elf.",
            category = PrivateNoteCategory.NPC,
            isPinned = true,
            nowMs = 2000L,
        )
        val edited = doc2.entries.first()
        assertEquals(1, edited.history.size)
        assertEquals("Tavern Clue", edited.history.first().title)
        assertEquals(PrivateNoteCategory.CLUE.name, edited.history.first().categoryKey)
        assertTrue(edited.isPinned)

        val encoded = PrivateJournalCodec.encode(doc2)
        val decoded = PrivateJournalCodec.decode(encoded)
        assertEquals(doc2, decoded)

        val restoredDoc = PrivateJournalCodec.restoreRevision(
            document = decoded,
            entryId = entryId,
            revision = decoded.entries.first().history.first(),
            nowMs = 3000L,
        )
        val restored = restoredDoc.entries.first()
        assertEquals("Tavern Clue", restored.title)
        assertEquals("The barkeep knows the hooded elf.", restored.body)
        assertEquals(PrivateNoteCategory.CLUE, restored.category)
        assertEquals(2, restored.history.size)
    }

    @Test
    fun togglePinAndDeleteWorkCorrectly() {
        val doc1 = PrivateJournalCodec.upsertEntry(
            document = PrivateJournalDocument(),
            existingId = null,
            title = "Goblin Weakness",
            body = "Weak to fire.",
            category = PrivateNoteCategory.COMBAT,
            isPinned = false,
            nowMs = 5000L,
        )
        val id = doc1.entries.first().id
        val pinned = PrivateJournalCodec.togglePin(doc1, id)
        assertTrue(pinned.entries.first().isPinned)

        val unpinned = PrivateJournalCodec.togglePin(pinned, id)
        assertFalse(unpinned.entries.first().isPinned)

        val deleted = PrivateJournalCodec.deleteEntry(unpinned, id)
        assertTrue(deleted.entries.isEmpty())
        assertEquals("", PrivateJournalCodec.encode(deleted))
    }
}
