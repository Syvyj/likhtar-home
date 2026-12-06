<a href="README.md"><img src="docs/langs/en.svg" alt="English"></a> <a href="README.uk.md"><img src="docs/langs/uk.svg" alt="Українська"></a> <a href="README.de.md"><img src="docs/langs/de.svg" alt="Deutsch"></a> <a href="README.es.md"><img src="docs/langs/es-on.svg" alt="Español"></a> <a href="README.fr.md"><img src="docs/langs/fr.svg" alt="Français"></a> <a href="README.zh-CN.md"><img src="docs/langs/zh-CN.svg" alt="简体中文"></a> <a href="README.hi.md"><img src="docs/langs/hi.svg" alt="हिन्दी"></a>

<img src="docs/stats/es.svg" alt="Likhtar Home">

[![estrellas](https://img.shields.io/github/stars/Syvyj/likhtar-home?style=flat-square&labelColor=27231E&color=4A4238&label=estrellas)](https://github.com/Syvyj/likhtar-home/stargazers) [![versión](https://img.shields.io/github/v/release/Syvyj/likhtar-home?style=flat-square&labelColor=27231E&color=4A4238&label=versi%C3%B3n)](https://github.com/Syvyj/likhtar-home/releases/latest)

![Likhtar Home — Tu televisor. Tu hogar.](docs/readme-hero-en.webp)

# Likhtar Home

Una pantalla de inicio tranquila para Android TV y Google TV. Tus películas, juegos y aplicaciones a mano, sin ruido.

[Descubre las funciones ↓](#siéntete-como-en-casa) · [Cómo instalarlo ↓](#instalación) · [Sitio web](https://likhtar.syvyj.dev/es/)

Android TV / Google TV · Android 7.0+ · GPL-3.0

## Siéntete como en casa

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/06-likhtaryk.png" alt="Likhtaryk — tus series y una recomendación para esta noche"></td><td width="50%"><strong>Likhtaryk — tus series y una recomendación para esta noche</strong><br><br>Sigue las series que ves: nuevos episodios, lo que se emite esta semana y un calendario completo. Elige un formato y un estado de ánimo para recibir recomendaciones para esta noche; puedes conectar tu propia IA.</td></tr></table>

<table><tr><td width="50%"><strong>Cine y tus servicios de streaming</strong><br><br>Explora estrenos, filas según tu estado de ánimo y catálogos de streaming; con una pulsación se abre el título directamente en su aplicación.</td><td width="50%"><img src="docs/screenshots/1920x1080/02-cinema-hero.png" alt="Cine y tus servicios de streaming"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/18-games.png" alt="Dónde jugar, además de qué ver"></td><td width="50%"><strong>Dónde jugar, además de qué ver</strong><br><br>Más de 2900 juegos de Boosteroid, GeForce NOW y Xbox Cloud, cada uno con su página: dónde se puede jugar en streaming, desde qué tienda y si admite juego cooperativo y mando. Tus ROM aparecen en las mismas filas a través de RetroArch.</td></tr></table>

<table><tr><td width="50%"><strong>Películas y tus bibliotecas</strong><br><br>Conecta tus bibliotecas de Jellyfin y Plex y sincroniza Seguir viendo; también se admiten DLNA y SMB.</td><td width="50%"><img src="docs/screenshots/1920x1080/08-title.png" alt="Películas y tus bibliotecas"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/09-live-tv.png" alt="TV en directo desde tu lista"></td><td width="50%"><strong>TV en directo desde tu lista</strong><br><br>Añade M3U y XMLTV para ver los canales, los grupos y la guía de programación en tu televisor.</td></tr></table>

<table><tr><td width="50%"><strong>Casa inteligente desde el sofá</strong><br><br>Controla las habitaciones y los dispositivos de Home Assistant con el mando o con tu propio asistente de voz.</td><td width="50%"><img src="docs/screenshots/1920x1080/16-smart-home.png" alt="Casa inteligente desde el sofá"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/15-from-phone-qr.png" alt="Escribe desde el móvil"></td><td width="50%"><strong>Escribe desde el móvil</strong><br><br>Escanea un código QR para organizar las secciones, introducir contraseñas y direcciones o enviar archivos y enlaces.</td></tr></table>

[Todas las funciones y capturas de pantalla →](docs/features.md)

## Instalación

### Desde el móvil (la forma más fácil)

1. En el televisor: *Ajustes → Sistema → Información*, pulsa OK siete veces en *Compilación del SO Android TV*. Después, en
   *Opciones para desarrolladores*, activa *Depuración por USB* (en algunos televisores se llama *Depuración de red*).
2. En un móvil Android conectado a la misma red Wi-Fi, instala [**Likhtar Installer**](https://github.com/Syvyj/likhtar-home/releases/latest/download/likhtar-installer.apk).
   Pulsa *Buscar el televisor*, después *Instalar*, y permite la depuración cuando te lo pida el televisor.
3. Likhtar se abre en el televisor y te ofrece establecerlo como pantalla de inicio. Ya está.

El instalador aún no admite televisores que solo permiten la depuración inalámbrica mediante vinculación; utiliza el
método clásico.

### O con el método clásico

1. Descarga [**likhtar-home.apk**](https://github.com/Syvyj/likhtar-home/releases/latest/download/likhtar-home.apk) e instálalo con la aplicación *Downloader*, desde
   una memoria USB o con `adb install likhtar-home.apk`.
2. Abre Likhtar Home y sigue las indicaciones para establecerlo como pantalla de inicio. Google TV insiste en
   mantener su propio launcher, así que Likhtar te guía por una configuración que solo tienes que hacer una vez en el propio televisor, sin
   necesidad de ordenador.

| Quieres… | Haz esto |
|---|---|
| Probarlo | Instálalo y ábrelo como cualquier aplicación. No cambia nada en el televisor. |
| Establecerlo como pantalla de inicio | Pulsa *Establecer Likhtar como pantalla de inicio* dentro de la aplicación. Una confirmación en el televisor, sin ordenador. |
| Volver a la pantalla de inicio original | *Ajustes → Inicio → Botón HOME → Restaurar pantalla de inicio de fábrica.* Un solo botón. |

Funciona en televisores y dispositivos con Android TV o Google TV, a partir de Android 7.0. La interfaz está diseñada
para 1080p y se adapta a 720p y 4K. La forma en que un televisor permite establecer otra aplicación como pantalla de inicio varía
según el fabricante, por lo que el cambio puede comportarse de forma algo distinta en el tuyo. Consulta [dónde funciona](#dónde-funciona).

## Pruébalo con tranquilidad, vuelve atrás fácilmente

Establecerlo como pantalla de inicio en Google TV es el paso que más dudas puede dar, así que esto es exactamente lo que ocurre.

- **No se desinstala nada.** Likhtar se establece como actividad de inicio e *inhabilita*, sin eliminar,
  el launcher original de Google TV y su asistente de configuración. No se toca nada más.
- **Se comunica con el televisor, no con Internet.** El cambio utiliza la conexión de depuración del propio televisor
  (`127.0.0.1`), así que no necesitas ordenador ni cable. Lo autorizas una vez en pantalla.
- **Primero se comprueba tu Wi-Fi.** Si una red guardada pertenece a una aplicación que se va a inhabilitar, Likhtar
  no permite continuar: inhabilitarla podría hacer que el televisor olvidara tu red Wi-Fi.
- **Vuelve atrás con un botón.** *Ajustes → Inicio → Botón HOME → Restaurar pantalla de inicio de fábrica* vuelve a habilitar
  todo en orden inverso.
- **Protección ante cierres inesperados.** Si Likhtar se cierra inesperadamente tres veces en cinco minutos, intenta devolver
  automáticamente la pantalla de inicio al launcher original. Cubre los bucles de fallos habituales, pero no todos
  los fallos posibles, así que el botón anterior sigue siendo la forma de volver atrás.

> ⚠️ **Antes de desinstalar Likhtar, pulsa *Restaurar pantalla de inicio de fábrica*.** Android no permite que una
> aplicación deshaga sus cambios mientras se está desinstalando.

### ¿Lo has desinstalado y la pantalla se ha quedado en negro?

No se ha estropeado nada: la pantalla de inicio original solo está inhabilitada, así que el televisor no tiene ninguna pantalla de inicio que mostrar.
Vuelve a habilitarla de una de estas formas:

<details>
<summary><b>Mostrar las tres formas de volver atrás</b></summary>


1. **Sin ordenador.** Abre los ajustes del televisor: di *«Abre los ajustes»* al Asistente (con el
   botón del micrófono) o pulsa el botón ⚙ Ajustes si tu mando lo tiene. Ve a *Aplicaciones → Ver todas
   las aplicaciones → Mostrar aplicaciones del sistema*, abre **Google TV Home** y **Google TV Setup** (los nombres varían un poco
   según la marca) y pulsa **Habilitar** en cada una. Después, pulsa HOME o reinicia el televisor.
2. **Desde un ordenador** conectado a la misma red; la depuración por USB sigue activada:
   ```bash
   adb connect <TV address>:5555
   adb shell pm enable com.google.android.tungsten.setupwraith
   adb shell pm enable com.google.android.apps.tv.launcherx
   ```
   Acepta la solicitud de depuración en el televisor si aparece.
3. **O vuelve a instalar Likhtar** (`adb install likhtar-home.apk`), ábrelo, pulsa *Restaurar la pantalla de inicio
   original* y, solo entonces, desinstálalo.

</details>

## Privacidad, en palabras sencillas

- Tu historial, listas, perfiles, PIN y ajustes se quedan en el televisor.
- Las claves, los tokens, las contraseñas y las direcciones de las listas se almacenan cifrados.
- Los datos de películas proceden de TMDB a través de una pequeña pasarela de Likhtar de solo lectura, así que no tienes que
  pegar ninguna clave de API. Como cualquier sitio web, ve tu dirección IP, los títulos y las búsquedas que consultas, pero
  no tu historial, tus listas, tus ajustes ni nada de lo que le preguntes a la IA. Las solicitudes normales no se registran.
- Todos los detalles: [docs/privacy-policy.md](docs/privacy-policy.md).

## IA, a tu manera (opcional)

Conecta un modelo de IA y di qué te apetece ver: *«algo como Interstellar, pero
más ligero»*, *«una serie acogedora para un fin de semana lluvioso»*, *«qué ver con un niño de siete años»*. Likhtaryk
responde con una recomendación, una frase que explica por qué y una fila de alternativas.

**Un asesor de cine con IA que funciona en cualquier país, no necesita una cuenta de Google y utiliza el modelo que
elijas**, en tu idioma, en cualquier televisor o dispositivo con Android TV, sin limitarse a los televisores más recientes de unos pocos mercados.

- **Tu clave, tu modelo.** Utiliza tu propia clave de API de **Anthropic Claude, OpenAI, Google Gemini u
  OpenRouter**, o conecta Likhtar a un modelo que se ejecute en tu propio ordenador (**Ollama, LM Studio**),
  gratis y con total privacidad.
- **La escribes en el móvil**, se escanea mediante un código QR y se guarda en el televisor cifrada con una clave del Android
  Keystore que nunca sale del dispositivo.
- **Directamente al proveedor.** Tu solicitud va directamente al proveedor de IA que elijas. El servidor de Likhtar
  no la recibe.
- **Comprobamos cada título.** Cada sugerencia se contrasta con TMDB por título y año antes de
  mostrarse, para que una película inventada por el modelo no llegue a la pantalla.
- **Resúmenes de temporadas.** Antes de la temporada 3, pide un breve resumen de la temporada 2, elaborado a partir de las
  sinopsis de los episodios, sin destripar lo que aún no has visto.

Sin una IA conectada, Likhtaryk sigue funcionando: las recomendaciones por formato y estado de ánimo proceden de tarjetas seleccionadas,
y las búsquedas se realizan en TMDB.

## Preguntas frecuentes

**¿Es gratis?** Sí, y de código abierto bajo GPL-3.0. Sin suscripciones ni versión de pago.

**¿Necesito un servidor o un ordenador?** No. La versión pública funciona por sí sola; los datos de películas llegan a través de una
pequeña pasarela de solo lectura. Solo necesitas un ordenador si quieres instalarla con `adb`.

**¿Reproduce las películas directamente?** No. Likhtar muestra qué hay disponible y dónde, y después abre la aplicación
oficial: Netflix, Disney+, YouTube o el reproductor de tu proveedor. TV en directo reproduce la lista que añadas *tú*.

**¿Necesito una suscripción de IA?** No. Las recomendaciones según tu estado de ánimo, las búsquedas y todas las secciones funcionan sin IA. Conectar
tu propio modelo solo añade peticiones en lenguaje natural y resúmenes de temporadas; además, un modelo local no cuesta nada.

**¿Dejará de funcionar con las actualizaciones de Google TV?** Una actualización del sistema puede volver a habilitar el launcher original. En el
siguiente arranque, Likhtar recupera la pantalla de inicio sin que tengas que hacer nada, siempre que la depuración por USB siga activada. Tus
ajustes no se modifican.

**¿Tengo que dejar activada la depuración por USB?** Solo si quieres esa corrección automática tras las actualizaciones. Si la
desactivas, Likhtar sigue siendo tu pantalla de inicio; después de una actualización tendrías que pulsar *Establecer como pantalla de inicio*
de nuevo (Ajustes → Inicio → Botón HOME).

**¿Cómo juego a mis propios juegos?** Consulta [docs/games.md](docs/games.md). Likhtar no incluye ni descarga ningún juego.

**¿En qué idiomas está disponible?** La interfaz sigue el idioma de tu televisor: inglés o ucraniano.

## Dónde funciona

Likhtar Home funciona en televisores y dispositivos con Android TV o Google TV, a partir de Android 7.0. Los
dispositivos de abajo son ejemplos en los que lo hemos probado, no una lista de los únicos compatibles.

| Dispositivo | Android | Estado |
|---|---|---|
| Dispositivo Google TV Skyworth / RockTek (4K) | 14 | Uso diario desde agosto de 2026 |
| Emulador de Google TV de Android Studio | 14 | En cada versión |

¿Lo usas en otro televisor o dispositivo? [Abre una incidencia](https://github.com/Syvyj/likhtar-home/issues) e indica el modelo y qué ha funcionado o qué no: nos ayuda a corregir problemas y a ampliar la lista.

## Para desarrolladores

Se agradecen los informes de errores, las experiencias con dispositivos, las correcciones y las traducciones: consulta [CONTRIBUTING.md](CONTRIBUTING.md)
y las [incidencias](https://github.com/Syvyj/likhtar-home/issues).

### Compilar desde el código fuente

Requisitos: Android Studio (última versión estable), JDK 17.

```bash
./gradlew assemblePlayDebug        # public build, debug
./gradlew assemblePlayRelease      # public build, release (needs your own key, see below)
./gradlew testPlayDebugUnitTest lintPlayRelease
```

Opcional, en un archivo `.env` local (nunca se incluye en el repositorio):

```properties
TMDB_key=your-tmdb-api-key            # use TMDB directly instead of the gateway
LIKHTAR_KEYSTORE=/path/to/release.jks # required for release builds: your own key
LIKHTAR_KEYSTORE_PASSWORD=…
LIKHTAR_KEY_ALIAS=…
LIKHTAR_KEY_PASSWORD=…
```

El proyecto se divide en `app`, `core/*` (sistema de diseño, datos, catálogo, TV, casa inteligente,
fondos) y `feature/*` (un módulo por pantalla).

## La historia de Likhtar

Likhtar llega en un momento en que todo el mundo habla de liberar su televisor, pero no empezó por ahí, ni
empezó como un launcher. Fue creciendo para resolver pequeñas molestias, una a una, en un televisor real de un salón real.

| Cuándo | Qué ocurrió |
|---|---|
| **Ene 2026** | *Studios Master*: un pequeño plugin para la aplicación multimedia Lampa que reunía colecciones de TMDB de grandes estudios y servicios de streaming en su barra lateral. Solo metadatos, unas 400 líneas de JavaScript. |
| **Mar 2026** | Aparece *Likhtar*: una página de inicio personalizada para esa aplicación, con un banner destacado, logotipos de títulos e insignias, centrada en contenido en ucraniano. |
| **5 ago 2026** | Nace *Likhtaryk*, el asistente que recomienda películas, dentro del plugin; al principio utiliza un modelo local en un ordenador doméstico. |
| **11 ago 2026** | El plugin llega a los límites de una aplicación ajena. Primer commit de un launcher nativo para Android TV en Kotlin y Compose. |
| **12 ago 2026** | TV en directo con una parrilla de canales y una guía de programación completas, y la sección Cine basada en el catálogo de TMDB. |
| **Sep 2026** | Sección Realities, páginas de títulos con episodios y sagas, y el sistema de selección para navegar con el mando reconstruido desde cero. Likhtaryk pasa a tener su propia página. |
| **20 oct 2026** | Una versión pública que no necesita un servidor doméstico propio y ajustes desde el móvil mediante QR. |
| **23 oct 2026** | Conecta tu propia IA, datos confidenciales cifrados y este README. |
| **29 oct 2026** | Organiza el televisor desde el móvil, además de una aplicación móvil para instalar Likhtar por Wi-Fi. |

El origen sigue siendo público: [el plugin original en GitHub](https://github.com/Syvyj/studios_4lampa).
Este repositorio comienza de cero con la primera versión pública del launcher.

## Más del autor

[![Dropyk](https://raw.githubusercontent.com/Syvyj/Syvyj/main/assets/dropyk-card.png)](https://dropyk.syvyj.dev)

**Dropyk.** Archivos y enlaces del móvil al televisor con un solo escaneo. Y [Quick Share en Mac](https://github.com/Syvyj/dropyk-mac). [Sitio web](https://dropyk.syvyj.dev) · [GitHub](https://github.com/Syvyj/dropyk-android)

[![Shotleaf](https://raw.githubusercontent.com/Syvyj/Syvyj/main/assets/shotleaf-card.png)](https://shotleaf.syvyj.dev)

**Shotleaf.** Capturas de pantalla, historial del portapapeles y fragmentos de texto en la barra de menús del Mac. [Sitio web](https://shotleaf.syvyj.dev) · [GitHub](https://github.com/Syvyj/shotleaf)

## Apoyo

Likhtar es gratis y seguirá siéndolo. Si te ha hecho las noches un poco más fáciles, puedes hacer una aportación:
[Ko-fi](https://ko-fi.com/syvyj) · [Buy Me a Coffee](https://buymeacoffee.com/syvyj) ·
[Hucha de Monobank](https://send.monobank.ua/jar/5juJPj142b). Los mismos enlaces están en el
[sitio web](https://likhtar.syvyj.dev/#support) y, como código QR, en *Ajustes → Información → Apoyar al autor*.

## Créditos

- Datos e imágenes de películas y series: [TMDB](https://www.themoviedb.org). Este producto utiliza la API de TMDB,
  pero TMDB no lo avala ni lo certifica. Datos sobre dónde ver los títulos: JustWatch, a través de TMDB.
- Tiempo: [Open-Meteo](https://open-meteo.com) (CC BY 4.0).
- Carátulas y capturas de juegos: [libretro-thumbnails](https://github.com/libretro-thumbnails). Los nombres y los iconos de las aplicaciones de Boosteroid,
  Xbox, GeForce NOW y PlayStation pertenecen a sus respectivos propietarios y solo enlazan a sus aplicaciones.
- El cliente ADB que se ejecuta en el dispositivo y permite establecer Likhtar como pantalla de inicio es una adaptación de
  [Free My TV](https://github.com/simbasjungles/free-my-tv) (MIT).
- Tipografías: Manrope, JetBrains Mono, Oswald (SIL OFL 1.1).
- Todos los componentes de terceros y sus licencias se enumeran en la aplicación, en *Ajustes → Información*, y en
  [NOTICE.md](NOTICE.md).

## Licencia

Copyright © 2026 Syvyj. Likhtar Home es software libre bajo la [Licencia Pública General de GNU v3.0](LICENSE).

El nombre «Likhtar Home» y el logotipo del farol no están cubiertos por la GPL. Puedes crear una bifurcación del código, pero dale un nombre y un icono propios para que se pueda distinguir del original.

Hecho en Ucrania, para salones de todo el mundo. Incluido en [CleanYourTV Showcase](https://github.com/Gathin23/cleanyourtv/blob/main/SHOWCASE.md).
