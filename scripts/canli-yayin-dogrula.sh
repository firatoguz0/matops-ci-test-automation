#!/usr/bin/env bash
# Uygulamanın HTTPS vekil sunucusu arkasında canlı yayın (WebSocket) bağlantısını kabul ettiğini doğrular.
# Vekil sunucunun eklediği başlıklar burada taklit edilir. 101: kabul, 403: ret.
# Kullanım: bash scripts/canli-yayin-dogrula.sh http://localhost:8080
adres="${1%/}"

baglan() {
  curl -s -i -N --http1.1 --max-time 5 \
    -H "Host: matops.example" -H "X-Forwarded-Host: matops.example" -H "X-Forwarded-Proto: https" \
    -H "Origin: $1" -H "Connection: Upgrade" -H "Upgrade: websocket" \
    -H "Sec-WebSocket-Version: 13" -H "Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==" \
    "$adres/ws" | head -1 | cut -d' ' -f2
}

kendi=$(baglan https://matops.example)
baska=$(baglan https://baska.example)
echo "Canlı yayın: kendi sitemizden $kendi (beklenen 101), başka siteden $baska (beklenen 403)"
[ "$kendi" = 101 ] && [ "$baska" = 403 ]
