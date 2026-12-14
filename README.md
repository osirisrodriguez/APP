# Xagenda (XVideos)

Cliente Android no oficial, desarrollado en Kotlin + Jetpack Compose, que obtiene contenido de **xvideos.es**, **xhamster**, **ok.xxx** y **muyzorras.com** mediante scraping y reproduce los streams con Media3/ExoPlayer. Interfaz con estética verde/teal tipo *glass*.

> Aviso: este proyecto es de terceros, no está afiliado al sitio. El uso del contenido es responsabilidad del usuario y debe respetar los términos del servicio y la legislación aplicable.

## Características

- **Fuentes seleccionables**: XVideos, xHamster, OK.XXX y MuyZorras, o todas combinadas.
- **Búsqueda** de videos por texto y cuadrícula con miniaturas, duración y calidad.
- **Borde por fuente**: el contorno de cada tarjeta cambia de color según el sitio (XVideos, xHamster, OK.XXX y MuyZorras en morado).
- **Miniaturas robustas**: cabeceras de navegador y Referer para el CDN, reintento ante 403/429 y respaldo visual por fuente.
- **Paginación** mediante "Cargar más".
- **Refresco** con pull-to-refresh, botón en el encabezado y al abrir/volver a la app; en la portada cada refresco avanza de página y rota el orden de las fuentes para mostrar videos distintos.
- **Red y datos**: detección de conexión, opción «Solo Wi-Fi» y calidad más ligera automática en datos móviles.
- **Menú lateral de dos niveles** (Gay / Hetero) con subcategorías.
- **Reproductor** (Media3/ExoPlayer) con soporte HLS/MP4, selector de calidad, silencio y rotación.
- **Modo limpio en horizontal**: al girar la pantalla solo se ve el video; los controles aparecen al tocar.
- **Vertical y horizontal**: la reproducción continúa al rotar el dispositivo.
- **Metadatos**: título, protagonistas y etiquetas (HTML + JSON-LD).
- **Cuentas locales**: registro e inicio de sesión con usuario y contraseña; la sesión se mantiene al cerrar la app.
- **Datos por usuario**: cada cuenta guarda sus propios favoritos e historial en el dispositivo.
- **Favoritos** persistentes en local.
- **Historial** de reproducción (máx. 100) con opción de vaciarlo.
- **Cerrar sesión** desde el menú lateral para cambiar de usuario.
- **Navegación inferior**: Inicio / Favoritos / Historial.
- **Pantalla de inicio**: logo "Xvideos" animado sobre el fondo verde de la app, con el texto «Todos tus videos», antes del menú principal.
- **Doble toque**: en Inicio vuelve al feed principal; en Favoritos oculta/muestra la lista por privacidad (al ocultarla muestra «Sin favoritos»).

## Stack técnico

| Componente | Versión |
| --- | --- |
| Kotlin | 2.2.10 |
| Android Gradle Plugin | 9.3.3 |
| Jetpack Compose BOM | 2026.02.01 |
| Material 3 | vía Compose BOM |
| Navigation Compose | 2.9.5 |
| Media3 (ExoPlayer + HLS) | 1.5.1 |
| OkHttp | 4.12.0 |
| Jsoup | 1.18.3 |
| Coil | 2.7.0 |
| compileSdk / targetSdk | 37 |
| minSdk | 27 (Android 8.1+) |

## Estructura del proyecto

```
app/src/main/java/com/yomu/xvideos/
├── MainActivity.kt              # Punto de entrada, edge-to-edge
├── XvideosApplication.kt
├── data/
│   ├── Categories.kt            # Categorías y subcategorías del menú
│   ├── AuthResult.kt            # Resultado de login/registro
│   ├── LocalStore.kt            # Persistencia (cuentas, favoritos e historial)
│   ├── Source.kt                # Fuentes disponibles (XVideos, xHamster, OK.XXX, MuyZorras)
│   ├── Video.kt                 # Modelos Video, StreamOption, VideoDetails
│   └── VideoApi.kt              # Scraper multi-fuente (búsqueda, streams, metadatos)
└── ui/
    ├── AppNavigation.kt         # NavHost, drawer y barra inferior
    ├── XvideosViewModel.kt      # Estado y lógica (búsqueda, player, favoritos)
    ├── components/
    │   ├── Glass.kt             # Superficies de vidrio, fondo y botones
    │   ├── MenuDrawer.kt        # Menú lateral de dos niveles
    │   └── VideoCard.kt         # Tarjeta de video
    ├── screens/
    │   ├── HomeScreen.kt
    │   ├── PlayerScreen.kt
    │   ├── FavoritesScreen.kt
    │   ├── HistoryScreen.kt
    │   ├── LoginScreen.kt        # Entrar o crear cuenta local
    │   └── SplashScreen.kt       # Pantalla de inicio ("Xvideos")
    └── theme/                   # Color, Theme, Type
```

