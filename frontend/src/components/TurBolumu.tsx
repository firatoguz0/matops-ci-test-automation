import { puanMetni } from '../metinler';
import type { TurDurumu } from '../services/maclar';
import { MacSatiri } from './MacSatiri';
import type { Islem } from './useIslem';

interface Props {
  tur: TurDurumu;
  sonucGirebilir: boolean;
  islem: Islem;
}

/** Güncel turun maçları ve yanında puan durumu. */
export function TurBolumu({ tur, sonucGirebilir, islem }: Props) {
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
      <section className="kart bolum" aria-labelledby="puan-baslik">
        <h2 id="puan-baslik">Puan durumu</h2>
        <table className="puan-tablosu">
          <thead className="gizli-yazi">
            <tr>
              <th scope="col">Sıra</th>
              <th scope="col">Oyuncu</th>
              <th scope="col">Puan</th>
            </tr>
          </thead>
          <tbody>
            {tur.puanDurumu.map((satir, sira) => (
              <tr key={satir.oyuncuId} data-testid="puan-satiri">
                <td>
                  <span className="sira">{sira + 1}</span>
                </td>
                <td>{satir.ad}</td>
                <td className="puan" data-testid="puan">
                  {puanMetni(satir.puan)}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  );
}
