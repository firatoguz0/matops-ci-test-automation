import type { TurDurumu } from '../services/maclar';
import { MacSatiri } from './MacSatiri';
import { PuanDurumu } from './PuanDurumu';
import type { Islem } from './useIslem';

interface Props {
  tur: TurDurumu;
  kullaniciId: number;
  sonucGirebilir: boolean;
  islem: Islem;
}

/** Güncel turun maçları ve yanında puan durumu. */
export function TurBolumu({ tur, kullaniciId, sonucGirebilir, islem }: Props) {
  // Maçlarda yalnız oyuncu ID'si gelir, adlar puan tablosundadır.
  const adlar = new Map(tur.puanDurumu.map((satir) => [satir.oyuncuId, satir.ad]));
  const sonuclanan = tur.maclar.filter((mac) => mac.sonuc !== 'OYNANMADI').length;
  const adi = (oyuncuId: number) => adlar.get(oyuncuId) ?? `Oyuncu ${oyuncuId}`;

  return (
    <div className="tur-duzeni">
      <section className="kart bolum" aria-labelledby="maclar-baslik">
        <div className="baslik">
          <h2 id="maclar-baslik" data-testid="tur-basligi">
            {tur.turNo}. tur maçları
          </h2>
          <span className="ikincil">
            {sonuclanan} / {tur.maclar.length} sonuçlandı
          </span>
        </div>
        <div className="ilerleme" aria-hidden="true">
          <span style={{ width: `${(sonuclanan / tur.maclar.length) * 100}%` }} />
        </div>
        <ul className="maclar">
          {tur.maclar.map((mac) => (
            <MacSatiri
              key={mac.id}
              mac={mac}
              beyaz={adi(mac.beyazId)}
              siyah={mac.siyahId === null ? null : adi(mac.siyahId)}
              sonucGirebilir={sonucGirebilir}
              islem={islem}
            />
          ))}
        </ul>
      </section>
      <PuanDurumu puanDurumu={tur.puanDurumu} kullaniciId={kullaniciId} />
    </div>
  );
}