## Requisitos

- Android Studio (versión compatible con AGP 9.3.3) o JDK 17+ y el SDK de Android instalado.
- Conexión a internet para compilar dependencias y para usar la app.
- `local.properties` con `sdk.dir` apuntando al SDK de Android.

## Compilación

Desde la raíz del proyecto:

```powershell
# APK de depuración
.\gradlew.bat assembleDebug

# APK de release (firmado con la clave de debug; no apto para Play Store)
.\gradlew.bat assembleRelease
```

APK de depuración generado en:

```
app\build\outputs\apk\debug\app-debug.apk
```

Copia de entrega en la raíz del proyecto:

```
Xagenda.apk
```

## Uso

1. Instala `Xagenda.apk` en un dispositivo Android 8.1 o superior (permite "Instalar apps de origen desconocido").
2. Abre la app; verás la intro tipo Netflix y luego la pantalla de acceso.
3. Crea una cuenta (usuario y contraseña) o inicia sesión. Después entrarás al catálogo inicial.
4. Busca por texto o abre el menú (icono superior izquierdo) para elegir categoría/subcategoría.
5. Toca un video para reproducirlo; usa el selector de calidad y el icono de corazón para favoritos.
6. Consulta Favoritos e Historial desde la barra inferior. Para cambiar de usuario, abre el menú y pulsa cerrar sesión.

## Persistencia

Las cuentas se guardan en `SharedPreferences` (archivo `xv_reader`) como JSON:

- `accounts_v1`: usuarios registrados y sesión activa. Cada usuario incluye su `salt` y su hash PBKDF2 de la contraseña, además de sus propios `favorites` e `history`.
- `wifi_only`: evita reproducir con datos móviles (preferencia del dispositivo).

Notas:

- Las contraseñas se derivan con PBKDF2-HMAC-SHA256 (100.000 iteraciones y sal aleatoria); nunca se guardan en claro.
- La sesión activa se conserva entre aperturas; «Cerrar sesión» vuelve a la pantalla de acceso.
- Si actualizas desde una versión anterior, al crear la primera cuenta se migran automáticamente los favoritos e historial existentes.
- Los datos son locales al dispositivo: desinstalar la app o borrar sus datos elimina las cuentas y sus listas.

## Limitaciones

- Funciona con `xvideos.es`, `es.xhamster.com`, `es.ok.xxx` y `www.muyzorras.com`, y depende de que mantengan su estructura HTML y sus streams; si cambian, la extracción puede fallar.
- En MuyZorras solo se listan los videos de proveedores cuyo reproductor permite resolver un stream (Pornhub y XVideos); los enlaces de afiliados se omiten.
- Requiere internet; no hay descarga ni reproducción offline.
- Las cuentas son solo locales: no se sincronizan entre dispositivos ni en la nube, y no hay recuperación de contraseña.
- No hay recomendaciones, comentarios ni reanudación por minuto (el historial se registra al abrir el video).
- Categorías y textos de la interfaz están fijos en código.
- La firma de release usa la clave de debug.
- El tráfico es HTTPS; ya no se permite tráfico en claro.

## Descargo de responsabilidad

Este software se proporciona únicamente con fines educativos y de aprendizaje. No se ofrece ninguna garantía. El contenido mostrado es propiedad de sus respectivos dueños y se accede a través del sitio; el autor de la app no aloja ni distribuye dicho contenido. Usa la aplicación de forma legal y responsable.
