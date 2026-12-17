package kz.qarjyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kz.qarjyflow.ui.navigation.QarjyNavHost
import kz.qarjyflow.ui.theme.QarjyTheme

/** Жалғыз Activity. Барлық экран Compose-та, навигация QarjyNavHost-та. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QarjyTheme {
                QarjyNavHost()
            }
        }
    }
}
