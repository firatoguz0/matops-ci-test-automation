import { guncelOturum } from './oturum';

/** Sunucunun "buna yetkin yok" kapanışı: oturum bitti veya kişinin turnuvadaki görevi sona erdi. */
const YETKI_YOK = 1008;
const ILK_BEKLEME = 1_000;
const EN_UZUN_BEKLEME = 30_000;

/**
 * Turnuvayı canlı izler, değişiklik olunca haber verir. Bağlantı koparsa yeniden kurar.
 * Dönen işlev izlemeyi bitirir.
 */
export function turnuvayiIzle(turnuvaId: number, degisti: () => void): () => void {
  let baglanti: WebSocket;
  let zamanlayici: number | undefined;
  let bekleme = ILK_BEKLEME;
  let bitti = false;

  function baglan() {
    baglanti = new WebSocket(`${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}/ws`);
    // Anahtar adrese yazılmaz, çünkü adresler sunucu kayıtlarında görünür.
    baglanti.onopen = () => baglanti.send(JSON.stringify({ turnuvaId, token: guncelOturum()?.token }));
    // İlk mesaj abonelik yanıtıdır. Onda da haber verilir, bağlantı yokken olanlar böyle yakalanır.
    baglanti.onmessage = () => {
      bekleme = ILK_BEKLEME;
      if (!bitti) degisti();
    };
    baglanti.onclose = ({ code }) => {
      if (bitti) return;
      if (code === YETKI_YOK) {
        degisti();
        return;
      }
      zamanlayici = window.setTimeout(baglan, bekleme);
      bekleme = Math.min(bekleme * 2, EN_UZUN_BEKLEME);
    };
  }

  baglan();
  return () => {
    bitti = true;
    window.clearTimeout(zamanlayici);
    baglanti.close();
  };
}
