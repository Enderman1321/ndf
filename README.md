# Visualsy+ (Fabric, Minecraft 1.21.4)

Etap 1 + 2: ClickGUI z configami i zmianą fontu, komendy `/aura config ...`, moduły Combat, HUD, Custom Crosshair.

## Jak zbudować jara
**GitHub Actions (polecane):** wrzuć ten folder do repo -> zakładka Actions -> `build` -> artefakt `visualsy-plus` (jar).
**Lokalnie:** JDK 21 + Gradle 8.12:  `gradle build`  -> `build/libs/visualsy-plus-0.1.0.jar`
Wymagane: Fabric Loader >= 0.16, Fabric API, MC 1.21.4. Mod jest client-only.

## Sterowanie
- **Right Shift** - ClickGUI (LPM: włącz/wyłącz moduł, PPM: ustawienia; w ustawieniach LPM/PPM zmienia tryb, suwaki przeciągasz)
- Zakładka **HUD -> Edit HUD positions** (albo Settings) - przeciąganie elementów HUD
- `/aura gui`
- `/aura config share` - kopiuje kod do schowka (zapisuje tylko wartości różne od domyślnych, więc jest krótki)
- `/aura config load <kod>` albo samo `/aura config load` - wczytuje kod ze schowka (czat ma limit 256 znaków)
- `/aura config save <nazwa>`, `/aura config use <nazwa>`, `/aura config delete <nazwa>`, `/aura config list`
- Pliki: `config/visualsy_plus/current.json` i `config/visualsy_plus/configs/*.json`

## Moduły
Combat: Hit Marker, Damage Numbers, Hit particles, Hit Bubbles, Target ESP, Totem pop, Hit Color, Hitbox Customizer
HUD: Hud Style, Watermark, Target HUD (3 layouty + opcje), Potions, Cooldowns, Combo Counter, Cooldown Ring, Custom Crosshair

## Własny font
W ClickGUI -> Settings -> GUI font -> "Custom". Domyślnie wskazuje na font `uniform`. Żeby dać własny, zrób resource pack
z plikiem `assets/visualsy_plus/font/custom.json` (provider `ttf` + plik `.ttf`).

## Etap 3 (jeszcze nie zrobiony)
Kill efekty (+ tung tung sahur), pelerynki na elytrze, Player Animations, Custom Sky, Cinematic Text, więcej saturation, optymalizacja FPS, ranga Discord.


## Etap 3 (dodane)
Kill Effect (w tym Tung Tung Sahur), Hit Sounds, Jump Circles/Particles, Ambient Particles, Trails, Halo, China Hat, Atmosphere, Custom Sky, Aspect Ratio, Fullbright, Swing Animations, Hurt Cam, Performance, Cinematic Text (`/aura cinematic <tekst>`).
Nie zrobione: Motion Blur, Color Saturation (shader), pelerynki na elytrze, Player Animations, ranga Discord (wymaga serwera).
