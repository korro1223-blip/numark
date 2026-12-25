# Numark LED OFF — projekt Android

To jest **projekt źródłowy Android Studio**, a nie gotowy APK. Nie jest to konwersja pliku `EXIT DEMO MODE.exe` 1:1: plik EXE jest aplikacją Windows (PyInstaller) i nie uruchomi się na Androidzie. Projekt Android odtwarza widoczną funkcję potrzebną do testu: wysyła do wybranego portu MIDI IN kontrolera komunikat SysEx zgłaszany przez użytkowników Mixtrack Platinum FX.

## Ważne

- Komenda nie jest oficjalnie udokumentowana przez Numark. Nie ma gwarancji, że zadziała z każdym firmware.
- Wysyłanie SysEx może nic nie zmienić; samo potwierdzenie „wysłano” oznacza tylko, że Android przekazał bajty do portu MIDI.
- Nie flashuje firmware'u i nie zmienia zawartości pamięci kontrolera.
- Zamknij WaveCoreDJ i inne aplikacje MIDI przed uruchomieniem.

## Budowanie APK

1. Zainstaluj Android Studio na komputerze.
2. Rozpakuj ZIP.
3. W Android Studio wybierz **Open** i wskaż folder `NumarkLEDOff`.
4. Poczekaj na synchronizację Gradle (wymagane połączenie z internetem przy pierwszym buildzie).
5. Wybierz **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
6. Gotowy plik znajdziesz w `app/build/outputs/apk/debug/app-debug.apk`.

## Użycie

1. Podłącz Mixtrack Platinum FX do tabletu przez kabel USB-C OTG lub hub USB-C z zasilaniem.
2. Zamknij WaveCoreDJ.
3. Uruchom Numark LED OFF i naciśnij **Skanuj urządzenia MIDI**.
4. Wybierz port wejściowy urządzenia Numark (port, do którego aplikacja ma wysłać dane).
5. Naciśnij **WYŚLIJ LED OFF** i potwierdź wysłanie.
6. Sprawdź kontroler. Jeśli nic się nie zmieni, nie wysyłaj komendy w pętli.

## Komunikat testowy

`F0 00 20 7F 04 01 00 00 00 00 00 00 F7`

## Budowanie w chmurze przez GitHub Actions

Projekt zawiera workflow `.github/workflows/build-apk.yml`.

1. Utwórz repozytorium na https://github.com/new.
2. Wgraj **zawartość folderu `NumarkLEDOff`** do repozytorium (tak, aby plik `build.gradle.kts` był w katalogu głównym repozytorium).
3. Otwórz zakładkę **Actions** i wybierz **Build Numark LED OFF APK**.
4. Kliknij **Run workflow**.
5. Po zakończeniu zadania otwórz wykonany workflow i pobierz artefakt `NumarkLEDOff-debug-apk`.
6. Rozpakuj pobrany artefakt ZIP. W środku będzie `app-debug.apk`.

Workflow buduje wersję debug. Nie wymaga klucza do podpisywania publikacyjnego; Android pozwala zainstalować debug APK do testów.
