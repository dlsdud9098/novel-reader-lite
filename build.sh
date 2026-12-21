#!/bin/bash
# 노벨리더 빌드: Gradle 없이 javac → d8 → aapt2 → apksigner
#   ./build.sh            배포용 APK (build/novel-reader.apk)
#   DEBUG=1 ./build.sh    디버그 APK (PC 크롬 chrome://inspect 로 웹뷰 점검 가능)
# 필요: JDK 17+ , Android SDK(build-tools 35.0.0, platforms;android-35)
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-/Volumes/SharedSSD/android-sdk}"
BT="$SDK/build-tools/35.0.0"
JAR="$SDK/platforms/android-35/android.jar"
KS="${NOVELREADER_KEYSTORE:-release.keystore}"
KS_PASS="${NOVELREADER_KS_PASS:-novelreader}"
DEBUG_FLAG=""
[ "${DEBUG:-0}" = "1" ] && DEBUG_FLAG="--debug-mode"

rm -rf build && mkdir -p build/classes build/dex
javac -nowarn -Xlint:-options -source 8 -target 8 -bootclasspath "$JAR" -d build/classes $(find src -name '*.java')
"$BT/d8" --release --min-api 30 --lib "$JAR" --output build/dex $(find build/classes -name '*.class')
# local-res/ (저장소에 없음)가 있으면 그 아이콘을 쓴다. 없으면 안드로이드 기본 아이콘.
MANIFEST=AndroidManifest.xml
RES_ARGS=()
if [ "${NO_LOCAL_RES:-0}" != "1" ] && [ -f local-res/mipmap-xxxhdpi/ic_launcher.png ]; then
  "$BT/aapt2" compile --dir local-res -o build/res.zip
  sed 's#@android:drawable/sym_def_app_icon#@mipmap/ic_launcher#' AndroidManifest.xml > build/AndroidManifest.xml
  MANIFEST=build/AndroidManifest.xml
  RES_ARGS=(-R build/res.zip --auto-add-overlay)
fi
"$BT/aapt2" link -o build/unsigned.apk -I "$JAR" --manifest "$MANIFEST" -A assets ${RES_ARGS[@]+"${RES_ARGS[@]}"} $DEBUG_FLAG \
  --min-sdk-version 30 --target-sdk-version 34 --version-code 3 --version-name 0.2.1
(cd build/dex && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk
# 서명 키가 없으면 새로 만든다. 키가 바뀌면 이미 설치된 앱 위에 덮어 설치할 수 없다(삭제 후 재설치).
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass "$KS_PASS" -keypass "$KS_PASS" \
  -alias novelreader -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=NovelReader" >/dev/null 2>&1
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$KS_PASS" --out build/novel-reader.apk build/aligned.apk
ls -l build/novel-reader.apk
