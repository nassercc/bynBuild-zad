#!/usr/bin/env bash
# يتحقق من APK الناتج فعليًا ويكتب build-report.txt. أي فشل = خروج برمز غير صفري.
# آخر سطر في السجل يسرد أسماء الفحوص الفاشلة دائمًا.
set -uo pipefail
APK="${APK:-app/build/outputs/apk/debug/app-debug.apk}"
SRC=app/src/main/assets
REPORT=build-report.txt
: > "$REPORT"
FAILS=()
log()  { echo "$*" | tee -a "$REPORT"; }
ok()   { log "PASS: $*"; }
bad()  { log "FAIL: $*"; FAILS+=("$*"); }

[ -f "$APK" ] && ok "app-debug.apk موجود ($(stat -c %s "$APK") bytes)" || { bad "APK غير موجود"; log "RESULT: FAILED — ${FAILS[*]}"; exit 1; }
unzip -Z1 "$APK" > apk_list.txt
grep -qx 'classes.dex' apk_list.txt && ok "classes.dex موجود" || bad "classes.dex مفقود"

if [ "${SKIP_AAPT:-0}" != "1" ]; then
  BT=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
  log "build-tools: $BT"
  "$BT/aapt2" dump badging "$APK" > badging.txt
  chk() { grep -q -- "$2" badging.txt && ok "$1" || bad "$1"; }
  chk "اسم الحزمة com.zad.dhakireen" "package: name='com.zad.dhakireen'"
  chk "minSdk 26" "\(minSdkVersion\|sdkVersion\):'26'"
  chk "targetSdk 35" "targetSdkVersion:'35'"
  chk "صلاحية VIBRATE" "uses-permission: name='android.permission.VIBRATE'"
  chk "النشاط الرئيسي (launchable)" "launchable-activity: name='com.zad.dhakireen.MainActivity'"
  grep -q "application-label.*زاد الذاكرين" badging.txt && ok "اسم التطبيق زاد الذاكرين" || bad "اسم التطبيق"
  "$BT/aapt2" dump xmltree "$APK" --file AndroidManifest.xml > manifest.txt
  grep -q "supportsRtl.*=true" manifest.txt && ok "supportsRtl=true" || bad "supportsRtl"
  "$BT/apksigner" verify "$APK" > signer.txt 2>&1 && ok "توقيع APK صالح" || bad "توقيع APK"
  "$BT/aapt2" dump resources "$APK" > resources.txt
  for r in amiri_regular amiri_bold noto_naskh_regular noto_naskh_medium noto_naskh_semibold noto_naskh_bold; do
    grep -q "font/$r" resources.txt && ok "مورد الخط $r" || bad "مورد الخط $r مفقود"
  done
fi

# الأصول: كل ملف مصدر يجب أن يوجد في APK مطابقًا بايتًا لبايت. الإضافات من أدوات البناء تُسجَّل INFO فقط.
grep '^assets/' apk_list.txt | grep -v '/$' | sed 's#^assets/##' | sort > apk_assets.txt
( cd "$SRC" && find . -type f | sed 's#^\./##' | sort ) > src_assets.txt
missing=$(comm -13 apk_assets.txt src_assets.txt)
extras=$(comm -23 apk_assets.txt src_assets.txt)
[ -z "$missing" ] && ok "كل ملفات assets المصدرية ($(wc -l < src_assets.txt)) موجودة في APK" || bad "ملفات assets ناقصة في APK: $(echo $missing)"
[ -n "$extras" ] && log "INFO: ملفات إضافية في assets أضافتها أدوات البناء: $(echo $extras)"
mism=0
while IFS= read -r rel; do
  cmp -s <(unzip -p "$APK" "assets/$rel") "$SRC/$rel" || { log "  اختلاف: $rel"; mism=$((mism+1)); }
done < src_assets.txt
[ "$mism" = 0 ] && ok "كل ملفات assets مطابقة بايتًا لبايت" || bad "$mism ملف assets غير مطابق"

# الخطوط داخل APK مطابقة للبصمات المثبتة
grep '\.ttf$' apk_list.txt | while IFS= read -r e; do unzip -p "$APK" "$e" | sha256sum | cut -d' ' -f1; done | sort > apk_fonts.txt
cut -d' ' -f1 third_party/fonts.sha256 | sort > expected_fonts.txt
diff -q apk_fonts.txt expected_fonts.txt >/dev/null && ok "الخطوط المضمّنة في APK مطابقة للبصمات المثبتة ($(wc -l < apk_fonts.txt) خطوط)" || bad "الخطوط في APK لا تطابق البصمات"

if [ "${#FAILS[@]}" != 0 ]; then
  log "---------- تشخيص الفشل ----------"
  for f in badging.txt manifest.txt signer.txt; do
    [ -f "$f" ] && { log "--- $f (أول 40 سطرًا)"; head -40 "$f" | tee -a "$REPORT"; }
  done
  log "---------- الفحوص الفاشلة ----------"
  for f in "${FAILS[@]}"; do log "FAIL: $f"; done
  log "RESULT: FAILED — ${#FAILS[@]} فحص فاشل: $(printf '[%s] ' "${FAILS[@]}")"
  exit 1
fi
log "RESULT: SUCCESS"