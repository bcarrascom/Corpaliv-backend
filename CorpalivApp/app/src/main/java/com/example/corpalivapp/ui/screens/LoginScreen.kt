package com.example.corpalivapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.ui.components.BarraSuperior
import com.example.corpalivapp.ui.components.BotonEnvio
import com.example.corpalivapp.ui.components.CampoContrasena
import com.example.corpalivapp.ui.components.CampoFormulario
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.ui.components.LogoCorpaliv
import com.example.corpalivapp.viewmodel.CuentaViewModelFactory
import com.example.corpalivapp.viewmodel.LoginViewModel

// Inicio de sesión con correo y contraseña. Desde aquí se va al registro o a recuperar la contraseña.
@Composable
fun LoginScreen(
    onVolver: () -> Unit,
    onIngresoExitoso: () -> Unit,
    onRegistrarse: () -> Unit,
    onRecuperarContrasena: () -> Unit,
    sesionLocal: SesionLocal
) {
    val factory = remember(sesionLocal) {
        CuentaViewModelFactory(sesionLocal)
    }
    val loginViewModel: LoginViewModel = viewModel(factory = factory)
    val estado by loginViewModel.estado.collectAsStateWithLifecycle()

    // Cuando el servidor acepta la contraseña, se vuelve al inicio ya con la sesión iniciada.
    LaunchedEffect(estado.ingresoExitoso) {
        if (estado.ingresoExitoso) {
            loginViewModel.ingresoAtendido()
            onIngresoExitoso()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(
                titulo = "Iniciar sesión",
                alVolver = onVolver,
                descripcionVolver = "Volver al inicio"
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
                LogoCorpaliv(
                    tamano = 96.dp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Text(
                    text = "Ingresa para enviar y seguir tus solicitudes de colaboración.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                CampoFormulario(
                    valor = estado.correo,
                    alCambiar = loginViewModel::cambiarCorreo,
                    etiqueta = "Correo electrónico",
                    icono = Icons.Filled.Email,
                    error = estado.errorCorreo,
                    tipoTeclado = KeyboardType.Email
                )

                CampoContrasena(
                    valor = estado.contrasena,
                    alCambiar = loginViewModel::cambiarContrasena,
                    etiqueta = "Contraseña",
                    error = estado.errorContrasena
                )

                BotonEnvio(
                    texto = "Ingresar",
                    enviando = estado.enviando,
                    errorEnvio = estado.errorEnvio,
                    alPresionar = loginViewModel::iniciarSesion
                )

                TextButton(
                    onClick = onRecuperarContrasena,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("¿Olvidaste tu contraseña?")
                }

                TextButton(
                    onClick = onRegistrarse,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("¿No tienes cuenta? Regístrate")
                }
            }
        }
    }
}
