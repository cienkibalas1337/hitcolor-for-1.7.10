HitColor 1.7.10 - zmiana koloru nakladki przy trafieniu (Forge 1.7.10, client-side)

JAK DOSTAC .JAR (bez instalowania czegokolwiek):
1. Zaloz darmowe konto na github.com i utworz nowe repo (New repository).
2. Wrzuc do repo zawartosc tego zipa: foldery ".github" i "src" (Add file -> Upload files).
   Jesli przegladarka nie wrzuci ukrytego folderu .github, utworz plik recznie:
   Add file -> Create new file -> nazwa: .github/workflows/build.yml -> wklej tresc pliku.
3. Wejdz w zakladke Actions -> poczekaj ok. 3-6 min az build bedzie zielony.
4. Wejdz w ten build -> na dole "Artifacts" -> pobierz HitColor-jar (zip).
5. W zipie wez jar BEZ koncowki -dev i -sources (np. hitcolor-1.0.jar) -> do .minecraft/mods.

KOMENDY W GRZE:
  /hitcolor #00FF00 | /hitcolor 0 255 0 60 (RGB + krycie %, vanilla=40) | on | off | reset
Config: config/hitcolor.cfg
