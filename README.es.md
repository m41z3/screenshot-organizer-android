<p align="center">
  <img src="docs/es/banner.png" alt="Screenshot Organizer: convierte una carpeta de capturas sin fin en sesiones fáciles de ordenar">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.id.md">Bahasa Indonesia</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <b>Español</b> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.ar.md">العربية</a> ·
  <a href="README.ur.md">اردو</a> ·
  <a href="README.hi.md">हिन्दी</a> ·
  <a href="README.bn.md">বাংলা</a> ·
  <a href="README.zh.md">简体中文</a>
</p>

<p align="center">
  <a href="https://github.com/m41z3/screenshot-organizer-android/releases/latest"><img src="https://img.shields.io/badge/Descargar-APK-12544B?style=for-the-badge&logo=android&logoColor=white" alt="Descargar: APK"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-23806F?style=for-the-badge" alt="Android 11 o posterior">
  <img src="https://img.shields.io/badge/Acceso_a_Internet-ninguno-23806F?style=for-the-badge" alt="Acceso a Internet: ninguno">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Licencia-GPL--3.0-23806F?style=for-the-badge" alt="Licencia: GPL 3.0"></a>
</p>

<p align="center">
  <a href="#el-problema">El problema</a> ·
  <a href="#la-idea">La idea</a> ·
  <a href="#cómo-funciona">Cómo funciona</a> ·
  <a href="#funciones">Funciones</a> ·
  <a href="#instalación">Instalación</a> ·
  <a href="#privacidad">Privacidad</a> ·
  <a href="#transparencia">Transparencia</a>
</p>

## El problema

Una captura de pantalla es la forma más rápida de guardar algo: una ruta, un producto, una receta, un paso de un tutorial. También es la forma más rápida de perderlo, porque Android guarda todas las capturas en la misma carpeta. Al cabo de unos meses hay miles de imágenes sin ningún orden, y ordenarlas una por una es tan pesado que casi nadie lo hace.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/es/problem-dark.svg">
  <img src="docs/es/problem-light.svg" width="100%" alt="Antes: una carpeta con miles de capturas mezcladas. Después: sesiones ordenadas en las carpetas Viaje, Piso y Recetas.">
</picture></p>

## La idea

Rara vez se hace una sola captura. Mientras planeas un viaje o comparas sofás, haces varias en pocos minutos y luego ninguna durante un rato. Screenshot Organizer se basa en eso:

> <b>Las capturas relacionadas se hicieron con poco tiempo de diferencia.</b> Una sesión es un bloque de capturas seguidas, y una pausa más larga inicia la siguiente.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/es/timeline-dark.svg">
  <img src="docs/es/timeline-light.svg" width="100%" alt="Una línea de tiempo con tres sesiones de capturas separadas por pausas largas.">
</picture></p>

Así ya no ordenas miles de imágenes, sino un número mucho menor de sesiones. Reconoces cada una por sus miniaturas, su hora y las apps de las que procede.

Sin embargo, a veces lo que va junto se reparte a lo largo de muchos meses, por ejemplo todo lo que guardaste de una misma app. Para eso está el <b>viaje en el tiempo</b>: <b>exploras</b> capturas similares de todas las sesiones y ves cuándo se hicieron. El <b>diario de viaje</b> convierte la exploración en <b>selección</b>. Recuerda cada imagen visitada, y tú decides cuáles mover juntas.

Y si solo recuerdas lo que ponía en una captura, la <b>búsqueda</b> la encuentra por su texto, incluso entre capturas que nunca ordenaste. El reconocimiento de texto de tu teléfono ya las ha leído por ti.

## Cómo funciona

<table>
  <tr>
    <th width="33%">1. Busca una sesión</th>
    <th width="33%">2. Revisa la selección</th>
    <th width="33%">3. Elige una carpeta</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/es/sessions.png" width="250" alt="1. Busca una sesión"></td>
    <td align="center"><img src="docs/es/selection.png" width="250" alt="2. Revisa la selección"></td>
    <td align="center"><img src="docs/es/folders.png" width="250" alt="3. Elige una carpeta"></td>
  </tr>
  <tr>
    <td valign="top">Recorre tus capturas, las más recientes primero. <b>Mover</b> se lleva toda la sesión.</td>
    <td valign="top">O ábrela, mira las imágenes en grande y desmarca las que no correspondan.</td>
    <td valign="top">Elige una carpeta existente o escribe un nombre nuevo. Si te equivocas, puedes deshacerlo al momento.</td>
  </tr>
</table>

### Tú decides qué cuenta como pausa

<table>
  <tr>
    <td width="42%" align="center"><img src="docs/es/slider.gif" width="240" alt="Tú decides qué cuenta como pausa"></td>
    <td>
      La pausa adecuada depende de cómo trabajas. El control va de <b>1 minuto a 8 horas</b> y empieza en <b>30 minutos</b>. La lista se reagrupa mientras lo mueves, así que ves el efecto al instante.
      <br><br>
      <b>Pausa más corta:</b> más sesiones y más pequeñas<br>
      <b>Pausa más larga:</b> menos sesiones y más grandes
    </td>
  </tr>
