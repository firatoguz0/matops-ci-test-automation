import { puanMetni } from '../metinler';
import type { PuanSatiri } from '../services/maclar';
import { Tas } from './Tas';

/** Biten turnuvanın ilk üçü. Turnuva sürerken sıralama yalnız puan durumundadır, maçlar aşağı itilmez. */
export function OneCikanlar({ puanDurumu }: { puanDurumu: PuanSatiri[] }) {
  return (
    <ol className="one-cikanlar" aria-label="Turnuvanın ilk üçü">
      {puanDurumu.slice(0, 3).map((satir, sira) => (
        <li key={satir.oyuncuId} className="kart">
          <span className="one-cikan-sira">{sira === 0 ? 'Turnuvanın birincisi' : `${sira + 1}. sıra`}</span>
          <strong>{satir.ad}</strong>
          <span>
            <span className="buyuk-puan">{puanMetni(satir.puan)}</span> puan
          </span>
          {sira === 0 && <Tas tur="vezir" boyut={56} />}
        </li>
      ))}
    </ol>
  );
}
