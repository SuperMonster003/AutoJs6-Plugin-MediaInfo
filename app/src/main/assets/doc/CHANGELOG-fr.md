******

### Historique Des Versions

******

# v2.1.5

###### 2026/12/03

* `Correction` Un script lisant un fichier d'un répertoire privé d'AutoJs6 (comme files ou cache) obtenait "Error opening file..." au lieu des informations multimédias
* `Amélioration` Réécriture des instructions affichées dans le Centre des plugins en quatre parties: prise en main, utilisation dans les scripts, prérequis et questions fréquentes
* `Amélioration` Remplacement des liens vers autojs6.com par leurs adresses GitHub (ce domaine expire en mars 2027)

# v2.1.4

###### 2026/10/05

* `Amélioration` Les icônes du centre de plugins utilisent les tailles, positions, images claires et sombres et fonds circulaires réglés dans Icon Studio, avec les sources et paramètres permettant de les reproduire
* `Amélioration` Les icônes des informations d'application Android utilisent les illustrations et les fonds clairs et sombres d'Icon Studio, en conservant les images transparentes du centre de plugins et les choix du lanceur

# v2.1.3

###### 2026/09/19

* `Correction` Avertissements de lecture SDK XML v4 avec AGP 9.1 et contrôles d'alignement natif des APK déclenchés par erreur lors de l'assemblage des tests unitaires JVM, avec les plugins de compilation partagés 1.8.3
* `Amélioration` compileSdk et targetSdk passent à 37 (Android 17) ; le comportement du plugin ne dépend pas de la nouvelle cible

# v2.1.2

###### 2026/09/13

* `Correction` La collecte utilise la compilation actuelle et vérifie versions et signatures pour éviter de renommer un ancien APK en nouvelle version
* `Correction` Utiliser des dates de compilation en anglais indépendamment de la langue de la machine
* `Amélioration` Harmonisation de l'activation, des métadonnées, de la documentation traduite et de la collecte des APK signés

# v2.1.1

###### 2026/09/11

* `Amélioration` Vérification à la compilation de l'alignement des pages de 16 KB des bibliothèques natives 64 bits, avec contrôle du contrat manifest et rapports JSON

# v2.1.0

###### 2026/09/10

* `Nouveauté` Les requêtes MediaInfo prennent en charge streamNumber à partir de 0, countGet et infoKind pour les unités, descriptions et noms lisibles; Rhino et Node conservent TEXT sur le premier flux par défaut et négocient les capacités du plugin
* `Nouveauté` Le schéma snapshot v2 optionnel regroupe les flux JSON natifs en tableaux et expose la version du moteur, avec snapshot v1 par défaut
* `Correction` Complete name affiche le chemin du fichier source dans les détails et instantanés MediaInfo au lieu du cache privé ou du descripteur, sans modifier le nom de fichier de l'instantané
* `Amélioration` Actualisation de l’accès aux chemins Node et ajout de captures réelles claires/sombres avec un exemple exécutable à deux pistes

# v2.0.0

###### 2026/09/01

* `Nouveauté` Compilation depuis les sources officielles: les quatre ABI sont générées directement depuis MediaArea MediaInfoLib 26.05 et ZenLib 0.4.41 épinglés, sans les bibliothèques précompilées de l'ancien dépôt personnel
* `Nouveauté` Provenance reproductible: les tags, commits complets, réglages NDK / CMake et textes de licence sont consignés dans le verrou et chaque APK, avec audit automatique des ELF et des cinq APK
* `Nouveauté` Suivi des versions stables: les vérifications hebdomadaires ou manuelles proposent les mises à jour officielles épinglées via des Draft PR, détectent les tags déplacés et ne fusionnent ni ne publient automatiquement
* `Correction` Conservation de la classe JNI exacte et de ses méthodes avec R8, plus un test AIDL public installant le véritable APK Release minifié afin d'éviter les échecs de chargement natif en production
* `Amélioration` MediaInfoLib 26.05 fournit davantage de métadonnées de codec, HDR / couleur, somme de contrôle et pochette tout en conservant les contrats AIDL publics et `autojs6-plugin-mediainfo-snapshot-v1`
* `Amélioration` Chaque ABI prend en charge les pages de 16 KB et passe les contrôles API 24-37, x86 / x86_64, ARM32 / ARM64, délai, cache, médias réels et fichiers immenses
* `Amélioration` Les rapports complets, requêtes de champs et sections de 0.7.83 et 26.05 ont été comparés sur les mêmes médias; conteneurs et flux principaux restent compatibles tandis que le texte des champs suit l'analyse amont
* `Amélioration` Uniformiser la mise en page du README et la gestion des versions de la plateforme Gradle
* `Dépendance` Mise à niveau du moteur natif figé de MediaInfoLib 0.7.83 vers 26.05, avec ZenLib 0.4.41 et Android NDK 29.0.14206865 épinglés

