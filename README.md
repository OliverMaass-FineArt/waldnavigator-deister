# WaldNavigator Deister

**Version 1.0.0-beta.1 — unabhängiger Android-Teststand**

Ein ruhiger, offlinefähiger Wegweiser zu den RuheBiotopen des RuheForsts Deister. Keine offizielle App, keine Werbung, kein Konto. Die Anwendung benötigt zur Laufzeit keine Internetverbindung. Der APK-Build selbst benötigt Internet für Gradle und Android SDK.

## Schnellstart: APK mit GitHub Actions erstellen

1. ZIP vollständig entpacken. Der Projektordner enthält `app`, `tests`, `quellen`, `.github`, `settings.gradle` und `build.gradle`.
2. Auf GitHub ein **privates** Repository erstellen, z. B. `waldnavigator-deister`. Noch nicht öffentlich machen: die Nutzungsrechte der RuheBiotopdaten sind nicht geklärt.
3. Den Inhalt des Projektordners (nicht einen zusätzlichen übergeordneten Ordner) in den Repository-Stamm hochladen. Besonders wichtig: `.github/workflows/android.yml` muss erhalten bleiben. GitHub Desktop oder Git sind zuverlässiger als ein Browser-Upload.
4. Auf GitHub `Actions → Android APK → Run workflow → Run workflow` auswählen. Ein Push auf `main` oder `master` startet den Build ebenfalls.
5. Nach erfolgreichem Lauf unten im Lauf unter `Artifacts` auf `WaldNavigator-Deister-1.0.0-beta.1` klicken. ZIP entpacken, `app-debug.apk` auf das Android-Telefon kopieren und installieren. Gegebenenfalls die Installation aus dieser Quelle erlauben.

Kein Android Studio, kein API-Key, keine GitHub-Secrets für den ersten Testbuild erforderlich. Der Workflow installiert Gradle 8.9 und SDK 35, verwendet JDK 17 und AGP 8.7.3. Er prüft die Daten, führt die Navigationstests aus, baut und lintet die APK, kontrolliert die eingebetteten Dateien, die Signatur und das Fehlen der Internet-Berechtigung. Bei Fehlern siehe die jeweilige Step-Ausgabe. **Der Workflow wurde hier nicht auf GitHub ausgeführt, der vollständige Android-Build konnte mangels SDK/Netzzugang nicht lokal getestet werden.**

### Upload per Git (Windows PowerShell, Git installiert)

Im entpackten Projektordner ausführen; URL durch die deines leeren privaten Repositories ersetzen:

```powershell
git init -b main
git add .
git commit -m "Initialer WaldNavigator Android Teststand"
git remote add origin https://github.com/DEIN-NAME/waldnavigator-deister.git
git push -u origin main
```

Falls Git nach Name und E-Mail fragt, die eigene Git-Konfiguration setzen. Niemals Zugriffstoken oder Kennwörter in die Projektdateien schreiben.

### Wiederholte Testbuilds installieren

Ohne eigene Testsignatur generieren frische CI-Runner möglicherweise unterschiedliche Debug-Schlüssel. Android lehnt dann ein Update über die alte APK ab. Deinstallieren und neu installieren funktioniert, entfernt aber gespeicherte Favoriten. Optional kann ein eigener, dauerhaft gesicherter Debug-Schlüssel über das Repository-Secret `DEBUG_KEYSTORE_BASE64` eingebunden werden. Standard-Debug-Keystore: Alias `androiddebugkey`, Store-/Key-Passwort `android`. Mit lokal installiertem JDK z. B.:

```powershell
keytool -genkeypair -keystore debug.keystore -storetype JKS -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\debug.keystore))) | Set-Clipboard
```

Den Inhalt der Zwischenablage in GitHub unter `Settings → Secrets and variables → Actions → New repository secret` einfügen, Name `DEBUG_KEYSTORE_BASE64`. Schlüssel sicher außerhalb des Repositories aufbewahren. Nicht im Repo veröffentlichen. Er muss von Anfang an konsistent verwendet werden. Vor öffentlicher Verteilung wird ein eigener Release-Signaturprozess benötigt; dieser ist nicht Bestandteil des Beta-Workflows.

## Funktionen

