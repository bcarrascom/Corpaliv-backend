package com.example.corpalivapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.CorpalivDatabase
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.Producto
import com.example.corpalivapp.ui.components.BarraSuperior
import com.example.corpalivapp.ui.components.BotonEnvio
import com.example.corpalivapp.ui.components.CampoFormulario
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.ui.components.SelectorTipo
import com.example.corpalivapp.validacion.ProductoValidador
import com.example.corpalivapp.viewmodel.CorpalivViewModelFactory
import com.example.corpalivapp.viewmodel.FormularioProductoViewModel

// Crear o editar un producto (solo Administrador). producto = null significa producto nuevo.
@Composable
fun FormularioProductoScreen(
    producto: Producto?,
    onVolver: () -> Unit,
    database: CorpalivDatabase,
    sesionLocal: SesionLocal
) {
    val factory = remember(database, sesionLocal) {
        CorpalivViewModelFactory(database, sesionLocal)
    }
    val formularioViewModel: FormularioProductoViewModel = viewModel(factory = factory)
    val formulario by formularioViewModel.formulario.collectAsStateWithLifecycle()

    // Al abrir: formulario vacío (nuevo) o con los datos del producto a editar.
    LaunchedEffect(producto?.id) {
        formularioViewModel.iniciar(producto)
    }

    // Cuando el servidor confirma, se vuelve a la lista (que se recarga sola).
    LaunchedEffect(formulario.guardado) {
        if (formulario.guardado) {
            formularioViewModel.guardadoAtendido()
            onVolver()
        }
    }

    var titulo = "Nuevo producto"
    var textoBoton = "Crear producto"
    if (producto != null) {
        titulo = "Editar producto"
        textoBoton = "Guardar cambios"
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(titulo = titulo, alVolver = onVolver, descripcionVolver = "Volver a productos")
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
                CampoFormulario(
                    valor = formulario.nombre,
                    alCambiar = formularioViewModel::cambiarNombre,
                    etiqueta = "Nombre",
                    icono = Icons.Filled.ShoppingBag,
                    error = formulario.errorNombre
                )

                CampoFormulario(
                    valor = formulario.descripcion,
                    alCambiar = formularioViewModel::cambiarDescripcion,
                    etiqueta = "Descripción",
                    icono = Icons.Filled.Description,
                    error = formulario.errorDescripcion
                )

                CampoFormulario(
                    valor = formulario.precio,
                    alCambiar = formularioViewModel::cambiarPrecio,
                    etiqueta = "Precio en pesos (vacío = a convenir)",
                    icono = Icons.Filled.AttachMoney,
                    error = formulario.errorPrecio,
                    tipoTeclado = KeyboardType.Number
                )

                SelectorTipo(
                    seleccionado = formulario.categoria,
                    opciones = ProductoValidador.CATEGORIAS,
                    alElegir = formularioViewModel::cambiarCategoria,
                    error = formulario.errorCategoria,
                    etiqueta = "Categoría",
                    icono = Icons.Filled.Category
                )

                FilaDisponible(
                    disponible = formulario.disponible,
                    alCambiar = formularioViewModel::cambiarDisponible
                )

                BotonEnvio(
                    texto = textoBoton,
                    enviando = formulario.guardando,
                    errorEnvio = formulario.errorEnvio,
                    alPresionar = formularioViewModel::guardar
                )
            }
        }
    }
}

// Interruptor "Disponible". Toda la fila se puede tocar (más fácil y accesible).
@Composable
private fun FilaDisponible(disponible: Boolean, alCambiar: (Boolean) -> Unit) {
    var texto = "Disponible en el catálogo"
    if (!disponible) {
        texto = "Sin stock por ahora"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = disponible, onValueChange = alCambiar, role = Role.Switch)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = texto, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            // onCheckedChange = null: el toque lo maneja la fila completa.
            Switch(checked = disponible, onCheckedChange = null)
        }
    }
}
