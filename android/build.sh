#!/bin/sh
# Rebuilds psx-agent.apk on Ubuntu/Debian. Needs: sudo apt install aapt apksigner zipalign libandroid-23-java dalvik-exchange openjdk-21-jdk-headless
# Create your own signing key first:  keytool -genkeypair -keystore psx-agent.keystore -alias psxagent -keyalg RSA -keysize 2048 -validity 10000
set -e
AJ=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf build && mkdir -p build/classes
aapt package -f -M AndroidManifest.xml -S res -A assets -I $AJ -F build/app-unsigned.apk
javac --release 8 -cp $AJ -d build/classes src/pk/psxagent/MainActivity.java
dalvik-exchange --dex --min-sdk-version=23 --output=build/classes.dex build/classes
(cd build && aapt add app-unsigned.apk classes.dex && zipalign -f -p 4 app-unsigned.apk app-aligned.apk)
apksigner sign --ks psx-agent.keystore ${KS_PASS:+--ks-pass pass:$KS_PASS} --out build/psx-agent.apk build/app-aligned.apk
echo "Built build/psx-agent.apk"
