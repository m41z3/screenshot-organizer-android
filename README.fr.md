<p align="center">
  <img src="docs/fr/banner.png" alt="Screenshot Organizer : transforme un dossier de captures sans fin en sessions faciles à trier">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.id.md">Bahasa Indonesia</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.es.md">Español</a> ·
  <b>Français</b> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.ar.md">العربية</a> ·
  <a href="README.ur.md">اردو</a> ·
  <a href="README.hi.md">हिन्दी</a> ·
  <a href="README.bn.md">বাংলা</a> ·
  <a href="README.zh.md">简体中文</a>
</p>

<p align="center">
  <a href="https://github.com/m41z3/screenshot-organizer-android/releases/latest"><img src="https://img.shields.io/badge/T%C3%A9l%C3%A9charger-APK-12544B?style=for-the-badge&logo=android&logoColor=white" alt="Télécharger l’APK"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-23806F?style=for-the-badge" alt="Android 11 ou version ultérieure">
  <img src="https://img.shields.io/badge/Acc%C3%A8s_Internet-aucun-23806F?style=for-the-badge" alt="Aucun accès à Internet">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Licence-GPL--3.0-23806F?style=for-the-badge" alt="Licence GPL 3.0"></a>
</p>

<p align="center">
  <a href="#le-problème">Problème</a> ·
  <a href="#lidée">Idée</a> ·
  <a href="#fonctionnement">Fonctionnement</a> ·
  <a href="#fonctionnalités">Fonctionnalités</a> ·
  <a href="#installation">Installation</a> ·
  <a href="#confidentialité">Confidentialité</a> ·
  <a href="#transparence">Transparence</a> ·
  <a href="#développement">Développement</a>
</p>

## Le problème

Une capture d’écran est le moyen le plus rapide de garder quelque chose : un itinéraire, un produit, une recette, une étape d’un tutoriel. C’est aussi le moyen le plus rapide de le perdre, car Android range toutes les captures dans le même dossier. Au bout de quelques mois, il contient des milliers d’images sans aucun ordre. Les trier une par une est si fastidieux que presque personne ne le fait.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/fr/problem-dark.svg">
  <img src="docs/fr/problem-light.svg" width="100%" alt="Avant : un dossier avec des milliers de captures mélangées. Après : des sessions rangées dans les dossiers Voyage, Logement et Recettes.">
</picture></p>

## L’idée

On fait rarement une seule capture d’écran. Quand vous préparez un voyage ou comparez des canapés, vous en faites plusieurs en quelques minutes, puis plus aucune pendant un moment. Screenshot Organizer part de ce constat :

> **Les captures qui vont ensemble ont été faites à peu d’intervalle.** Une session est un bloc de captures successives, et une pause plus longue commence la suivante.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/fr/timeline-dark.svg">
  <img src="docs/fr/timeline-light.svg" width="100%" alt="Une ligne du temps avec trois sessions de captures, séparées par de longues pauses.">
</picture></p>

Vous ne triez donc plus des milliers d’images, mais un nombre bien plus réduit de sessions. Vous reconnaissez chacune à ses aperçus, à son heure et aux applications d’où elle provient.

Parfois, ce qui va ensemble s’étale pourtant sur de nombreux mois, par exemple tout ce que vous avez gardé d’une même application. C’est là qu’intervient le **voyage dans le temps** : vous **explorez** des captures similaires à travers toutes les sessions et voyez quand elles ont été faites. Le **journal de voyage** transforme l’exploration en **sélection**. Il retient chaque image visitée, et vous décidez lesquelles déplacer ensemble.

Et si vous vous souvenez seulement de ce qui figurait sur une capture, la <b>recherche</b> la retrouve grâce à son texte, même parmi des captures que vous n’avez jamais triées. La reconnaissance de texte de votre téléphone les a déjà lues pour vous.

## Fonctionnement

