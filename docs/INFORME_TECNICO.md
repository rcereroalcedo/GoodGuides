# Informe técnico — Good Guides (GG) 🏴‍☠️

**Módulo:** Programación Multimedia y Dispositivos Móviles (PMDM) · 2º CFGS DAM · 2026-2027
**Equipo:** Antonio Gil Cabrera (líder), Juan María Aparicio Falcon, Raúl Cerero Alcedo, Nicolás Durán Rodríguez y Álvaro Márquez Serrano.

---

## 1. Descripción del proyecto

Good Guides (GG) es una app nativa Android, escrita en **Kotlin**, para **consultar, organizar y compartir guías de videojuegos**.
Cada guía es un "mapa del tesoro": un juego, una categoría (Historia, Jefes, Coleccionables, Builds, Logros),
una plataforma, una dificultad y la ruta (pasos) para conseguir el objetivo.

Funcionalidades:

| Funcionalidad | Dónde está |
|---|---|
| Iniciar sesión o crear una cuenta con correo y contraseña, y recuperar la contraseña | `LoginActivity` (Firebase Authentication) |
| Guías compartidas: lo que publica un usuario lo ve toda la tripulación en su móvil | `NubeGuias` (Cloud Firestore) + copia local en SQLite |
| Mensajes en botella: comentarios en cada guía | `ComentariosNube`, `DetalleGuiaActivity` |
| Marcar los pasos de la ruta como hechos y ver el progreso | `DetalleGuiaActivity` + `PreferenciasManager` |
| Ordenar el mapa (más recientes, mejor valoradas, de la A a la Z) | `Filtro.ordenar` y diálogo de filtros |
| Rumbo al azar: abrir una guía cualquiera | Menú ⋮ de `MainActivity` |
| Catálogo ("Mapa") con portada, juego, autor, categoría y valoración media | `CatalogoFragment` + `GuiaAdapter` |
| Búsqueda con texto predictivo por nombre del juego | `AutoCompleteTextView` del catálogo |
| Filtros por plataforma, categoría y dificultad | Diálogo personalizado `dialog_filtros.xml` |
| Cada guía con su portada y, si hace falta, varias "fotos del viaje" (galería que se amplía al pulsar) | `ImagenUtils`, `DetalleGuiaActivity` |
| Detalle con portada, pasos numerados, consejos, aviso de spoilers y valoración del usuario | `DetalleGuiaActivity` |
| Guardar en "Mi botín" (favoritas) y compartir la guía con otras apps | `DetalleGuiaActivity` |
| Crear, editar y hundir (borrar) guías propias, con portada y varias fotos de la galería | `CrearGuiaActivity` |
| Mi botín: guías favoritas guardadas | `FavoritosFragment` |
| Camarote del capitán: nombre, bitácora (estadísticas), rango pirata y mapas creados | `PerfilFragment` |
| Ajustes del barco: modo noche y tamaño de texto | `AjustesActivity` |
| Notificación al publicar una guía | `NotificacionHelper` |

### Modificación de la aplicación base (RA1.g)

Partimos de la plantilla **Empty Views Activity** de Android Studio (`MainActivity` con un "Hello World!",
paquete `com.example.goodguides`). Sobre ella hemos:

- Cambiado el nombre de la app, el icono (nuestro logo: un cofre con las letras "gg", también en la barra del Mapa), los colores y el tema (claro "pergamino" y oscuro "noche en alta mar").
- Convertido `MainActivity` en el contenedor de la app con `MaterialToolbar`, `BottomNavigationView` y 3 fragments.
- Reutilizado el código *edge-to-edge* de la plantilla en una función de extensión (`ajustarABarrasDelSistema`) para todas las pantallas.
- Añadido una clase `Application` (`GoodGuidesApp`), 4 activities más (entre ellas el login) y la organización en paquetes.
- Sustituido los tests de ejemplo por tests propios.

---

## 2. Estructura del código (RA2.a)

