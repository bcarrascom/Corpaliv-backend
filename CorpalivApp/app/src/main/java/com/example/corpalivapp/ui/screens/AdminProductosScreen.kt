package com.example.corpalivapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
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
import com.example.corpalivapp.data.local.CorpalivDatabase
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.Producto
import com.example.corpalivapp.ui.components.BarraSuperior
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.viewmodel.AdminProductosViewModel
import com.example.corpalivapp.viewmodel.CorpalivViewModelFactory
import java.text.NumberFormat
import java.util.Locale

// Administrar productos (solo Administrador): lista con editar y eliminar, y botón para crear.
@Composable
fun AdminProductosScreen(
    onVolver: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Producto) -> Unit,
    database: CorpalivDatabase,
    sesionLocal: SesionLocal
) {
    val factory = remember(database, sesionLocal) {
        CorpalivViewModelFactory(database, sesionLocal)
    }
    val adminViewModel: AdminProductosViewModel = viewModel(factory = factory)
    val estado by adminViewModel.estado.collectAsStateWithLifecycle()
    val estadoSnackbar = remember { SnackbarHostState() }

    // Producto que se quiere borrar; null = no hay diálogo abierto.
    var porEliminar by remember { mutableStateOf<Producto?>(null) }

    // Cada vez que se entra (también al volver del formulario) se trae la lista actual.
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
            BarraSuperior(
                titulo = "Administrar productos",
                alVolver = onVolver,
                descripcionVolver = "Volver al inicio"
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevo,
                icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nuevo producto") }
            )
        },
        snackbarHost = { SnackbarHost(hostState = estadoSnackbar) }
    ) { paddingValues ->
        FondoCorpaliv {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                // Espacio abajo para que el botón flotante no tape la última tarjeta.
                contentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                        items = estado.productos,
                        key = { producto -> producto.id }
                    ) { producto ->
                        TarjetaAdminProducto(
                            producto = producto,
                            alEditar = { onEditar(producto) },
                            alEliminar = { porEliminar = producto },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    // Se copia a un val porque Kotlin no deja revisar null directo en un "by remember".
    val seleccionado = porEliminar
    if (seleccionado != null) {
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar este producto?") },
            text = { Text("\"${seleccionado.nombre}\" dejará de aparecer en el catálogo.") },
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

// Una fila de la lista: datos del producto y botones de editar y eliminar.
@Composable
private fun TarjetaAdminProducto(
    producto: Producto,
    alEditar: () -> Unit,
    alEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var precio = "Precio a convenir"
    if (producto.precio != null) {
        precio = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(producto.precio)
    }
    var disponibilidad = "Disponible"
    if (!producto.disponible) {
        disponibilidad = "Sin stock"
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${producto.categoria} · $precio · $disponibilidad",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = alEditar) {
                Icon(imageVector = Icons.Filled.Edit, contentDescription = "Editar ${producto.nombre}")
            }
            IconButton(onClick = alEliminar) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Eliminar ${producto.nombre}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
