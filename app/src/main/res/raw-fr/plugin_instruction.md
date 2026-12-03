Le plugin MediaInfo lit pour AutoJs6 les informations techniques des fichiers vidéo, audio et image, comme le format du conteneur, les codecs, la durée, la résolution, le débit et les canaux. Les scripts les obtiennent via le module `mediainfo`, et le plugin fournit aussi le rapport complet dans la boîte de dialogue d'informations multimédias du gestionnaire de fichiers d'AutoJs6. L'analyse repose sur la bibliothèque libre MediaInfoLib.

### Prise en main

1. Vérifiez que ce plugin est activé dans le Centre des plugins d'AutoJs6.
2. Touchez un fichier vidéo ou audio dans le gestionnaire de fichiers d'AutoJs6, puis touchez "MediaInfo" dans la boîte de dialogue pour afficher le rapport complet.
3. Appelez `mediainfo("chemin du fichier")` dans un script pour lire les mêmes informations. Des exemples suivent.

### Utilisation dans les scripts

Dans les scripts Rhino, `mediainfo(path)` renvoie de façon synchrone l'objet analysé. Les types de flux (`general`, `video`, `audio`, etc.) servent à la fois de propriétés pour lire les champs analysés et de fonctions pour interroger les paramètres natifs de MediaInfo:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

Dans les scripts Node.js, chargez le module avec `require("mediainfo")`; toutes les méthodes renvoient une Promise:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- `mediainfo.get(path, streamKind, parameter)` renvoie le texte brut d'un paramètre; `streamKind` peut valoir `general`, `video`, `audio`, `text`, etc. Un flux ou un paramètre absent renvoie une chaîne vide.
- Passez un chemin de fichier et non une URI content; les chemins relatifs sont résolus par rapport au répertoire de travail du script. Le fichier doit se trouver à un emplacement qu'AutoJs6 peut lire.
- Dans Bun, utilisez `host.mediainfo` après avoir activé `mediainfo.control` dans la page de paramètres du plugin Bun Runtime.

### Prérequis

- Android 7.0 ou version ultérieure, AutoJs6 6.8.0 ou version ultérieure.
- AutoJs6 ouvre les fichiers lus, il a donc besoin de l'autorisation de stockage; le plugin lui-même ne nécessite aucune autorisation supplémentaire.

### Questions fréquentes

**Raisons pour lesquelles le bouton "MediaInfo" de la boîte de dialogue est indisponible**

Lorsque ce plugin n'est pas activé ou ne peut pas analyser le fichier, le bouton est indisponible et la boîte de dialogue n'affiche que les informations de base. Activez ce plugin dans le Centre des plugins, puis rouvrez la boîte de dialogue.

**Raisons pour lesquelles un appel à `mediainfo` lève une exception**

Un appel lève une exception lorsque AutoJs6 ne trouve aucun plugin MediaInfo utilisable, le plus souvent parce que ce plugin est désactivé dans le Centre des plugins ou que sa version n'est pas compatible avec AutoJs6. Un fichier inexistant lève aussi une exception.

Toutes les méthodes et tous les champs sont décrits dans [Documentation AutoJs6 > MediaInfo](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo); les autres informations se trouvent sur la [page du projet](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo).