```
com.example.goodguides
├── GoodGuidesApp.kt            → Application: aplica el tema y crea el canal de notificaciones
├── MainActivity.kt             → Pantalla principal (Toolbar + BottomNavigation + fragments)
├── model/                      → Data classes
│   ├── Guia.kt
│   ├── Comentario.kt
│   ├── Paso.kt
│   ├── Usuario.kt
│   └── Filtro.kt
├── data/                       → Persistencia
│   ├── GuiasDbHelper.kt        → SQLiteOpenHelper (crea la tabla y las guías de ejemplo)
│   ├── GuiaRepositorio.kt      → Consultas, inserciones, cambios y borrados
│   ├── NubeGuias.kt            → Sube y baja las guías de Cloud Firestore
│   ├── ComentariosNube.kt      → Mensajes en botella (comentarios) en Firestore
│   ├── Sesion.kt               → Usuario que ha iniciado sesión (Firebase Authentication)
│   └── PreferenciasManager.kt  → SharedPreferences (perfil y ajustes)
├── adapter/
│   └── GuiaAdapter.kt          → RecyclerView.Adapter de las tarjetas de guía
├── ui/                         → Pantallas
│   ├── LoginActivity.kt
│   ├── CatalogoFragment.kt
│   ├── FavoritosFragment.kt
│   ├── PerfilFragment.kt
│   ├── DetalleGuiaActivity.kt
│   ├── CrearGuiaActivity.kt
│   └── AjustesActivity.kt
└── util/
    ├── BarrasSistema.kt        → Extensión View.ajustarABarrasDelSistema() (edge-to-edge)
    ├── ImagenUtils.kt          → Copia, carga y paso a texto (Base64) de las imágenes
    └── NotificacionHelper.kt   → Canal y notificación "guía publicada"
```

Hemos usado lo que Kotlin facilita para que el código sea corto y fácil de leer:
**data classes** para el modelo, **lambdas** para los clics del `RecyclerView`, **funciones de extensión**,
`object` para las utilidades y `companion object` para las constantes.

### Diagrama de clases

```mermaid
classDiagram
    class Guia {
        <<data class>>
        +Long id
        +String titulo
        +String juego
        +String autor
        +String categoria
        +String plataforma
        +String dificultad
        +String descripcion
        +String pasos
        +String consejos
        +String? imagen
        +String fotos
        +String fecha
        +Float valoracionMedia
        +Int numVotos
        +Float miValoracion
        +Boolean favorita
        +Boolean propia
        +Boolean spoilers
        +String remotoId
        +String autorUid
        +Long actualizado
        +valoracionMostrada() Float
        +listaPasos() List~Paso~
        +listaFotos() List~String~
    }
    class Paso {
        <<data class>>
        +Int numero
        +String texto
    }
    class Usuario {
        <<data class>>
        +String nombre
        +Boolean modoOscuro
        +Int tamanoTexto
        +calcularRango(Int)$ String
    }
    class Filtro {
        <<data class>>
        +String texto
        +String plataforma
        +String categoria
        +String dificultad
        +String orden
        +cumple(Guia) Boolean
        +ordenar(List~Guia~) List~Guia~
        +hayFiltrosActivos() Boolean
        +limpiar()
    }
    class GuiasDbHelper {
        +onCreate(SQLiteDatabase)
        +onUpgrade(SQLiteDatabase, Int, Int)
    }
    class GuiaRepositorio {
        +obtenerTodas() List~Guia~
        +obtenerFavoritas() List~Guia~
        +obtenerPropias() List~Guia~
        +obtenerPorId(Long) Guia?
        +obtenerNombresJuegos() List~String~
        +insertar(Guia) Long
        +actualizar(Guia)
        +eliminar(Long)
        +cambiarFavorita(Long, Boolean)
        +guardarMiValoracion(Long, Float)
        +guardarDeLaNube(Guia)
        +eliminarLasQueNoEstan(Set~String~) List~Guia~
        +marcarPropias(String)
    }
    class PreferenciasManager {
        +getUsuario() Usuario
        +guardarNombre(String)
        +guardarModoOscuro(Boolean)
        +guardarTamanoTexto(Int)
        +pasoHecho(String, Int) Boolean
        +marcarPaso(String, Int, Boolean)
    }
    class GuiaAdapter {
        +setGuias(List~Guia~)
    }
    class Comentario {
        <<data class>>
        +String autor
        +String autorUid
        +String texto
        +Long fecha
        +fechaTexto() String
    }
    class Sesion {
        <<object>>
        +haySesion() Boolean
        +uid() String
        +correo() String
        +nombre() String
        +cambiarNombre(String)
        +cerrar()
    }
    class NubeGuias {
        <<object>>
        +subir(Context, Guia)
        +borrar(Guia)
        +descargar(Context, alTerminar)
    }
    class ComentariosNube {
        <<object>>
        +cargar(Guia, alTerminar)
        +enviar(Guia, String) Comentario
    }

    Guia "1" --> "*" Paso : listaPasos()
    Filtro ..> Guia : filtra
    GuiaRepositorio --> GuiasDbHelper
    GuiaRepositorio ..> Guia
    PreferenciasManager ..> Usuario
    GuiaAdapter ..> Guia
    CatalogoFragment --> GuiaRepositorio
    CatalogoFragment --> GuiaAdapter
    CatalogoFragment --> Filtro
    FavoritosFragment --> GuiaAdapter
    PerfilFragment --> GuiaAdapter
    PerfilFragment --> PreferenciasManager
    DetalleGuiaActivity --> GuiaRepositorio
    CrearGuiaActivity --> GuiaRepositorio
    AjustesActivity --> PreferenciasManager
    NubeGuias --> GuiaRepositorio : copia local
    NubeGuias ..> Sesion : autorUid
    ComentariosNube ..> Comentario
    ComentariosNube ..> Sesion
    LoginActivity --> Sesion
    MainActivity --> Sesion
    CatalogoFragment --> NubeGuias : descargar
    CrearGuiaActivity --> NubeGuias : subir
    DetalleGuiaActivity --> NubeGuias : borrar
    DetalleGuiaActivity --> ComentariosNube
    DetalleGuiaActivity --> PreferenciasManager : pasos hechos
    PerfilFragment --> Sesion
```