<table>
  <tr>
    <th width="33%">1. Trouver une session</th>
    <th width="33%">2. Vérifier la sélection</th>
    <th width="33%">3. Choisir un dossier</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/fr/sessions.png" width="250" alt="Liste des sessions avec aperçus"></td>
    <td align="center"><img src="docs/fr/selection.png" width="250" alt="Toutes les images d’une session, dont une désélectionnée"></td>
    <td align="center"><img src="docs/fr/folders.png" width="250" alt="Liste des dossiers avec champ de recherche"></td>
  </tr>
  <tr>
    <td valign="top">Parcourez vos captures, les plus récentes en premier. <b>Déplacer</b> emporte toute la session.</td>
    <td valign="top">Ou ouvrez-la, regardez les images en grand et désélectionnez celles qui n’en font pas partie.</td>
    <td valign="top">Choisissez un dossier existant ou saisissez un nouveau nom. Une erreur peut être annulée aussitôt.</td>
  </tr>
</table>

### Vous décidez de ce qui compte comme une pause

<table>
  <tr>
    <td width="42%" align="center"><img src="docs/fr/slider.gif" width="240" alt="Déplacer le curseur divise et réunit aussitôt les sessions"></td>
    <td>
      La bonne durée dépend de votre façon de travailler. Le curseur va de <b>1 minute à 8 heures</b> et se trouve au départ sur <b>30 minutes</b>. La liste se regroupe pendant que vous le déplacez : l’effet est immédiat.
      <br><br>
      <b>Pause plus courte :</b> des sessions plus nombreuses et plus petites<br>
      <b>Pause plus longue :</b> des sessions moins nombreuses et plus grandes
    </td>
  </tr>
</table>

### Voyager dans le temps

<b>Vers le haut pour le passé, vers le bas pour revenir à aujourd’hui.</b> Ouvrez une image et balayez pour voyager vers des captures similaires d’autres époques, même déjà rangées. Sur les côtés, vous parcourez toujours la session. La date reste visible, et l’histogramme montre quand les captures similaires ont été faites. Touchez-le ou faites glisser le doigt dessus pour changer d’époque.

<p align="center">
  <img src="docs/travel.gif" width="240" alt="En balayant vers le haut, on traverse un tunnel d’étoiles vers des captures plus anciennes de la même application pendant que la date remonte le temps">
</p>

Deux captures sont considérées comme similaires si elles proviennent de **la même application**. Son nom est lu dans le nom du fichier. Il faut donc un téléphone qui l’y enregistre, par exemple un Samsung Galaxy.

### Journal de voyage : votre itinéraire dans le temps

<b>Suivez le fil rouge.</b> Le journal de voyage montre toutes les images visitées et relie leurs dates à travers les histogrammes. Désélectionnez des images, filtrez par période ou par application, ajoutez toutes les images d’une application et déplacez la sélection en une fois.

<p align="center">
  <img src="docs/fr/trail.gif" width="240" alt="Journal de voyage : les images visitées en colonne, reliées par un fil rouge à travers des histogrammes">
</p>

### Rechercher par le texte

Touchez la <b>loupe</b> ronde dans la liste des sessions et saisissez un mot dont vous vous souvenez sur une capture. La recherche tolère les petites erreurs de lecture et affiche d’abord les meilleurs résultats. Touchez un résultat pour voyager dans le temps à partir de là.

<p align="center">
  <img src="docs/fr/search.gif" width="240" alt="La recherche de Oslo trouve des captures de nombreuses sessions et dossiers, un toucher en ouvre une">
</p>

La reconnaissance de texte est activée par défaut. Elle lit vos captures en arrière-plan et affiche sa progression dans une notification, où vous pouvez la mettre en pause. Tant qu’elle n’a pas terminé, les résultats se complètent peu à peu. Elle lit la langue que vous utilisez dans l’application, avec l’anglais en plus pour les langues qui n’utilisent pas l’alphabet latin. Après un changement de langue, elle relit toutes les captures. La désactiver dans les paramètres supprime tout le texte reconnu.

