Minna Sports Live - Android Studio source (Phase 1 wrapper)
============================================================

ಇದು ಏನು:
- 15 Dec 2026 ರ ಹೊಸ scorer HTML (screenshot layout) ಅನ್ನು Android app ಒಳಗೆ
  WebView ಆಗಿ ಹಾಕಿರುವ source project.
- Package: com.ifadesign.minnasportslive, version 0.1, min Android 8.0 (API 26).

PC ಅಲ್ಲಿ APK ಮಾಡೋ ವಿಧಾನ:
1. Zip unzip ಮಾಡಿ.
2. Android Studio -> Open -> MinnaSportsLive folder select ಮಾಡಿ.
3. Gradle sync ಮುಗಿಯೋವರೆಗೆ wait ಮಾಡಿ (first time internet ಬೇಕು).
4. Phone USB connect ಮಾಡಿ Run button ಒತ್ತಿ, ಅಥವಾ
   Build -> Build App Bundle(s) / APK(s) -> Build APK(s).
5. APK ಇಲ್ಲಿ ಸಿಗುತ್ತೆ:
   app/build/outputs/apk/debug/app-debug.apk

ಹೊಸ HTML ಬಂದಾಗ update ಮಾಡೋದು:
- app/src/main/assets/index.html ಅನ್ನು ಹೊಸ file ಇಂದ replace ಮಾಡಿ,
  ಮತ್ತೆ Build APK ಮಾಡಿ. ಬೇರೆ code change ಬೇಕಿಲ್ಲ.

Honest limits (Phase 1):
- ಇದು ಇನ್ನೂ server ಇಲ್ಲದ local version. Phone scorer ಇಂದ PC OBS ಗೆ
  live sync ಆಗಲ್ಲ - ಅದಕ್ಕೆ Phase 2 Firebase/server ಬೇಕು.
- Pro login ಇನ್ನೂ local profile ಮಾತ್ರ, real username/password ಅಲ್ಲ.
  Client ಗೆ ಕೊಡಬೇಡಿ.
- Fonts internet ಇದ್ದಾಗ load ಆಗುತ್ತೆ; offline ಇದ್ದರೂ app work ಆಗುತ್ತೆ,
  font ಮಾತ್ರ default ಆಗುತ್ತೆ.
- ಈ source ಅನ್ನು server ಅಲ್ಲಿ build ಮಾಡಿ test ಮಾಡಿಲ್ಲ (ಇಲ್ಲಿ Java/Android SDK ಇಲ್ಲ).
  Android Studio ಅಲ್ಲಿ ಏನಾದ್ರೂ error ಬಂದ್ರೆ screenshot ಕಳಿಸಿ, ಅದೇ error fix ಮಾಡೋಣ.
