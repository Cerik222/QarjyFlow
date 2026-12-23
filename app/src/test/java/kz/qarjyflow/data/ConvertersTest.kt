package kz.qarjyflow.data

import kz.qarjyflow.data.local.Converters
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Room enum-ды өзі сақтай алмайды, сондықтан Converters оны String-ке айналдырады.
 * Бұл тест әр мәннің дерекқорға жазылып, қайта дұрыс оқылатынын тексереді.
 */
class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `every transaction type survives round trip`() {
        TransactionType.entries.forEach { type ->
            assertEquals(type, converters.toType(converters.fromType(type)))
        }
    }

    @Test
    fun `every category survives round trip`() {
        Category.entries.forEach { category ->
            assertEquals(category, converters.toCategory(converters.fromCategory(category)))
        }
    }

    @Test
    fun `category is stored by its name`() {
        assertEquals("FOOD", converters.fromCategory(Category.FOOD))
    }

    @Test
    fun `unknown category from old database falls back to OTHER_EXPENSE`() {
        // Мысалы, келешекте бір санат өшірілсе, қолданба құламауы керек
        assertEquals(Category.OTHER_EXPENSE, converters.toCategory("CRYPTO"))
    }
}
