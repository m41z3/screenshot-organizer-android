<p align="center">
  <img src="docs/de/banner.png" alt="Screenshot Organizer: macht aus einem endlosen Screenshot-Ordner Sitzungen, die du sortieren kannst">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.id.md">Bahasa Indonesia</a> ·
  <b>Deutsch</b> ·
  <a href="README.es.md">Español</a> ·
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
  <a href="https://github.com/m41z3/screenshot-organizer-android/releases/latest"><img src="https://img.shields.io/badge/Download-APK-12544B?style=for-the-badge&logo=android&logoColor=white" alt="APK herunterladen"></a>
  <img src="https://img.shields.io/badge/Android-ab_11-23806F?style=for-the-badge" alt="Ab Android 11">
  <img src="https://img.shields.io/badge/Internetzugriff-keiner-23806F?style=for-the-badge" alt="Kein Internetzugriff">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Lizenz-GPL--3.0-23806F?style=for-the-badge" alt="Lizenz: GPL 3.0"></a>
</p>

<p align="center">
  <a href="#das-problem">Problem</a> ·
  <a href="#die-idee">Idee</a> ·
  <a href="#so-funktioniert-es">So funktioniert es</a> ·
  <a href="#funktionen">Funktionen</a> ·
  <a href="#installation">Installation</a> ·
  <a href="#datenschutz">Datenschutz</a> ·
  <a href="#transparenz">Transparenz</a> ·
  <a href="#entwicklung">Entwicklung</a>
</p>

## Das Problem

Mit einem Screenshot hältst du etwas am schnellsten fest: eine Route, ein Produkt, ein Rezept, einen Schritt aus einer Anleitung. Genauso schnell geht es verloren, denn Android legt alle Screenshots in denselben Ordner. Nach ein paar Monaten liegen dort tausende Bilder ohne Struktur. Sie einzeln zu sortieren ist so mühsam, dass es kaum jemand tut.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/de/problem-dark.svg">
  <img src="docs/de/problem-light.svg" width="100%" alt="Vorher: ein Ordner mit tausenden gemischten Screenshots. Nachher: Sitzungen, sortiert in die Ordner Reise, Wohnung und Rezepte.">
</picture></p>

## Die Idee

Screenshots entstehen selten einzeln. Während du eine Reise planst oder Sofas vergleichst, machst du mehrere in wenigen Minuten und danach eine Weile keinen. Darauf baut Screenshot Organizer auf:

> **Was zusammengehört, ist kurz nacheinander entstanden.** Eine Sitzung ist ein Block aufeinanderfolgender Screenshots, und nach einer längeren Pause beginnt die nächste.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/de/timeline-dark.svg">
  <img src="docs/de/timeline-light.svg" width="100%" alt="Eine Zeitachse mit drei Sitzungen voller Screenshots, getrennt durch lange Pausen.">
</picture></p>

Du sortierst also nicht mehr tausende Bilder, sondern deutlich weniger Sitzungen. Jede erkennst du an den Vorschaubildern, der Uhrzeit und den Apps, aus denen sie stammt.

Manchmal verteilt sich Zusammengehöriges aber über viele Monate, zum Beispiel alles, was du aus derselben App festgehalten hast. Dafür gibt es die **Zeitreise**: Du **erkundest** ähnliche Screenshots über alle Sitzungen hinweg und siehst, wann sie entstanden sind. Der **Reiseverlauf** macht aus dem Erkunden ein **Auswählen**. Er merkt sich jedes besuchte Bild, und du entscheidest, welche davon du gemeinsam verschiebst.

Und erinnerst du dich nur noch daran, was auf einem Screenshot stand, findet ihn die <b>Suche</b> über seinen Text, auch zwischen Screenshots, die du nie sortiert hast. Die Texterkennung auf deinem Handy hat sie schon für dich gelesen.

## So funktioniert es

