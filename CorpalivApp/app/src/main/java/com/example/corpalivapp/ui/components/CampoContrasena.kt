package com.example.corpalivapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

// Campo de contraseña: muestra puntos en vez de letras, con un botón "ojo" para verla.
// Igual que CampoFormulario, no valida nada: muestra el error que le entrega el ViewModel.
@Composable
fun CampoContrasena(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    error: String?,
    modifier: Modifier = Modifier
) {
    val hayError = error != null
    // Si la contraseña se ve o no. Es un detalle visual: vive en la pantalla, no en el ViewModel.
    var visible by rememberSaveable { mutableStateOf(false) }

    var transformacion: VisualTransformation = PasswordVisualTransformation()
    var iconoOjo = Icons.Filled.Visibility
    var descripcionOjo = "Mostrar contraseña"
    if (visible) {
        transformacion = VisualTransformation.None
        iconoOjo = Icons.Filled.VisibilityOff
        descripcionOjo = "Ocultar contraseña"
    }

    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        leadingIcon = {
            Icon(imageVector = Icons.Filled.Lock, contentDescription = null)
        },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(imageVector = iconoOjo, contentDescription = descripcionOjo)
            }
        },
        isError = hayError,
        supportingText = {
            AnimatedVisibility(
                visible = hayError,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(text = error ?: "")
            }
        },
        visualTransformation = transformacion,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next
        ),
        modifier = modifier.fillMaxWidth()
    )
}
