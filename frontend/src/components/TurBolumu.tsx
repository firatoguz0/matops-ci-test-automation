import { kararBekliyor, type Itiraz } from '../services/itirazlar';
import { cekildiMi, oyuncuAdi, type Mac, type TurDurumu } from '../services/maclar';
import { BolumSeridi } from './BolumSeridi';
import { MacSatiri } from './MacSatiri';
import { PuanDurumu } from './PuanDurumu';
import type { Islem } from './useIslem';

export const MACLAR_BASLIGI = 'maclar-baslik';

interface Props {
  turnuvaId: number;
  tur: TurDurumu;
  /** Seçilen eski tur. Güncel tur gösterilirken null olur. */
  gecmisTur: number | null;
  gecmisMaclar: Mac[];
  turSec: (turNo: number) => void;
  /** Kullanıcının görebildiği itirazlar. */
  itirazlar: Itiraz[];
  kullaniciId: number;
  sonucGirebilir: boolean;
  sonucDuzeltebilir: boolean;
  islem: Islem;
}

/** Seçilen turun maçları ve yanında güncel puan durumu. */
export function TurBolumu(props: Props) {
  const { tur, gecmisTur, gecmisMaclar, turSec, itirazlar, kullaniciId, islem } = props;
  const kendiMaci = (mac: Mac) => mac.beyazId === kullaniciId || mac.siyahId === kullaniciId;
  // Oyuncu kendi maçını aramasın diye o başa gelir, diğerleri masa sırasında kalır.
  const maclar = (gecmisTur === null ? tur.maclar : gecmisMaclar).toSorted(
    (a, b) => Number(kendiMaci(b)) - Number(kendiMaci(a)),
  );
  const sonuclanan = maclar.filter((mac) => mac.sonuc !== 'OYNANMADI').length;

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
              beyaz={oyuncuAdi(tur, mac.beyazId)}
              siyah={mac.siyahId === null ? null : oyuncuAdi(tur, mac.siyahId)}
              kendiMaci={kendiMaci(mac)}
              itirazBekliyor={itirazlar.some((itiraz) => itiraz.macId === mac.id && kararBekliyor(itiraz))}
              // Geçmiş turun sonucu geri alınamaz (FR-12.2), maçına itiraz da açılamaz (FR-17.1).
              sonucGirebilir={props.sonucGirebilir && gecmisTur === null}
              // Çekilmeyle kapanan maçı masa hakemi geri alamaz, baş hakem düzeltir (FR-21.9).
              cekilenVar={cekildiMi(tur, mac.beyazId) || cekildiMi(tur, mac.siyahId)}
              sonucDuzeltebilir={props.sonucDuzeltebilir}
              islem={islem}
            />
          ))}
        </ul>
      </section>
      <PuanDurumu turnuvaId={props.turnuvaId} puanDurumu={tur.puanDurumu} kullaniciId={kullaniciId} />
    </div>
  );
}
