#!/usr/bin/env bash
# Installs the debug APK on a running emulator, opens every activity and saves screenshots.
# Fails if the app crashes anywhere.
set -x
OUT=smoke
PKG=com.crayzoo.coloring.kids
mkdir -p "$OUT"
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
# Skip the one-time "Viewing full screen" tip so it doesn't cover screenshots.
adb shell settings put secure immersive_mode_confirmations confirmed
adb logcat -c
adb shell am start -n $PKG/.MainActivity
sleep 15
# On a fresh install the consent form may cover the home screen.
adb exec-out screencap -p > "$OUT/00-first-launch.png"
adb shell input keyevent 4
sleep 2
adb shell am start -n $PKG/.MainActivity
sleep 4
adb exec-out screencap -p > "$OUT/01-home.png"
# Scroll the grid to show the locked tiles too.
adb shell input swipe 1800 600 300 600 400
sleep 2
adb exec-out screencap -p > "$OUT/02-home-scrolled.png"

n=10
for id in $(cat scripts/activities.txt); do
  adb shell am force-stop $PKG
  adb shell am start -n $PKG/.MainActivity --es open "$id" --ez demo true
  sleep 9
  adb exec-out screencap -p > "$OUT/$n-$id.png"
  n=$((n+1))
done

# Play a quiz: tap around the answer row, then the celebration.
adb shell am force-stop $PKG
adb shell am start -n $PKG/.MainActivity --es open count
sleep 9
for x in 700 1100 1500 900 1300; do adb shell input tap $x 800; sleep 1; done
adb exec-out screencap -p > "$OUT/90-quiz-played.png"

adb logcat -d > "$OUT/logcat.txt"
if grep -q "FATAL EXCEPTION" "$OUT/logcat.txt"; then
  grep -A30 "FATAL EXCEPTION" "$OUT/logcat.txt"
  exit 1
fi
exit 0
