# Games

Collection de mini-jeux Android (Jetpack Compose), inspirée de l'app *1234 Player Games*.

## État — Partie 1 Player

Cette itération livre la partie **1 Player** : les 6 modes du menu d'accueil sont présents,
seul **1 Player** est actif avec ses 24 jeux :

| | | | |
|---|---|---|---|
| 5 Fruits | Reflex Race | Farkle | Triple |
| Guess the Person | Guess the Animal | Snakes | Nuts and Bolts |
| Color Blocks | Fruit Merge | Spider Solitaire | Golf |
| Throw | Oops | Find Match | Crash It |
| Pizza Memory | Cup Pong | Wheelie | Animal Stack |
| Basketball Hoops | Brainrot Stack | Archery | Gravity Run |

Les modes 2 Players, 3 Players, 4 Players, 2 vs 2 et Party Games sont verrouillés
et arriveront dans de prochaines itérations.

## Build

```bash
./gradlew assembleDebug
```

Le workflow `.github/workflows/build-apk.yml` compile un APK debug à chaque PR/push sur `main`
et le publie en artifact (`games-debug-apk`).

## Stack

- Kotlin + Jetpack Compose (Material 3)
- minSdk 24 / targetSdk 36
- Navigation Compose
- Aucune dépendance externe : tous les jeux sont dessinés en Canvas/Compose avec des emoji
