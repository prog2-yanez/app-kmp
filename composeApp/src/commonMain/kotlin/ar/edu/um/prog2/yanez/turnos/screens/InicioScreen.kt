package ar.edu.um.prog2.yanez.turnos.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen

// Primera pantalla de la app. Voyager dibuja cada pantalla con su Content()
class InicioScreen : Screen {

    @Composable
    override fun Content() {
        Column(
            modifier = Modifier.fillMaxSize().safeContentPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = TITULO, style = MaterialTheme.typography.headlineMedium)
            Text(text = SUBTITULO, style = MaterialTheme.typography.bodyLarge)
        }
    }

    companion object {
        const val TITULO = "Turnos"
        const val SUBTITULO = "Reservá un turno con un profesional"
    }
}
