import type { Istatistik, SonucSayilari } from '../services/oyuncu';
import { BolumSeridi } from './BolumSeridi';

const DILIMLER = [
  { alan: 'galibiyet', sinif: 'dilim-galibiyet' },
  { alan: 'beraberlik', sinif: 'dilim-beraberlik' },
  { alan: 'yenilgi', sinif: 'dilim-yenilgi' },
] as const;

const macSayisi = ({ galibiyet, beraberlik, yenilgi }: SonucSayilari) => galibiyet + beraberlik + yenilgi;

/** Oyuncunun bütün turnuvalardaki sonuçları: üstte toplam, altında turnuva turnuva. */
export function GenelIstatistik({ istatistik }: { istatistik: Istatistik }) {
  const toplam = macSayisi(istatistik);
  const gizliMacVar = istatistik.turnuvalar.reduce((sayi, turnuva) => sayi + macSayisi(turnuva), 0) < toplam;

  return (
    <section className="kart bolum" aria-labelledby="genel-baslik">
      <BolumSeridi id="genel-baslik" baslik="Bütün turnuvalar" durum={toplam > 0 ? `${toplam} maç` : null} />
      {toplam === 0 ? (
        <p data-testid="genel-bos">Henüz oynanmış maçı yok.</p>
      ) : (
        <>
          <ul className="grafik-aciklamasi" data-testid="genel-sonuclar">
            {DILIMLER.map(({ alan, sinif }) => (
              <li key={alan}>
                <span className={`grafik-rengi ${sinif}`} aria-hidden="true" />
                <strong>{istatistik[alan]}</strong> {alan}
              </li>
            ))}
          </ul>
          <SonucCubugu sayilar={istatistik} />
          {istatistik.turnuvalar.length > 0 && (
            <ul className="genel-turnuvalar">
              {istatistik.turnuvalar.map((turnuva) => (
                <li key={turnuva.turnuvaId} data-testid="genel-turnuva">
                  <span className="genel-turnuva-adi">{turnuva.ad}</span>
                  <SonucCubugu sayilar={turnuva} />
                  <span className="genel-turnuva-maclari">{macSayisi(turnuva)} maç</span>
                </li>
              ))}
            </ul>
          )}
          <p className="ikincil">
            Sonucu girilmemiş maçlar ve BAY sayılmaz.
            {gizliMacVar && ' Yalnız puan durumunu görebildiğiniz turnuvalar tek tek yazılır.'}
          </p>
        </>
      )}
    </section>
  );
}

/** Sonuçların payı. Sayılar dilimlerin içinde de yazar, renk tek başına anlam taşımaz. */
function SonucCubugu({ sayilar }: { sayilar: SonucSayilari }) {
  const aciklama = DILIMLER.map(({ alan }) => `${sayilar[alan]} ${alan}`).join(', ');
  return (
    <div className="sonuc-cubugu" role="img" aria-label={aciklama} title={aciklama}>
      {DILIMLER.filter(({ alan }) => sayilar[alan] > 0).map(({ alan, sinif }) => (
        <span key={alan} className={sinif} style={{ flexGrow: sayilar[alan] }}>
          {sayilar[alan]}
        </span>
      ))}
    </div>
  );
}
