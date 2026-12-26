#!/usr/bin/env bash
# Maven'ın test raporlarını sayar ve sonucu Markdown tablo olarak yazar.
# Kullanım: bash scripts/test-ozeti.sh "Unit Test"
asama="$1"
raporlar=target/surefire-reports

if ! ls "$raporlar"/TEST-*.xml > /dev/null 2>&1; then
  echo "### $asama: rapor yok, testler çalışmadı"
  exit 0
fi

# Her raporun <testsuite ...> satırındaki sayıyı toplar (tests, failures, errors, skipped).
topla() {
  cat "$raporlar"/TEST-*.xml | grep '^<testsuite ' | grep -o " $1=\"[0-9]*\"" \
    | grep -o '[0-9]*' | awk '{ toplam += $1 } END { print toplam + 0 }'
}

toplam=$(topla tests)
kalan=$(( $(topla failures) + $(topla errors) ))
atlanan=$(topla skipped)

echo "### $asama"
echo "| Toplam | Geçen | Kalan | Atlanan |"
echo "|---|---|---|---|"
echo "| $toplam | $(( toplam - kalan - atlanan )) | $kalan | $atlanan |"
