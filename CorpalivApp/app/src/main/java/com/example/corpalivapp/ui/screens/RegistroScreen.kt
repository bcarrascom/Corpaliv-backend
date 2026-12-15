package com.example.corpalivapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.ui.components.BarraSuperior
import com.example.corpalivapp.ui.components.BotonEnvio
import com.example.corpalivapp.ui.components.CampoContrasena
import com.example.corpalivapp.ui.components.CampoFormulario
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.validacion.CuentaValidador
import com.example.corpalivapp.viewmodel.CuentaViewModelFactory
import com.example.corpalivapp.viewmodel.RegistroViewModel

// Crear cuenta. Al terminar, la sesión queda iniciada y se vuelve al inicio como Colaborador.
@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    onRegistroExitoso: () -> Unit,
    sesionLocal: SesionLocal
) {
    val factory = remember(sesionLocal) {
        CuentaViewModelFactory(sesionLocal)
    }
    val registroViewModel: RegistroViewModel = viewModel(factory = factory)
    val estado by registroViewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado.registroExitoso) {
        if (estado.registroExitoso) {
            registroViewModel.registroAtendido()
            onRegistroExitoso()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(
                titulo = "Crear cuenta",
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
                Text(
                    text = "Con tu cuenta podrás enviar solicitudes de colaboración y revisar " +
                            "su estado.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                CampoFormulario(
                    valor = estado.nombre,
                    alCambiar = registroViewModel::cambiarNombre,
                    etiqueta = "Nombre completo",
                    icono = Icons.Filled.Person,
                    error = estado.errorNombre
                )

                CampoFormulario(
                    valor = estado.correo,
                    alCambiar = registroViewModel::cambiarCorreo,
                    etiqueta = "Correo electrónico",
                    icono = Icons.Filled.Email,
                    error = estado.errorCorreo,
                    tipoTeclado = KeyboardType.Email
                )

                CampoFormulario(
                    valor = estado.organizacion,
                    alCambiar = registroViewModel::cambiarOrganizacion,
                    etiqueta = "Organización (o \"Particular\")",
                    icono = Icons.Filled.Business,
                    error = estado.errorOrganizacion
                )

                CampoContrasena(
                    valor = estado.contrasena,
                    alCambiar = registroViewModel::cambiarContrasena,
                    etiqueta = "Contraseña (mín. ${CuentaValidador.LARGO_MINIMO_CONTRASENA}, letras y números)",
                    error = estado.errorContrasena
                )

                CampoContrasena(
                    valor = estado.repetirContrasena,
                    alCambiar = registroViewModel::cambiarRepetirContrasena,
                    etiqueta = "Repite la contraseña",
                    error = estado.errorRepetir
                )

                BotonEnvio(
                    texto = "Crear cuenta",
                    enviando = estado.enviando,
                    errorEnvio = estado.errorEnvio,
                    alPresionar = registroViewModel::registrar
                )
            }
        }
    }
}
