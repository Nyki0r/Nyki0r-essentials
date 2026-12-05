# Nyki0r Essentials (Minecraft 1.21.11, Fabric)

Hub-Menü im Frost-Glas-Look mit Kacheln (Bild + Text + Hover-Effekt). Aktuell enthalten:

1. **DROP GUARD** – schützt Item-Typen vor versehentlichem Wegwerfen (Q-Taste und Inventar).
   - **Items hinzufügen:** scrollbares Raster mit allen Items, Suche, Filter „Geschützt“, Liste der geschützten Items rechts.
   - Item in der Hand schützen/freigeben, Drop Guard an/aus.

Hub öffnen: Taste **N** (änderbar unter Steuerung → Nyki0r Essentials).

## Variante A: lokal bauen
Voraussetzungen: **JDK 21**, Internet.
```
gradle wrapper --gradle-version 9.2.1     # einmalig, falls kein ./gradlew vorhanden
./gradlew build                            # Windows: gradlew.bat build
```
Fertige Datei: `build/libs/nyki0r-essentials-1.1.0+mc1.21.11.jar` (nicht die `-sources.jar`).

## Variante B: ohne Installation, mit GitHub Actions
1. Auf github.com ein neues Repository anlegen (public).
2. Den **Inhalt** dieses Ordners hochladen (inkl. `.github/workflows/build.yml`).
3. Reiter **Actions** → Workflow „build“ läuft automatisch → nach ~2-3 Minuten unter **Artifacts** die Jar herunterladen (kommt als Zip, darin liegt die Jar).

Benötigt im Spiel: Fabric Loader 0.18.1+ und Fabric API für 1.21.11.

## Neues Feature ergänzen
In `HubScreen.addTiles()` eine weitere `Tile` hinzufügen (Nummer, Name, Beschreibung, Bild, Akzentfarbe, Aktion).
