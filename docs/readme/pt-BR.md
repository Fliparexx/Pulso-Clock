<div align="center">
  <p><strong>Leia em</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <a href="es.md">Español (neutro)</a> · <a href="fr.md">Français</a> · <a href="it.md">Italiano</a> · <a href="de.md">Deutsch</a> · <strong>Português (Brasil)</strong><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>Um despertador para Android com uma conversa breve e música que combina com o seu jeito de acordar.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="Baixar APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=Baixar%20APK"></a>
  <img alt="Android 10 ou superior" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">Capturas de tela</a> · <a href="#pulso-app-languages">Idiomas do app</a> · <a href="#pulso-getting-started">Primeiros passos</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">Versão 2.3</a> · <a href="../../LICENSE">Licença MIT</a></p>
</div>

<a name="pulso-screenshots"></a>

## Capturas de tela

<table align="center">
  <tr>
    <th scope="col">Início</th>
    <th scope="col">Conversa ao acordar</th>
  </tr>
  <tr>
    <td><img src="../capturas/pt-BR/home.png" alt="Início" width="235"></td>
    <td><img src="../capturas/pt-BR/chat.png" alt="Conversa ao acordar" width="235"></td>
  </tr>
</table>

## Sua manhã com o Pulso

- **Alarmes sem internet.** Programe vários alarmes com nome, dias de repetição e duração da soneca próprios. Se tocarem ao mesmo tempo, você pode atender um de cada vez. Deslize para desligar o alarme.
- **Um toque diferente a cada dia.** O Pulso pode usar até 12 segundos do arquivo de áudio que tocou na rotina de ontem. Se o arquivo não estiver disponível ou a música veio do Spotify, YouTube Music ou YouTube, ele usa um dos sete toques incluídos.
- **Uma conversa breve ao acordar.** Conte o que estiver na sua cabeça. O Gemini estima seu humor pelas suas palavras e pelo tom de voz. O Pulso pode ler a resposta em voz alta com a síntese de voz do Android. Escolha o estilo das mensagens ou escreva se preferir.
- **Um incentivo antes da música.** Ative **Me incentivar todas as manhãs** em **Preferências** → **Música e mensagens**. O Pulso mostra uma mensagem de incentivo e a lê se **Ler as respostas em voz alta** estiver ativado. **Começar com música** também oferece uma mensagem sem internet.
- **Música do seu jeito.** O Pulso lembra os artistas, gêneros e músicas que você menciona ou marca com **Gostei** ou **Não gostei**. Você pode ver ou apagar essa memória em **Preferências** → **Gostos aprendidos**.
- **Seu player preferido.** Use Spotify, YouTube Music, YouTube ou um arquivo de áudio do celular. Os arquivos locais tocam direto. Dependendo do player externo, ele pode abrir a faixa ou os resultados da busca. [Reprodução no Android](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## Idiomas do app

Acesse **Preferências** → **Idioma** para escolher um dos 13 idiomas. Por padrão, o Pulso segue o idioma do Android e usa espanhol neutro quando precisa. A escolha vale para a interface, as notificações de alarme, as mensagens sem internet e as respostas do Gemini. A leitura em voz alta usa as vozes instaladas no Android.

<a name="pulso-getting-started"></a>

## Primeiros passos

1. Baixe e instale o APK no **Android 10 ou superior**. [Baixar APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. Adicione sua própria chave do Gemini em **Preferências** e toque em **Testar conexão**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Toque em **Adicionar alarme** e ajuste o horário, os dias de repetição e a duração da soneca. O Android pode pedir permissões para alarmes exatos, notificações e alertas em tela cheia. Ajuste o toque pelo volume do alarme do celular.
4. Toque em **Experimentar agora** para experimentar uma conversa. Quando o alarme tocar, abra a conversa com **Falar com o Pulso**.

## Privacidade

O Pulso usa o Android para criptografar a chave antes de armazená-la no celular. Durante a conversa, envia ao Gemini o trecho de voz de até 15 segundos e o texto dos últimos diálogos. O Pulso descarta o áudio após processá-lo e guarda seus gostos musicais no celular. **Testar conexão** envia apenas uma mensagem de exemplo. [Gemini API](https://ai.google.dev/api/generate-content)

## Compilar a partir do código-fonte

Abra o projeto no Android Studio com SDK 35, JDK 17 e Gradle 8.9. Selecione **Build APK(s)** ou execute `gradle :app:assembleDebug`. O nome do pacote é `com.pulso.despertador`.

## Créditos

[@Fliparexx](https://github.com/Fliparexx) propôs a ideia e liderou o projeto.
