package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import java.util.Calendar

/**
 * Алғаш іске қосқанда көрсетілетін мысал деректер: соңғы 3 айдың кірісі мен шығысы.
 * Пайдаланушы бос экранды емес, жұмыс істеп тұрған қолданбаны көреді.
 * Басты экрандағы мәзірден бәрін бір батырмамен өшіруге болады.
 */
object DemoData {

    private data class Template(
        val dayOfMonth: Int,
        val amount: Double,
        val currency: String,
        val type: TransactionType,
        val category: Category,
        val note: String
    )

    private val monthTemplate = listOf(
        Template(1, 350_000.0, "KZT", TransactionType.INCOME, Category.SALARY, "Жалақы"),
        Template(2, 120_000.0, "KZT", TransactionType.EXPENSE, Category.HOUSING, "Пәтер жалы"),
        Template(3, 8_500.0, "KZT", TransactionType.EXPENSE, Category.FOOD, "Magnum"),
        Template(5, 4_200.0, "KZT", TransactionType.EXPENSE, Category.TRANSPORT, "Onay карта"),
        Template(7, 12.99, "USD", TransactionType.EXPENSE, Category.ENTERTAINMENT, "Spotify + кино"),
        Template(9, 15_600.0, "KZT", TransactionType.EXPENSE, Category.FOOD, "Апталық азық-түлік"),
        Template(10, 45_000.0, "KZT", TransactionType.INCOME, Category.SCHOLARSHIP, "Стипендия"),
        Template(12, 22_000.0, "KZT", TransactionType.EXPENSE, Category.SHOPPING, "Киім"),
        Template(14, 3_500.0, "KZT", TransactionType.EXPENSE, Category.TRANSPORT, "Такси"),
        Template(15, 50.0, "EUR", TransactionType.EXPENSE, Category.EDUCATION, "Онлайн курс"),
        Template(17, 9_800.0, "KZT", TransactionType.EXPENSE, Category.HEALTH, "Дәріхана"),
        Template(19, 14_300.0, "KZT", TransactionType.EXPENSE, Category.FOOD, "Азық-түлік"),
        Template(21, 30_000.0, "KZT", TransactionType.INCOME, Category.GIFT, "Туған күнге сыйлық"),
        Template(23, 6_000.0, "KZT", TransactionType.EXPENSE, Category.ENTERTAINMENT, "Достармен кафе"),
        Template(25, 100.0, "USD", TransactionType.INCOME, Category.OTHER_INCOME, "Фриланс"),
        Template(27, 5_400.0, "KZT", TransactionType.EXPENSE, Category.OTHER_EXPENSE, "Байланыс, интернет")
    )

    /** Ағымдағы ай және алдыңғы 2 ай. Болашақ күндер (бүгіннен кейінгі) қосылмайды. */
    fun generate(now: Long = System.currentTimeMillis()): List<Transaction> {
        val result = mutableListOf<Transaction>()
        for (monthsBack in 2 downTo 0) {
            monthTemplate.forEachIndexed { index, t ->
                val date = Calendar.getInstance().apply {
                    timeInMillis = now
                    add(Calendar.MONTH, -monthsBack)
                    set(Calendar.DAY_OF_MONTH, minOf(t.dayOfMonth, getActualMaximum(Calendar.DAY_OF_MONTH)))
                    set(Calendar.HOUR_OF_DAY, 10 + index % 9)
                    set(Calendar.MINUTE, (index * 7) % 60)
                }.timeInMillis
                if (date <= now) {
                    // Айдан айға сәл өзгеріс: график бірдей болмауы үшін
                    val factor = 1.0 + 0.08 * (monthsBack - 1) * (if (index % 2 == 0) 1 else -1)
                    val amount = if (t.category == Category.SALARY) t.amount else t.amount * factor
                    result += Transaction(
                        amount = kotlin.math.round(amount * 100) / 100,
                        currency = t.currency,
                        type = t.type,
                        category = t.category,
                        note = t.note,
                        dateMillis = date
                    )
                }
            }
        }
        return result
    }

    /**
     * Интернетсіз алғашқы іске қосуға арналған шамамен алынған бағамдар (1 USD = ...).
     * updatedAt = 0, сондықтан экран оларды «ескірген» деп көрсетеді,
     * ал интернет пайда болғанда нақты бағам бұларды ауыстырады.
     */
    val fallbackRatesPerUsd: Map<String, Double> = mapOf(
        "USD" to 1.0,
        "KZT" to 520.0,
        "EUR" to 0.92,
        "RUB" to 92.0,
        "CNY" to 7.2,
        "GBP" to 0.79,
        "TRY" to 34.0,
        "KGS" to 87.0,
        "UZS" to 12_700.0,
        "AED" to 3.67
    )
}
