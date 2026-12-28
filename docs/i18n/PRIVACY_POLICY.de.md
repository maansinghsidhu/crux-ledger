# Datenschutzbestimmungen — CruxLedger

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Kontakt:** maanindersinghsidhu@gmail.com  
**Adresse:** 89 Queens Head Road, Birmingham, UK  
**Kanonische URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. Lokale Offline-First-Speicherung
CruxLedger speichert deine Kletterticks, Hangboard-Protokolle, Einstellungen und Beta-Fotoannotationen lokal auf deinem Gerät unter Verwendung von Android Room und DataStore. Es ist kein Konto erforderlich, und es sind keine Werbe-SDKs oder Verhaltens-Tracker von Drittanbietern enthalten.

## 2. Berechtigungsfreier Fotoauswahl
Wandfotos, die für den Beta-Foto-Canvas ausgewählt wurden, verwenden den System-Fotoauswahl (PickVisualMedia) von Android, ohne umfassende Gerätespeicherberechtigungen anzufordern. Fotos bleiben lokal, es sei denn, du löst explizit die Pro-KI-Griff- &amp; Sequenzanalyse aus.

## 3. Optionaler Pro-Cloud-Sync &amp; KI-Coach
- **Google-Anmeldung &amp; Cloud Firestore-Sync (Optional):** Wenn du dich über den Google Credential Manager anmeldest, werden deine Kletterticks und Beta-Markup-Metadaten unter deinem mandantenisolierten Benutzerdatensatz (`/users/{uid}/...`) in Cloud Firestore (`fleet-03-maani` / `crux-ledger`) gespeichert. Du kannst dich jederzeit abmelden.
- **KI-Griff- &amp; Sequenzcoach (Pro):** Wenn du auf **Sequenz analysieren** tippst, werden das aktive Foto und die Griffkoordinaten an die Firebase AI Logic (`gemini-2.5-flash`) gesendet, ausschließlich um die Griffartaufschlüsselung und das Beta-Coaching zurückzugeben.

## 4. Abonnements &amp; Zahlungen
In-App-Abonnements und lebenslange Freischaltungen werden ausschließlich über Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`) abgewickelt. Northfield Software LTD sammelt oder speichert keine Zahlungskartendaten.
