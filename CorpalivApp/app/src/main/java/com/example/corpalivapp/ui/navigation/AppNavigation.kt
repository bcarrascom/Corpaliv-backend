package com.example.corpalivapp.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.CorpalivDatabase
import com.example.corpalivapp.data.local.SesionLocal
import com.example.corpalivapp.data.model.Colaboracion
import com.example.corpalivapp.data.model.Usuario
import com.example.corpalivapp.ui.screens.LoginScreen
import com.example.corpalivapp.ui.screens.PerfilScreen
import com.example.corpalivapp.ui.screens.RecuperarContrasenaScreen
import com.example.corpalivapp.ui.screens.RegistroScreen
import com.example.corpalivapp.viewmodel.CuentaViewModelFactory
import com.example.corpalivapp.viewmodel.SesionViewModel
import com.example.corpalivapp.ui.screens.CatalogoScreen
import com.example.corpalivapp.ui.screens.ContactoScreen
import com.example.corpalivapp.ui.screens.EditarSolicitudScreen
import com.example.corpalivapp.ui.screens.HomeScreen
import com.example.corpalivapp.ui.screens.PanelVinculacionScreen
import com.example.corpalivapp.ui.screens.ProgramasScreen
import com.example.corpalivapp.ui.screens.SolicitudesScreen

@Composable
fun AppNavigation(database: CorpalivDatabase, sesionLocal: SesionLocal) {
    var pantallaActual by rememberSaveable {
        mutableStateOf("inicio")
    }

    // Sesión de toda la app (null = Visitante). Se lee de DataStore al abrir la app.
    val cuentaFactory = remember(sesionLocal) {
        CuentaViewModelFactory(sesionLocal)
    }
    val sesionViewModel: SesionViewModel = viewModel(factory = cuentaFactory)
    val usuario by sesionViewModel.sesion.collectAsStateWithLifecycle()

    // Solicitud elegida en "Mis solicitudes" para editar (null = ninguna).
    var solicitudEnEdicion by remember {
        mutableStateOf<Colaboracion?>(null)
    }

    // Botón atrás del sistema: cada pantalla vuelve a la que la abrió (ver pantallaAnterior).
    BackHandler(enabled = pantallaActual != "inicio") {
        pantallaActual = pantallaAnterior(pantallaActual)
    }

    // Cada vez que cambia pantallaActual, la pantalla vieja sale y la nueva entra deslizándose.
    AnimatedContent(
        targetState = pantallaActual,
        transitionSpec = {
            // Se vuelve atrás si la pantalla nueva es la "anterior" de la que se deja.
            val vuelveAtras = targetState == pantallaAnterior(initialState)
            crearTransicion(vuelveAtras)
        },
        label = "navegacion"
    ) { pantalla ->
        when (pantalla) {
            "programas" -> ProgramasScreen(
                onVolver = { pantallaActual = "inicio" },
                database = database
            )

            "catalogo" -> CatalogoScreen(
                onVolver = { pantallaActual = "inicio" },
                database = database
            )

            "contacto" -> ContactoScreen(
                onVolver = { pantallaActual = "inicio" },
                database = database
            )

            "solicitudes" -> SolicitudesScreen(
                onVolver = { pantallaActual = "inicio" },
                onEditar = { colaboracion ->
                    solicitudEnEdicion = colaboracion
                    pantallaActual = "editar"
                },
                database = database
            )

            "editar" -> PantallaEditar(
                colaboracion = solicitudEnEdicion,
                onVolver = { pantallaActual = "solicitudes" },
                database = database
            )

            "panel" -> PanelVinculacionScreen(
                onVolver = { pantallaActual = "inicio" },
                database = database
            )

            "login" -> LoginScreen(
                onVolver = { pantallaActual = "inicio" },
                onIngresoExitoso = { pantallaActual = "inicio" },
                onRegistrarse = { pantallaActual = "registro" },
                onRecuperarContrasena = { pantallaActual = "recuperar" },
                sesionLocal = sesionLocal
            )

            "registro" -> RegistroScreen(
                onVolver = { pantallaActual = "login" },
                onRegistroExitoso = { pantallaActual = "inicio" },
                sesionLocal = sesionLocal
            )

            "recuperar" -> RecuperarContrasenaScreen(
                onVolver = { pantallaActual = "login" },
                onRecuperada = { pantallaActual = "login" },
                sesionLocal = sesionLocal
            )

            "perfil" -> PantallaPerfil(
                usuario = usuario,
                onVolver = { pantallaActual = "inicio" },
                sesionLocal = sesionLocal
            )

            else -> HomeScreen(
                onProgramasClick = { pantallaActual = "programas" },
                onCatalogoClick = { pantallaActual = "catalogo" },
                onContactoClick = { pantallaActual = "contacto" },
                onSolicitudesClick = { pantallaActual = "solicitudes" },
                onPanelClick = { pantallaActual = "panel" },
                usuario = usuario,
                onIniciarSesionClick = { pantallaActual = "login" },
                onPerfilClick = { pantallaActual = "perfil" }
            )
        }
    }
}

// A qué pantalla vuelve cada una con la flecha o el botón atrás del sistema.
private fun pantallaAnterior(pantalla: String): String {
    if (pantalla == "editar") {
        return "solicitudes"
    }
    if (pantalla == "registro" || pantalla == "recuperar") {
        return "login"
    }
    return "inicio"
}

// Si no hay sesión (por ejemplo, se cerró desde otra pantalla), se vuelve al inicio
// en vez de mostrar un perfil vacío. Mismo criterio que PantallaEditar.
@Composable
private fun PantallaPerfil(
    usuario: Usuario?,
    onVolver: () -> Unit,
    sesionLocal: SesionLocal
) {
    if (usuario == null) {
        LaunchedEffect(Unit) {
            onVolver()
        }
        return
    }
    PerfilScreen(
        usuario = usuario,
        onVolver = onVolver,
        onSesionCerrada = onVolver,
        sesionLocal = sesionLocal
    )
}

// Si la app se recreó (por ejemplo al girar el teléfono) y se perdió la solicitud elegida,
// se vuelve a "Mis solicitudes" en vez de mostrar un formulario vacío.
@Composable
private fun PantallaEditar(
    colaboracion: Colaboracion?,
    onVolver: () -> Unit,
    database: CorpalivDatabase
) {
    if (colaboracion == null) {
        LaunchedEffect(Unit) {
            onVolver()
        }
        return
    }
    EditarSolicitudScreen(
        colaboracion = colaboracion,
        onVolver = onVolver,
        database = database
    )
}

// Al avanzar, la nueva pantalla llega desde la derecha.
// Al volver (al inicio o desde "editar"), llega desde la izquierda.
private fun crearTransicion(vuelveAtras: Boolean): ContentTransform {
    if (vuelveAtras) {
        val entrada = slideInHorizontally { ancho -> -ancho } + fadeIn()
        val salida = slideOutHorizontally { ancho -> ancho } + fadeOut()
        return entrada togetherWith salida
    }
    val entrada = slideInHorizontally { ancho -> ancho } + fadeIn()
    val salida = slideOutHorizontally { ancho -> -ancho } + fadeOut()
    return entrada togetherWith salida
}
