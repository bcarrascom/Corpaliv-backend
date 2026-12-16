package com.example.corpalivapp.roles

import com.example.corpalivapp.data.model.Usuario

// Los 4 roles de la app, con sus privilegios. POO:
// - Herencia: Visitante, Colaborador, Vinculacion y Administrador heredan de Rol.
// - Polimorfismo: las pantallas preguntan rol.puedeVerPanel() sin saber qué rol es;
//   cada subclase responde a su manera (sobrescribe solo lo que le corresponde).
// "sealed": no puede haber otros roles fuera de este archivo, así el compilador conoce todos.
sealed class Rol(val nombreVisible: String) {

    // Por defecto, ningún permiso. Cada rol activa los suyos con "override".
    open fun puedeEnviarSolicitudes(): Boolean = false

    open fun puedeVerPanel(): Boolean = false

    open fun puedeAdministrar(): Boolean = false

    // Sin cuenta: solo mira programas, catálogo, contacto directo y clima.
    data object Visitante : Rol("Visitante")

    // Cuenta normal: envía, edita y elimina sus propias solicitudes.
    data object Colaborador : Rol("Colaborador") {
        override fun puedeEnviarSolicitudes(): Boolean = true
    }

    // Equipo de vinculación de CORPALIV: además ve todas las solicitudes y cambia su estado.
    data object Vinculacion : Rol("Equipo de vinculación") {
        override fun puedeEnviarSolicitudes(): Boolean = true
        override fun puedeVerPanel(): Boolean = true
    }

    // Todo lo anterior + administrar productos, programas y usuarios.
    data object Administrador : Rol("Administrador") {
        override fun puedeEnviarSolicitudes(): Boolean = true
        override fun puedeVerPanel(): Boolean = true
        override fun puedeAdministrar(): Boolean = true
    }

    companion object {
        // Convierte la sesión en un Rol. Sin sesión (null) = Visitante.
        // El texto es el que guarda ms-usuarios: "COLABORADOR", "VINCULACION", "ADMINISTRADOR".
        fun deUsuario(usuario: Usuario?): Rol {
            if (usuario == null) {
                return Visitante
            }
            if (usuario.rol == "ADMINISTRADOR") {
                return Administrador
            }
            if (usuario.rol == "VINCULACION") {
                return Vinculacion
            }
            return Colaborador
        }
    }
}
