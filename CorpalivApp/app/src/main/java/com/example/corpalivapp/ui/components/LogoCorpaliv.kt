package com.example.corpalivapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.corpalivapp.R

// Logo de la app: el mismo sol del ícono, dentro de un círculo verde.
// Se reutiliza el drawable del ícono (ic_launcher_foreground) para no dibujarlo dos veces.
@Composable
fun LogoCorpaliv(
    modifier: Modifier = Modifier,
    tamano: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(colorResource(R.color.corpaliv_verde))
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            // Es decorativo: el nombre de la organización ya está escrito al lado.
            contentDescription = null,
            // El dibujo deja un margen grande (zona segura del ícono); aquí se agranda
            // un 40% y el círculo (clip) corta lo que sobra.
            modifier = Modifier
                .size(tamano)
                .scale(1.4f)
        )
    }
}
