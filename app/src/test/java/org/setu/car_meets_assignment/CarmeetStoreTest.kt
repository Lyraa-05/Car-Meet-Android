package org.setu.car_meets_assignment.models

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

class CarmeetStoreTest {

    private lateinit var store: CarmeetStore

    @Before
    fun setUp() {
        // Fresh, empty file for each test so tests don't share saved data
        val file = File.createTempFile("carmeets", ".json").apply {
            delete()
            deleteOnExit()
        }
        store = CarmeetStore(file)
    }

    @Test
    fun testCreateAndFindAll() {
        val meet1 = CarmeetModel(title = "Cars & Coffee", description = "Morning meet", x = 52.2593, y = -7.1101, date = "01/11/2024")
        val meet2 = CarmeetModel(title = "Night Meet", description = "Evening cruise", x = 51.8985, y = -8.4756, date = "02/11/2024")

        store.create(meet1)
        store.create(meet2)

        val meets = store.findAll()
        assertEquals(2, meets.size)
        assertEquals(1L, meets[0].id)
        assertEquals(2L, meets[1].id)
        assertEquals("Cars & Coffee", meets[0].title)
    }

    @Test
    fun testFindOneById() {
        val meet = CarmeetModel(title = "Track Day", description = "Circuit racing", x = 53.2567, y = -6.7464, date = "15/11/2024")
        store.create(meet)

        val found = store.findOnebyID(1L)
        assertNotNull(found)
        assertEquals("Track Day", found?.title)

        val notFound = store.findOnebyID(99L)
        assertNull(notFound)
    }

    @Test
    fun testUpdateCarmeet() {
        val meet = CarmeetModel(title = "Old Title", description = "Old Desc", x = 52.0, y = -7.0, date = "01/01/2024")
        store.create(meet)

        val updated = CarmeetModel(id = 1L, title = "New Title", description = "New Desc", x = 53.0, y = -8.0, date = "02/02/2024")
        val result = store.update(updated)

        assertTrue(result)
        val retrieved = store.findOnebyID(1L)
        assertEquals("New Title", retrieved?.title)
        assertEquals("New Desc", retrieved?.description)
        assertEquals(53.0, retrieved!!.x, 0.0)
        assertEquals(-8.0, retrieved.y, 0.0)
        assertEquals("02/02/2024", retrieved?.date)
    }

    @Test
    fun testDeleteCarmeet() {
        val meet = CarmeetModel(title = "Meet to Delete", description = "Desc", x = 52.5, y = -7.5, date = "01/01/2024")
        store.create(meet)

        assertEquals(1, store.findAll().size)

        val deleted = store.delete(1L)
        assertTrue(deleted)
        assertEquals(0, store.findAll().size)

        val deleteNonExistent = store.delete(99L)
        assertFalse(deleteNonExistent)
    }

    @Test
    fun testFindByLocation() {
        val meet1 = CarmeetModel(title = "Meet A", description = "Desc", x = 52.1588, y = -7.1463, date = "01/01/2024")
        val meet2 = CarmeetModel(title = "Meet B", description = "Desc", x = 53.3498, y = -6.2603, date = "02/01/2024")

        store.create(meet1)
        store.create(meet2)

        val found = store.findOnebyLocation(52.1588, -7.1463)
        assertNotNull(found)
        assertEquals("Meet A", found?.title)

        val notFound = store.findOnebyLocation(53.2707, -9.0568)
        assertNull(notFound)
    }

    @Test
    fun testSearch() {
        store.create(CarmeetModel(title = "Cars & Coffee", description = "Morning meet", x = 52.0, y = -7.0, date = "01/11/2024"))
        store.create(CarmeetModel(title = "Night Meet", description = "Evening cruise", x = 51.0, y = -8.0, date = "02/11/2024"))

        assertEquals(1, store.search("coffee").size)       // title, any case
        assertEquals(1, store.search("CRUISE").size)       // description
        assertEquals(1, store.search("02/11").size)        // date
        assertEquals(2, store.search("meet").size)         // matches both
        assertEquals(2, store.search("  ").size)           // blank returns all
        assertTrue(store.search("drift").isEmpty())        // no match
    }
}
