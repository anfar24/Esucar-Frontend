package cl.duoc.tutorvirtual

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import cl.duoc.tutorvirtual.ui.navigation.AppNavegacion
import cl.duoc.tutorvirtual.ui.theme.TutorVirtualESUCARTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TutorVirtualESUCARTheme(darkTheme = false) { TutorVirtualApp() } }
    }
}
/** La app parte en la navegación raíz: login → mis trabajos → trabajo. */
@Composable fun TutorVirtualApp() { AppNavegacion() }