</table>

### Viaja en el tiempo

<b>Hacia arriba, el pasado; hacia abajo, hoy.</b> Abre una imagen y viaja deslizando a capturas similares de otras épocas, también a las que ya has ordenado. Hacia los lados sigues recorriendo la sesión. La fecha siempre está visible y el gráfico de barras muestra cuándo se hicieron las capturas similares. Tócalo o arrastra el dedo sobre él para saltar.

<p align="center">
  <img src="docs/travel.gif" width="240" alt="Hacia arriba, el pasado; hacia abajo, hoy.">
</p>

Dos capturas se consideran similares si proceden de <b>la misma app</b>. Su nombre se lee del nombre del archivo, así que hace falta un teléfono que lo guarde ahí, como un Samsung Galaxy.

### Diario de viaje: tu ruta por el tiempo

<b>Sigue el hilo rojo.</b> El diario de viaje muestra todas las imágenes visitadas y une sus fechas a través de los gráficos. Desmarca imágenes, filtra por período o app, añade todas las de una app y mueve la selección de una vez.

<p align="center">
  <img src="docs/es/trail.gif" width="240" alt="Sigue el hilo rojo.">
</p>

### Buscar por texto

Toca la <b>lupa</b> redonda en la lista de sesiones y escribe una palabra que recuerdes de una captura. La búsqueda tolera pequeños errores de lectura y muestra primero los mejores resultados. Toca un resultado para viajar en el tiempo desde ahí.

<p align="center">
  <img src="docs/es/search.gif" width="240" alt="Al buscar Oslo aparecen capturas de muchas sesiones y carpetas, y un toque abre una de ellas">
</p>

El reconocimiento de texto está activado de forma predeterminada. Lee tus capturas en segundo plano y muestra su progreso en una notificación, donde puedes pausarlo. Hasta que termina, los resultados se van completando. Lee el idioma que usas en la app y, en los idiomas que no usan el alfabeto latino, también el inglés. Tras cambiar de idioma, vuelve a leer todas las capturas. Al desactivarlo en los ajustes se borra todo el texto reconocido.

## Funciones

<table>
  <tr>
    <td width="36%" align="center" rowspan="8"><img src="docs/es/settings.png" width="250" alt="Apariencia"></td>
    <td><b>Ordenar</b><br>Sesiones con miniaturas, hora y apps. Mueve sesiones enteras o imágenes sueltas a carpetas de <code>DCIM</code> y <code>Pictures</code>, con opción de deshacer. Las carpetas que ya contienen capturas similares se sugieren primero.</td>
  </tr>
  <tr><td><b>Viaje en el tiempo</b><br>Capturas similares de todas las sesiones y un gráfico de barras a lo largo del tiempo. Desliza, toca o arrastra para viajar.</td></tr>
  <tr><td><b>Diario de viaje</b><br>Tu ruta por el tiempo, dibujada como un hilo rojo. Revisa las imágenes visitadas, desmarca algunas, filtra por período o app y mueve muchas a la vez.</td></tr>
  <tr><td><b>Búsqueda</b><br>Toca la lupa para encontrar capturas por el texto que contienen. El reconocimiento de texto funciona por completo en tu teléfono, lee el idioma que usas en la app y se puede desactivar en cualquier momento.</td></tr>
  <tr><td><b>Apariencia</b><br>Tema claro y oscuro, colores del fondo de pantalla (desde Android 12) o cuatro colores fijos, tres tamaños de miniatura.</td></tr>
  <tr><td><b>Accesibilidad</b><br>Tema de contraste alto, adaptación a letra grande (probada al 200 %), descripciones claras para lectores de pantalla. El efecto túnel desaparece si las animaciones están desactivadas en Android.</td></tr>
  <tr><td><b>Idiomas</b><br>Doce idiomas, que se pueden elegir en la app.</td></tr>
  <tr><td><b>Poco mantenimiento</b><br>Sin cuenta, sin internet, sin anuncios. La app siempre muestra lo que hay en tu teléfono. Solo el reconocimiento de texto lee las capturas nuevas en segundo plano y guarda su texto cifrado en un archivo dentro de la app, con el progreso en una notificación.</td></tr>
</table>

## Instalación

