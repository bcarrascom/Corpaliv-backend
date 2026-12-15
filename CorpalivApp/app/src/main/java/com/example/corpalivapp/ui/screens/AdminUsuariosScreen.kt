package com.example.corpalivapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.roles.Rol
import com.example.corpalivapp.ui.components.BarraSuperior
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.viewmodel.AdminUsuariosViewModel
import com.example.corpalivapp.viewmodel.CuentaViewModelFactory

// Roles que el Administrador puede asignar, con el texto que guarda ms-usuarios.
// (Visitante no se asigna: es la persona sin cuenta.)
private val ROLES_ASIGNABLES = listOf(Rol.Colaborador, Rol.Vinculacion, Rol.Administrador)

private fun textoDelServidor(rol: Rol): String {
    if (rol == Rol.Administrador) {
        return "ADMINISTRADOR"
    }
    if (rol == Rol.Vinculacion) {
        return "VINCULACION"
    }
    return "COLABORADOR"
}

// Usuarios y roles (solo Administrador): cambiar el rol de cada cuenta o eliminarla.
@Composable
fun AdminUsuariosScreen(
    usuarioActual: Usuario,
    onVolver: () -> Unit,
    sesionLocal: SesionLocal
) {
    val factory = remember(sesionLocal) {
        CuentaViewModelFactory(sesionLocal)
    }
    val adminViewModel: AdminUsuariosViewModel = viewModel(factory = factory)
    val estado by adminViewModel.estado.collectAsStateWithLifecycle()
    val estadoSnackbar = remember { SnackbarHostState() }

    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(Unit) {
        adminViewModel.cargar()
    }

    LaunchedEffect(estado.mensaje) {
        val mensaje = estado.mensaje
        if (mensaje != null) {
            estadoSnackbar.showSnackbar(mensaje)
            adminViewModel.mensajeMostrado()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(titulo = "Usuarios y roles", alVolver = onVolver, descripcionVolver = "Volver al inicio")
        },
        snackbarHost = { SnackbarHost(hostState = estadoSnackbar) }
    ) { paddingValues ->
        FondoCorpaliv {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Elige el rol de cada cuenta. Las cuentas nuevas parten como Colaborador.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (estado.cargando) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (estado.error != null) {
                    item {
                        Column {
                            Text(text = estado.error ?: "", color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = { adminViewModel.cargar() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                } else {
                    items(
                        items = estado.usuarios,
                        key = { usuario -> usuario.id }
                    ) { usuario ->
                        TarjetaUsuario(
                            usuario = usuario,
                            esCuentaPropia = usuario.id == usuarioActual.id,
                            alCambiarRol = { rol -> adminViewModel.cambiarRol(usuario, textoDelServidor(rol)) },
                            alEliminar = { porEliminar = usuario },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    val seleccionado = porEliminar
    if (seleccionado != null) {
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar esta cuenta?") },
            text = { Text("${seleccionado.nombre} (${seleccionado.correo}) ya no podrá iniciar sesión.") },
            confirmButton = {
                TextButton(onClick = {
                    adminViewModel.eliminar(seleccionado)
                    porEliminar = null
                }) {
                    Text(text = "Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// Una cuenta: nombre, correo, un chip por rol y el botón de eliminar.
// La cuenta propia no se puede cambiar ni eliminar (el servidor también lo impide).
@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    esCuentaPropia: Boolean,
    alCambiarRol: (Rol) -> Unit,
    alEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rolActual = Rol.deUsuario(usuario)
    var nombre = usuario.nombre
    if (esCuentaPropia) {
        nombre = "${usuario.nombre} (tú)"
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = nombre, style = MaterialTheme.typography.titleMedium)
                    Text(text = usuario.correo, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = alEliminar, enabled = !esCuentaPropia) {
                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "Eliminar cuenta de ${usuario.nombre}")
                }
            }
            // FlowRow: si los chips no caben en una línea, bajan a la siguiente.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (rol in ROLES_ASIGNABLES) {
                    FilterChip(
                        selected = rolActual == rol,
                        onClick = { alCambiarRol(rol) },
                        enabled = !esCuentaPropia,
                        label = { Text(rol.nombreVisible) }
                    )
                }
            }
        }
    }
}
