# Datenschutzerklärung

[English](PRIVACY.md) · Stand: 17. Dezember 2026

Diese Erklärung gilt für die Android-App **Screenshot Organizer** und ihre Projektseite auf GitHub. Entwickler und Kontakt: [m41z3](https://github.com/m41z3).

## Kurz gesagt

Die App arbeitet vollständig auf deinem Handy. Sie hat keine Internetberechtigung, kein Nutzerkonto, keine Werbung, keine Nutzungsanalyse und keine Absturzberichte. Der Entwickler erhält keine Daten aus der App und hat keinen Zugriff auf deine Bilder.

## Was die App auf deinem Handy verarbeitet

| Daten | Zweck | Speichert die App sie? |
| --- | --- | --- |
| Dateiname, Ordner, Zeitpunkt und interne Nummer deiner Bilder | Screenshots zu Sitzungen gruppieren, Screenshots derselben App finden und Ordner auflisten | Nein, sie werden jedes Mal neu gelesen |
| Die Bilder selbst | Vorschau und Großansicht anzeigen | Nein, nur im Arbeitsspeicher |
| Bis zu vier zuletzt genutzte Ordner | Beim Verschieben vorschlagen | Ja, auf deinem Handy |
| Einstellungen wie Design und Sitzungspause sowie schon gesehene Hinweise | Deine Auswahl merken | Ja, auf deinem Handy |
| In deinen Screenshots erkannter Text (abschaltbar, anfangs an) | Screenshots über ihren Text finden | Ja, auf deinem Handy und verschlüsselt (AES-256-GCM, Schlüssel im Android-Keystore), bis du die Texterkennung abschaltest |

Beim Verschieben ändert Android den Ordner der Bilder. Die Bilder selbst werden nicht verändert. Außer der abschaltbaren Texterkennung wertet die App nicht aus, was auf deinen Bildern zu sehen ist, und sie trifft keine automatisierten Entscheidungen über dich. Die Texterkennung (Tesseract) läuft vollständig auf deinem Handy, auch im Hintergrund, und sendet nichts. Du kannst sie in den Einstellungen jederzeit abschalten, dann wird aller erkannte Text gelöscht.

Gespeicherte Einstellungen und erkannter Text sind von der Cloud-Sicherung von Android ausgenommen und werden beim Deinstallieren gelöscht. Beim Umzug auf ein neues Handy kann das Übertragungsprogramm des Herstellers sie direkt kopieren. Verschobene Bilder bleiben, wo sie sind.

## Berechtigungen

- **Fotos (alle Bilder):** nötig, um Screenshots und Ordner anzuzeigen.
- **Standort in Fotos:** Android verlangt ihn zusammen mit der Medienverwaltung, damit Bilder ohne Rückfrage verschoben werden können. Die App liest keine Standorte aus.
- **Medienverwaltung:** freiwillig, erspart die Rückfrage vor jedem Verschieben.
- **Benachrichtigungen:** freiwillig, zeigen den Fortschritt der Texterkennung, solange sie im Vordergrund läuft.

Du kannst alle Berechtigungen jederzeit in den Android-Einstellungen entziehen.

## Wann Daten die App verlassen

Nur wenn du es auslöst:

- **In Galerie öffnen** übergibt das gewählte Bild an die App, die es öffnet. Dann gilt deren Datenschutzerklärung.
- **Quellcode, Problem melden und Datenschutz** öffnen GitHub in deinem Browser. Die App gibt mit dem Link keine Daten weiter.

## GitHub

Downloads, Projektseite und Meldungen (Issues) betreibt GitHub. GitHub verarbeitet dabei in eigener Verantwortung Daten wie deine IP-Adresse. Näheres steht in der [Datenschutzerklärung von GitHub](https://docs.github.com/de/site-policy/privacy-policies/github-general-privacy-statement).

Wenn du eine Meldung schreibst, sind dein Nutzername und dein Text öffentlich. Der Entwickler nutzt sie nur, um dein Anliegen zu bearbeiten (Art. 6 Abs. 1 Buchst. f DSGVO, berechtigtes Interesse an der Verbesserung der App). Bitte veröffentliche keine privaten Screenshots oder personenbezogenen Daten, auch nicht von anderen.

## Deine Rechte

Da der Entwickler keine Daten aus der App erhält, gibt es zu deiner Nutzung nichts, worüber er Auskunft geben oder was er berichtigen oder löschen könnte. Für Meldungen auf GitHub kannst du Auskunft, Berichtigung, Löschung oder Einschränkung verlangen und der Verarbeitung widersprechen. Eigene Beiträge kannst du auch selbst bearbeiten. Außerdem hast du das Recht, dich bei einer Datenschutzaufsichtsbehörde zu beschweren.

Für Fragen zum Datenschutz [öffne eine Meldung](https://github.com/m41z3/screenshot-organizer-android/issues) ohne persönliche Angaben. Bei Bedarf vereinbaren wir einen privaten Weg.

## Änderungen

Ändert sich das Verhalten der App, wird auch diese Erklärung angepasst. Alle früheren Fassungen bleiben im [Verlauf](https://github.com/m41z3/screenshot-organizer-android/commits/main/PRIVACY.de.md) sichtbar.
