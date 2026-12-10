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
| Catálogo ("Mapa") con portada, juego, autor, categoría y valoración media | `CatalogoFragment` + `GuiaAdapter` |
| Búsqueda con texto predictivo por nombre del juego | `AutoCompleteTextView` del catálogo |
| Filtros por plataforma, categoría y dificultad | Diálogo personalizado `dialog_filtros.xml` |
| Detalle con portada, pasos numerados, consejos, aviso de spoilers y valoración del usuario | `DetalleGuiaActivity` |
| Guardar en "Mi botín" (favoritas) y compartir la guía con otras apps | `DetalleGuiaActivity` |
| Crear, editar y hundir (borrar) guías propias, con portada de la galería | `CrearGuiaActivity` |
| Mi botín: guías favoritas guardadas | `FavoritosFragment` |
| Camarote del capitán: nombre, bitácora (estadísticas), rango pirata y mapas creados | `PerfilFragment` |
| Ajustes del barco: modo noche y tamaño de texto | `AjustesActivity` |
| Notificación al publicar una guía | `NotificacionHelper` |

### Modificación de la aplicación base (RA1.g)

Partimos de la plantilla **Empty Views Activity** de Android Studio (`MainActivity` con un "Hello World!",
paquete `com.example.goodguides`). Sobre ella hemos:

- Cambiado el nombre de la app, el icono (un cofre del tesoro), los colores y el tema (claro "pergamino" y oscuro "noche en alta mar").
- Convertido `MainActivity` en el contenedor de la app con `MaterialToolbar`, `BottomNavigationView` y 3 fragments.
- Reutilizado el código *edge-to-edge* de la plantilla en una función de extensión (`ajustarABarrasDelSistema`) para todas las pantallas.
- Añadido una clase `Application` (`GoodGuidesApp`), 3 activities más y la organización en paquetes.
- Sustituido los tests de ejemplo por tests propios.

---

## 2. Estructura del código (RA2.a)

```
com.example.goodguides
├── GoodGuidesApp.kt            → Application: aplica el tema y crea el canal de notificaciones
├── MainActivity.kt             → Pantalla principal (Toolbar + BottomNavigation + fragments)
├── model/                      → Data classes
│   ├── Guia.kt
│   ├── Paso.kt
│   ├── Usuario.kt
│   └── Filtro.kt
├── data/                       → Persistencia
│   ├── GuiasDbHelper.kt        → SQLiteOpenHelper (crea la tabla y las guías de ejemplo)
│   ├── GuiaRepositorio.kt      → Consultas, inserciones, cambios y borrados
│   └── PreferenciasManager.kt  → SharedPreferences (perfil y ajustes)
├── adapter/
│   └── GuiaAdapter.kt          → RecyclerView.Adapter de las tarjetas de guía
├── ui/                         → Pantallas
│   ├── CatalogoFragment.kt
│   ├── FavoritosFragment.kt
│   ├── PerfilFragment.kt
│   ├── DetalleGuiaActivity.kt
│   ├── CrearGuiaActivity.kt
│   └── AjustesActivity.kt
└── util/
    ├── BarrasSistema.kt        → Extensión View.ajustarABarrasDelSistema() (edge-to-edge)
    ├── ImagenUtils.kt          → Copia y carga de portadas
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
        +String fecha
        +Float valoracionMedia
        +Int numVotos
        +Float miValoracion
        +Boolean favorita
        +Boolean propia
        +Boolean spoilers
        +valoracionMostrada() Float
        +listaPasos() List~Paso~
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
        +cumple(Guia) Boolean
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
    }
    class PreferenciasManager {
        +getUsuario() Usuario
        +guardarNombre(String)
        +guardarModoOscuro(Boolean)
        +guardarTamanoTexto(Int)
    }
    class GuiaAdapter {
        +setGuias(List~Guia~)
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
    Main["MainActivity<br/>(Toolbar + BottomNavigation)"]
    Main --> Cat["CatalogoFragment<br/>Mapa"]
    Main --> Fav["FavoritosFragment<br/>Mi botín"]
    Main --> Per["PerfilFragment<br/>Camarote del capitán"]
    Main -- "Menú ⋮ → Ajustes del barco" --> Aju["AjustesActivity"]
    Main -- "Menú ⋮ → La tripulación" --> D1(["AlertDialog"])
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
| 4 pantallas conectadas | 3 fragments (Mapa, Mi botín, Capitán) + 3 activities (Detalle, Crear/Editar, Ajustes) |
| Menú | `BottomNavigationView` + `OptionsMenu` en la Toolbar (principal y detalle) |
| 2 diálogos | `AlertDialog` (tripulación, hundir, abandonar, permiso denegado), `DatePickerDialog` y **Custom Dialog** de filtros |
| 5 componentes | `Button`, `EditText`, `AutoCompleteTextView`, `Spinner`, `RadioGroup`, `CheckBox`, `MaterialSwitch`, `SeekBar`, `ImageView`, `RatingBar`, `ProgressBar`, `FloatingActionButton`, `RecyclerView` |

---

## 4. Persistencia de datos (RA2.f)

Usamos **tres formas de guardar datos**, cada una para lo que mejor encaja:

1. **SQLite** (`GuiasDbHelper` + `GuiaRepositorio`): base de datos `goodguides.db` con la tabla `guias`.
   Guarda las guías (las de ejemplo y las creadas por el usuario), si están en el botín y la valoración del usuario.
   La primera vez que se abre la app se insertan 8 guías de ejemplo.

   | Columna | Tipo | Descripción |
   |---|---|---|
   | id | INTEGER PK | Identificador autoincremental |
   | titulo, juego, autor | TEXT | Datos básicos |
   | categoria, plataforma, dificultad | TEXT | Usados en los filtros |
   | descripcion, pasos, consejos | TEXT | Contenido (pasos: uno por línea) |
   | imagen | TEXT | Ruta del fichero interno de la portada |
   | fecha | TEXT | dd/MM/yyyy |
   | valoracion, votos | REAL, INTEGER | Valoración media de la comunidad |
   | mi_valoracion | REAL | Valoración del usuario (0 = sin valorar) |
   | favorita, propia, spoilers | INTEGER (0/1) | Booleanos |

2. **SharedPreferences** (`PreferenciasManager`): nombre de pirata, modo noche, tamaño de texto y si ya se pidió el permiso de notificaciones.

3. **Ficheros internos** (`ImagenUtils`): la imagen elegida de la galería se copia a `filesDir` para que la portada siga existiendo aunque el usuario borre la foto original.

Todos los datos se mantienen al cerrar y volver a abrir la app.

