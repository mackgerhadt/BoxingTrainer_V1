# Boxing Trainer (Android)

Kotlin + Jetpack Compose app, min SDK 26 (Android 8.0).

## Features
- **Technique library**: 8 punches, 5 defensive moves, 4 footwork drills and 8 combinations, filterable by category. Each has step-by-step form and coach's tips.
- **Rep counter**: set reps per set and number of sets, then tap after every punch. Haptic feedback, undo and reset.
- **Round timer**: custom rounds, round length and rest, plus presets (Beginner 3×2, Amateur 3×3, Pro 12×3, HIIT). 10s get-ready countdown, bell sounds at round start/end, 10-second warning beep, last-3-seconds ticks on rest, pause/resume/skip/stop.
- Every round shows a random combo to work on; the next round's combo is shown during rest.
- **Animated bag demos**: every technique has a looping side-view boxer throwing it at a swinging heavy bag, with pause and slow-motion. Combos play each punch in order and name the current one; defensive moves show the bag swinging in like an incoming punch.
- Screen stays on during workouts, and the timer keeps running while you browse techniques.

## Build
1. Open the `BoxingTrainer` folder in Android Studio (Ladybug or newer).
2. Let Gradle sync (Studio will download Gradle 8.9 and the dependencies).
3. Run on a device or emulator, or use **Build > Build APK(s)**.

Command line (after Studio has generated the wrapper, or with Gradle 8.9 installed):
`gradle assembleDebug`, which produces `app/build/outputs/apk/debug/app-debug.apk`.

## Customize
- Add or edit techniques in `app/src/main/java/com/boxingtrainer/app/data/Techniques.kt`.
- Timer presets and the get-ready length are in `timer/TimerViewModel.kt`.
