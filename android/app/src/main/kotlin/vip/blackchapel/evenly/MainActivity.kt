package vip.blackchapel.evenly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import vip.blackchapel.evenly.ui.EvenlyApp
import vip.blackchapel.evenly.ui.theme.EvenlyTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EvenlyTheme {
                EvenlyApp()
            }
        }
    }
}
