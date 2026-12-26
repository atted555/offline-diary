#!/bin/bash
set -e
export JAVA_HOME=$HOME/workspace/jdk
export PATH=$JAVA_HOME/bin:$PATH
SDK=$HOME/workspace/android-sdk
BT=$SDK/build-tools/34.0.0
JAR=$SDK/platforms/android-34/android.jar
ROOT=$HOME/workspace/offline-diary-app
cd $ROOT
rm -rf build/gen build/classes build/dex build/compiled.zip build/unsigned.apk build/withdex.apk build/aligned.apk
mkdir -p build/gen build/classes build/dex
$BT/aapt2 compile --dir res -o build/compiled.zip
$BT/aapt2 link -o build/unsigned.apk -I $JAR --manifest AndroidManifest.xml -A assets --java build/gen build/compiled.zip
find src build/gen -name "*.java" > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath $JAR -d build/classes @build/sources.txt
$BT/d8 --lib $JAR --output build/dex $(find build/classes -name "*.class")
cd build/dex && zip -q ../withdex.apk classes.dex && cd $ROOT
cp build/unsigned.apk build/withdex-full.apk
zip -q -j build/withdex-full.apk build/dex/classes.dex
$BT/zipalign -f 4 build/withdex-full.apk build/aligned.apk
if [ ! -f build/debug.keystore ]; then
  keytool -genkeypair -keystore build/debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Offline Diary Debug,O=Lan,C=CN"
fi
mkdir -p $HOME/workspace/your_files
$BT/apksigner sign --ks build/debug.keystore --ks-pass pass:android --key-pass pass:android --out $HOME/workspace/your_files/offline-diary-v171.apk build/aligned.apk
echo BUILD_OK
