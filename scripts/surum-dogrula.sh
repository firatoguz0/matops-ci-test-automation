#!/usr/bin/env bash
# Adreste beklenen sürümün çalıştığını doğrular. Yeni sürüm açılana kadar bekler.
# Kullanım: bash scripts/surum-dogrula.sh https://site-adresi 33abb7a [en çok kaç saniye]
adres="${1%/}"
beklenen="$2"
sure="${3:-300}"

if [ -z "$adres" ] || [ -z "$beklenen" ]; then
  echo "Adres ve beklenen sürüm yazılmalı."
  exit 1
fi

while true; do
  yanit=$(curl -s --max-time 10 "$adres/api/durum")
  if [[ "$yanit" == *"\"surum\":\"$beklenen\""* ]]; then
    echo "Doğru sürüm çalışıyor: $beklenen ($SECONDS sn)"
    exit 0
  fi
  [ "$SECONDS" -ge "$sure" ] && break
  sleep 3
done

echo "Beklenen sürüm $sure saniyede gelmedi: $beklenen"
echo "Son yanıt: ${yanit:-yok}"
exit 1
