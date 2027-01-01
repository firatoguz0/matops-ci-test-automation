import type { Mac, TurDurumu } from '../services/maclar';
import { BolumSeridi } from './BolumSeridi';
import { MacSatiri } from './MacSatiri';
import { PuanDurumu } from './PuanDurumu';
import type { Islem } from './useIslem';

export const MACLAR_BASLIGI = 'maclar-baslik';

interface Props {
  tur: TurDurumu;
  /** Seçilen eski tur. Güncel tur gösterilirken null olur. */
  gecmisTur: number | null;
  gecmisMaclar: Mac[];
  turSec: (turNo: number) => void;
  kullaniciId: number;
  sonucGirebilir: boolean;
  islem: Islem;
}

/** Seçilen turun maçları ve yanında güncel puan durumu. */
export function TurBolumu({ tur, gecmisTur, gecmisMaclar, turSec, kullaniciId, sonucGirebilir, islem }: Props) {
  // Maçlarda yalnız oyuncu ID'si gelir, adlar puan tablosundadır.
  const adlar = new Map(tur.puanDurumu.map((satir) => [satir.oyuncuId, satir.ad]));
  const maclar = gecmisTur === null ? tur.maclar : gecmisMaclar;
  const sonuclanan = maclar.filter((mac) => mac.sonuc !== 'OYNANMADI').length;
  const adi = (oyuncuId: number) => adlar.get(oyuncuId) ?? `Oyuncu ${oyuncuId}`;

  return (
    <div className="tur-duzeni">
      <section className="kart bolum" aria-labelledby={MACLAR_BASLIGI}>
        <BolumSeridi
          id={MACLAR_BASLIGI}
          baslik={`${gecmisTur ?? tur.turNo}. tur maçları`}
          durum={`${sonuclanan} / ${maclar.length} sonuçlandı`}
          testId="tur-basligi"
        />
        <div className="ilerleme" aria-hidden="true">
          <span style={{ width: `${(sonuclanan / maclar.length) * 100}%` }} />
        </div>
        {gecmisTur !== null && (
          <button
            type="button"
            className="dugme-ikincil dugme-tek"
            data-testid="son-tura-don"
            onClick={() => turSec(tur.turNo)}
          >
            Son tura dön
          </button>
        )}
        <ul className="maclar">
          {maclar.map((mac) => (
            <MacSatiri
              key={mac.id}
              mac={mac}
              beyaz={adi(mac.beyazId)}
              siyah={mac.siyahId === null ? null : adi(mac.siyahId)}
              // Geçmiş turun sonucu geri alınamaz (FR-12.2).
              sonucGirebilir={sonucGirebilir && gecmisTur === null}
              islem={islem}
            />
          ))}
        </ul>
      </section>
      <PuanDurumu puanDurumu={tur.puanDurumu} kullaniciId={kullaniciId} />
    </div>
  );
}