1. Descarga el APK de la [última versión](https://github.com/m41z3/screenshot-organizer-android/releases/latest).
2. Ábrelo y permite que tu navegador o gestor de archivos instale apps. En los teléfonos Samsung puede que tengas que desactivar la función <b>Auto Blocker</b> (bloqueo automático, en los ajustes de seguridad) durante la instalación.
3. Inicia la app y permite el acceso a <b>todas</b> las imágenes. Si solo compartes algunas, faltarán capturas y carpetas.

<b>Requisitos:</b> Android 11 o posterior. La app se desarrolló para teléfonos Samsung Galaxy, cuyos nombres de archivo indican de qué app procede una captura (`Screenshot_20261215_120500_Chrome.jpg`). En otros teléfonos las sesiones funcionan igual, pero puede faltar el nombre de la app. Entonces el viaje en el tiempo no encuentra imágenes similares.

## Privacidad

La app <b>no tiene permiso de acceso a Internet</b>. No puede subir nada y tus imágenes se quedan en el teléfono. El desarrollador no recibe ningún dato de la app. Los detalles están en la [política de privacidad](PRIVACY.md) (en inglés, [Deutsch](PRIVACY.de.md)).

| Permiso | Finalidad |
| --- | --- |
| Fotos (todas las imágenes) | Mostrar capturas y carpetas |
| Ubicación de las fotos | Android lo exige para mover imágenes sin preguntar cada vez; la app no lee ubicaciones |
| Gestión de archivos multimedia (opcional) | Evita la confirmación de Android antes de cada movimiento |
| Notificaciones (opcional) | Mostrar el progreso del reconocimiento de texto |

## Transparencia

### Por qué es gratis

He creado esta app para resolver mi propio problema con las capturas y la comparto porque probablemente a otras personas les pase lo mismo. No tiene precio, ni publicidad, ni enlace de donación, ni rastreo, y no pretendo ganar dinero con ella. La mantengo en mi tiempo libre, así que no esperes fechas fijas ni asistencia garantizada. La licencia GPL permite que cualquiera continúe el proyecto por su cuenta.

### Por qué la GPL

He elegido la Licencia Pública General de GNU (GPL) para que nadie se aproveche de esta buena voluntad. Cualquiera puede usar, estudiar, modificar y compartir la app. Pero quien distribuya una versión, modificada o no, también debe ofrecer su código fuente y conceder a todos las mismas libertades. Cobrar no está prohibido, pero nadie puede convertir la app en un producto cerrado y dejar fuera a los demás para ganar dinero.

### Cómo se creó esta app

Esta app se desarrolló con IA. Las ideas (sesiones, viaje en el tiempo y diario de viaje), las decisiones y las pruebas en un teléfono real son mías. La mayor parte del código, las pruebas automáticas, las traducciones, las ilustraciones y esta documentación la escribió <b>Claude Opus 5.5</b> (`claude-opus-5-5`), un modelo de IA de Anthropic, siguiendo mis instrucciones. Los commits citan el modelo como coautor (`Co-Authored-By: Claude Opus 5.5`). La app se desarrolló en privado antes de publicarse, por eso el historial empieza con la primera versión pública.

**Aparte del reconocimiento de texto opcional, la app no contiene IA.** Para la búsqueda, el motor de código abierto Tesseract lee el texto de tus capturas con una pequeña red neuronal, por completo en tu teléfono. Al desactivarlo se borra todo el texto reconocido. Las sesiones se basan solo en la hora de cada captura, y los nombres de las apps salen de los nombres de archivo. El viaje en el tiempo solo compara esos nombres.

### Qué se ha comprobado y qué no

- Las pruebas automáticas cubren la agrupación, el viaje en el tiempo, mover, deshacer, la búsqueda de texto, los ajustes, los idiomas y la letra grande. Se ejecutan en un entorno Android simulado.
- En dispositivos reales, la app solo se ha usado hasta ahora en un Samsung Galaxy.
- Nadie independiente ha revisado todavía el código. Las revisiones son muy bienvenidas.
- Salvo el alemán, ningún texto ha sido revisado por hablantes nativos.

### Comprueba tu descarga

Todas las versiones están firmadas con la misma clave. La huella SHA-256 de su certificado es:

```
4f862c0e95e0782d9a8a63b92f9f2edcaa7160ac365ad9324040bee4a99449a3
```

Para compararla, ejecuta `apksigner verify --print-certs` con el APK. La herramienta forma parte del SDK de Android.

## Conviene saber

- <b>Temas mezclados:</b> si buscaste dos cosas a la vez, acabarán en la misma sesión. Desmarca imágenes antes de mover o prueba una pausa más corta.
- <b>Carpeta de origen:</b> la app lee todas las carpetas llamadas `Screenshots`. Las imágenes que muevas a otro lugar dejan de aparecer en la lista, pero puedes llegar a ellas viajando en el tiempo.
- <b>Carpetas vacías:</b> Android solo informa de carpetas con imágenes. Para usar una carpeta vacía de `DCIM`, escribe su nombre.
- <b>Copia de seguridad:</b> La app mueve imágenes y no borra ninguna. Aun así, guarda antes una copia de las imágenes importantes, porque incluso el software probado puede tener errores. Se ofrece sin garantía; más detalles en la [licencia](LICENSE).

## Desarrollo

La estructura del código, la compilación y las pruebas se explican en la [versión inglesa](README.md#development).

### Colaborar

Agradecemos informes de errores, ideas, revisiones de código y mejores traducciones, a ser posible en inglés o alemán. Recuerda que los avisos son públicos y no adjuntes capturas privadas. [Abrir un aviso](https://github.com/m41z3/screenshot-organizer-android/issues).

## Licencia

[GPL-3.0-or-later](LICENSE) © 2026 m41z3

La app también contiene bibliotecas de Google, JetBrains y otros, además de iconos de Material Icons de Google, todo bajo la licencia Apache 2.0. La lista completa está en los ajustes de la app, en «Licencias».