---

## 3. Interfaz gráfica (RA2.b)

### Diseño "mapa del tesoro"

El logo de la app es un cofre con las letras "gg", así que toda la app imita un **mapa pirata**:

| Elemento | Cómo está hecho |
|---|---|
| Fondo de pergamino envejecido | `fondo_pergamino.xml` (degradado radial) como `windowBackground` |
| Barra superior y menú inferior de madera | Colores `madera` y `oro` en `themes.xml` (`GG.Toolbar`) |
| Tarjetas con borde de "ruta" discontinua | `fondo_tarjeta_mapa.xml` (`stroke` con `dashWidth`) |
| Portadas de las guías de ejemplo | Imágenes de cada juego en `drawable-nodpi/portada_*.jpg` y fotos del viaje dibujadas (`foto_*.xml`) |
| Menú ⋮ de pergamino | Estilo `GG.Popup` como `popupTheme` de la Toolbar |
| La X roja del tesoro en las favoritas | `ic_x_marca.xml` |
| Pasos de la ruta como monedas de oro | `fondo_numero_paso.xml` (óvalo dorado) |
| Títulos con letra de imprenta antigua | `fontFamily="serif"` en los estilos `GG.Titulo` y `GG.Seccion` |
| Diálogos de pergamino | `GG.Dialogo` + `fondo_dialogo.xml` |
| Modo noche "en alta mar" | `values-night/themes.xml` y `drawable-night/fondo_pergamino.xml` |
| Textos piratas | "Mi botín", "Camarote del capitán", "Hundir guía", rangos de Grumete a Leyenda de los siete mares |

Todos los colores están en `colors.xml` (`pergamino`, `madera`, `oro`, `rojo_x`, `tinta`...) y los
iconos son *vector drawables*, así que se ven nítidos en cualquier pantalla.

### Diagrama de pantallas

