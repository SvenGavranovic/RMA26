# RMA26
GitHub repo za projekt iz predmeta Razvoj mobilnih aplikacija.

## Predškolske igre (Android)

Edukativna Android igra za djecu predškolske dobi. Ovo je port Unity igre iz završnog rada
u Kotlin + Jetpack Compose.

## Igre
| Igra | Opis | Leveli |
|---|---|---|
| Bojanka | dodir na područje ga oboji; 12 boja, gumica, poništi, kreni ispočetka | auto, mačka, cvijet, robot |
| Nastavi niz | povuci (ili dodirni) sličicu koja nedostaje | oblici, životinje, strelice, žaba |
| Brojevi | povuci brojeve na njihove sjene, broj se izgovori | 2, 3, 4, 5 brojeva |
| Abeceda | povuci slovo na sjenu, čuje se "A – auto" | 30 slova hrvatske abecede |
| Memori | pronađi parove | 2×2, 3×2, 4×2, 4×3 |
| Slagalica | dodirom okreći pločice dok slika ne bude uspravna | proljeće, ljeto (2×2), jesen, zima (3×3) |

Bojanka je slobodna (nema zadanih boja), a gotova slika sprema se u galeriju (album PreschoolGames).

Na kraju levela padaju konfete. U igrama s povlačenjem (brojevi, abeceda, nastavi niz) točan dio
se zatrese ako dijete 5 sekundi ništa ne dodirne.

Ostalo: uključivanje i isključivanje glazbe na početnom ekranu, postavke (glazba, zvukovi, jezik:
hr / en / de / fr / it / es), zvjezdica na riješenim levelima, cijeli ekran, landscape.

## Tehnologije
- Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM (ViewModel + StateFlow)
- DataStore Preferences: postavke i riješeni leveli
- AppCompat per-app language: odabir jezika (na Androidu 13+ vidljiv i u sistemskim postavkama)
- SoundPool (efekti) i MediaPlayer (glazba, izgovor)
- minSdk 26, targetSdk 35

## Struktura (`app/src/main/java/hr/preschool/game`)
```
MainActivity, PreschoolApp      – ulaz u aplikaciju, "DI kontejner"
audio/SoundManager              – glazba i zvukovi
data/SettingsRepository         – DataStore
navigation/AppNavigation        – home → levels/{game} → play/{game}/{level}
games/Game.kt, GameHost.kt      – katalog igara, zajednički "Bravo!" i ponovno igranje
games/<igra>/                   – podaci o levelima (…Level), pravila igre (…Game, čisti Kotlin),
                                  …ViewModel i Compose ekran (…Screen)
games/coloring/                 – RegionMap (pronalazak područja), GallerySaver (spremanje u galeriju)
ui/components                   – gumbi, drag & drop, GameScaffold, pobjednički popup, konfete,
                                  pomoć kad dijete zapne (IdleHint)
ui/home, ui/levels, ui/settings – ekrani
ui/theme                        – boje, font, tema
```

Unit testovi (`app/src/test`) pokrivaju pravila Memorija, Slagalice, Brojeva, Nastavi niz i
pronalaska područja u bojanci. Stil koda prati `.editorconfig` (Android Studio → Code → Reformat).

## Pokretanje
- Android Studio: *Open* → folder `PredskolskaIgra` → Run.
- Komandna linija: `./gradlew installDebug` (uređaj spojen preko USB-a uz uključeno USB debugging).
- Testovi: `./gradlew testDebugUnitTest`.

## Resursi
Slike i zvukovi preuzeti su iz Unity projekta skriptom `tools/extract_assets.py`, koja reže
sprite sheetove prema podacima iz `.meta` datoteka. Font je Fredoka (SIL OFL); statične debljine
izvedene su iz `tools/Fredoka-Variable.ttf` alatom fontTools.
