# EthioPay (ኢትዮ-ፔይ) Android App

በ Jetpack Compose እና Room የተሰራ የአማርኛ የሞባይል ዋሌት መተግበሪያ።

## በ GitHub ወደ ስልክዎ APK ለመጫን (How to build & install via GitHub)

1. በ AI Studio **Settings** ሜኑ በኩል ፕሮጀክቱን ወደ **GitHub** ይላኩ (Push to GitHub)። (ወይም በቀጥታ ከ AI Studio Settings ሜኑ APK ማመንጨት ይችላሉ።)
2. በ GitHub ሪፖዚቶሪዎ ውስጥ **Actions** የሚለውን ታብ ይክፈቱ።
3. **Build EthioPay APK** የሚለው የስራ ሂደት ሲጠናቀቅ፣ ከታች **Artifacts** ስር **EthioPay-APK** የሚለውን ፋይል ያውርዱ።
4. የወረደውን zip ፋይል ከፍተው `app-debug.apk` የሚለውን በአንድሮይድ ስልክዎ ላይ ይጫኑ (ከማይታወቁ ምንጮች መጫንን / Install unknown apps ይፍቀዱ)።

## በኮምፒውተር APK ለማመንጨት (Local build)

```bash
./gradlew :app:assembleDebug
```
ፋይሉ በ `app/build/outputs/apk/debug/app-debug.apk` ይገኛል።
