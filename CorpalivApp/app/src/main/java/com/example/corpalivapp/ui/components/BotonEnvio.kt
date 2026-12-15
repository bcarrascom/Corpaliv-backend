package com.example.corpalivapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// Botón principal de un formulario de cuenta, con el error del servidor encima.
// Mientras espera la respuesta cambia su texto y se desactiva, para no enviar dos veces.
@Composable
fun BotonEnvio(
    texto: String,
    enviando: Boolean,
    errorEnvio: String?,
    alPresionar: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = errorEnvio != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                text = errorEnvio ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        var textoVisible = texto
        if (enviando) {
            textoVisible = "Enviando..."
        }
        Button(
            onClick = alPresionar,
            enabled = !enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(textoVisible)
        }
    }
}