# v1.1.0

###### 2026/08/31

* `Nouveauté` Analyse sans copie intégrale: les descripteurs de fichiers ordinaires positionnables sont lus directement par MediaInfoLib via /proc/self/fd; seuls les tubes ou les échecs de lecture directe utilisent une copie temporaire privée
* `Nouveauté` Cache de résultats dans le processus: sur API 27+, les rapports complets, requêtes de champs et instantanés utilisent une identité de fichier stable, un LRU, une durée glissante de 10 minutes et une purge en cas de mémoire faible
* `Nouveauté` Annulation coopérative et délai: chaque appel AIDL est limité à 30 secondes; le dépassement arrête l'analyse native ou la copie de repli, libère les ressources temporaires et renvoie MEDIAINFO_TIMEOUT
* `Correction` Suppression de la copie systématique du fichier multimédia complet et fermeture fiable des descripteurs, analyseurs natifs, flux et fichiers temporaires sur tous les chemins d'erreur
* `Correction` L'identité du cache conserve les horodatages à la nanoseconde et le cache est désactivé sur API 24 a 26, ou ces informations ne peuvent pas être validées en toute sécurité
* `Amélioration` L'inventaire dynamique des ABI vérifie les bibliothèques MediaInfoLib réellement empaquetées et maintient cohérents le rapport d'exécution, les métadonnées et les cinq variantes APK
* `Amélioration` L'analyseur d'instantané tolère mieux les libellés localisés, les groupes répétés, les champs inconnus et les sorties partielles de MediaInfoLib
* `Amélioration` Ajout d'outils de benchmark reproductibles pour les appels à froid et à chaud, la concurrence, les délais et la validation sur de vrais médias, avec manifeste de sources et résumé SHA-256
* `Amélioration` La génération documentaire validée couvre désormais 10 langues et produit de façon déterministe README, instructions intégrées et journaux des modifications

# v1.0.0

###### 2026/07/15

* `Nouveauté` Première version stable: apporte a AutoJs6 la lecture des informations de fichiers multimédias via MediaInfoLib, obtenant format du conteneur, codec, durée, résolution, débit, canaux et plus en un seul appel
* `Nouveauté` API de script: l'environnement Node reçoit `read`/`get` asynchrones via `require("mediainfo")`; l'environnement Rhino reçoit le module global `mediainfo(path)` renvoyant de manière synchrone un objet analysé accessible par propriétés
* `Nouveauté` Trois capacités de lecture: rapport texte complet (`inform`), requête de paramètre unique (`get`) et instantané JSON structuré (`snapshot`, schéma `autojs6-plugin-mediainfo-snapshot-v1`)
* `Nouveauté` Découvert automatiquement par AutoJs6 via `org.autojs.plugin.MEDIAINFO`; le plugin reçoit et analyse le contenu multimédia dans son propre processus via des descripteurs de fichier en lecture seule, sans permission réseau ni permission système sensible
* `Nouveauté` Fournit quatre paquets mono-architecture (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) plus un paquet `universal` toutes architectures, avec des noms de fichiers de publication portant version, ABI et résumé CRC32
* `Nouveauté` Métadonnées du plugin, instructions, README et journal des modifications couvrent 10 langues: chinois simplifié, chinois traditionnel de Hong Kong, chinois traditionnel de Taiwan, anglais, français, espagnol, japonais, coréen, russe et arabe
