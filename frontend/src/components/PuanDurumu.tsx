import { useState } from 'react';
import { puanMetni } from '../metinler';
import { adEslesir } from '../services/arama';
import type { TurDurumu } from '../services/maclar';
import { AramaKutusu } from './AramaKutusu';

interface Props {
  puanDurumu: TurDurumu['puanDurumu'];
  kullaniciId: number;
}

export function PuanDurumu({ puanDurumu, kullaniciId }: Props) {
  const [aranan, setAranan] = useState('');
  // Sıra, aramadan önce verilir. Yoksa aranan oyuncu hep 1. görünürdü.
  const bulunan = puanDurumu
    .map((satir, i) => ({ ...satir, sira: i + 1 }))
    .filter((satir) => adEslesir(satir.ad, aranan));

  return (
    <section className="kart bolum" aria-labelledby="puan-baslik">
      <h2 id="puan-baslik">Puan durumu</h2>
      <AramaKutusu id="oyuncu-ara" etiket="Oyuncu ara" deger={aranan} degisince={setAranan} />
      {bulunan.length === 0 && (
        <p role="status" data-testid="oyuncu-bulunamadi">
          Bu adla oyuncu bulunamadı.
        </p>
      )}
      <table className="puan-tablosu">
        <thead className="gizli-yazi">
          <tr>
            <th scope="col">Sıra</th>
            <th scope="col">Oyuncu</th>
            <th scope="col">Puan</th>
          </tr>
        </thead>
        <tbody>
          {bulunan.map((satir) => (
            <tr
              key={satir.oyuncuId}
              className={satir.oyuncuId === kullaniciId ? 'kendi-satiri' : undefined}
              data-testid="puan-satiri"
            >
              <td>
                <span className="sira" data-testid="puan-sirasi">
                  {satir.sira}
                </span>
              </td>
              <td data-testid="puan-adi">
                {satir.ad} {satir.oyuncuId === kullaniciId && <span className="siz">Siz</span>}
              </td>
              <td className="puan" data-testid="puan">
                {puanMetni(satir.puan)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