<table>
  <tr>
    <th width="33%">1. Sitzung finden</th>
    <th width="33%">2. Auswahl prüfen</th>
    <th width="33%">3. Ordner wählen</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/de/sessions.png" width="250" alt="Liste der Sitzungen mit Vorschaubildern"></td>
    <td align="center"><img src="docs/de/selection.png" width="250" alt="Alle Bilder einer Sitzung, eines davon abgewählt"></td>
    <td align="center"><img src="docs/de/folders.png" width="250" alt="Ordnerliste mit Suchfeld"></td>
  </tr>
  <tr>
    <td valign="top">Scrolle durch deine Screenshots, die neuesten zuerst. <b>Verschieben</b> nimmt die ganze Sitzung mit.</td>
    <td valign="top">Oder öffne sie, sieh dir Bilder groß an und wähle ab, was nicht dazugehört.</td>
    <td valign="top">Wähle einen vorhandenen Ordner oder tippe einen neuen Namen ein. Was falsch gelandet ist, lässt sich sofort zurückholen.</td>
  </tr>
</table>

### Du bestimmst, was als Pause zählt

<table>
  <tr>
    <td width="42%" align="center"><img src="docs/de/slider.gif" width="240" alt="Beim Bewegen des Reglers teilen und verbinden sich die Sitzungen sofort"></td>
    <td>
      Welche Pause passt, hängt davon ab, wie du arbeitest. Der Regler reicht von <b>1 Minute bis 8 Stunden</b> und steht anfangs auf <b>30 Minuten</b>. Die Liste gruppiert sich schon beim Ziehen neu, du siehst die Wirkung also sofort.
      <br><br>
      <b>Kürzere Pause:</b> mehr und kleinere Sitzungen<br>
      <b>Längere Pause:</b> weniger und größere Sitzungen
    </td>
  </tr>
</table>

### Reise durch die Zeit

<b>Hoch in die Vergangenheit, runter Richtung heute.</b> Öffne ein Bild und reise per Wischen zu ähnlichen Screenshots aus anderen Zeiten, auch zu schon einsortierten. Seitlich blätterst du weiter durch die Sitzung. Das Datum ist immer zu sehen, und das Balkendiagramm zeigt, wann ähnliche Screenshots entstanden sind. Tippe darauf oder ziehe darüber, um zu springen.

<p align="center">
  <img src="docs/travel.gif" width="240" alt="Beim Hochwischen geht es durch einen Sternentunnel zu älteren Screenshots derselben App, während das Datum zurückzählt">
</p>

Als ähnlich gelten Screenshots aus **derselben App**. Deren Namen liest Screenshot Organizer aus dem Dateinamen. Das klappt nur auf Handys, die ihn dort ablegen, zum Beispiel auf einem Samsung Galaxy.

### Reiseverlauf: deine Route durch die Zeit

<b>Folge dem roten Faden.</b> Der Reiseverlauf zeigt alle besuchten Bilder und verbindet ihre Zeitpunkte über die Diagramme hinweg. Wähle Bilder ab, filtere nach Zeitraum oder App, füge alle Bilder einer App hinzu und verschiebe die Auswahl auf einmal.

<p align="center">
  <img src="docs/de/trail.gif" width="240" alt="Reiseverlauf: besuchte Bilder untereinander, verbunden durch einen roten Faden über Balkendiagramme">
</p>

### Mit Text suchen

Tippe in der Sitzungsliste auf die runde <b>Lupe</b> und gib ein Wort ein, an das du dich von einem Screenshot erinnerst. Die Suche verzeiht kleine Lesefehler und zeigt die besten Treffer zuerst. Tippst du auf einen Treffer, reist du von dort aus durch die Zeit.

<p align="center">
  <img src="docs/de/search.gif" width="240" alt="Die Suche nach Oslo findet Screenshots aus vielen Sitzungen und Ordnern, ein Tipp öffnet einen davon">
</p>

Die Texterkennung ist von Anfang an eingeschaltet. Sie liest deine Screenshots im Hintergrund und zeigt den Fortschritt in einer Benachrichtigung, in der du sie auch pausieren kannst. Bis sie fertig ist, werden die Ergebnisse immer vollständiger. Sie liest die Sprache, die du in der App nutzt, bei nicht lateinischen Schriften zusätzlich Englisch. Nach einem Sprachwechsel liest sie alle Screenshots neu. Schaltest du sie in den Einstellungen ab, wird aller erkannte Text gelöscht.

