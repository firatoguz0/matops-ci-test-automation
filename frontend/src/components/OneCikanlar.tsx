import { puanMetni } from '../metinler';
import type { PuanSatiri } from '../services/maclar';
import { Tas } from './Tas';

/** Biten turnuvanın ilk üçü. Turnuva sürerken sıralama yalnız puan durumundadır, maçlar aşağı itilmez. */
export function OneCikanlar({ puanDurumu }: { puanDurumu: PuanSatiri[] }) {
  const birinciler = puanDurumu.filter((satir) => satir.puan === puanDurumu[0]?.puan).length;

  return (
    <>
      <ol className="one-cikanlar" aria-label="Turnuvanın ilk üçü">
        {puanDurumu.slice(0, 3).map((satir, sira) => (
          <li key={satir.oyuncuId} className="kart">
            <span className="one-cikan-sira">{sira === 0 ? 'Turnuvanın birincisi' : `${sira + 1}. sıra`}</span>
            <strong>
              {satir.ad} {satir.cekildi && <span className="cekildi">Çekildi</span>}
            </strong>
            <span>
              <span className="buyuk-puan">{puanMetni(satir.puan)}</span> puan
            </span>
            {sira === 0 && <Tas tur="vezir" boyut={56} />}
          </li>
        ))}
      </ol>
      {birinciler > 1 && (
        <p className="bilgi-kutusu" data-testid="esitlik-notu">
          En yüksek puanda {birinciler} oyuncu eşit. Eşit puanda, turnuva başındaki Elo sıralamasında üstte olan önde
          yer alır.
        </p>
      )}
    </>
  );
}
