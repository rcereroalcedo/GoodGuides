# 🏴‍☠️ Good Guides (GG)

App Android para **consultar, organizar y compartir guías de videojuegos**, con aspecto de mapa del tesoro.
Cada pirata entra con su cuenta y las guías que publica las ve toda la tripulación.
Proyecto de PMDM · 2º DAM · 2026-2027.

## Tripulación

| Pirata | Parte del barco |
|---|---|
| Antonio Gil Cabrera (capitán del equipo) | Tema pirata, pantalla principal, menús, ajustes, manifest, configuración de Firebase e integración |
| Juan María Aparicio Falcon | Modelo (data classes), base de datos SQLite, comentarios en Firestore y tests |
| Raúl Cerero Alcedo | Mapa (catálogo), tarjetas, buscador, filtros, Mi botín, login y sincronización con Firestore |
| Nicolás Durán Rodríguez | Logo e icono, detalle de la guía (fotos, pasos hechos, mensajes en botella) y Camarote del capitán |
| Álvaro Márquez Serrano | Crear/editar guía, portadas e imágenes, permisos, notificaciones e informe técnico |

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