## Funktionen

<table>
  <tr>
    <td width="36%" align="center" rowspan="8"><img src="docs/de/settings.png" width="250" alt="Einstellungen im dunklen Design"></td>
    <td><b>Sortieren</b><br>Sitzungen mit Vorschaubildern, Uhrzeit und Apps. Verschiebe ganze Sitzungen oder einzelne Bilder in Ordner unter <code>DCIM</code> und <code>Pictures</code>, mit Rückgängig-Funktion. Ordner, in denen schon ähnliche Screenshots liegen, stehen ganz oben.</td>
  </tr>
  <tr><td><b>Zeitreise</b><br>Ähnliche Screenshots aus allen Sitzungen und ein Balkendiagramm über die Zeit. Du reist durch Wischen, Tippen oder Ziehen.</td></tr>
  <tr><td><b>Reiseverlauf</b><br>Deine Route durch die Zeit als roter Faden. Sieh dir die besuchten Bilder an, wähle einzelne ab, filtere nach Zeitraum oder App und verschiebe viele auf einmal.</td></tr>
  <tr><td><b>Suche</b><br>Tippe auf die Lupe und finde Screenshots über den Text darauf. Die Texterkennung läuft ganz auf deinem Handy, liest die Sprache, die du in der App nutzt, und lässt sich jederzeit abschalten.</td></tr>
  <tr><td><b>Aussehen</b><br>Helles und dunkles Design, Farben aus dem Hintergrundbild (ab Android 12) oder vier feste Farben, drei Vorschaugrößen.</td></tr>
  <tr><td><b>Barrierefreiheit</b><br>Design mit hohem Kontrast, Anpassung an große Schrift (getestet bei 200 %), eindeutige Beschreibungen für Screenreader. Sind Animationen in Android abgeschaltet, entfällt der Tunneleffekt.</td></tr>
  <tr><td><b>Sprachen</b><br>Zwölf Sprachen, in der App wählbar: Deutsch, Arabisch, Bengalisch, vereinfachtes Chinesisch, Englisch, Französisch, Hindi, Indonesisch, Portugiesisch, Russisch, Spanisch und Urdu.</td></tr>
  <tr><td><b>Wartungsarm</b><br>Kein Konto, kein Internet, keine Werbung. Die App zeigt immer, was auf deinem Handy liegt. Nur die Texterkennung liest neue Screenshots im Hintergrund und legt deren Text verschlüsselt in einer Datei innerhalb der App ab. Den Fortschritt zeigt eine Benachrichtigung.</td></tr>
</table>

## Installation

