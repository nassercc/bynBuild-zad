#!/usr/bin/env bash
# يتحقق من APK الناتج فعليًا ويكتب build-report.txt. أي فشل = خروج برمز غير صفري.
set -uo pipefail
APK="${APK:-app/build/outputs/apk/debug/app-debug.apk}"
SRC=app/src/main/assets
REPORT=build-report.txt
: > "$REPORT"
FAILED=0
log()  { echo "$*" | tee -a "$REPORT"; }
ok()   { log "PASS: $*"; }
bad()  { log "FAIL: $*"; FAILED=1; }

[ -f "$APK" ] && ok "app-debug.apk موجود ($(stat -c %s "$APK") bytes)" || { bad "APK غير موجود"; exit 1; }
unzip -Z1 "$APK" > apk_list.txt
grep -qx 'classes.dex' apk_list.txt && ok "classes.dex موجود" || bad "classes.dex مفقود"

if [ "${SKIP_AAPT:-0}" != "1" ]; then
  BT=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
  log "build-tools: $BT"
  "$BT/aapt2" dump badging "$APK" > badging.txt
  chk() { grep -q -- "$2" badging.txt && ok "$1" || bad "$1"; }
  chk "اسم الحزمة com.zad.dhakireen" "package: name='com.zad.dhakireen'"
  chk "minSdk 26" "sdkVersion:'26'"
  chk "targetSdk 35" "targetSdkVersion:'35'"
  chk "صلاحية VIBRATE" "uses-permission: name='android.permission.VIBRATE'"
  chk "النشاط الرئيسي (launchable)" "launchable-activity: name='com.zad.dhakireen.MainActivity'"
  grep -q "application-label.*زاد الذاكرين" badging.txt && ok "اسم التطبيق زاد الذاكرين" || bad "اسم التطبيق"
  "$BT/aapt2" dump xmltree "$APK" --file AndroidManifest.xml > manifest.txt
  grep -q "supportsRtl.*=true" manifest.txt && ok "supportsRtl=true" || bad "supportsRtl"
  "$BT/apksigner" verify "$APK" && ok "توقيع APK صالح" || bad "توقيع APK"
  "$BT/aapt2" dump resources "$APK" > resources.txt
  for r in amiri_regular amiri_bold noto_naskh_regular noto_naskh_medium noto_naskh_semibold noto_naskh_bold; do
    grep -q "font/$r" resources.txt && ok "مورد الخط $r" || bad "مورد الخط $r مفقود"
  done
fi

# الأصول: العدد والمطابقة بايتًا لبايت
src_count=$(find "$SRC" -type f | wc -l)
apk_count=$(unzip -Z1 "$APK" | grep '^assets/' | grep -vc '/$')
[ "$src_count" = "$apk_count" ] && ok "عدد ملفات assets = $apk_count" || bad "عدد assets: المصدر $src_count مقابل APK $apk_count"
mism=0
while IFS= read -r f; do
  rel="${f#$SRC/}"
  cmp -s <(unzip -p "$APK" "assets/$rel") "$f" || { log "  اختلاف/نقص: $rel"; mism=$((mism+1)); }
done < <(find "$SRC" -type f | sort)
[ "$mism" = 0 ] && ok "كل ملفات assets مطابقة بايتًا لبايت" || bad "$mism ملف assets غير مطابق"

# الخطوط داخل APK مطابقة للبصمات المثبتة
unzip -Z1 "$APK" | grep '\.ttf$' | while IFS= read -r e; do unzip -p "$APK" "$e" | sha256sum | cut -d' ' -f1; done | sort > apk_fonts.txt
cut -d' ' -f1 third_party/fonts.sha256 | sort > expected_fonts.txt
diff -q apk_fonts.txt expected_fonts.txt >/dev/null && ok "الخطوط المضمّنة في APK مطابقة للبصمات المثبتة ($(wc -l < apk_fonts.txt) خطوط)" || bad "الخطوط في APK لا تطابق البصمات"

if [ "$FAILED" != 0 ]; then
  log "---------- تشخيص الفشل ----------"
  log "أسطر FAIL:"; grep '^FAIL' "$REPORT" | tee -a /dev/null
  for f in badging.txt manifest.txt; do
    [ -f "$f" ] && { log "--- $f (أول 60 سطرًا)"; head -60 "$f" | tee -a "$REPORT"; }
  done
  [ -f resources.txt ] && { log "--- موارد الخطوط"; grep -m12 'font/' resources.txt | tee -a "$REPORT"; }
fi
[ "$FAILED" = 0 ] && log "RESULT: SUCCESS" || log "RESULT: FAILED"
exit "$FAILED"