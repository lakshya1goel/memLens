package dev.memlens.storage

import dev.memlens.core.MemorySession
import dev.memlens.core.MemorySnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileSessionStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun store() = FileSessionStore(tempFolder.root, Dispatchers.Unconfined)

    private fun session(id: String, label: String? = null) = MemorySession(
        id = id,
        label = label,
        startedAtMillis = 10,
        endedAtMillis = 20,
        snapshots = listOf(
            MemorySnapshot(10, 1, 2, 100, 3),
            MemorySnapshot(20, 4, 5, 100, 6)
        )
    )

    @Test
    fun `save then load returns an equal session`() = runTest {
        val store = store()
        val original = session("a", "run one")

        store.save(original)

        assertEquals(original, store.load("a"))
    }

    @Test
    fun `load returns null for an unknown id`() = runTest {
        assertNull(store().load("missing"))
    }

    @Test
    fun `list returns summaries newest first`() = runTest {
        val store = store()
        store.save(session("old").copy(startedAtMillis = 100))
        store.save(session("new").copy(startedAtMillis = 200))

        assertEquals(listOf("new", "old"), store.list().map { it.id })
    }

    @Test
    fun `delete removes a session`() = runTest {
        val store = store()
        store.save(session("a"))

        store.delete("a")

        assertNull(store.load("a"))
        assertTrue(store.list().isEmpty())
    }
}
