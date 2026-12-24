package kz.qarjyflow.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kz.qarjyflow.QarjyApp
import kz.qarjyflow.ui.add.AddTransactionViewModel
import kz.qarjyflow.ui.analytics.AnalyticsViewModel
import kz.qarjyflow.ui.components.labelRes
import kz.qarjyflow.ui.home.HomeViewModel
import kz.qarjyflow.ui.rates.RatesViewModel

/**
 * ViewModel-дерді жасайтын фабрика (қолмен DI).
 * ViewModel конструкторына репозиторийлерді AppContainer-ден береміз.
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val app = qarjyApp()
            val c = app.container
            HomeViewModel(
                c.transactionRepository,
                c.ratesRepository,
                c.settingsRepository,
                categoryLabel = { app.getString(it.labelRes()) }
            )
        }
        initializer {
            val c = qarjyApp().container
            AddTransactionViewModel(c.transactionRepository, c.settingsRepository)
        }
        initializer {
            val c = qarjyApp().container
            RatesViewModel(c.ratesRepository, c.settingsRepository)
        }
        initializer {
            val c = qarjyApp().container
            AnalyticsViewModel(c.transactionRepository, c.ratesRepository, c.settingsRepository)
        }
    }
}

private fun CreationExtras.qarjyApp(): QarjyApp = this[APPLICATION_KEY] as QarjyApp
