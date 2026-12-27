# Política de Privacidad — CruxLedger

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Contacto:** maanindersinghsidhu@gmail.com  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**URL canónica:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. Almacenamiento local offline
CruxLedger almacena tus marcas de escalada, protocolos de suspensiones, ajustes y anotaciones de fotos beta localmente en tu dispositivo mediante Android Room y DataStore. No se requiere ninguna cuenta y no incluye SDKs de anuncios de terceros ni rastreadores de comportamiento.

## 2. Selector de fotos sin permisos
Las fotos de pared seleccionadas para el lienzo de foto beta utilizan el selector de fotos del sistema de Android (`PickVisualMedia`) sin solicitar permisos amplios de almacenamiento en el dispositivo. Las fotos permanecen locales a menos que actives explícitamente el análisis Pro de IA de presas y secuencia.

## 3. Sincronización en la nube Pro opcional y Entrenador de IA
- **Inicio de sesión de Google y sincronización en Cloud Firestore (Opcional):** Si decides iniciar sesión mediante Google Credential Manager, tus registros de escalada y metadatos de marcado beta se almacenan bajo tu registro de usuario aislado por inquilino (`/users/{uid}/...`) en Cloud Firestore (`fleet-03-maani` / `crux-ledger`). Puedes cerrar sesión en cualquier momento.
- **Entrenador IA de presas y secuencia (Pro):** Al tocar **Analizar secuencia**, la foto activa y las coordenadas de las presas se envían a Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para devolver el desglose de tipos de presa y entrenamiento de beta.

## 4. Suscripciones y pagos
Las suscripciones dentro de la aplicación y los desbloqueos vitalicios se procesan exclusivamente mediante Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). Northfield Software LTD no recopila ni almacena datos de tarjetas de pago.
