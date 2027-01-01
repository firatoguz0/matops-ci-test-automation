import { OYUNCU_SONUCLARI, puanMetni } from '../metinler';
import { oyuncuAdi, type TurDurumu } from '../services/maclar';
import type { OyuncuMaci } from '../services/oyuncu';
import { BolumSeridi } from './BolumSeridi';
import { OyuncuBaglantisi } from './OyuncuBaglantisi';

interface Props {
  turnuvaId: number;
  tur: TurDurumu;
  maclar: OyuncuMaci[];
}

/** Oyuncunun turnuvadaki maçları, tur tur. */
export function OyuncuMaclari({ turnuvaId, tur, maclar }: Props) {
  return (
    <section className="kart bolum" aria-labelledby="oyuncu-maclari-baslik">
      <BolumSeridi id="oyuncu-maclari-baslik" baslik="Bu turnuvadaki maçları" />
      <div className="oyuncu-maclari">
        {/* Dar ekranda sütun kalmaz, başlık gizlenir ve rakibin önünde "Rakip:" yazar. */}
        <div className="oyuncu-maclari-basligi" aria-hidden="true">
          <span>Tur</span>
          <span>Renk</span>
          <span>Rakip</span>
          <span>Sonuç</span>
          <span>Puan</span>
        </div>
        <ul>
          {maclar.map((mac) => (
            <li key={mac.id} data-testid="oyuncu-maci">
              <span className="oyuncu-maci-turu">{mac.turNo}. tur</span>
              <span className="oyuncu-maci-rengi">
                {mac.renk && <span className={`renk-karesi ${mac.renk.toLowerCase()}`} aria-hidden="true" />}
                {mac.renk === 'BEYAZ' && 'Beyaz'}
                {mac.renk === 'SIYAH' && 'Siyah'}
              </span>
              <span className="oyuncu-maci-rakibi">
                {mac.rakipId === null ? (
                  'Rakip yok'
                ) : (
                  <>
                    <span className="rakip-etiketi">Rakip: </span>
                    <OyuncuBaglantisi turnuvaId={turnuvaId} oyuncuId={mac.rakipId} ad={oyuncuAdi(tur, mac.rakipId)} />
                  </>
                )}
              </span>
              <span className={`oyuncu-sonucu sonuc-${mac.sonuc}`}>{OYUNCU_SONUCLARI[mac.sonuc]}</span>
              <span className="oyuncu-maci-puani">{mac.puan !== null && `${puanMetni(mac.puan)} puan`}</span>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