- 3.072 originale RuheBiotope, inklusive Buchstabenkennungen und R1–R12; keine synthetischen Bäume.
- Native Android-Oberfläche, keine WebView und keine externen Kartenbibliotheken.
- Nordorientierte Vektorkarte mit 72 tatsächlichen OSM-Wegobjekten, 38 vorhandenen Flächen und 25 Orientierungspunkten. Keine erfundene Waldflächenbegrenzung.
- Zoom, Verschieben, Doppeltipp, Auswahl auf Karte, Ziel fokussieren, Gesamtübersicht.
- Lokale Suche nach Nummer, Label und Art, exakte Nummer zuerst; Favoriten, zuletzt gewähltes Ziel lokal gespeichert.
- GPS nur bei geöffneter App und nach Freigabe. Letzte gültige Position mit Genauigkeit; Live-Daten älter als 30 Sekunden werden verworfen. Keine Standortchronik.
- Luftlinie und geografische Himmelsrichtung zum Ziel, auch wenn keine Route möglich ist. Kein Gerätekompass, keine Sprachansagen.
- Fußwegrouting über 501 reale OSM-Segmente mittels Dijkstra, gerichtete Kanten, getrennte Komponenten, Annäherung an kartierte Wege. Start maximal 35 m, Ziel maximal 50 m vom Wegenetz entfernt. Berechnung bei jeder neuen GPS-Position, nur bei Genauigkeit ≤25 m. Parkplatzvorschau ohne GPS.
- Die blaue Linie zeigt nur den kartierten Abschnitt. Nicht geroutete Start- und Zielabstände werden als solche angezeigt. Keine Route quer durch Ruhestätten, keine erfundenen Abbiegungen.
- Keine `INTERNET`-Berechtigung, kein Backend, kein Tracking. Android 8 (API 26) bis neuere Versionen; kompakte Hoch- und Querformatansicht. Erhöhte Schriftgrößen noch im Gerätetest prüfen.

## Grenzen & Veröffentlichung

- Der Bestand ist vollständig bezogen auf die bereitgestellte RuheVis-Datei, nicht zwingend auf den heutigen Betreiberbestand. 1407 und 3057 fehlen in der Quelle; sie werden nicht ergänzt. 347 Arten stehen als `unbekannt` in der Quelle.
- Koordinatenumrechnung basiert auf angenommener Quelle EPSG:31467. Die Metadaten dokumentieren die Transformation; genaue Quelle und Stichproben vor Ort durch den RuheForst bestätigen lassen. Die GPS-Genauigkeit unter Bäumen kann stark schwanken.
- 2.401 von 3.072 Biotopen liegen innerhalb von 50 m eines erfassten Weges und sind im Graphen von beiden kartierten Parkplätzen aus bis zum Annäherungspunkt erreichbar. Bei 671 liegt das Ziel weiter entfernt. Das ist eine technische Simulation, keine Zusicherung der Begehbarkeit. Nicht jedes Kartenobjekt gehört zum RuheForst.
- OSM-Kartenausschnitt hat unvollständige Wald-Multipolygon-Relationen. Fehlende interne Wege und Waldbereiche müssen nach Betreiberfreigabe anhand georeferenzierter offizieller Daten oder vor Ort ergänzt werden. Keine Luftbilder enthalten.
- Erst nach Betreiberfreigabe der Daten, Lizenzprüfung, Android-Gerätetests und Begehung im Gelände öffentlich verteilen. Es sind keine Namen Verstorbener enthalten.
- Die APK ist ein Debug-Testbuild. Vor dauerhafter Verteilung Release-Signatur, Ziel-API nach Verteilungsweg, App-Name/Logo-Freigabe, Datenschutzinformationen und Wartungs-/Updateprozess klären.

## Datenquellen und Lizenzen

- `quellen/ruhevis.htm`: bereitgestellter RuheVis-Listenexport des RuheForsts Deister. `app/src/main/assets/biotope.json` ist der daraus aufbereitete Bestand. Keine Rechtefreigabe angenommen. Quelle: https://www.ruheforst-deutschland.de/deister/ (Datei aus Nutzerupload). Originalkoordinaten, PDF-Referenzen und Datenprüfsummen sind erhalten.
- `quellen/deister.osm`: bereitgestellte OpenStreetMap-Rohdaten, © OpenStreetMap-Mitwirkende, ODbL 1.0, https://www.openstreetmap.org/copyright und https://opendatacommons.org/licenses/odbl/1-0/ . Daraus abgeleitete Kartendaten und Routing-Graph: `app/src/main/assets/offline-map.json`, ebenfalls ODbL. Datenbestand separat von Biotopdaten. Bei öffentlicher Verwendung sind die ODbL-Pflichten (einschließlich Verfügbarkeit der abgeleiteten Datenbank) einzuhalten. Kein Anspruch auf Rechte an den RuheForst-Daten.
- Der neu erstellte App-Code ist vom OSM-Datenbestand getrennt. Es wird keine automatische Lizenzierung fremder Daten vorgenommen.

## Tests

`bash tests/run.sh` benötigt nur Python 3 und JDK 17+. Der Test gleicht jeden Originaleintrag ab, prüft Graphkanten gegen die OSM-Topologie und verwendet dieselbe Java-Engine wie die App. Nach dem Build vergleicht `tests/verify_apk.py` die eingebetteten JSON-Dateien Byte für Byte mit den Projektressourcen. Details: `TESTPROTOKOLL.md`.

## Projektstruktur

```text
.github/workflows/android.yml        APK-Build und Abnahme
app/src/main/AndroidManifest.xml    Standortfreigabe, kein Internet
app/src/main/assets/                Biotop- und Kartendaten
app/src/main/java/de/waldnavigator/deister/
  MainActivity.java                 UI, Suche, Favoriten, GPS
  MapView.java                      native Vektorkarte
  OfflineData.java                  Datenimport zur Laufzeit
  RouteEngine.java                  lokale Fußwegberechnung
quellen/                            Originaldaten für Qualitätssicherung
 tests/                             Daten-, Routing- und APK-Tests
```
