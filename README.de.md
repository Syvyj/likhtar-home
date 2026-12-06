<a href="README.md"><img src="docs/langs/en.svg" alt="English"></a> <a href="README.uk.md"><img src="docs/langs/uk.svg" alt="Українська"></a> <a href="README.de.md"><img src="docs/langs/de-on.svg" alt="Deutsch"></a> <a href="README.es.md"><img src="docs/langs/es.svg" alt="Español"></a> <a href="README.fr.md"><img src="docs/langs/fr.svg" alt="Français"></a> <a href="README.zh-CN.md"><img src="docs/langs/zh-CN.svg" alt="简体中文"></a> <a href="README.hi.md"><img src="docs/langs/hi.svg" alt="हिन्दी"></a>

<img src="docs/stats/de.svg" alt="Likhtar Home">

[![Sterne](https://img.shields.io/github/stars/Syvyj/likhtar-home?style=flat-square&labelColor=27231E&color=4A4238&label=Sterne)](https://github.com/Syvyj/likhtar-home/stargazers) [![Version](https://img.shields.io/github/v/release/Syvyj/likhtar-home?style=flat-square&labelColor=27231E&color=4A4238&label=Version)](https://github.com/Syvyj/likhtar-home/releases/latest)

![Likhtar Home — Ihr Fernseher. Ihr Zuhause.](docs/readme-hero-en.webp)

# Likhtar Home

Eine ruhige Startseite für Android TV und Google TV. Ihre Filme, Spiele und Apps griffbereit, ohne Ablenkung.

[Funktionen entdecken ↓](#fühlen-sie-sich-wie-zu-hause) · [Installation ↓](#installation) · [Website](https://likhtar.syvyj.dev/de/)

Android TV / Google TV · Android 7.0+ · GPL-3.0

## Fühlen Sie sich wie zu Hause

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/06-likhtaryk.png" alt="Likhtaryk — Ihre Serien und eine Empfehlung für heute Abend"></td><td width="50%"><strong>Likhtaryk — Ihre Serien und eine Empfehlung für heute Abend</strong><br><br>Behält Ihre Serien im Blick: neue Folgen, was diese Woche läuft und einen vollständigen Kalender. Wählen Sie Format und Stimmung für Empfehlungen für heute Abend; Sie können auch Ihre eigene KI anbinden.</td></tr></table>

<table><tr><td width="50%"><strong>Kino und Ihre Streamingdienste</strong><br><br>Entdecken Sie Neuerscheinungen, Reihen nach Stimmung und Streamingkataloge; ein Tastendruck öffnet den Titel direkt in der jeweiligen App.</td><td width="50%"><img src="docs/screenshots/1920x1080/02-cinema-hero.png" alt="Kino und Ihre Streamingdienste"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/18-games.png" alt="Auch Spiele finden ihren Platz"></td><td width="50%"><strong>Auch Spiele finden ihren Platz</strong><br><br>Über 2.900 Spiele von Boosteroid, GeForce NOW und Xbox Cloud, jeweils mit eigener Seite: Streamingdienst, zugehöriger Store sowie Unterstützung für Koop und Gamepads. Ihre ROMs erscheinen über RetroArch in denselben Reihen.</td></tr></table>

<table><tr><td width="50%"><strong>Filme und Ihre Mediatheken</strong><br><br>Binden Sie Ihre Mediatheken aus Jellyfin und Plex ein, samt synchronisierter „Weiterschauen“-Reihe; auch DLNA und SMB werden unterstützt.</td><td width="50%"><img src="docs/screenshots/1920x1080/08-title.png" alt="Filme und Ihre Mediatheken"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/09-live-tv.png" alt="Live-TV aus Ihrer Playlist"></td><td width="50%"><strong>Live-TV aus Ihrer Playlist</strong><br><br>Fügen Sie M3U und XMLTV hinzu, um Sender, Gruppen und die Programmübersicht auf Ihrem Fernseher zu sehen.</td></tr></table>

<table><tr><td width="50%"><strong>Smart Home vom Sofa aus</strong><br><br>Steuern Sie Ihre Räume und Geräte in Home Assistant mit der Fernbedienung oder Ihrem eigenen Sprachassistenten.</td><td width="50%"><img src="docs/screenshots/1920x1080/16-smart-home.png" alt="Smart Home vom Sofa aus"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/15-from-phone-qr.png" alt="Tippen Sie einfach auf dem Smartphone"></td><td width="50%"><strong>Tippen Sie einfach auf dem Smartphone</strong><br><br>Scannen Sie einen QR-Code, um Bereiche anzuordnen, Passwörter und Adressen einzugeben oder Dateien und Links zu senden.</td></tr></table>

[Alle Funktionen und Screenshots →](docs/features.md)

## Installation

### Vom Smartphone aus (am einfachsten)

1. Auf dem Fernseher: Öffnen Sie *Einstellungen → System → Info* und drücken Sie bei *Android TV-Betriebssystem-Build* siebenmal auf OK. Aktivieren Sie dann unter
   *Entwickleroptionen* die Option *USB-Debugging* (auf manchen Fernsehern heißt sie *Netzwerk-Debugging*).
2. Installieren Sie auf einem Android-Smartphone im selben WLAN den [**Likhtar Installer**](https://github.com/Syvyj/likhtar-home/releases/latest/download/likhtar-installer.apk).
   Tippen Sie auf *Fernseher suchen*, dann auf *Installieren*, und erlauben Sie das Debugging, wenn der Fernseher danach fragt.
3. Likhtar öffnet sich auf dem Fernseher und bietet an, Ihre Startseite zu werden. Fertig.

Fernseher, die drahtloses Debugging nur mit Kopplung erlauben, werden vom Installer noch nicht unterstützt; verwenden Sie
den klassischen Weg.

### Oder auf dem klassischen Weg

1. Laden Sie [**likhtar-home.apk**](https://github.com/Syvyj/likhtar-home/releases/latest/download/likhtar-home.apk) herunter und installieren Sie die Datei mit der App *Downloader*, von
   einem USB-Stick oder mit `adb install likhtar-home.apk`.
2. Öffnen Sie Likhtar Home und folgen Sie der Aufforderung, es als Startseite festzulegen. Google TV versucht nachdrücklich,
   seinen eigenen Launcher beizubehalten. Deshalb führt Likhtar Sie direkt auf dem Fernseher durch eine einmalige Einrichtung —
   ganz ohne Computer.

| Sie möchten … | So geht’s |
|---|---|
| Es einfach ausprobieren | Installieren und öffnen Sie es wie jede andere App. Am Fernseher ändert sich nichts. |
| Es als Startseite festlegen | Drücken Sie in der App auf *Likhtar als Startseite festlegen*. Eine Bestätigung auf dem Fernseher, kein Computer nötig. |
| Zur ursprünglichen Startseite zurückkehren | *Einstellungen → Startseite → HOME-Taste → Ursprüngliche Startseite wiederherstellen.* Ein Tastendruck. |

Funktioniert auf Fernsehern und Boxen mit Android TV oder Google TV ab Android 7.0. Die Oberfläche ist
für 1080p ausgelegt und skaliert auf 720p und 4K. Wie eine andere App zur Startseite wird, hängt
vom Hersteller ab. Der Wechsel kann sich auf Ihrem Gerät daher etwas anders verhalten. Siehe [Unterstützte Geräte](#unterstützte-geräte).

## Sicher ausprobieren, einfach rückgängig machen

Der Wechsel der Startseite auf Google TV kann verunsichern. Deshalb erfahren Sie hier genau, was dabei passiert.

- **Es wird nichts deinstalliert.** Likhtar legt sich als Startseiten-App fest und *deaktiviert* den
  ursprünglichen Google-TV-Launcher samt Einrichtungsassistenten — beide bleiben installiert. Alles andere bleibt unverändert.
- **Die Verbindung bleibt auf dem Fernseher.** Der Wechsel nutzt die eigene Debugging-Verbindung des Fernsehers
  (`127.0.0.1`), deshalb sind weder Computer noch Kabel nötig. Sie bestätigen dies einmal auf dem Bildschirm.
- **Ihr WLAN wird zuerst geprüft.** Falls ein gespeichertes Netzwerk zu einer App gehört, die deaktiviert würde, setzt Likhtar
  den Vorgang nicht fort — durch das Deaktivieren könnte Ihre WLAN-Verbindung verloren gehen.
- **Mit einer Taste zurück.** *Einstellungen → Startseite → HOME-Taste → Ursprüngliche Startseite wiederherstellen* aktiviert
  alles in umgekehrter Reihenfolge wieder.
- **Absicherung bei Abstürzen.** Stürzt Likhtar innerhalb von fünf Minuten dreimal ab, versucht es,
  die Startseite selbstständig an den ursprünglichen Launcher zurückzugeben. Das fängt typische Absturzschleifen ab, aber nicht
  jeden möglichen Fehler. Die oben genannte Taste bleibt daher der Weg zurück.

> ⚠️ **Drücken Sie vor der Deinstallation von Likhtar zuerst auf *Ursprüngliche Startseite wiederherstellen*.** Android gibt einer
> App während ihrer Deinstallation keine Möglichkeit, ihre Änderungen rückgängig zu machen.

### Deinstalliert und jetzt ist der Bildschirm schwarz?

Nichts ist kaputt: Die ursprüngliche Startseite ist nur deaktiviert, deshalb kann der Fernseher keine Startseite anzeigen.
Aktivieren Sie sie auf einem dieser Wege wieder:

<details>
<summary><b>Die drei Wege zurück anzeigen</b></summary>


1. **Ohne Computer.** Öffnen Sie die Einstellungen des Fernsehers — sagen Sie zum Assistant *„Einstellungen öffnen“* (über die
   Mikrofontaste) oder drücken Sie die Taste ⚙ für Einstellungen, falls Ihre Fernbedienung eine hat. Gehen Sie zu *Apps → Alle
   Apps anzeigen → System-Apps anzeigen*, öffnen Sie **Google TV Home** und **Google TV Setup** (die Namen unterscheiden sich
   je nach Hersteller etwas) und wählen Sie jeweils **Aktivieren**. Drücken Sie danach HOME oder starten Sie den Fernseher neu.
2. **Von einem Computer** im selben Netzwerk aus — USB-Debugging ist weiterhin aktiviert:
   ```bash
   adb connect <TV address>:5555
   adb shell pm enable com.google.android.tungsten.setupwraith
   adb shell pm enable com.google.android.apps.tv.launcherx
   ```
   Bestätigen Sie die Debugging-Anfrage auf dem Fernseher, falls sie erscheint.
3. **Oder installieren Sie Likhtar erneut** (`adb install likhtar-home.apk`), öffnen Sie es, drücken Sie auf *Ursprüngliche Startseite
   wiederherstellen* und deinstallieren Sie es erst danach.

</details>

## Datenschutz, verständlich erklärt

- Ihr Verlauf, Ihre Listen, Profile, PINs und Einstellungen bleiben auf dem Fernseher.
- Schlüssel, Tokens, Passwörter und Playlist-Adressen werden verschlüsselt gespeichert.
- Filmdaten stammen von TMDB und werden über ein kleines Likhtar-Gateway mit reinem Lesezugriff abgerufen. Sie müssen daher keinen API-Schlüssel
  einfügen. Wie jede Website sieht es Ihre IP-Adresse sowie die abgefragten Titel und Suchanfragen — aber
  weder Ihren Verlauf, Ihre Listen und Einstellungen noch Ihre Anfragen an die KI. Normale Anfragen werden nicht protokolliert.
- Alle Einzelheiten: [docs/privacy-policy.md](docs/privacy-policy.md).

## KI nach Ihren Vorstellungen (optional)

Binden Sie ein KI-Modell an und sagen Sie einfach, worauf Sie Lust haben: *„Etwas wie Interstellar, aber
leichter“*, *„eine gemütliche Serie für ein verregnetes Wochenende“*, *„was kann ich mit einem siebenjährigen Kind schauen“*. Likhtaryk
antwortet mit einer Empfehlung, einer kurzen Begründung und einer Reihe mit Alternativen.

**Ein KI-Filmberater, der in jedem Land funktioniert, kein Google-Konto braucht und das Modell Ihrer
Wahl nutzt** — in Ihrer Sprache, auf jedem Fernseher und jeder Box mit Android TV, nicht nur auf den neuesten Fernsehern in wenigen Ländern.

- **Ihr Schlüssel, Ihr Modell.** Nutzen Sie Ihren eigenen API-Schlüssel für **Anthropic Claude, OpenAI, Google Gemini oder
  OpenRouter** — oder verbinden Sie Likhtar mit einem Modell auf Ihrem eigenen Computer (**Ollama, LM Studio**),
  kostenlos und vollständig privat.
- **Auf dem Smartphone eingegeben**, per QR-Code eingelesen und auf dem Fernseher verschlüsselt gespeichert — mit einem Schlüssel aus dem Android
  Keystore, der das Gerät nie verlässt.
- **Direkt zum Anbieter.** Ihre Anfrage geht direkt an den KI-Anbieter Ihrer Wahl. Der Server von Likhtar
  erhält sie nicht.
- **Wir prüfen jeden Titel.** Jeder Vorschlag wird vor der Anzeige anhand von Titel und Jahr mit TMDB
  abgeglichen. So schafft es kein vom Modell erfundener Film auf den Bildschirm.
- **Staffelrückblicke.** Fragen Sie vor Staffel 3 nach einer kurzen Zusammenfassung von Staffel 2, erstellt aus den
  Folgenbeschreibungen — ohne Spoiler über Ihren aktuellen Stand hinaus.

Auch ohne angebundene KI funktioniert Likhtaryk: Empfehlungen nach Format und Stimmung stammen aus kuratierten Karten,
und die Suche läuft über TMDB.

## Häufige Fragen

**Ist es kostenlos?** Ja, und quelloffen unter GPL-3.0. Keine Abos, keine kostenpflichtige Version.

**Brauche ich einen Server oder Computer?** Nein. Die öffentliche Version funktioniert eigenständig; Filmdaten werden über ein
kleines Gateway mit reinem Lesezugriff abgerufen. Einen Computer brauchen Sie nur, wenn Sie die App mit `adb` installieren möchten.

**Spielt es selbst Filme ab?** Nein. Likhtar zeigt, was wo verfügbar ist, und öffnet dann die offizielle
App — Netflix, Disney+, YouTube oder den Player Ihres Anbieters. Live-TV spielt die Playlist ab, die *Sie* hinzufügen.

**Brauche ich ein KI-Abo?** Nein. Empfehlungen nach Stimmung, die Suche und alle Bereiche funktionieren ohne KI. Mit
Ihrem eigenen Modell kommen nur frei formulierte Anfragen und Staffelrückblicke hinzu — und ein lokales Modell kostet nichts.

**Können Google-TV-Updates die Funktion beeinträchtigen?** Ein Systemupdate kann den ursprünglichen Launcher wieder aktivieren. Beim
nächsten Start übernimmt Likhtar die Startseite automatisch wieder — solange USB-Debugging noch aktiviert ist. Ihre
Einstellungen bleiben immer unverändert.

**Muss USB-Debugging aktiviert bleiben?** Nur wenn Sie diese automatische Wiederherstellung nach Updates möchten. Wenn Sie es
deaktivieren, bleibt Likhtar Ihre Startseite; nach einem Update drücken Sie erneut auf *Als Startseite festlegen*
(Einstellungen → Startseite → HOME-Taste).

**Wie spiele ich meine eigenen Spiele?** Siehe [docs/games.md](docs/games.md). Likhtar enthält keine Spiele und lädt auch keine herunter.

**Welche Sprachen gibt es?** Die Oberfläche richtet sich nach Ihrem Fernseher: Englisch oder Ukrainisch.

## Unterstützte Geräte

Likhtar Home läuft auf Fernsehern und Boxen mit Android TV oder Google TV ab Android 7.0. Die
folgenden Geräte sind Beispiele, auf denen wir es getestet haben. Auch andere Geräte können funktionieren.

| Gerät | Android | Status |
|---|---|---|
| Skyworth / RockTek Google-TV-Box (4K) | 14 | Seit August 2026 täglich im Einsatz |
| Google-TV-Emulator in Android Studio | 14 | Bei jeder Veröffentlichung |

Nutzen Sie es auf einem anderen Fernseher oder einer anderen Box? [Erstellen Sie ein Issue](https://github.com/Syvyj/likhtar-home/issues) mit dem Modell und Angaben dazu, was funktioniert hat und was nicht — das hilft uns, Besonderheiten zu beheben und die Liste zu erweitern.

## Für Entwickler

Fehlermeldungen, Geräteberichte, Korrekturen und Übersetzungen sind willkommen: siehe [CONTRIBUTING.md](CONTRIBUTING.md)
und [Issues](https://github.com/Syvyj/likhtar-home/issues).

### Aus dem Quellcode bauen

Voraussetzungen: Android Studio (aktuelle stabile Version), JDK 17.

```bash
./gradlew assemblePlayDebug        # public build, debug
./gradlew assemblePlayRelease      # public build, release (needs your own key, see below)
./gradlew testPlayDebugUnitTest lintPlayRelease
```

Optional in einer lokalen `.env` (niemals committen):

```properties
TMDB_key=your-tmdb-api-key            # use TMDB directly instead of the gateway
LIKHTAR_KEYSTORE=/path/to/release.jks # required for release builds: your own key
LIKHTAR_KEYSTORE_PASSWORD=…
LIKHTAR_KEY_ALIAS=…
LIKHTAR_KEY_PASSWORD=…
```

Das Projekt ist aufgeteilt in `app`, `core/*` (Designsystem, Daten, Katalog, TV, Smart Home,
Hintergründe) und `feature/*` (ein Modul pro Bildschirm).

## Die Geschichte hinter Likhtar

Likhtar erscheint zu einer Zeit, in der alle darüber sprechen, ihren Fernseher zu befreien. Doch dort nahm es nicht seinen Anfang,
und es begann auch nicht als Launcher. Es wuchs mit jedem kleinen Ärgernis, auf einem echten Fernseher in einem echten Wohnzimmer.

| Wann | Was geschah |
|---|---|
| **Jan. 2026** | *Studios Master*: ein kleines Plugin für die Medien-App Lampa, das TMDB-Sammlungen großer Studios und Streamingdienste in deren Seitenleiste zusammenführte. Nur Metadaten, etwa 400 Zeilen JavaScript. |
| **März 2026** | *Likhtar* entsteht — eine eigene Startseite für diese App mit großem Banner, Titellogos und Kennzeichnungen, mit Schwerpunkt auf ukrainischsprachigen Inhalten. |
| **5. Aug. 2026** | *Likhtaryk*, der Assistent für Filmempfehlungen, wird innerhalb des Plugins entwickelt — zunächst mit einem lokalen Modell auf einem Heim-PC. |
| **11. Aug. 2026** | Das Plugin stößt an die Grenzen der fremden App. Erster Commit eines nativen Android-TV-Launchers in Kotlin und Compose. |
| **12. Aug. 2026** | Live-TV mit einem richtigen Senderraster und einer Programmübersicht sowie der Bereich Kino mit einem TMDB-Katalog. |
| **Sept. 2026** | Der Bereich Reality-Shows, Titelseiten mit Folgen und Filmreihen, eine von Grund auf erneuerte Fokussteuerung für die Fernbedienung. Likhtaryk erhält eine eigene Seite. |
| **20. Okt. 2026** | Eine öffentliche Version, die keinen eigenen Heimserver braucht, und Einstellungen per QR-Code vom Smartphone aus. |
| **23. Okt. 2026** | Eigene KI anbinden, verschlüsselte Zugangsdaten und diese README-Datei. |
| **29. Okt. 2026** | Den Fernseher vom Smartphone aus einrichten und eine Smartphone-App, die Likhtar über WLAN installiert. |

Die Anfänge sind weiterhin öffentlich: [das ursprüngliche Plugin auf GitHub](https://github.com/Syvyj/studios_4lampa).
Dieses Repository beginnt mit der ersten öffentlichen Veröffentlichung des Launchers neu.

## Mehr vom Autor

[![Dropyk](https://raw.githubusercontent.com/Syvyj/Syvyj/main/assets/dropyk-card.png)](https://dropyk.syvyj.dev)

**Dropyk.** Dateien und Links mit einem Scan vom Smartphone auf den Fernseher. Und [Quick Share auf dem Mac](https://github.com/Syvyj/dropyk-mac). [Website](https://dropyk.syvyj.dev) · [GitHub](https://github.com/Syvyj/dropyk-android)

[![Shotleaf](https://raw.githubusercontent.com/Syvyj/Syvyj/main/assets/shotleaf-card.png)](https://shotleaf.syvyj.dev)

**Shotleaf.** Screenshots, Zwischenablageverlauf und Textbausteine in der Mac-Menüleiste. [Website](https://shotleaf.syvyj.dev) · [GitHub](https://github.com/Syvyj/shotleaf)

## Unterstützen

Likhtar ist kostenlos und bleibt es. Wenn es Ihre Abende etwas angenehmer gemacht hat, können Sie einen Beitrag leisten:
[Ko-fi](https://ko-fi.com/syvyj) · [Buy Me a Coffee](https://buymeacoffee.com/syvyj) ·
[Monobank-Spendentopf](https://send.monobank.ua/jar/5juJPj142b). Dieselben Links finden Sie auf der
[Website](https://likhtar.syvyj.dev/#support) und als QR-Code unter *Einstellungen → Info → Autor unterstützen*.

## Danksagungen

- Daten und Bilder zu Filmen und Serien: [TMDB](https://www.themoviedb.org). Dieses Produkt nutzt die TMDB API,
  wird aber von TMDB weder unterstützt noch zertifiziert. Angaben zur Streamingverfügbarkeit: JustWatch über TMDB.
- Wetter: [Open-Meteo](https://open-meteo.com) (CC BY 4.0).
- Spielecover und Screenshots: [libretro-thumbnails](https://github.com/libretro-thumbnails). Die Namen und App-Symbole von Boosteroid,
  Xbox, GeForce NOW und PlayStation gehören ihren jeweiligen Eigentümern und verlinken lediglich auf deren Apps.
- Der ADB-Client auf dem Gerät, der Likhtar als Startseite festlegt, wurde aus
  [Free My TV](https://github.com/simbasjungles/free-my-tv) (MIT) portiert.
- Schriftarten: Manrope, JetBrains Mono, Oswald (SIL OFL 1.1).
- Alle Komponenten von Drittanbietern und ihre Lizenzen sind in der App unter *Einstellungen → Info* und in
  [NOTICE.md](NOTICE.md) aufgeführt.

## Lizenz

Copyright © 2026 Syvyj. Likhtar Home ist freie Software unter der [GNU General Public License v3.0](LICENSE).

Der Name „Likhtar Home“ und das Laternenlogo fallen nicht unter die GPL. Sie können den Code gerne forken. Geben Sie Ihrem Fork aber bitte einen eigenen Namen und ein eigenes Symbol, damit er sich vom Original unterscheiden lässt.

In der Ukraine entwickelt, für Wohnzimmer überall. Gelistet im [CleanYourTV Showcase](https://github.com/Gathin23/cleanyourtv/blob/main/SHOWCASE.md).
