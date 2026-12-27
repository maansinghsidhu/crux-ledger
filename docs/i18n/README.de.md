# CruxLedger — Klettergrad-Pyramide, Hangboard-Timer &amp; Beta-Foto-Canvas

**CruxLedger** (`com.northfield.cruxledger`) ist ein Offline-First-Klettertrainingstagebuch, ein Hangboard-Repeater-Timer und ein Vektor-Beta-Foto-Markup-Studio für Boulderer und Sportkletterer.

## Hauptfunktionen
- **Interaktive Gradpyramide**: Protokolliere Durchstiege über einheitliche **V-Skala (V0–V17)**-, **Font (4–9A)**- und **YDS (5.6–5.15d)**-Gradtabellen mit gewichteter Pyramidendichte-Bewertung und Basis-Apex-Balance-Tracking.
- **Hangboard-Repeater-Timer im Vordergrund**: Kreisförmiger Countdown für kalkige Hände mit synthetisierten Tonsignalen, Sperrbildschirm-Mediensteuerung, Bildschirm-Wachhalten, Voreinstellungen (`7-3s`, `10-5s`, `Max Hang`) und benutzerdefinierten Protokollen.
- **Beta-Foto-Canvas**: Importiere Wandfotos über den berechtigungsfreien Android-Fotoauswahl, zoome per Pinch, platziere nummerierte Hand-/Fuß-/Schlüsselstellen-/End-Griffmarker mit gerichteten Beta-Linien und speichere zerstörungsfreie Vektorblätter lokal.
- **Offline-Backups**: Formelsicherer CSV-Export und begrenztes JSON-Backup/Wiederherstellung.
- **CruxLedger Pro (Optional)**: Gemini-Vision-Griff- &amp; Schlüsselstellen-Coach (`gemini-2.5-flash`), optionaler geräteübergreifender Firebase-Auth- &amp; Cloud-Firestore-Sync, Export des saisonalen Trainings- &amp; Durchstiegsdossiers als PDF sowie Leistentiefe- &amp; %-KG-Zusatzlast-Progressionsmatrix.

## Erstellen &amp; Überprüfen
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
