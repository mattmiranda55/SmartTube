#!/usr/bin/env bash
# Walks through the home screen on an emulator and saves what it sees.
set -u
PKG=app.smarttube.modern
mkdir -p shots

shot() { sleep "${2:-2}"; adb exec-out screencap -p > "shots/$1.png"; }
key() { for k in "$@"; do adb shell input keyevent "$k"; sleep 0.7; done; }

adb install -r apks/*_x86.apk || exit 1
adb logcat -c
adb shell monkey -p "$PKG" -c android.intent.category.LEANBACK_LAUNCHER 1
shot 01-start 25
key DPAD_LEFT;                          shot 02-sidebar-open
key DPAD_UP DPAD_UP DPAD_UP DPAD_UP;    shot 03-sidebar-top
key DPAD_DOWN DPAD_DOWN DPAD_DOWN;      shot 04-sidebar-second-item 8
for _ in $(seq 1 18); do key DPAD_DOWN; done
shot 05-sidebar-bottom 6
key DPAD_RIGHT;                         shot 06-settings
key DPAD_LEFT;                          shot 07-back-to-settings-item
for _ in $(seq 1 22); do key DPAD_UP; done
key DPAD_DOWN DPAD_DOWN;                shot 08-first-item 8
key DPAD_RIGHT;                         shot 09-content 8
key DPAD_RIGHT;                         shot 10-second-card
key DPAD_DOWN;                          shot 11-second-row 4
key DPAD_UP DPAD_UP;                    shot 12-search-bar
key BACK;                               shot 13-back-key

adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 && adb pull /sdcard/ui.xml shots/ui.xml
adb logcat -d > shots/logcat.txt
if grep -q "FATAL EXCEPTION" shots/logcat.txt; then
  grep -A 25 "FATAL EXCEPTION" shots/logcat.txt | head -80
  exit 1
fi
adb shell pidof "$PKG" || { echo "The app is not running"; exit 1; }
