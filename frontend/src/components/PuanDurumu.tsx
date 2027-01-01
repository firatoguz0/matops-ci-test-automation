import { useState } from 'react';
import { puanMetni } from '../metinler';
import { adEslesir } from '../services/arama';
import type { TurDurumu } from '../services/maclar';
import { AramaKutusu } from './AramaKutusu';
import { BolumSeridi } from './BolumSeridi';
import { OyuncuBaglantisi } from './OyuncuBaglantisi';

interface Props {
  turnuvaId: number;
  puanDurumu: TurDurumu['puanDurumu'];
  kullaniciId: number;
}

export function PuanDurumu({ turnuvaId, puanDurumu, kullaniciId }: Props) {
  const [aranan, setAranan] = useState('');
  // Sıra, aramadan önce verilir. Yoksa aranan oyuncu hep 1. görünürdü.
  const bulunan = puanDurumu
    .map((satir, i) => ({ ...satir, sira: i + 1 }))
    .filter((satir) => adEslesir(satir.ad, aranan));

  return (
    <section className="kart bolum" aria-labelledby="puan-baslik">
      <BolumSeridi id="puan-baslik" baslik="Puan durumu" />
      <AramaKutusu
        id="oyuncu-ara"
        etiket="Oyuncu ara"
        deger={aranan}
        sonuc={bulunan.length > 0 ? `${bulunan.length} oyuncu bulundu.` : 'Bu adla oyuncu bulunamadı.'}
        degisince={setAranan}
      />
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
                <OyuncuBaglantisi turnuvaId={turnuvaId} oyuncuId={satir.oyuncuId} ad={satir.ad} />{' '}
                {satir.oyuncuId === kullaniciId && <span className="siz">Siz</span>}{' '}
                {satir.cekildi && <span className="cekildi">Çekildi</span>}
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