1. Lade die APK aus dem [neuesten Release](https://github.com/m41z3/screenshot-organizer-android/releases/latest) herunter.
2. Öffne sie und erlaube deinem Browser oder Dateimanager, Apps zu installieren. Auf Samsung-Handys musst du dafür eventuell die **Automatische Sperre** für die Dauer der Installation ausschalten.
3. Starte die App und erlaube den Zugriff auf **alle** Bilder. Gibst du nur einzelne Bilder frei, fehlen Screenshots und Ordner.

**Voraussetzung:** Android 11 oder neuer. Entwickelt wurde die App für Samsung-Galaxy-Handys. Dort steht im Dateinamen, aus welcher App ein Screenshot stammt (`Screenshot_20261215_120500_Chrome.jpg`). Auf anderen Handys funktionieren die Sitzungen genauso, der App-Name kann aber fehlen. Die Zeitreise findet dann keine ähnlichen Bilder.

## Datenschutz

Die App hat **keine Internetberechtigung**. Sie kann nichts hochladen, und deine Bilder bleiben auf deinem Handy. Der Entwickler erhält keine Daten aus der App. Einzelheiten stehen in der [Datenschutzerklärung](PRIVACY.de.md) ([English](PRIVACY.md)).

| Berechtigung | Zweck |
| --- | --- |
| Fotos (alle Bilder) | Screenshots und Ordner anzeigen |
| Standort in Fotos | Von Android verlangt, um Bilder ohne Rückfrage zu verschieben; die App liest keine Standorte aus |
| Medienverwaltung (freiwillig) | Erspart Androids Rückfrage vor jedem Verschieben |
| Benachrichtigungen (freiwillig) | Zeigen den Fortschritt der Texterkennung |

## Transparenz

### Warum sie kostenlos ist

Ich habe diese App gebaut, um mein eigenes Screenshot-Chaos zu lösen, und teile sie, weil es anderen vermutlich genauso geht. Es gibt keinen Preis, keine Werbung, keinen Spendenlink und kein Tracking, und ich will damit kein Geld verdienen. Ich pflege die App in meiner Freizeit. Bitte erwarte deshalb keine festen Termine und keinen garantierten Support. Dank der GPL kann jeder das Projekt eigenständig weiterführen.

### Warum die GPL

Ich habe die GNU General Public License (GPL) gewählt, damit dieser gute Wille nicht ausgenutzt wird. Alle dürfen die App nutzen, untersuchen, verändern und weitergeben. Wer eine Version weitergibt, ob verändert oder nicht, muss aber auch deren Quellcode anbieten und allen dieselben Freiheiten einräumen. Geld zu verlangen ist damit nicht verboten. Niemand darf die App aber zu einem geschlossenen Produkt machen und andere aussperren, um daran zu verdienen.

### Wie diese App entstanden ist

Diese App wurde mit KI entwickelt. Die Ideen (Sitzungen, Zeitreise und Reiseverlauf), die Entscheidungen und die Tests auf einem echten Handy stammen von mir. Den größten Teil des Codes, der Tests, der Übersetzungen, der Grafiken und dieser Dokumentation hat **Claude Opus 5.5** (`claude-opus-5-5`), ein KI-Modell von Anthropic, nach meinen Vorgaben geschrieben. Commits nennen das Modell als Mitautor (`Co-Authored-By: Claude Opus 5.5`). Bis zur Veröffentlichung wurde die App privat entwickelt, deshalb beginnt die Historie mit der ersten öffentlichen Version.

**Außer der abschaltbaren Texterkennung enthält die App keine KI.** Für die Suche liest die quelloffene Texterkennung Tesseract mit einem kleinen neuronalen Netz den Text auf deinen Screenshots, ganz auf deinem Handy. Schaltest du sie ab, wird aller erkannte Text gelöscht. Sitzungen beruhen allein auf dem Zeitpunkt der Screenshots, und die App-Namen stammen aus den Dateinamen. Auch die Zeitreise vergleicht nur diese Namen.

### Was geprüft ist und was nicht

- Automatische Tests decken Gruppierung, Zeitreise, Verschieben, Rückgängig, Textsuche, Einstellungen, Sprachen und große Schrift ab. Sie laufen in einer simulierten Android-Umgebung.
- Auf echter Hardware lief die App bisher nur auf einem Samsung Galaxy.
- Den Code hat noch niemand unabhängig geprüft. Wer das tun möchte, ist herzlich willkommen.
- Außer den deutschen wurden die Texte nicht von Muttersprachlern geprüft.

### Download prüfen

Jedes Release ist mit demselben Schlüssel signiert. Der SHA-256-Fingerabdruck des Zertifikats lautet:

```
4f862c0e95e0782d9a8a63b92f9f2edcaa7160ac365ad9324040bee4a99449a3
```

Zum Vergleichen führst du `apksigner verify --print-certs` mit der APK aus. Das Werkzeug gehört zum Android SDK.

## Gut zu wissen

- **Gemischte Themen:** Wenn du zu zwei Dingen gleichzeitig recherchiert hast, landen sie in derselben Sitzung. Wähle Bilder vor dem Verschieben ab oder stelle eine kürzere Pause ein.
- **Quellordner:** Die App liest jeden Ordner namens `Screenshots`. Verschobene Bilder erscheinen nicht mehr in der Liste, per Zeitreise erreichst du sie weiterhin.
- **Leere Ordner:** Android meldet nur Ordner, die Bilder enthalten. Um einen leeren Ordner in `DCIM` zu nutzen, tippe seinen Namen ein.
- <b>Sicherung:</b> Die App verschiebt Bilder und löscht keine. Sichere wichtige Bilder trotzdem vorher, denn auch getestete Software kann Fehler haben. Die Nutzung erfolgt ohne Gewähr, Näheres steht in der [Lizenz](LICENSE).

## Entwicklung

Geschrieben in Kotlin mit Jetpack Compose und Material 3. Neben Googles AndroidX-Bibliotheken und den Bibliotheken von Kotlin selbst wird nur die Texterkennung [Tesseract](https://github.com/tesseract-ocr/tesseract) verwendet, aus dem Quellcode gebaut über [Tesseract4Android](https://github.com/adaptech-cz/Tesseract4Android). Alle Versionen stehen in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

<p align="center"><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/de/code-dark.svg">
  <img src="docs/de/code-light.svg" width="560" alt="So arbeiten die Teile der App zusammen.">
</picture></p>

| Pfad | Zweck |
| --- | --- |
| `data/Session.kt` | Liest Dateinamen und gruppiert Screenshots zu Sitzungen |
| `data/TimeTravel.kt` | Findet ähnliche Screenshots und Ordner, teilt die Zeit in Balken ein |
| `data/Folder.kt` | Ordner und Regeln für neue Ordnernamen |
| `data/MediaRepository.kt` | Einziger Zugang zur Mediendatenbank von Android |
| `data/TextSearch.kt`, `data/TextIndex.kt` | Vereinfacht erkannten Text, findet Treffer trotz kleiner Lesefehler und speichert den Text |
| `ocr/` | Texterkennung mit Tesseract im Hintergrund |
| `data/SettingsRepository.kt` | Aussehen und Sitzungspause; die Sprache speichert Android |
| `MainViewModel.kt` | Laden, Verschieben, Rückgängig |
| `ui/` | Oberfläche mit Compose |

### Bauen und testen

Öffne das Projekt in Android Studio oder führe aus:

```
./gradlew testDebugUnitTest assembleDebug
```

Tesseract liegt als Git-Submodul in `third_party/`. Klone mit `git clone --recurse-submodules` oder führe danach `git submodule update --init` aus. Zum Bauen braucht es das Android NDK.

<details>
<summary><b>Signierte Releases bauen</b></summary>

Lege `release.jks` und eine Datei `keystore.properties` mit `storeFile`, `storePassword`, `keyAlias` und `keyPassword` ins Hauptverzeichnis und führe `./gradlew assembleRelease` aus. Beide Dateien sind von Git ausgeschlossen.

</details>

<details>
<summary><b>Wenn die Tests beim Start abstürzen</b></summary>

Die Oberflächentests nutzen Robolectric. Mit OpenJDK 21 bricht es manchmal vor dem ersten Test mit `Class not found: java/nio/...Buffer` ab. Dann hilft es, die Tests noch einmal zu starten.

</details>

<details>
<summary><b>Eine Sprache hinzufügen</b></summary>

Die Texte stehen in `app/src/main/res/values*/strings.xml`, Standard ist Englisch. Lege einen Ordner für die Sprache an und ergänze ihr Kürzel in `localeFilters` (`app/build.gradle.kts`) und ihren Namen in `ui/SettingsScreen.kt`. Diese README gibt es einmal je Sprache, maßgeblich ist die [englische Fassung](README.md).

</details>

<details>
<summary><b>Die Bilder dieser README aktualisieren</b></summary>

`ReadmeImagesTest` zeichnet die App mit erfundenen Beispielbildern, und [`docs/make_images.py`](docs/make_images.py) macht daraus die Bilder oben. Beide decken alle Sprachen ab.

</details>

### Mitmachen

Fehlerberichte, Ideen, Code-Reviews und bessere Übersetzungen sind willkommen, gern auch auf Deutsch. Bitte denk daran, dass Meldungen öffentlich sind, und hänge keine privaten Screenshots an. [Meldung schreiben](https://github.com/m41z3/screenshot-organizer-android/issues).

## Lizenz

[GPL-3.0-or-later](LICENSE) © 2026 m41z3

Die App enthält außerdem Bibliotheken von Google, JetBrains und anderen sowie Symbole aus Googles Material Icons, alle unter Apache 2.0. Die vollständige Liste steht in der App unter „Einstellungen“, „Lizenzen“.
