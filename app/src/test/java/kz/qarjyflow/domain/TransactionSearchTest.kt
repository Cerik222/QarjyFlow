package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.fake.TestData.tx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionSearchTest {

    private val labels = mapOf(Category.FOOD to "Тамақ", Category.TRANSPORT to "Көлік")
    private val labelOf: (Category) -> String = { labels.getValue(it) }

    private val coffee = tx(1, 1_500.0, category = Category.FOOD).copy(note = "Кофе")
    private val taxi = tx(2, 2_000.0, category = Category.TRANSPORT).copy(note = "Такси")
    private val items = listOf(coffee, taxi)

    @Test
    fun `finds by note`() {
        assertEquals(listOf(coffee), items.search("коф", labelOf))
    }

    @Test
    fun `finds by category label`() {
        assertEquals(listOf(taxi), items.search("Көлік", labelOf))
    }

    @Test
    fun `ignores case and outer spaces`() {
        assertEquals(listOf(taxi), items.search("  ТАКСИ ", labelOf))
        assertEquals(listOf(taxi), items.search("көЛІК", labelOf))
    }

    @Test
    fun `blank query returns everything`() {
        assertEquals(items, items.search("", labelOf))
        assertEquals(items, items.search("   ", labelOf))
    }

    @Test
    fun `no match returns empty list`() {
        assertTrue(items.search("кітап", labelOf).isEmpty())
    }
}
