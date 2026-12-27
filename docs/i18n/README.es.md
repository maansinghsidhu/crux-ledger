# CruxLedger — Pirámide de grados de escalada, temporizador de suspensiones y lienzo de foto beta

**CruxLedger** (`com.northfield.cruxledger`) es un cuaderno de entrenamiento de escalada offline, temporizador de suspensiones y estudio vectorial de marcado de fotos beta diseñado para bloqueros y escaladores deportivos.

## Capacidades principales
- **Pirámide de grados interactiva**: Registra encadenamientos en tablas unificadas de **V-Scale (V0–V17)**, **Font (4–9A)** y **YDS (5.6–5.15d)** con puntuación de densidad de pirámide ponderada y seguimiento de equilibrio base-ápice.
- **Temporizador de suspensiones en primer plano**: Cuenta atrás circular adaptada a manos con tiza con avisos de audio sintetizados, controles multimedia en pantalla de bloqueo, mantenimiento de pantalla activa, preajustes (`7-3s`, `10-5s`, `Max Hang`) y protocolos personalizados.
- **Lienzo de foto beta**: Importa fotos de pared mediante el selector de fotos sin permisos de Android, haz zoom con pellizco, coloca marcadores de Mano/Pie/Crux/Fin numerados con líneas de beta direccionales y guarda hojas vectoriales no destructivas localmente.
- **Respaldos offline**: Exportación CSV segura para fórmulas y respaldo/restauración JSON acotado.
- **CruxLedger Pro (Opcional)**: Entrenador de presas y secuencia con Gemini Vision (`gemini-2.5-flash`), sincronización opcional con Firebase Auth y Cloud Firestore multidispositivo, exportación de PDF de entrenamiento estacional y dossier, y matriz de progresión de carga % PC según profundidad de regleta.

## Compilar y verificar
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
