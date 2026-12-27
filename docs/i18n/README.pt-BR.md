# CruxLedger — Pirâmide de Graus de Escalada, Timer de Hangboard & Tela de Foto Beta

O **CruxLedger** (`com.northfield.cruxledger`) é um diário de treino de escalada offline, timer de repetições de hangboard e estúdio vetorial de marcação de fotos beta criado para praticantes de boulder e escalada esportiva.

## Principais Capacidades
- **Pirâmide de Graus Interativa**: Registre sends em tabelas unificadas de **V-Scale (V0–V17)**, **Font (4–9A)** e **YDS (5.6–5.15d)** com pontuação ponderada de densidade da pirâmide e acompanhamento do equilíbrio base-ápice.
- **Timer de Repetições de Hangboard em Primeiro Plano**: Contagem regressiva em arco amigável para mãos com magnésio, com avisos sonoros sintetizados, controles de mídia na tela de bloqueio, wake-lock de tela, predefinições (`7-3s`, `10-5s`, `Max Hang`) e protocolos personalizados.
- **Tela de Foto Beta**: Importe fotos de parede usando o Seletor de Fotos sem permissões do Android, aplique zoom por pinça, posicione marcadores numerados de Mão/Pé/Crux/Fim com splines de beta direcionais e salve folhas vetoriais não destrutivas localmente.
- **Backups Offline**: Exportação CSV segura para fórmulas e backup/restauração JSON delimitado.
- **CruxLedger Pro (Opcional)**: Treinador de Agarras e Sequência com Gemini Vision (`gemini-2.5-flash`), sincronização opcional com Firebase Auth e Cloud Firestore multidispositivo, exportação de PDF de Treino Sazonal e Dossiê, e matriz de progressão de carga por profundidade de régua (% PC).

## Compilar & Verificar
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
