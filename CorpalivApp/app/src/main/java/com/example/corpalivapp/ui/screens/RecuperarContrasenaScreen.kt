package com.example.corpalivapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.notificaciones.NotificacionCuenta
import com.example.corpalivapp.ui.components.BarraSuperior
import com.example.corpalivapp.ui.components.BotonEnvio
import com.example.corpalivapp.ui.components.CampoContrasena
import com.example.corpalivapp.ui.components.CampoFormulario
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.viewmodel.CuentaViewModelFactory
import com.example.corpalivapp.viewmodel.RecuperacionEstado
import com.example.corpalivapp.viewmodel.RecuperacionViewModel

// Recuperar la contraseña en dos pasos: pedir el código y luego escribirlo con la contraseña nueva.
@Composable
fun RecuperarContrasenaScreen(
    onVolver: () -> Unit,
    onRecuperada: () -> Unit,
    sesionLocal: SesionLocal
) {
    val factory = remember(sesionLocal) {
        CuentaViewModelFactory(sesionLocal)
    }
    val recuperacionViewModel: RecuperacionViewModel = viewModel(factory = factory)
    val estado by recuperacionViewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // true si el código llegó por notificación; false si hay que mostrarlo en pantalla.
    var codigoNotificado by remember { mutableStateOf(true) }

    // Cuando llega un código nuevo, se intenta mostrar como notificación (simula el correo).
    LaunchedEffect(estado.codigoRecibido) {
        val codigo = estado.codigoRecibido
        if (codigo != null) {
            codigoNotificado = NotificacionCuenta.mostrarCodigoRecuperacion(
                context,
                codigo,
                estado.minutosVigencia
            )
        }
    }

    LaunchedEffect(estado.recuperada) {
        if (estado.recuperada) {
            recuperacionViewModel.recuperacionAtendida()
            onRecuperada()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(
                titulo = "Recuperar contraseña",
                alVolver = onVolver,
                descripcionVolver = "Volver a iniciar sesión"
            )
        }
    ) { paddingValues ->
        FondoCorpaliv {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cambia entre el paso 1 y el paso 2 con una transición suave.
                AnimatedContent(
                    targetState = estado.codigoRecibido != null,
                    label = "pasoRecuperacion"
                ) { enPaso2 ->
                    if (enPaso2) {
                        PasoNuevaContrasena(
                            estado = estado,
                            codigoNotificado = codigoNotificado,
                            viewModel = recuperacionViewModel
                        )
                    } else {
                        PasoPedirCodigo(estado = estado, viewModel = recuperacionViewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun PasoPedirCodigo(estado: RecuperacionEstado, viewModel: RecuperacionViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Escribe el correo de tu cuenta y te enviaremos un código de 6 números.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        CampoFormulario(
            valor = estado.correo,
            alCambiar = viewModel::cambiarCorreo,
            etiqueta = "Correo electrónico",
            icono = Icons.Filled.Email,
            error = estado.errorCorreo,
            tipoTeclado = KeyboardType.Email
        )
        BotonEnvio(
            texto = "Enviar código",
            enviando = estado.enviando,
            errorEnvio = estado.errorEnvio,
            alPresionar = viewModel::solicitarCodigo
        )
    }
}

@Composable
private fun PasoNuevaContrasena(
    estado: RecuperacionEstado,
    codigoNotificado: Boolean,
    viewModel: RecuperacionViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AvisoCodigo(estado = estado, codigoNotificado = codigoNotificado)

        CampoFormulario(
            valor = estado.codigo,
            alCambiar = viewModel::cambiarCodigo,
            etiqueta = "Código de 6 números",
            icono = Icons.Filled.Pin,
            error = estado.errorCodigo,
            tipoTeclado = KeyboardType.Number
        )
        CampoContrasena(
            valor = estado.contrasena,
            alCambiar = viewModel::cambiarContrasena,
            etiqueta = "Contraseña nueva",
            error = estado.errorContrasena
        )
        CampoContrasena(
            valor = estado.repetirContrasena,
            alCambiar = viewModel::cambiarRepetirContrasena,
            etiqueta = "Repite la contraseña nueva",
            error = estado.errorRepetir
        )
        BotonEnvio(
            texto = "Cambiar contraseña",
            enviando = estado.enviando,
            errorEnvio = estado.errorEnvio,
            alPresionar = viewModel::confirmar
        )
        TextButton(
            onClick = viewModel::volverAPedirCodigo,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pedir otro código")
        }
    }
}

// Dónde está el código: en la notificación, o aquí mismo si no hay permiso de notificaciones.
@Composable
private fun AvisoCodigo(estado: RecuperacionEstado, codigoNotificado: Boolean) {
    var texto = "Te enviamos el código en una notificación. Vence en ${estado.minutosVigencia} minutos."
    if (!codigoNotificado) {
        texto = "No hay permiso de notificaciones, así que aquí va tu código: " +
                "${estado.codigoRecibido}. Vence en ${estado.minutosVigencia} minutos."
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}
