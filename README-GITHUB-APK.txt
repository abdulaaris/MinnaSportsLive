Minna Sports Live - GitHub Cloud APK (PC / Android Studio ಬೇಡ)
==============================================================

ಇದು ಏನು:
- 15 Dec 2026 scorer HTML ಇರೋ ಅದೇ Minna Android source.
- ಹೊಸದಾಗಿ .github/workflows/build-apk.yml ಸೇರಿಸಿದ್ದೀನಿ.
- GitHub server ಅಲ್ಲೇ APK build ಆಗುತ್ತೆ. ನಿನ್ನ ಸಣ್ಣ PC hang ಆಗಲ್ಲ,
  Android Studio install ಮಾಡೋದು ಬೇಡ.

ಹೇಗೆ build ಆಗುತ್ತೆ (repo ಗೆ upload ಆದಮೇಲೆ):
1. GitHub repo -> Actions tab
2. "Build Minna Sports Live APK" workflow run ಆಗುತ್ತೆ
   (push ಆದಾಗ auto, ಅಥವಾ Run workflow ಒತ್ತಬಹುದು)
3. Run ಮುಗಿದಮೇಲೆ ಕೆಳಗೆ Artifacts ಅಲ್ಲಿ
   "MinnaSportsLive-debug-apk" download ಮಾಡು
4. Zip ಒಳಗೆ app-debug.apk ಇರುತ್ತೆ - phone ಅಲ್ಲಿ install ಮಾಡು
   (Install unknown apps permission ಕೇಳಬಹುದು, ಅದು normal)

Honest limits:
- ಇದು debug APK, test ಗಾಗಿ. Play Store / client release ಗಾಗಿ ಅಲ್ಲ.
- Phase 1 local version: phone ಇಂದ OBS ಗೆ live sync ಇನ್ನೂ ಇಲ್ಲ,
  Pro login local profile ಮಾತ್ರ - client ಗೆ ಕೊಡಬೇಡ.
- Workflow file ready ಮಾಡಿದ್ದೀನಿ, ಆದ್ರೆ GitHub ಅಲ್ಲಿ ಇನ್ನೂ run ಮಾಡಿ
  test ಮಾಡಿಲ್ಲ. Error ಬಂದ್ರೆ Actions log screenshot ಕಳ್ಸು, fix ಮಾಡೋಣ.
