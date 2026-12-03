El plugin MediaInfo lee para AutoJs6 la información técnica de archivos de vídeo, audio e imagen, como el formato del contenedor, los códecs, la duración, la resolución, la tasa de bits y los canales. Los scripts la obtienen mediante el módulo `mediainfo`, y el plugin también proporciona el informe completo en el diálogo de información multimedia del gestor de archivos de AutoJs6. El análisis procede de la biblioteca de código abierto MediaInfoLib.

### Primeros pasos

1. Compruebe que este plugin está activado en el Centro de plugins de AutoJs6.
2. Toque un archivo de vídeo o audio en el gestor de archivos de AutoJs6 y, en el diálogo, toque "MediaInfo" para ver el informe completo.
3. Llame a `mediainfo("ruta del archivo")` en un script para leer la misma información. Más ejemplos a continuación.

### Uso en scripts

En los scripts Rhino, `mediainfo(path)` devuelve de forma síncrona el objeto analizado. Los tipos de flujo (`general`, `video`, `audio`, etc.) sirven como propiedades para leer los campos analizados y como funciones para consultar parámetros nativos de MediaInfo:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

En los scripts Node.js, cárguelo con `require("mediainfo")`; todos los métodos devuelven una Promise:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- `mediainfo.get(path, streamKind, parameter)` devuelve el texto sin procesar de un parámetro; `streamKind` puede ser `general`, `video`, `audio`, `text`, entre otros. Un flujo o parámetro inexistente devuelve una cadena vacía.
- Pase una ruta de archivo, no un URI content; las rutas relativas se resuelven respecto al directorio de trabajo del script. El archivo debe estar en una ubicación que AutoJs6 pueda leer.
- En Bun, use `host.mediainfo` tras activar `mediainfo.control` en la página de ajustes del plugin Bun Runtime.

### Requisitos

- Android 7.0 o posterior, AutoJs6 6.8.0 o posterior.
- AutoJs6 abre los archivos que se leen, por lo que necesita el permiso de almacenamiento; el plugin en sí no requiere permisos adicionales.

### Preguntas frecuentes

**Motivos por los que el botón "MediaInfo" del diálogo no está disponible**

Cuando este plugin no está activado o no puede analizar el archivo, el botón no está disponible y el diálogo solo muestra información básica. Active este plugin en el Centro de plugins y vuelva a abrir el diálogo.

**Motivos por los que una llamada a `mediainfo` lanza una excepción**

Una llamada lanza una excepción cuando AutoJs6 no encuentra ningún plugin MediaInfo utilizable, normalmente porque este plugin está desactivado en el Centro de plugins o su versión no es compatible con AutoJs6. También lanza una excepción si el archivo no existe.

Consulte [Documentación de AutoJs6 > MediaInfo](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo) para todos los métodos y campos, y la [página del proyecto](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo) para más información.
