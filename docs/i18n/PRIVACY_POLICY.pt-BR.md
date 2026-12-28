# Política de Privacidade — CruxLedger

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Contato:** maanindersinghsidhu@gmail.com  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**URL Canônica:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crux-ledger

## 1. Armazenamento Local Offline
O CruxLedger armazena seus registros de escalada, protocolos de hangboard, configurações e anotações de fotos beta localmente no seu dispositivo usando Android Room e DataStore. Nenhuma conta é obrigatória e nenhum SDK de anúncios de terceiros ou rastreador comportamental está incluído.

## 2. Seletor de Fotos Sem Permissões
As fotos de parede selecionadas para a Tela de Foto Beta utilizam o Seletor de Fotos nativo do Android (`PickVisualMedia`) sem solicitar permissões amplas de armazenamento no dispositivo. As fotos permanecem locais, a menos que você acione explicitamente a análise Pro de IA de Agarras e Sequência.

## 3. Sincronização em Nuvem Pro Opcional & Treinador de IA
- **Login com Google & Sincronização no Cloud Firestore (Opcional):** Se você optar por entrar via Google Credential Manager, seus registros de escalada e metadatos de marcação de beta serão armazenados sob seu registro de usuário isolado por locatário (`/users/{uid}/...`) no Cloud Firestore (`fleet-03-maani` / `crux-ledger`). Você pode sair a qualquer momento.
- **Treinador IA de Agarras & Sequência (Pro):** Ao tocar em **Analisar Sequência**, a foto ativa e as coordenadas das agarras são enviadas para o Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para retornar o detalhamento de tipos de agarras e o coaching de beta.

## 4. Assinaturas & Pagamentos
As assinaturas no aplicativo e os desbloqueios vitalícios são processados exclusivamente pelo Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). A Northfield Software LTD não coleta nem armazena dados de cartões de pagamento.
