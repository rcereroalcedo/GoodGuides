# 🏴‍☠️ Good Guides (GG)

App Android para **consultar, organizar y compartir guías de videojuegos**, con aspecto de mapa del tesoro.
Cada pirata entra con su cuenta y las guías que publica las ve toda la tripulación.
Proyecto de PMDM · 2º DAM · 2026-2027.

## Tripulación

Lo que ha hecho cada uno, sacado de los commits de GitHub (97 commits y 11 uniones de ramas).

| Pirata | Usuario en GitHub | Commits | Qué ha hecho |
|---|---|---|---|
| Antonio Gil Cabrera (capitán del equipo) | `antoniogilcabrera` | 9 | Iconos y menús de navegación y de opciones, preferencias con SharedPreferences, clase Application, pantalla de Ajustes, pantalla principal con menú inferior, permiso de notificaciones, diálogo de la tripulación, manifest y primer README |
| Juan María Aparicio Falcon | `JuanAparicioFalcon` y `japariciofalcon` | 22 | Data classes (Guia, Paso, Usuario, Filtro, Comentario), base de datos SQLite (versiones 1, 2 y 3) con las guías de ejemplo, repositorio, comentarios en Firestore, ordenar el mapa y los tests. También las librerías de Firebase, las reglas de seguridad y el logo en la barra del Mapa |
| Raúl Cerero Alcedo | `rcereroalcedo` | 23 + 10 uniones | Proyecto base, tarjetas de guía, Mapa con buscador, filtros y orden, Mi botín y la X para quitar del botín, sesión y pantalla de login, subir y bajar guías de Firestore, pasos completados en las preferencias y README de la fase 2. Unió casi todas las ramas en `develop` |
| Nicolás Durán Rodríguez | `nicoduran0` | 26 + 2 uniones | Base común (tema pirata, colores, textos), logo e icono, detalle de la guía (ruta, valoración, botín, compartir, editar, hundir, fotos, pasos hechos y mensajes en botella), Camarote del capitán, proyecto de Firebase, login obligatorio y menú de cerrar sesión y rumbo al azar, informe y capturas finales. Unió la última rama y pasó `develop` a `main` |
| Álvaro Márquez Serrano | `alvaro562` | 17 | Crear y editar guía (fecha, portada y varias fotos de la galería con permiso), notificación al publicar, portadas y fotos de las guías de ejemplo, imágenes para la nube (Base64), publicar en Firestore, informe técnico y capturas |

## Tecnología

- Kotlin · minSdk 24 · targetSdk 37
- Vistas XML con Material 3 (tema propio "pergamino" y modo noche "en alta mar")
- SQLite (`SQLiteOpenHelper`), SharedPreferences y ficheros internos
- Firebase: Authentication (login con correo) y Cloud Firestore (guías y comentarios compartidos)
- Permisos en tiempo de ejecución y notificaciones

## Cómo abrirlo

1. Abrir la carpeta del proyecto con Android Studio.
   Hace falta el archivo `app/google-services.json` de nuestro proyecto de Firebase (ya está en el repositorio).
2. Esperar a que termine la sincronización de Gradle.
3. Ejecutar en un emulador con el botón ▶ (configuración `app`).

Los tests unitarios se lanzan con clic derecho en `app/src/test` → *Run Tests*, y el test de la base de datos
con clic derecho en `app/src/androidTest` → *Run Tests* (necesita un emulador abierto).

## Ramas

`main` (versión entregable) ← `develop` (integración) ← una rama por persona:
`rama-antonio`, `rama-juanma`, `rama-raul`, `rama-nico`, `rama-alvaro`.

Las reglas de seguridad de Firestore están en [`docs/firestore.rules`](docs/firestore.rules).

Más detalles en [`docs/INFORME_TECNICO.md`](docs/INFORME_TECNICO.md).
