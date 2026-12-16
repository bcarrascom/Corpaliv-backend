package com.example.corpalivapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Lo que ve el Visitante donde iría una acción que pide cuenta (por ejemplo, el formulario).
// Explica por qué no puede usarla y lo lleva a iniciar sesión.
@Composable
fun TarjetaIngresar(
    alIngresar: () -> Unit,
    texto: String = "Para enviar una solicitud de colaboración necesitas una cuenta. " +
            "Así podrás revisar su estado después."
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Inicia sesión para colaborar", style = MaterialTheme.typography.titleMedium)
            Text(text = texto, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = alIngresar, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Login, contentDescription = null)
                Text(text = "Ingresar o crear cuenta", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
