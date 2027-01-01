#!/usr/bin/env bash
# Android SDK araçlarıyla (Gradle'sız) APK derler. GitHub Actions'ta çalışır.
# Gerekli: ANDROID_HOME, JDK 17, imza için KEYSTORE_B64 / KEYSTORE_PASS ortam değişkenleri.
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
BT=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)
PL=$(ls -d "$SDK"/platforms/android-3[4-9]* 2>/dev/null | sort -V | head -1)
[ -z "$PL" ] && PL=$(ls -d "$SDK"/platforms/android-* | sort -V | tail -1)
JAR="$PL/android.jar"
echo "build-tools: $BT  platform: $PL"
VC="${VERSION_CODE:-1}"; VN="${VERSION_NAME:-1.0}"
rm -rf out && mkdir -p out/gen out/obj out/dex
sed -e "s/android:versionCode=\"1\"/android:versionCode=\"$VC\"/" -e "s/android:versionName=\"1.0\"/android:versionName=\"$VN\"/" AndroidManifest.xml > out/AndroidManifest.xml
"$BT/aapt2" compile --dir res -o out/res.zip
"$BT/aapt2" link -I "$JAR" --manifest out/AndroidManifest.xml --java out/gen -o out/base.apk out/res.zip --auto-add-overlay
javac -source 8 -target 8 -encoding UTF-8 -bootclasspath "$JAR" -classpath "$JAR" -d out/obj $(find src out/gen -name '*.java') -Xlint:-options
"$BT/d8" --release --min-api 24 --lib "$JAR" --output out/dex $(find out/obj -name '*.class')
cp out/base.apk out/unsigned.apk
python3 -c "import zipfile;z=zipfile.ZipFile('out/unsigned.apk','a',zipfile.ZIP_DEFLATED);z.write('out/dex/classes.dex','classes.dex');z.close()"
"$BT/zipalign" -p -f 4 out/unsigned.apk out/aligned.apk
if [ -n "${KEYSTORE_B64:-}" ]; then echo "$KEYSTORE_B64" | base64 -d > out/imza.jks; else keytool -genkeypair -keystore out/imza.jks -storepass android -keypass android -alias atlas -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Norajans26A (test), O=Norajans26A, C=TR"; KEYSTORE_PASS=android; fi
"$BT/apksigner" sign --ks out/imza.jks --ks-pass "pass:$KEYSTORE_PASS" --ks-key-alias atlas --key-pass "pass:$KEYSTORE_PASS" --out out/istanbul-edebiyat-atlasi.apk out/aligned.apk
"$BT/apksigner" verify --print-certs out/istanbul-edebiyat-atlasi.apk | head -3
rm -f out/imza.jks
ls -la out/istanbul-edebiyat-atlasi.apk
