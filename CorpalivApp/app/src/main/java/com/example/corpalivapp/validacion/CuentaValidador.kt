package com.example.corpalivapp.validacion

// Reglas de los formularios de cuenta: login, registro, recuperación y perfil.
// Igual que ColaboracionValidador: cada función devuelve el mensaje de error, o null si está bien.
// Nombre, correo y organización usan las mismas reglas del formulario de colaboración.
object CuentaValidador {

    const val LARGO_MINIMO_CONTRASENA = 8
    private const val LARGO_CODIGO = 6

    fun validarNombre(nombre: String): String? {
        return ColaboracionValidador.validarNombre(nombre)
    }

    fun validarCorreo(correo: String): String? {
        return ColaboracionValidador.validarCorreo(correo)
    }

    fun validarOrganizacion(organizacion: String): String? {
        return ColaboracionValidador.validarOrganizacion(organizacion)
    }

    // En el login solo se revisa que venga: si es correcta lo decide el servidor.
    fun validarContrasenaIngresada(contrasena: String): String? {
        if (contrasena.isEmpty()) {
            return "Ingresa tu contraseña"
        }
        return null
    }

    // Contraseña nueva (registro, cambio y recuperación): misma regla que ms-usuarios.
    fun validarContrasenaNueva(contrasena: String): String? {
        if (contrasena.isEmpty()) {
            return "La contraseña es obligatoria"
        }
        if (contrasena.length < LARGO_MINIMO_CONTRASENA) {
            return "Debe tener al menos $LARGO_MINIMO_CONTRASENA caracteres"
        }
        val tieneLetra = contrasena.any { it.isLetter() }
        val tieneNumero = contrasena.any { it.isDigit() }
        if (!tieneLetra || !tieneNumero) {
            return "Debe tener letras y números"
        }
        return null
    }

    fun validarConfirmacion(contrasena: String, repetida: String): String? {
        if (repetida.isEmpty()) {
            return "Repite la contraseña"
        }
        if (repetida != contrasena) {
            return "Las contraseñas no coinciden"
        }
        return null
    }

    fun validarCodigo(codigo: String): String? {
        val limpio = codigo.trim()
        if (limpio.isEmpty()) {
            return "Ingresa el código que te enviamos"
        }
        val soloNumeros = limpio.all { it.isDigit() }
        if (limpio.length != LARGO_CODIGO || !soloNumeros) {
            return "El código tiene $LARGO_CODIGO números"
        }
        return null
    }
}
