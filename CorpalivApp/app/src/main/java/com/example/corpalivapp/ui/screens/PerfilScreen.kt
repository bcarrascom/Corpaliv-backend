package com.example.corpalivapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.roles.Rol
import com.example.corpalivapp.ui.components.BarraSuperior
import com.example.corpalivapp.ui.components.BotonEnvio
import com.example.corpalivapp.ui.components.CampoContrasena
import com.example.corpalivapp.ui.components.CampoFormulario
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.viewmodel.CuentaViewModelFactory
import com.example.corpalivapp.viewmodel.PerfilEstado
import com.example.corpalivapp.viewmodel.PerfilViewModel

// "Mi perfil": datos de la cuenta, cambio de contraseña y cerrar sesión.
@Composable
fun PerfilScreen(
    usuario: Usuario,
    onVolver: () -> Unit,
    onSesionCerrada: () -> Unit,
    sesionLocal: SesionLocal
) {
    val factory = remember(sesionLocal) {
        CuentaViewModelFactory(sesionLocal)
    }
    val perfilViewModel: PerfilViewModel = viewModel(factory = factory)
    val estado by perfilViewModel.estado.collectAsStateWithLifecycle()
    val estadoSnackbar = remember { SnackbarHostState() }

    // Al abrir la pantalla (o si cambia la cuenta), los campos parten con los datos de la sesión.
    LaunchedEffect(usuario.id) {
        perfilViewModel.iniciar(usuario)
    }

    // Avisos del ViewModel ("Perfil actualizado", errores del servidor) en un Snackbar.
    LaunchedEffect(estado.mensaje) {
        val mensaje = estado.mensaje
        if (mensaje != null) {
            estadoSnackbar.showSnackbar(mensaje)
            perfilViewModel.mensajeMostrado()
        }
    }

    LaunchedEffect(estado.sesionCerrada) {
        if (estado.sesionCerrada) {
            onSesionCerrada()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(
                titulo = "Mi perfil",
                alVolver = onVolver,
                descripcionVolver = "Volver al inicio"
            )
        },
        snackbarHost = { SnackbarHost(hostState = estadoSnackbar) }
    ) { paddingValues ->
        FondoCorpaliv {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SeccionFotoPerfil(idUsuario = usuario.id, estadoSnackbar = estadoSnackbar)
                ResumenCuenta(usuario = usuario)
                FormularioDatos(estado = estado, viewModel = perfilViewModel)
                FormularioContrasena(estado = estado, viewModel = perfilViewModel)

                OutlinedButton(
                    onClick = perfilViewModel::cerrarSesion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Text(text = "Cerrar sesión", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

// Datos que no se editan aquí: correo (identifica la cuenta) y rol (lo cambia un administrador).
@Composable
private fun ResumenCuenta(usuario: Usuario) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = usuario.correo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Rol: ${Rol.deUsuario(usuario).nombreVisible}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun FormularioDatos(estado: PerfilEstado, viewModel: PerfilViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Mis datos", style = MaterialTheme.typography.titleMedium)
            CampoFormulario(
                valor = estado.nombre,
                alCambiar = viewModel::cambiarNombre,
                etiqueta = "Nombre completo",
                icono = Icons.Filled.Person,
                error = estado.errorNombre
            )
            CampoFormulario(
                valor = estado.organizacion,
                alCambiar = viewModel::cambiarOrganizacion,
                etiqueta = "Organización",
                icono = Icons.Filled.Business,
                error = estado.errorOrganizacion
            )
            BotonEnvio(
                texto = "Guardar datos",
                enviando = estado.guardando,
                errorEnvio = null,
                alPresionar = viewModel::guardarPerfil
            )
        }
    }
}

@Composable
private fun FormularioContrasena(estado: PerfilEstado, viewModel: PerfilViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Cambiar contraseña", style = MaterialTheme.typography.titleMedium)
            CampoContrasena(
                valor = estado.contrasenaActual,
                alCambiar = viewModel::cambiarContrasenaActual,
                etiqueta = "Contraseña actual",
                error = estado.errorActual
            )
            CampoContrasena(
                valor = estado.contrasenaNueva,
                alCambiar = viewModel::cambiarContrasenaNueva,
                etiqueta = "Contraseña nueva",
                error = estado.errorNueva
            )
            CampoContrasena(
                valor = estado.repetirContrasena,
                alCambiar = viewModel::cambiarRepetirContrasena,
                etiqueta = "Repite la contraseña nueva",
                error = estado.errorRepetir
            )
            BotonEnvio(
                texto = "Cambiar contraseña",
                enviando = estado.guardando,
                errorEnvio = null,
                alPresionar = viewModel::guardarContrasena
            )
        }
    }
}
