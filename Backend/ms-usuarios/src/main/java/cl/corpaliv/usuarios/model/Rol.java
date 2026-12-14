package cl.corpaliv.usuarios.model;

// Los 4 roles de la app. Cada uno tiene privilegios distintos:
// - VISITANTE: sin cuenta; solo mira programas, catálogo y clima (la app lo usa sin sesión).
// - COLABORADOR: envía, edita y elimina sus propias solicitudes, y edita su perfil.
// - VINCULACION: ve todas las solicitudes y cambia su estado (panel de vinculación).
// - ADMINISTRADOR: administra productos, programas y los roles de los usuarios.
// Al registrarse, toda persona queda como COLABORADOR.
public enum Rol {
    VISITANTE,
    COLABORADOR,
    VINCULACION,
    ADMINISTRADOR
}
