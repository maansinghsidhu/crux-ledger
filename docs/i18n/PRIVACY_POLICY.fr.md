# Politique de confidentialité — CruxLedger

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Contact :** maanindersinghsidhu@gmail.com  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**URL canonique :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. Stockage local hors ligne
CruxLedger stocke vos enchaînements d'escalade, protocoles de hangboard, paramètres et annotations de photos beta localement sur votre appareil à l'aide d'Android Room et DataStore. Aucun compte n'est requis et aucun SDK publicitaire tiers ni traqueur comportemental n'est inclus.

## 2. Sélecteur de photos sans permission
Les photos de mur sélectionnées pour la toile de photo beta utilisent le sélecteur de photos système d'Android (`PickVisualMedia`) sans demander de permissions d'accès globales au stockage de l'appareil. Les photos restent locales, sauf si vous déclenchez explicitement l'analyse Pro d'IA de prises et de séquence.

## 3. Synchronisation cloud Pro optionnelle & Coach IA
- **Connexion Google & Synchronisation Cloud Firestore (Optionnel) :** Si vous choisissez de vous connecter via Google Credential Manager, vos enchaînements et métadonnées de balisage beta sont stockés sous votre enregistrement utilisateur isolé par locataire (`/users/{uid}/...`) dans Cloud Firestore (`fleet-03-maani` / `crux-ledger`). Vous pouvez vous déconnecter à tout moment.
- **Coach IA de prises & de séquence (Pro) :** Lorsque vous touchez **Analyser la séquence**, la photo active et les coordonnées des prises sont envoyées à Firebase AI Logic (`gemini-2.5-flash`) exclusivement pour retourner la décomposition des types de prises et le coaching de beta.

## 4. Abonnements & Paiements
Les abonnements intégrés à l'application et les déblocages à vie sont traités exclusivement par Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). Northfield Software LTD ne collecte ni ne stocke aucune donnée de carte de paiement.