## Fonctionnalités

<table>
  <tr>
    <td width="36%" align="center" rowspan="8"><img src="docs/fr/settings.png" width="250" alt="Paramètres avec le thème sombre"></td>
    <td><b>Tri</b><br>Des sessions avec aperçus, heure et applications. Déplacez des sessions entières ou des images isolées vers des dossiers de <code>DCIM</code> et <code>Pictures</code>, avec annulation possible. Les dossiers contenant déjà des captures similaires sont proposés en premier.</td>
  </tr>
  <tr><td><b>Voyage dans le temps</b><br>Des captures similaires de toutes les sessions et un histogramme dans le temps. Balayez, touchez ou faites glisser pour voyager.</td></tr>
  <tr><td><b>Journal de voyage</b><br>Votre itinéraire dans le temps, dessiné comme un fil rouge. Passez en revue les images visitées, désélectionnez-en, filtrez par période ou application et déplacez-en beaucoup à la fois.</td></tr>
  <tr><td><b>Recherche</b><br>Touchez la loupe pour trouver des captures grâce au texte qu’elles contiennent. La reconnaissance de texte fonctionne entièrement sur votre téléphone, lit la langue que vous utilisez dans l’application et peut être désactivée à tout moment.</td></tr>
  <tr><td><b>Apparence</b><br>Thème clair et sombre, couleurs du fond d’écran (à partir d’Android 12) ou quatre couleurs fixes, trois tailles d’aperçu.</td></tr>
  <tr><td><b>Accessibilité</b><br>Thème à contraste élevé, adaptation aux grandes polices (testée à 200 %), descriptions distinctes pour les lecteurs d’écran. L’effet de tunnel disparaît si les animations sont désactivées dans Android.</td></tr>
  <tr><td><b>Langues</b><br>Douze langues, au choix dans l’application : français, allemand, anglais, arabe, bengali, chinois simplifié, espagnol, hindi, indonésien, ourdou, portugais et russe.</td></tr>
  <tr><td><b>Peu d’entretien</b><br>Pas de compte, pas d’internet, pas de publicité. L’application montre toujours ce qui se trouve sur votre téléphone. Seule la reconnaissance de texte lit les nouvelles captures en arrière-plan et garde leur texte chiffré dans un fichier interne à l’application, avec la progression affichée dans une notification.</td></tr>
</table>

## Installation

