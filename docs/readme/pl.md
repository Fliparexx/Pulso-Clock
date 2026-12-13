<div align="center">
  <p><strong>Czytaj w języku</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <a href="es.md">Español (neutro)</a> · <a href="fr.md">Français</a> · <a href="it.md">Italiano</a> · <a href="de.md">Deutsch</a> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <strong>Polski</strong> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>Budzik na Androida z krótką poranną rozmową i muzyką dopasowaną do tego, jak się budzisz.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="Pobierz APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=Pobierz%20APK"></a>
  <img alt="Android 10 lub nowszy" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">Zrzuty ekranu</a> · <a href="#pulso-app-languages">Języki aplikacji</a> · <a href="#pulso-getting-started">Pierwsze kroki</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">Wydanie 2.3</a> · <a href="../../LICENSE">Licencja MIT</a></p>
</div>

<a name="pulso-screenshots"></a>

## Zrzuty ekranu

<table align="center">
  <tr>
    <th scope="col">Ekran główny</th>
    <th scope="col">Rozmowa po przebudzeniu</th>
  </tr>
  <tr>
    <td><img src="../capturas/pl/home.png" alt="Ekran główny" width="235"></td>
    <td><img src="../capturas/pl/chat.png" alt="Rozmowa po przebudzeniu" width="235"></td>
  </tr>
</table>

## Twój poranek z Pulso

- **Alarmy bez internetu.** Zaplanuj kilka alarmów, każdy z własną nazwą, dniami powtarzania i czasem drzemki. Alarmy, które zadzwonią jednocześnie, możesz obsłużyć osobno. Przesuń suwak, aby wyłączyć alarm.
- **Inny dźwięk każdego dnia.** Pulso może użyć do 12 sekund pliku audio odtworzonego podczas wczorajszej porannej rutyny. Gdy plik jest niedostępny lub utwór pochodzi ze Spotify, YouTube Music albo YouTube, Pulso używa jednego z siedmiu wbudowanych dźwięków.
- **Krótka rozmowa po przebudzeniu.** Opowiedz, o czym myślisz. Gemini ocenia twój nastrój na podstawie słów i tonu głosu. Pulso może odczytać odpowiedź za pomocą syntezatora mowy Androida. Wybierz styl wiadomości lub pisz, gdy tak ci wygodniej.
- **Zachęta przed muzyką.** Włącz **Dodawaj mi otuchy każdego ranka** w **Ustawienia** → **Muzyka i wiadomości**. Pulso wyświetla wiadomość na dobry początek dnia i odczytuje ją, gdy włączono **Czytaj odpowiedzi na głos**. Opcja **Zacznij od muzyki** działa też bez internetu.
- **Muzyka w twoim stylu.** Pulso zapamiętuje wykonawców, gatunki i utwory, o których wspominasz lub które oznaczasz za pomocą **Lubię** lub **Nie lubię**. Możesz przejrzeć lub usunąć te informacje w **Ustawienia** → **Zapamiętane upodobania**.
- **Wybierz odtwarzacz.** Korzystaj ze Spotify, YouTube Music, YouTube lub pliku audio zapisanego na telefonie. Pliki lokalne są odtwarzane bezpośrednio. W zależności od zewnętrznego odtwarzacza Pulso może otworzyć utwór albo wyniki wyszukiwania. [Odtwarzanie w Androidzie](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## Języki aplikacji

Przejdź do **Ustawienia** → **Język**, aby wybrać jeden z 13 języków. Domyślnie Pulso używa języka Androida, a w razie potrzeby przechodzi na neutralny hiszpański. Wybór dotyczy interfejsu, powiadomień alarmowych, wiadomości offline i odpowiedzi Gemini. Do czytania na głos Pulso używa głosów zainstalowanych w Androidzie.

<a name="pulso-getting-started"></a>

## Pierwsze kroki

1. Pobierz i zainstaluj APK na urządzeniu z systemem **Android 10 lub nowszy**. [Pobierz APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. Dodaj własny klucz Gemini w **Ustawienia** i wybierz **Sprawdź połączenie**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Wybierz **Dodaj budzik**, a potem ustaw godzinę, dni powtarzania i czas drzemki. Android może poprosić o uprawnienia do ustawiania dokładnych alarmów, powiadomień i alertów pełnoekranowych. Głośność dzwonka ustawisz za pomocą głośności alarmu w telefonie.
4. Wybierz **Wypróbuj teraz**, aby rozpocząć próbną rozmowę. Gdy zadzwoni alarm, otwórz rozmowę za pomocą **Porozmawiaj z Pulso**.

## Prywatność

Pulso szyfruje klucz przy użyciu Androida przed zapisaniem go na telefonie. Podczas rozmowy wysyła do Gemini bieżące nagranie o długości do 15 sekund i tekst ostatnich wypowiedzi. Po przetworzeniu Pulso usuwa dźwięk i zachowuje twoje upodobania muzyczne na telefonie. **Sprawdź połączenie** wysyła tylko przykładową wiadomość. [Gemini API](https://ai.google.dev/api/generate-content)

## Kompilacja ze źródeł

Otwórz projekt w Android Studio z SDK 35, JDK 17 i Gradle 8.9. Wybierz **Build APK(s)** lub uruchom `gradle :app:assembleDebug`. Nazwa pakietu to `com.pulso.despertador`.

## Autorzy

[@Fliparexx](https://github.com/Fliparexx) zaproponował pomysł i kierował projektem.
