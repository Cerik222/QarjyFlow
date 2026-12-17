package kz.qarjyflow.data.repository

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kz.qarjyflow.domain.model.Currencies

/** Қарапайым баптау болғандықтан SharedPreferences жеткілікті. */
class PrefsSettingsRepository(context: Context) : SettingsRepository {

    // applicationContext: Activity-ге сілтеме сақтамаймыз, жад ағуы болмайды
    private val prefs = context.applicationContext
        .getSharedPreferences("qarjyflow_settings", Context.MODE_PRIVATE)

    private val _mainCurrency = MutableStateFlow(
        prefs.getString(KEY_MAIN_CURRENCY, null) ?: Currencies.DEFAULT
    )
    override val mainCurrency: StateFlow<String> = _mainCurrency.asStateFlow()

    override fun setMainCurrency(code: String) {
        prefs.edit().putString(KEY_MAIN_CURRENCY, code).apply()
        _mainCurrency.value = code
    }

    private companion object {
        const val KEY_MAIN_CURRENCY = "main_currency"
    }
}
