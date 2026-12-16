package com.example.corpalivapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.roles.Rol
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpalivapp.ui.components.FondoCorpaliv
import com.example.corpalivapp.ui.components.LogoCorpaliv

private val VerdeCorpaliv = Color(0xFF28594D)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProgramasClick: () -> Unit = {},
    onCatalogoClick: () -> Unit = {},
    onContactoClick: () -> Unit = {},
    onSolicitudesClick: () -> Unit = {},
    onPanelClick: () -> Unit = {},
    onAdminProductosClick: () -> Unit = {},
    onAdminUsuariosClick: () -> Unit = {},
    // Sesión iniciada (null = Visitante) y accesos a la cuenta.
    usuario: Usuario? = null,
    onIniciarSesionClick: () -> Unit = {},
    onPerfilClick: () -> Unit = {}
) {
    // Visitante si no hay sesión; si no, el rol de la cuenta.
    val rol = Rol.deUsuario(usuario)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                // Logo propio a la izquierda del nombre de la organización.
                navigationIcon = {
                    LogoCorpaliv(modifier = Modifier.padding(start = 12.dp, end = 4.dp))
                },
                title = {
                    Text(
                        text = "CORPALIV | Alba Lab",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = androidx.compose.material3.TopAppBarDefaults
                    .topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.92f
                        ),
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                // A la derecha: "Ingresar" para el Visitante, o el ícono del perfil si hay sesión.
                actions = {
                    if (usuario == null) {
                        TextButton(onClick = onIniciarSesionClick) {
                            Text("Ingresar")
                        }
                    } else {
                        IconButton(onClick = onPerfilClick) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = "Mi perfil"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        FondoCorpaliv {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = VerdeCorpaliv,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp)
                ) {
                    Text(
                        text = "INCLUSIÓN QUE TRANSFORMA VIDAS",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Conectamos personas, empresas y " +
                                "oportunidades para construir una sociedad " +
                                "más inclusiva.",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                SaludoSesion(usuario = usuario, rol = rol)

                Text(
                    text = "Descubre cómo participar",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                SeccionCard(
                    titulo = "Nuestros programas",
                    descripcion = "Conoce nuestras iniciativas de inclusión y desarrollo.",
                    textoBoton = "Explorar programas",
                    onClick = onProgramasClick
                )

                SeccionCard(
                    titulo = "Productos y servicios",
                    descripcion = "Descubre propuestas con impacto social.",
                    textoBoton = "Ver catálogo",
                    onClick = onCatalogoClick
                )

                SeccionCard(
                    titulo = "Colabora con nosotros",
                    descripcion = "Conversemos sobre donaciones, colaboraciones y alianzas.",
                    textoBoton = "Quiero colaborar",
                    onClick = onContactoClick
                )

                // Tarjetas según los privilegios del rol (cada Rol responde distinto).
                if (rol.puedeEnviarSolicitudes()) {
                    SeccionCard(
                        titulo = "Mis solicitudes",
                        descripcion = "Revisa el estado de las solicitudes que enviaste con tu cuenta.",
                        textoBoton = "Ver mis solicitudes",
                        onClick = onSolicitudesClick
                    )
                }

                if (rol.puedeVerPanel()) {
                    SeccionCard(
                        titulo = "Panel de vinculación",
                        descripcion = "Para el equipo de CORPALIV: revisa todas las solicitudes " +
                                "recibidas y actualiza su estado.",
                        textoBoton = "Abrir panel",
                        onClick = onPanelClick
                    )
                }

                if (rol.puedeAdministrar()) {
                    SeccionCard(
                        titulo = "Administrar productos",
                        descripcion = "Crea, edita y elimina los productos y servicios del catálogo.",
                        textoBoton = "Administrar productos",
                        onClick = onAdminProductosClick
                    )

                    SeccionCard(
                        titulo = "Usuarios y roles",
                        descripcion = "Revisa las cuentas y asigna el rol de cada persona.",
                        textoBoton = "Gestionar usuarios",
                        onClick = onAdminUsuariosClick
                    )
                }
            }
        }
    }
}

// Dice con quién está la sesión. Sin sesión, la persona navega como Visitante.
@Composable
private fun SaludoSesion(usuario: Usuario?, rol: Rol) {
    var texto = "Estás navegando como visitante. Ingresa para enviar y seguir tus solicitudes."
    if (usuario != null) {
        texto = "Hola, ${usuario.nombre} (${rol.nombreVisible})"
    }
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun SeccionCard(
    titulo: String,
    descripcion: String,
    textoBoton: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(
                alpha = 0.94f
            ),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = descripcion,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeCorpaliv
                )
            ) {
                Text(text = textoBoton,
                    color = Color.White)
            }
        }
    }
}
