package com.example.corpalivapp.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpalivapp.data.local.AlmacenFotos
import com.example.corpalivapp.viewmodel.FotoPerfilViewModel
import com.example.corpalivapp.viewmodel.FotoPerfilViewModelFactory

// Foto de perfil en "Mi perfil": dos recursos nativos del teléfono.
// - Cámara: necesita el permiso CAMERA, que se pide la primera vez que se toca "Tomar foto".
// - Galería: el Photo Picker de Android no necesita permiso, porque la persona elige
//   una sola foto y la app solo recibe esa.
@Composable
fun SeccionFotoPerfil(
    idUsuario: Long,
    estadoSnackbar: SnackbarHostState
) {
    val context = LocalContext.current
    val factory = remember(context) {
        FotoPerfilViewModelFactory(AlmacenFotos(context.applicationContext))
    }
    val fotoViewModel: FotoPerfilViewModel = viewModel(factory = factory)
    val estado by fotoViewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(idUsuario) {
        fotoViewModel.cargar(idUsuario)
    }

    LaunchedEffect(estado.mensaje) {
        val mensaje = estado.mensaje
        if (mensaje != null) {
            estadoSnackbar.showSnackbar(mensaje)
            fotoViewModel.mensajeMostrado()
        }
    }

    // 1. Cámara: abre la app de cámara, que guarda la foto en la dirección entregada.
    val lanzadorCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        fotoViewModel.fotoTomada(exito)
    }

    // 2. Permiso de cámara: si lo concede, se abre la cámara; si no, se explica qué hacer.
    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            lanzadorCamara.launch(fotoViewModel.uriParaCamara())
        } else {
            fotoViewModel.permisoCamaraDenegado()
        }
    }

    // 3. Galería (Photo Picker): devuelve la foto elegida o null si se cerró sin elegir.
    val lanzadorGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { imagen ->
        fotoViewModel.fotoElegida(imagen)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FotoCircular(foto = estado.foto, procesando = estado.procesando)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = {
                if (tienePermisoCamara(context)) {
                    lanzadorCamara.launch(fotoViewModel.uriParaCamara())
                } else {
                    lanzadorPermiso.launch(Manifest.permission.CAMERA)
                }
            }) {
                Icon(imageVector = Icons.Filled.PhotoCamera, contentDescription = null)
                Text(text = "Tomar foto", modifier = Modifier.padding(start = 8.dp))
            }

            FilledTonalButton(onClick = {
                lanzadorGaleria.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }) {
                Icon(imageVector = Icons.Filled.PhotoLibrary, contentDescription = null)
                Text(text = "Galería", modifier = Modifier.padding(start = 8.dp))
            }
        }

        if (estado.foto != null) {
            TextButton(onClick = fotoViewModel::quitarFoto) {
                Text("Quitar foto")
            }
        }
    }
}

private fun tienePermisoCamara(context: Context): Boolean {
    val estado = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
    return estado == PackageManager.PERMISSION_GRANTED
}

// Círculo de 120 dp con borde verde. La foto se recorta al centro (Crop) para llenar el
// círculo sin deformarse; sin foto, se muestra el ícono de la cuenta.
@Composable
private fun FotoCircular(foto: Bitmap?, procesando: Boolean) {
    val forma = Modifier
        .size(120.dp)
        .clip(CircleShape)
        .border(width = 3.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape)

    Box(contentAlignment = Alignment.Center) {
        if (foto != null) {
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = forma
            )
        } else {
            Icon(
                imageVector = Icons.Filled.AccountCircle,
                contentDescription = "Sin foto de perfil",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(120.dp)
            )
        }

        if (procesando) {
            CircularProgressIndicator()
        }
    }
}
