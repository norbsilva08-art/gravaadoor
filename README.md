# CallSinge

Aplicativo Android nativo em Kotlin + Jetpack Compose, com interface em Português (Brasil). Versão inicial: `1.0.0`; pacote: `com.callsinge.app`; Android 9 (API 28) ou superior.

## Estado inicial

Este repositório contém um protótipo funcional de **gravador manual de áudio pelo microfone**. Ele não grava chamadas telefônicas, não inicia gravações automaticamente e não oculta a captura. Enquanto grava, mantém uma notificação persistente com ação para parar. O usuário precisa conceder a permissão de microfone e as notificações são solicitadas para que a indicação da gravação seja apresentada.

As gravações são salvas como M4A/AAC no diretório privado do aplicativo (`files/records`) **sem criptografia**. É possível compartilhá-las pelo seletor nativo do Android. O destino escolhido passa a ter acesso ao arquivo compartilhado.

## Compilar

- Android Studio compatível com Android Gradle Plugin 8.7.3
- JDK 17
- Android SDK 35

Abra o repositório no Android Studio e sincronize o Gradle. Para compilar via linha de comando com Gradle instalado: `gradle assembleDebug`.

## Ainda não implementado

- Integração/autenticação e sincronização com Google Drive.
- Senha mestra/biometria para o histórico.
- Notificações push.
- Automação de qualquer tipo.

A integração de Drive deve ser adicionada com consentimento explícito e configuração própria de OAuth. A senha de acesso ao app, se adicionada futuramente, não criptografa os arquivos: sem criptografia, ela não impede acesso por outros meios ao conteúdo dos arquivos.

## Privacidade e uso responsável

Use gravações somente com as permissões e o consentimento exigidos pela legislação aplicável. O aplicativo não deve ser usado para capturar conversas sem conhecimento das pessoas envolvidas. A gravação por microfone pode capturar áudio ambiente, mas não oferece acesso garantido ao áudio interno de chamadas; restrições variam conforme Android e fabricante.
