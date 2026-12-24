#!/usr/bin/env bash
set -euo pipefail
adb install sefa-gorev-atolyesi/delivery/Sefa-Gorev-Atolyesi-v0.3.apk
adb shell am start -W -n com.sefa.gorevatolyesi.v03/com.sefa.gorevatolyesi.MainActivity | tee /tmp/sefa-launch.txt
grep -F 'Status: ok' /tmp/sefa-launch.txt
adb shell pidof com.sefa.gorevatolyesi.v03
adb shell uiautomator dump /sdcard/sefa-v03-screen.xml
adb pull /sdcard/sefa-v03-screen.xml /tmp/sefa-v03-screen.xml
grep -F 'Çalışma kumandası' /tmp/sefa-v03-screen.xml >/dev/null
grep -F 'GitHub ile güvenli yetkilendir' /tmp/sefa-v03-screen.xml >/dev/null
adb exec-out screencap -p > /tmp/sefa-v03-top.png
W=$(adb shell wm size | tail -1 | grep -oE '[0-9]+x[0-9]+' | cut -dx -f1)
H=$(adb shell wm size | tail -1 | grep -oE '[0-9]+x[0-9]+' | cut -dx -f2)
for i in 1 2 3; do
  adb shell input swipe $((W/2)) $((H*4/5)) $((W/2)) $((H*2/5)) 650
  adb shell uiautomator dump /sdcard/sefa-v03-controls.xml
  adb pull /sdcard/sefa-v03-controls.xml /tmp/sefa-v03-controls-$i.xml
  if python -c 'import sys,xml.etree.ElementTree as E; sys.exit(0 if any("Başlat" in n.attrib.get("text","") and n.attrib.get("class")=="android.widget.Button" for n in E.parse(sys.argv[1]).iter("node")) else 1)' /tmp/sefa-v03-controls-$i.xml; then
    adb exec-out screencap -p > /tmp/sefa-v03-controls.png
    break
  fi
done
python -c 'import glob,xml.etree.ElementTree as E; nodes=[n for f in glob.glob("/tmp/sefa-v03-*.xml") for n in E.parse(f).iter("node")]; assert any("Başlat" in n.attrib.get("text","") and n.attrib.get("class")=="android.widget.Button" and n.attrib.get("enabled")=="false" for n in nodes), "Unverified start must be disabled"; assert not any(n.attrib.get("text")=="Oturumu kapat" for n in nodes), "Technical settings should be collapsed"; print("Start guard and collapsed settings: PASS")'
test -s /tmp/sefa-v03-controls.png
