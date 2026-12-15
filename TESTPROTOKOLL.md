# Abnahmeprotokoll – 1.0.0-beta.1

## In der Entwicklungsumgebung ausgeführt

| Prüfung | Ergebnis |
|---|---|
| Originaldatei SHA-256 und Datenbestand SHA-256 | bestanden |
| Einzelvergleich ID, Art, Rechtswert und Hochwert mit Original | 3.072 / 3.072 |
| Sonderkennungen, fehlende Nummern, Artenstatistik | bestanden |
| OSM-Knoten und Wegobjekte gegen XML | bestanden |
| Jede Graphkante gegen benachbarte Knoten desselben Originalweges | 501 / 501 |
| Synthetische Java-Assertions (Richtung, Snap, Abstand, Verbindung) | 18 / 18 |
| Parkplatz 1 → alle Biotope | 2.401 berechenbar, 671 abgelehnt |
| Parkplatz 2 → alle Biotope | 2.401 berechenbar, 671 abgelehnt |

Die Android-SDK- und Gradle-Binärdateien sind hier nicht verfügbar; externer Download nicht möglich. Kein erfolgreicher Android-Build, kein Emulatorlauf und kein Smartphone-Test werden behauptet. GitHub Actions führt den tatsächlichen Android-Build, Lint, Asset- und Signaturprüfung aus.

## Erste Smartphone-Abnahme nach erfolgreichem CI-Build

- [ ] APK installiert, App startet ohne Internet und ohne Konto.
- [ ] Flugmodus aktivieren, App vollständig schließen und erneut starten. Karte und Suche müssen funktionieren.
- [ ] Suche nach 1, 158A, 222A, 741A, 2233B, 3058, R1, R12; Ergebnisnummer und Baumart prüfen.
- [ ] 1407 und 3057 ergeben keinen exakten Treffer; keine erfundenen Daten.
- [ ] Suche nach Buche und Favoriten testen, App schließen und neu starten, Favoriten und letztes Ziel bleiben erhalten.
- [ ] Karte verschieben, hinein- und herauszoomen, Baum antippen, Übersicht und Ziel zeigen.
- [ ] GPS zunächst verweigern: Karte und Suche bleiben verfügbar. Parkplatzvorschau testen.
- [ ] Genaues GPS freigeben, im Freien auf Fix warten; blauen Punkt und Genauigkeitskreis prüfen.
- [ ] Standort aus/ungenau/veraltet: keine scheinbar aktuelle Navigation. Bei Rückkehr soll neu berechnet werden.
- [ ] GPS-Route im Gelände für unterschiedliche Biotope prüfen, Wege respektieren; keine Linie über nicht kartierte Abschnitte.
- [ ] Ziel >50 m von Weg entfernt und Start außerhalb Wegenetz: klare Fehlermeldung statt erfundener Route.
- [ ] Schriftgröße auf 130–150 %, Hoch-/Querformat, Bildschirmleser für Such- und Schaltflächen testen.
- [ ] Auf mindestens zwei Android-Versionen und einem älteren Gerät ausprobieren.
- [ ] Bei App im Hintergrund keine Standortaktualisierung; keine Internetberechtigung vorhanden.

## Vor öffentlicher Veröffentlichung

- [ ] Betreiberfreigabe für Biotopdaten, App-Name/Branding und Verteilung schriftlich.
- [ ] Original-Koordinatenbezug und Stichproben in allen Bereichen bestätigen.
- [ ] Parkplatz-, Wege- und Zugangsdaten vor Ort prüfen, ggf. fehlende Wege nach genehmigter Datengrundlage ergänzen.
- [ ] Lizenzhinweise und Bereitstellung abgeleiteter OSM-Daten sicherstellen.
- [ ] Release-Signatur und Updateprozess, Datenschutzhinweise und Versionierung festlegen.
