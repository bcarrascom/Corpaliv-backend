package com.example.corpalivapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.CorpalivDatabase
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.ui.components.BarraSuperior
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.viewmodel.CorpalivViewModelFactory
import com.example.corpalivapp.viewmodel.ProgramaViewModel

@Composable
fun ProgramasScreen(
    onVolver: () -> Unit,
    database: CorpalivDatabase,
    sesionLocal: SesionLocal
) {
    val programaViewModel: ProgramaViewModel =
        viewModel(factory = CorpalivViewModelFactory(database, sesionLocal))
    val estado by programaViewModel.estado.collectAsStateWithLifecycle()
    val favoritos by programaViewModel.favoritos.collectAsStateWithLifecycle()
    val errorFavoritos by programaViewModel.errorFavoritos.collectAsStateWithLifecycle()

    LaunchedEffect(programaViewModel) {
        programaViewModel.cargarProgramas()
    }

    // Misma barra superior que las demás pantallas: el título no queda bajo la barra de estado
    // y la flecha vuelve al inicio.
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(
                titulo = "Nuestros programas",
                alVolver = onVolver,
                descripcionVolver = "Volver al inicio"
            )
        }
    ) { paddingValues ->
        FondoCorpaliv {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when {
                    estado.cargando -> item {
                        CircularProgressIndicator()
                    }
                    estado.error != null -> item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(estado.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                            Button(onClick = programaViewModel::cargarProgramas) {
                                Text("Reintentar")
                            }
                        }
                    }
                    estado.programas.isEmpty() -> item {
                        Text("Todavía no hay programas publicados.")
                    }
                    else -> {
                        errorFavoritos?.let { mensaje ->
                            item { Text(mensaje, color = MaterialTheme.colorScheme.error) }
                        }
                        items(estado.programas, key = { it.id }) { programa ->
                            val favorito = programa.id in favoritos
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = programa.nombre,
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        IconToggleButton(
                                            checked = favorito,
                                            onCheckedChange = {
                                                programaViewModel.guardarFavorito(programa.id, it)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (favorito) Icons.Filled.Star
                                                    else Icons.Outlined.StarBorder,
                                                contentDescription = if (favorito) "Quitar de favoritos"
                                                    else "Agregar a favoritos"
                                            )
                                        }
                                    }
                                    Text(programa.descripcion)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