```mermaid
flowchart LR
    Inicio(["Abrir la app"]) -- "Sin sesión" --> Login["LoginActivity<br/>Entrar / crear cuenta"]
    Inicio -- "Con sesión" --> Main
    Login -- "Entrar" --> Main["MainActivity<br/>(Toolbar + BottomNavigation)"]
    Login -- "¿Olvidaste la contraseña?" --> Correo(["Correo de Firebase"])
    Main --> Cat["CatalogoFragment<br/>Mapa"]
    Main --> Fav["FavoritosFragment<br/>Mi botín"]
    Main --> Per["PerfilFragment<br/>Camarote del capitán"]
    Main -- "Menú ⋮ → Ajustes del barco" --> Aju["AjustesActivity"]
    Main -- "Menú ⋮ → La tripulación" --> D1(["AlertDialog"])
    Main -- "Menú ⋮ → Rumbo al azar" --> Det
    Main -- "Menú ⋮ → Abandonar el barco" --> D6(["AlertDialog cerrar sesión"])
    D6 -- "Sí" --> Login
    Cat -- "Botón filtro" --> D2(["Custom Dialog filtros"])
    Cat -- "Botón +" --> Crear["CrearGuiaActivity"]
    Cat -- "Pulsar guía" --> Det["DetalleGuiaActivity"]
    Fav -- "Pulsar guía" --> Det
    Per -- "Pulsar guía" --> Det
    Det -- "Editar" --> Crear
    Det -- "Hundir guía" --> D3(["AlertDialog confirmar"])
    Crear -- "Fecha" --> D4(["DatePickerDialog"])
    Crear -- "Salir sin guardar" --> D5(["AlertDialog abandonar"])
```

### Requisitos cumplidos

| Requisito | Cómo lo cumplimos |
|---|---|
| 4 pantallas conectadas | 3 fragments (Mapa, Mi botín, Capitán) + 4 activities (Login, Detalle, Crear/Editar, Ajustes) |
| Menú | `BottomNavigationView` + `OptionsMenu` en la Toolbar (principal y detalle) |
| 2 diálogos | `AlertDialog` (tripulación, hundir, abandonar, cerrar sesión, permiso denegado), `DatePickerDialog` y **Custom Dialog** de filtros |
| 5 componentes | `Button`, `EditText`, `AutoCompleteTextView`, `Spinner`, `RadioGroup`, `CheckBox`, `MaterialSwitch`, `SeekBar`, `ImageView`, `RatingBar`, `ProgressBar`, `FloatingActionButton`, `RecyclerView` |

---

## 4. Persistencia de datos (RA2.f)

Usamos **cuatro formas de guardar datos**, cada una para lo que mejor encaja:

1. **SQLite** (`GuiasDbHelper` + `GuiaRepositorio`): base de datos `goodguides.db` con la tabla `guias`.
   Guarda las guías (las de ejemplo y las creadas por el usuario), si están en el botín y la valoración del usuario.
   La primera vez que se abre la app se insertan 8 guías de ejemplo.
   Desde la versión 3 de la base de datos, SQLite es también la **copia local** de las guías de la nube.

   | Columna | Tipo | Descripción |
   |---|---|---|
   | id | INTEGER PK | Identificador autoincremental |
   | titulo, juego, autor | TEXT | Datos básicos |
   | categoria, plataforma, dificultad | TEXT | Usados en los filtros |
   | descripcion, pasos, consejos | TEXT | Contenido (pasos: uno por línea) |
   | imagen | TEXT | Portada: `res:nombre` (imagen de la app) o ruta del fichero interno |
   | fotos | TEXT | Fotos extra, una por línea (mismo formato) |
   | fecha | TEXT | dd/MM/yyyy |
   | valoracion, votos | REAL, INTEGER | Valoración media de la comunidad |
   | mi_valoracion | REAL | Valoración del usuario (0 = sin valorar) |
   | favorita, propia, spoilers | INTEGER (0/1) | Booleanos |
   | remoto_id | TEXT | Id del documento en Firestore ("" = guía de ejemplo) |
   | autor_uid | TEXT | Usuario de Firebase que la creó |
   | actualizado | INTEGER | Última vez que se subió (ms); sirve para no descargarla dos veces |

2. **SharedPreferences** (`PreferenciasManager`): nombre de pirata, modo noche, tamaño de texto, los pasos marcados como hechos y si ya se pidió el permiso de notificaciones.

3. **Ficheros internos** (`ImagenUtils`): las imágenes elegidas de la galería (portada y fotos) se copian a `filesDir` para que la portada siga existiendo aunque el usuario borre la foto original.