1. Téléchargez l’APK depuis la [dernière version](https://github.com/m41z3/screenshot-organizer-android/releases/latest).
2. Ouvrez-le et autorisez votre navigateur ou gestionnaire de fichiers à installer des applications. Sur les téléphones Samsung, il faut parfois désactiver le **Bloqueur automatique** pendant l’installation.
3. Lancez l’application et autorisez l’accès à **toutes** les images. Si vous n’en autorisez que certaines, des captures et des dossiers manqueront.

**Configuration requise :** Android 11 ou version ultérieure. L’application a été conçue pour les téléphones Samsung Galaxy, dont les noms de fichiers indiquent l’application d’origine d’une capture (`Screenshot_20261215_120500_Chrome.jpg`). Sur les autres téléphones, les sessions fonctionnent de la même façon, mais le nom de l’application peut manquer. Le voyage dans le temps ne trouve alors aucune image similaire.

## Confidentialité

L’application n’a **aucune autorisation d’accès à Internet**. Elle ne peut rien envoyer, et vos images restent sur votre téléphone. Le développeur ne reçoit aucune donnée de l’application. Les détails figurent dans la [politique de confidentialité](PRIVACY.md) (en anglais, [Deutsch](PRIVACY.de.md)).

| Autorisation | Utilité |
| --- | --- |
| Photos (toutes les images) | Afficher les captures et les dossiers |
| Position des photos | Exigée par Android pour déplacer des images sans confirmation ; l’application ne lit aucune position |
| Gestion des fichiers multimédias (facultative) | Éviter la confirmation d’Android avant chaque déplacement |
| Notifications (facultatif) | Afficher la progression de la reconnaissance de texte |

## Transparence

### Pourquoi elle est gratuite

J’ai créé cette application pour régler mon propre problème de captures d’écran, et je la partage parce que d’autres ont probablement le même. Elle n’a ni prix, ni publicité, ni lien de don, ni suivi, et je ne compte pas en tirer d’argent. Je m’en occupe pendant mon temps libre : n’attendez donc ni calendrier fixe ni assistance garantie. La licence GPL permet à chacun de poursuivre le projet de son côté.

### Pourquoi la GPL

J’ai choisi la licence publique générale GNU (GPL) pour que cette bonne volonté ne soit pas exploitée. Chacun peut utiliser, étudier, modifier et partager l’application. Mais quiconque en transmet une version, modifiée ou non, doit aussi proposer son code source et accorder à tous les mêmes libertés. Demander de l’argent n’est pas interdit, mais personne ne peut en faire un produit fermé et exclure les autres pour en tirer profit.

### Comment cette application a été créée

Cette application a été développée avec une IA. Les idées (sessions, voyage dans le temps et journal de voyage), les décisions et les essais sur un vrai téléphone sont de moi. La majeure partie du code, des tests, des traductions, des illustrations et de cette documentation a été écrite par **Claude Opus 5.5** (`claude-opus-5-5`), un modèle d’IA d’Anthropic, selon mes instructions. Les commits citent le modèle comme coauteur (`Co-Authored-By: Claude Opus 5.5`). L’application a été développée en privé avant sa publication : l’historique commence donc avec la première version publique.

**À part la reconnaissance de texte facultative, l’application ne contient pas d’IA.** Pour la recherche, le moteur libre Tesseract lit le texte de vos captures avec un petit réseau de neurones, entièrement sur votre téléphone. La désactiver supprime tout le texte reconnu. Les sessions reposent uniquement sur l’heure des captures, et les noms d’applications proviennent des noms de fichiers. Le voyage dans le temps ne compare que ces noms.

### Ce qui a été vérifié, et ce qui ne l’a pas été

- Des tests automatiques couvrent le regroupement, le voyage dans le temps, le déplacement, l’annulation, la recherche de texte, les paramètres, les langues et les grandes polices. Ils s’exécutent dans un environnement Android simulé.
- Sur du vrai matériel, l’application n’a été utilisée jusqu’ici que sur un Samsung Galaxy.
- Personne d’indépendant n’a encore relu le code. Les relectures sont les bienvenues.
- À l’exception de l’allemand, aucun texte n’a été vérifié par des locuteurs natifs.

### Vérifier votre téléchargement

Toutes les versions sont signées avec la même clé. L’empreinte SHA-256 de son certificat est :

```
4f862c0e95e0782d9a8a63b92f9f2edcaa7160ac365ad9324040bee4a99449a3
```

Pour la comparer, exécutez `apksigner verify --print-certs` sur l’APK. L’outil fait partie du SDK Android.

## Bon à savoir

- **Sujets mélangés :** si vous avez fait des recherches sur deux sujets à la fois, ils se retrouvent dans la même session. Désélectionnez des images avant le déplacement ou essayez une pause plus courte.
- **Dossier source :** l’application lit tous les dossiers nommés `Screenshots`. Les images déplacées ailleurs n’apparaissent plus dans la liste, mais restent accessibles en voyageant dans le temps.
- **Dossiers vides :** Android ne signale que les dossiers contenant des images. Pour utiliser un dossier vide de `DCIM`, saisissez son nom.
- <b>Sauvegarde :</b> L’application déplace des images et n’en supprime aucune. Sauvegardez tout de même d’abord les images importantes, car même un logiciel testé peut contenir des erreurs. L’utilisation se fait sans garantie, voir la [licence](LICENSE).

## Développement

Écrite en Kotlin avec Jetpack Compose et Material 3. En plus des bibliothèques AndroidX de Google et de celles de Kotlin, seule la reconnaissance de texte [Tesseract](https://github.com/tesseract-ocr/tesseract) est utilisée, compilée depuis les sources via [Tesseract4Android](https://github.com/adaptech-cz/Tesseract4Android). Toutes les versions figurent dans [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

<p align="center"><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/fr/code-dark.svg">
  <img src="docs/fr/code-light.svg" width="560" alt="Comment les parties de l’application interagissent.">
</picture></p>

| Chemin | Rôle |
| --- | --- |
| `data/Session.kt` | Lit les noms de fichiers et regroupe les captures en sessions |
| `data/TimeTravel.kt` | Trouve les captures et dossiers similaires, découpe le temps en barres |
| `data/Folder.kt` | Dossiers et règles pour les nouveaux noms |
| `data/MediaRepository.kt` | Seul accès à la médiathèque d’Android |
| `data/TextSearch.kt`, `data/TextIndex.kt` | Simplifie le texte reconnu, trouve les résultats malgré de petites erreurs de lecture et enregistre le texte |
| `ocr/` | Reconnaissance de texte avec Tesseract en arrière-plan |
| `data/SettingsRepository.kt` | Apparence et durée de pause ; Android enregistre la langue |
| `MainViewModel.kt` | Chargement, déplacement, annulation |
| `ui/` | Interface Compose |

### Compiler et tester

Ouvrez le projet dans Android Studio ou exécutez :

```
./gradlew testDebugUnitTest assembleDebug
```

Tesseract est inclus comme sous-module Git dans `third_party/`. Clonez avec `git clone --recurse-submodules`, ou exécutez ensuite `git submodule update --init`. La compilation nécessite le NDK Android.

<details>
<summary><b>Versions signées</b></summary>

Placez `release.jks` et un fichier `keystore.properties` contenant `storeFile`, `storePassword`, `keyAlias` et `keyPassword` à la racine du projet, puis exécutez `./gradlew assembleRelease`. Les deux fichiers sont exclus de Git.

</details>

<details>
<summary><b>Si les tests plantent au démarrage</b></summary>

Les tests d’interface utilisent Robolectric. Avec OpenJDK 21, il s’arrête parfois avant le premier test avec `Class not found: java/nio/...Buffer`. Relancer les tests suffit en général.

</details>

<details>
<summary><b>Ajouter une langue</b></summary>

Les textes se trouvent dans `app/src/main/res/values*/strings.xml`, avec l’anglais par défaut. Ajoutez un dossier pour la langue, son code dans `localeFilters` (`app/build.gradle.kts`) et son nom dans `ui/SettingsScreen.kt`. Ce README existe dans chaque langue, la [version anglaise](README.md) fait référence.

</details>

<details>
<summary><b>Mettre à jour les images de ce README</b></summary>

`ReadmeImagesTest` dessine l’application avec des images inventées, et [`docs/make_images.py`](docs/make_images.py) en fait les illustrations ci-dessus. Les deux couvrent toutes les langues.

</details>

### Contribuer

Rapports d’erreurs, idées, relectures de code et meilleures traductions sont les bienvenus, si possible en anglais ou en allemand. N’oubliez pas que les tickets sont publics et n’y joignez pas de captures privées. [Ouvrir un ticket](https://github.com/m41z3/screenshot-organizer-android/issues).

## Licence

[GPL-3.0-or-later](LICENSE) © 2026 m41z3

L’application contient aussi des bibliothèques de Google, JetBrains et d’autres, ainsi que des icônes issues des Material Icons de Google, toutes sous licence Apache 2.0. La liste complète se trouve dans les paramètres de l’application, sous « Licences ».
