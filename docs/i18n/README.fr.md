# CruxLedger — Pyramide de cotations d'escalade, minuteur de hangboard & toile de photo beta

**CruxLedger** (`com.northfield.cruxledger`) est un carnet d'entraînement d'escalade hors ligne, un minuteur de répétition de hangboard et un studio vectoriel de marquage de photos beta conçu pour les bloqueurs et grimpeurs sportifs.

## Capacités principales
- **Pyramide de cotations interactive** : Enregistrez vos enchaînements sur des tables unifiées de **V-Scale (V0–V17)**, **Font (4–9A)** et **YDS (5.6–5.15d)** avec un score de densité de pyramide pondéré et le suivi de l'équilibre base-apex.
- **Minuteur de répétition de hangboard au premier plan** : Compte à rebours circulaire adapté aux mains poudrées avec signaux audio synthétisés, contrôles média sur l'écran de verrouillage, maintien de l'écran éveillé, préréglages (`7-3s`, `10-5s`, `Max Hang`) et protocoles personnalisés.
- **Toile de photo beta** : Importez des photos de mur via le sélecteur de photos natif d'Android sans permissions larges, zoomez par pincement, placez des marqueurs Main/Pied/Crux/Fin numérotés avec des splines de beta directionnelles et enregistrez des feuilles vectorielles non destructives localement.
- **Sauvegardes hors ligne** : Exportation CSV compatible tableur et sauvegarde/restauration JSON bornée.
- **CruxLedger Pro (Optionnel)** : Coach de prises et de séquence Gemini Vision (`gemini-2.5-flash`), synchronisation optionnelle Firebase Auth & Cloud Firestore multi-appareil, exportation PDF d'entraînement saisonnier et de dossier, ainsi que matrice de progression de charge % PC selon la profondeur de réglette.

## Compiler & Vérifier
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
