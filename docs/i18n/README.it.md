# CruxLedger — Piramide dei gradi di arrampicata, timer hangboard &amp; canvas foto beta

**CruxLedger** (`com.northfield.cruxledger`) è un registro di allenamento di arrampicata offline-first, un timer ripetitore hangboard e uno studio di markup foto beta vettoriale progettato per boulderer e scalatori sportivi.

## Funzionalità principali
- **Piramide dei gradi interattiva**: Registra le salite su tabelle di gradi unificate **Scala V (V0–V17)**, **Font (4–9A)** e **YDS (5.6–5.15d)** con punteggio di densità piramide pesato e tracciamento del bilanciamento base-apex.
- **Timer ripetitore hangboard in primo piano**: Countdown ad arco adatto alle mani di magnesio con segnali audio sintetizzati, controlli multimediali della schermata di blocco, blocco sveglia schermo, preset (`7-3s`, `10-5s`, `Max Hang`) e protocolli personalizzati.
- **Canvas foto beta**: Importa le foto della parete tramite il selettore foto Android senza permessi, pizzica per zoomare, posiziona marcatori numerati mano/piede/crux/fine con linee beta direzionali e salva fogli vettoriali non distruttivi localmente.
- **Backup offline**: Esportazione CSV sicura per formule e backup/ripristino JSON limitato.
- **CruxLedger Pro (Opzionale)**: Coach IA di prese &amp; sequenza Gemini Vision (`gemini-2.5-flash`), sincronizzazione opzionale Firebase Auth &amp; Cloud Firestore multi-dispositivo, esportazione PDF del dossier di allenamento e salite stagionale, e matrice di progressione del carico % PC della profondità tacche.

## Compilazione &amp; Verifica
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
