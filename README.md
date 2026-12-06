# Jdownloader 2 Black Pink Theme

Schwarze Oberfläche für **JDownloader 2** mit pinker Schrift und Akzenten in **RGB 255, 0, 70 · `#FF0046`**.

**Downloadfenster**

[![Jdownloader 2 Black Pink Theme: Downloadfenster mit Dateinamen und pinker Fortschrittsanzeige](assets/theme-preview.jpg)](assets/theme-preview.jpg)

**Einstellungen**

[![Jdownloader 2 Black Pink Theme: Einstellungen mit pinker Schrift, Checkboxen und Dropdowns](assets/settings-preview.jpg)](assets/settings-preview.jpg)

Beide Originalaufnahmen in **2560 × 1440 Pixeln**. Zum Vergrößern auf das jeweilige Bild klicken.

**[Theme herunterladen (ZIP)](https://github.com/error8x69-ux/Jdownloader-2-Black-Pink-Theme/releases/latest/download/JDownloader-Black-Pink-FF0046.zip)**

## Installation

1. Das ZIP herunterladen und vollständig entpacken.
2. JDownloader über **Datei → Beenden** vollständig schließen.
3. **`Installieren.cmd`** doppelklicken.
4. Falls gefragt, den Ordner auswählen bzw. eingeben, in dem `JDownloader.jar` liegt.
5. JDownloader normal starten.

Die übliche Installation unter `%LOCALAPPDATA%\JDownloader 2` wird automatisch erkannt. Der JDownloader-Ordner muss beschreibbar sein.

## Aussehen

- Schwarze Hintergründe, Menüs, Tabs und Schaltflächen.
- Pinke Schrift einschließlich der Prozentanzeige im Downloadfortschritt.
- Pinke Umrandungen für Dropdowns und inaktive Tabs.
- Leere Checkboxen mit pinkem Rand; aktivierte Checkboxen mit pinker Füllung und schwarzem Häkchen.
- Radiobuttons mit klar unterscheidbaren Zuständen.

Eine von Windows gezeichnete Titelleiste verwendet die Windows-Akzentfarbe des jeweiligen Computers. Programmsymbole behalten teilweise ihre eigenen Farben.

## Rückgängig machen

JDownloader beenden und **`Rueckgaengig.cmd`** starten. Sicherungen liegen im JDownloader-Ordner unter `.black-pink-theme`. Diesen Ordner bis zur Wiederherstellung behalten.

Andere Programmeinstellungen bleiben bei der Wiederherstellung erhalten. Inzwischen aktualisierte Programmdateien werden nicht durch ältere Sicherungen ersetzt.

## Nach JDownloader-Updates

Updates können die Theme-Dateien oder die pinke Prozentanzeige ersetzen. In diesem Fall JDownloader beenden und `Installieren.cmd` erneut ausführen.

## Voraussetzungen und Kompatibilität

- Windows mit Windows PowerShell 5.1 oder neuer.
- Java 8 oder neuer mit `java.desktop`; bevorzugt wird JDownloaders mitgeliefertes Java verwendet.
- JDownloader 2 mit vorhandenem Black-Eye-Theme (`libs/laf/syntheticaBlackEye.jar`).

Geprüft mit Java 25 und den JDownloader-Dateien vom 6. Dezember 2026. Die Hilfsklassen sind für Java 8 kompiliert; ein Test unter Java 8 selbst wurde nicht durchgeführt. Bei einem unbekannten Fortschritts-Renderer bricht die Installation ab, bevor installierte Dateien ersetzt werden.

Geprüft wurden außerdem die Gleichheit der erzeugten Theme-Ressourcen mit der eingerichteten Oberfläche, erneute Installation, Wiederherstellung, Erhalt anderer Einstellungen und der Schutz aktualisierter JAR-Dateien bei der Wiederherstellung.

## Was geändert wird

| Datei | Änderung |
| --- | --- |
| `libs/laf/syntheticaBlackEye.jar` | Farben und Grafiken des vorhandenen Themes |
| `cfg/laf/SyntheticaBlackEyeLookAndFeel.json` | Theme-Farbwerte |
| `cfg/org.jdownloader.settings.GraphicalUserInterfaceSettings.json` | Theme-Auswahl `lookandfeeltheme = BLACK_EYE` |
| `JDownloader.jar` | Ausschließlich die Standard-Schriftfarbe in `ExtProgressColumn.getDefaultForeground()` |

Die Theme-Dateien werden aus der lokal vorhandenen Installation erzeugt. JDownloader- oder Synthetica-JARs werden in diesem Repository nicht verteilt. Das Werkzeug benötigt keine Netzwerkverbindung und sendet keine Daten.

## Manueller Aufruf

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Theme.ps1 -JDownloaderPath 'D:\Programme\JDownloader 2'
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Theme.ps1 -Action Restore -JDownloaderPath 'D:\Programme\JDownloader 2'
```

Optional lässt sich mit `-JavaPath 'C:\Pfad\zu\java.exe'` ein Java-Laufzeitpfad angeben. Die Startdateien ändern die PowerShell-Ausführungsrichtlinie ausschließlich für ihren gestarteten Prozess.

## Quellcode und Build

Die Java-Quelltexte liegen in [`src/`](src), die kompilierten Hilfsklassen in [`tools/`](tools). Zum Neubauen wird ein JDK ab Version 9 benötigt:

```powershell
.\Build.ps1 -JavacPath 'C:\Pfad\zum\JDK\bin\javac.exe'
```

## Lizenz

Die Skripte und Hilfsklassen dieses Projekts stehen unter der [MIT-Lizenz](LICENSE). JDownloader und Synthetica behalten ihre jeweiligen eigenen Lizenzen. Dieses Projekt ist ein unabhängiges Community-Theme.
