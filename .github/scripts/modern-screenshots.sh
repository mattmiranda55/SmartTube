#!/usr/bin/env bash
# Walks through the home screen on an emulator and saves what it sees.
set -u
PKG=app.smarttube.modern
mkdir -p shots

shot() { sleep "${2:-2}"; adb exec-out screencap -p > "shots/$1.png"; }
key() { for k in "$@"; do adb shell input keyevent "$k"; sleep 0.7; done; }
times() { for _ in $(seq 1 "$1"); do key "$2"; done; }

adb install -r apks/*_x86.apk || exit 1
adb logcat -c
adb shell monkey -p "$PKG" -c android.intent.category.LEANBACK_LAUNCHER 1

# Music opens first when there is no account
shot 01-start 25
key DPAD_RIGHT;                    shot 02-second-card
key DPAD_RIGHT DPAD_RIGHT;         shot 03-fourth-card
key DPAD_DOWN;                     shot 04-second-row 4
key DPAD_DOWN;                     shot 05-third-row 4
key DPAD_UP DPAD_UP;               shot 06-first-row-again
key DPAD_UP;                       shot 07-search-bar
key DPAD_DOWN;                     shot 08-below-search-bar
times 4 DPAD_LEFT;                 shot 09-sidebar-open

# Sidebar: last item, settings, then back to the top
times 10 DPAD_DOWN;                shot 10-sidebar-settings 5
key DPAD_RIGHT;                    shot 11-settings
key DPAD_LEFT;                     shot 12-back-to-settings-item
key DPAD_UP;                       shot 13-above-settings
times 20 DPAD_UP;                  shot 14-account
key DPAD_DOWN DPAD_DOWN;           shot 15-home 6

# Other sections: Shorts, Gaming
key DPAD_DOWN DPAD_DOWN;           shot 16-shorts 10
key DPAD_RIGHT DPAD_RIGHT;         shot 17-shorts-content 6
times 4 DPAD_LEFT
times 7 DPAD_DOWN;                 shot 18-gaming 10
key DPAD_RIGHT DPAD_RIGHT;         shot 19-gaming-content
key BACK;                          shot 20-back-key

# Channel page
adb shell am start -a android.intent.action.VIEW -d "https://www.youtube.com/channel/UCBR8-60-B28hp2BmDPdntcQ" "$PKG"
shot 21-channel 15
key DPAD_DOWN DPAD_RIGHT;          shot 22-channel-second-card

# Loading of a backup made by the original app. Dummy data, no account.
B=data/org.smarttube.stable/Backup
mkdir -p "$B/shared_prefs" "$B/files/app_prefs"
echo "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map />" > "$B/shared_prefs/org.smarttube.stable_preferences.xml"
echo dummy > "$B/files/app_prefs/dummy_data"
zip -qr import.zip data
adb push import.zip "/sdcard/Android/media/$PKG/import.zip"
adb shell am start -a android.intent.action.VIEW -t application/zip \
  -d "file:///sdcard/Android/media/$PKG/import.zip" \
  -n "$PKG/com.liskovsoft.smartyoutubetv2.common.misc.BackupReceiverActivity"
shot 23-restore 5
key DPAD_CENTER;                   shot 24-restore-confirm 3
key DPAD_DOWN DPAD_CENTER;         shot 25-restore-done 1
sleep 3
adb shell pidof "$PKG" && echo "WARNING: the app should close itself after the restore"
adb shell ls -lR "/sdcard/Android/media/$PKG" > shots/restore-files.txt
adb shell monkey -p "$PKG" -c android.intent.category.LEANBACK_LAUNCHER 1
shot 26-after-restore 20

adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 && adb pull /sdcard/ui.xml shots/ui.xml
adb logcat -d > shots/logcat.txt
if grep -q "FATAL EXCEPTION" shots/logcat.txt; then
  grep -A 25 "FATAL EXCEPTION" shots/logcat.txt | head -80
  exit 1
fi
adb shell pidof "$PKG" || { echo "The app is not running"; exit 1; }
