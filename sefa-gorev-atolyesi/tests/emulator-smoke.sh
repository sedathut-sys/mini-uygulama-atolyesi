#!/usr/bin/env bash
set -euo pipefail
adb install sefa-gorev-atolyesi/delivery/Sefa-Gorev-Atolyesi-v0.2.apk
adb shell am start -W -n com.sefa.gorevatolyesi.v02/com.sefa.gorevatolyesi.MainActivity | tee /tmp/sefa-launch.txt
grep -F 'Status: ok' /tmp/sefa-launch.txt
adb shell pidof com.sefa.gorevatolyesi.v02
adb shell uiautomator dump /sdcard/sefa-screen.xml
adb pull /sdcard/sefa-screen.xml /tmp/sefa-screen.xml
grep -F 'Tek dokunuşla çalışma' /tmp/sefa-screen.xml >/dev/null
W=$(adb shell wm size | tail -1 | grep -oE '[0-9]+x[0-9]+' | cut -dx -f1)
H=$(adb shell wm size | tail -1 | grep -oE '[0-9]+x[0-9]+' | cut -dx -f2)
for i in 1 2 3 4; do
  adb shell input swipe $((W/2)) $((H*4/5)) $((W/2)) $((H/4)) 650
  adb shell uiautomator dump /sdcard/sefa-controls.xml
  adb pull /sdcard/sefa-controls.xml /tmp/sefa-controls-$i.xml
done
python -c 'import glob,xml.etree.ElementTree as E; nodes=[n for f in glob.glob("/tmp/sefa-controls-*.xml") for n in E.parse(f).iter("node")]; assert any("Başlat" in n.attrib.get("text","") and n.attrib.get("enabled")=="false" for n in nodes), "Unverified start must be disabled"; print("Unverified start disabled: PASS")'
