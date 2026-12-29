package ar.edu.um.prog2.yanez.turnos.screens.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

// Piezas de formulario que comparten el login y el registro
object Formulario {

    @Composable
    fun Campo(
        etiqueta: String,
        valor: String,
        alCambiar: (String) -> Unit,
        habilitado: Boolean,
        error: String? = null,
        teclado: KeyboardType = KeyboardType.Text,
        esContrasenia: Boolean = false
    ) {
        OutlinedTextField(
            value = valor,
            onValueChange = alCambiar,
            label = { Text(etiqueta) },
            enabled = habilitado,
            singleLine = true,
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (esContrasenia) KeyboardType.Password else teclado,
                imeAction = ImeAction.Next
            ),
            visualTransformation = if (esContrasenia) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth()
        )
    }

    @Composable
    fun Error(mensaje: String?) {
        mensaje?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
    }
}
