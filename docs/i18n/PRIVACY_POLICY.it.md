# Informativa sulla privacy — CruxLedger

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Contatto:** maanindersinghsidhu@gmail.com  
**Indirizzo:** 89 Queens Head Road, Birmingham, UK  
**URL canonico:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. Memorizzazione locale Offline-First
CruxLedger memorizza i tuoi tick di arrampicata, i protocolli hangboard, le impostazioni e le annotazioni delle foto beta localmente sul tuo dispositivo utilizzando Android Room e DataStore. Non è richiesto alcun account e non sono inclusi SDK pubblicitari o tracker comportamentali di terze parti.

## 2. Selettore foto senza permessi
Le foto delle pareti selezionate per il Canvas foto beta utilizzano il selettore foto di sistema di Android (`PickVisualMedia`) senza richiedere ampi permessi di archiviazione del dispositivo. Le foto rimangono locali a meno che tu non attivi esplicitamente l'analisi Pro AI Hold &amp; Sequence.

## 3. Sincronizzazione cloud Pro opzionale &amp; Coach IA
- **Accesso Google &amp; Sincronizzazione Cloud Firestore (Opzionale):** Se scegli di accedere tramite Google Credential Manager, i tuoi tick di arrampicata e i metadati di markup beta vengono archiviati sotto il tuo record utente isolato per tenant (`/users/{uid}/...`) in Cloud Firestore (`fleet-03-maani` / `crux-ledger`). Puoi disconnetterti in qualsiasi momento.
- **Coach IA prese &amp; sequenza (Pro):** Quando tocchi **Analizza sequenza**, la foto attiva e le coordinate delle prese vengono inviate a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per restituire la suddivisione del tipo di presa e il coaching beta.

## 4. Abbonamenti e pagamenti
Gli abbonamenti in-app e gli sblocchi a vita sono elaborati esclusivamente da Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). Northfield Software LTD non raccoglie né archivia i dettagli delle carte di pagamento.