4. **Firebase** (en internet):
   - **Authentication**: cuentas de usuario con correo y contraseña. Firebase recuerda la sesión.
   - **Cloud Firestore**: colección `guias` (una por documento, con las imágenes pasadas a texto Base64 y reducidas a 800 px) y colección `comentarios`.
   - Flujo: al publicar, editar o hundir una guía se guarda primero en SQLite y después se sube (`NubeGuias.subir` / `borrar`). Al abrir el Mapa se bajan las guías de todos (`NubeGuias.descargar`) y se guardan en SQLite. Las pantallas leen siempre de SQLite, así que la app funciona sin conexión con la última copia, y Firestore sube los cambios pendientes cuando vuelve internet.
   - Reglas de seguridad (`docs/firestore.rules`): solo usuarios con sesión pueden leer, y cada uno solo puede cambiar o borrar sus propias guías y comentarios.

Todos los datos se mantienen al cerrar y volver a abrir la app.

---

## 5. Permisos y justificación (RA2.j)

| Permiso | Para qué | Cuándo se pide |
|---|---|---|
| `READ_MEDIA_IMAGES` (Android 13+) / `READ_EXTERNAL_STORAGE` (Android 12 o menos) | Elegir una imagen de la galería como portada de la guía | Al pulsar "Añadir portada desde la galería" en `CrearGuiaActivity`. Si se deniega se muestra un `AlertDialog` ("Sin catalejo no hay portada") explicando cómo activarlo |
| `POST_NOTIFICATIONS` (Android 13+) | Avisar con una notificación cuando se publica una guía | Una sola vez al abrir la app (`MainActivity`). Si se deniega la app funciona igual, solo sin avisos |
| `INTERNET` | Conectar con Firebase (login, guías compartidas y comentarios) | No se pide: es un permiso normal, lo añade la librería de Firebase al manifest |

Se piden en tiempo de ejecución con `registerForActivityResult(ActivityResultContracts.RequestPermission())`.

---

## 6. Emulación y pruebas (RA1.h)

**Pruebas automáticas:**

- `ModeloTest` (pruebas unitarias, se ejecutan en el PC): separación de pasos, cálculo de valoración, filtros, orden del mapa y rangos.
- `GuiaRepositorioTest` (prueba instrumentada, se ejecuta en el emulador): insertar, leer, marcar favorita y borrar en SQLite.

**Pruebas manuales en emuladores** (capturas en `docs/capturas/`):

| Dispositivo | Tamaño / API | Capturas |
|---|---|---|
| Medium Phone (emulador) | 6,4" · 1080 × 2400 · API 37 | `capturas/01_mapa.png` ... `capturas/11_ajustes.png` |
| Pixel Tablet (emulador, horizontal) | 10,95" · 2560 × 1600 · API 37 | `capturas/12_tablet_login.png` ... `capturas/14_tablet_validacion.png` |

Casos probados: crear cuenta, entrar, recuperar contraseña, cerrar sesión, guía publicada en un móvil que aparece en otro, comentarios, pasos hechos, ordenar, rumbo al azar, navegación entre pestañas, búsqueda y filtros, ver detalle, valorar, guardar en el botín, compartir,
crear guía con y sin portada, editar, hundir, permisos concedidos/denegados, modo noche,
tamaño de texto, y cerrar y abrir la app comprobando que los datos se conservan.

| Captura | Qué se ve |
|---|---|
| `01_mapa` | Mapa con las guías de toda la tripulación (la primera, publicada desde otra cuenta) |
| `02_filtros` | Custom Dialog de filtros con el orden del mapa |
| `03_detalle` | Detalle de una guía con su portada |
| `04_ruta` | Pasos marcados como hechos, progreso ("Llevas 2 de 4 pasos") y mensajes en botella |
| `05_crear` | Formulario para trazar un mapa nuevo |
| `06_botin` | Mi botín con la X roja para quitar la guía |
| `07_capitan` | Camarote del capitán con el correo de la cuenta (tapado), bitácora y mis mapas |
| `08_hundir` | AlertDialog para hundir una guía propia |
| `09_noche` | Modo noche "en alta mar" |
| `10_menu` | Menú ⋮: rumbo al azar, ajustes, tripulación y cerrar sesión |
| `11_ajustes` | Ajustes del barco: modo noche y tamaño de la letra |
| `12_tablet_login` | Pantalla de login en la tablet |
| `13_tablet_crear_cuenta` | Modo "Únete a la tripulación" (crear cuenta, con nombre de pirata) |
| `14_tablet_validacion` | Validación: aviso en los campos vacíos al pulsar Entrar |
---

## 7. Generación del APK (RA2.h)

- APK de pruebas: `Build > Build App Bundle(s) / APK(s) > Build APK(s)` → `app/build/outputs/apk/debug/app-debug.apk`
- APK firmado: `Build > Generate Signed App Bundle / APK > APK`, creando un keystore del equipo → `app/release/app-release.apk`

---

## 8. Dificultades encontradas

- **Edge-to-edge en Android 15+:** las barras del sistema tapaban la Toolbar y el menú inferior. Sacamos el código de la plantilla a la extensión `ajustarABarrasDelSistema()`, que además consume los *insets* para que el menú inferior no deje el hueco dos veces, y también deja sitio al teclado.
- **Imágenes que desaparecían:** al guardar solo la URI de la galería, la imagen dejaba de verse al reiniciar. Ahora copiamos la imagen a la memoria interna.
- **Permisos distintos según la versión:** Android 13 cambió `READ_EXTERNAL_STORAGE` por `READ_MEDIA_IMAGES`, así que elegimos el permiso según `Build.VERSION.SDK_INT`.
- **Refrescar listas al volver de otra pantalla:** lo resolvimos recargando los datos en `onResume()`.
- **Menú ⋮ ilegible en modo claro:** heredaba los colores de la barra oscura; lo arreglamos con un `popupTheme` propio.
- **Logo cortado en la pantalla de carga:** Android recorta el icono en un círculo; le dimos más margen (31dp) dentro del icono adaptable.
- **La X de favoritas no hacía nada:** ahora la tarjeta recibe una segunda función (`alQuitarFavorita`) y muestra un Snackbar con "Deshacer".
- **Varias fotos por guía:** se guardan en una sola columna de texto (una ruta por línea) para no complicar la base de datos, y subimos la versión de la BD a 2.
- **Versión de Kotlin de Firebase:** la última versión de Firebase está compilada con un Kotlin más nuevo que el del proyecto y no compilaba. Usamos la BoM 34.19.0.
- **Imágenes en Firestore:** Firebase Storage ya no es gratis, así que las imágenes se reducen y se guardan como texto Base64 dentro de la guía (máximo 1 MB por documento).
- **Sin conexión:** si Firestore no responde, la app sigue con la copia de SQLite; solo se borran guías locales cuando la respuesta viene del servidor, no de la caché.
- **Diálogos blancos que rompían el estilo:** creamos el tema `GG.Dialogo` para que todos tengan fondo de pergamino.
- **Conflicto al unir la fase 2:** algunos commits de Antonio se hicieron desde otras ramas. `PreferenciasManager.kt` y `README.md` se añadieron en `rama-raul`, que no tenía la versión de la fase 1, y git dio un conflicto *add/add*. Lo resolvimos quedándonos con la versión nueva (`git checkout --theirs`) y aprendimos a hacer `git merge develop` en nuestra rama antes de empezar.
- **El emulador no instalaba la app** ("Broken pipe" del servicio de paquetes) después de arrancar desde una instantánea guardada. Se arregla con *Cold Boot Now* en el Device Manager.

## 9. Mejoras futuras

- Perfiles públicos de cada pirata y seguir a otros usuarios.
- Valoraciones compartidas en la nube (ahora la valoración de cada usuario es local).
- Avisos (notificaciones push) cuando alguien comenta tu guía.
- Hacer fotos con la cámara además de elegirlas de la galería.
- Pasar los textos a `strings.xml` para traducir la app a otros idiomas.
- Migrar SQLite a Room y las pantallas a Jetpack Compose.
- Fuente pirata descargable (p. ej. *Pirata One* de Google Fonts) para los títulos.
