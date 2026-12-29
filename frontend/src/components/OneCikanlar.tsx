import { puanMetni } from '../metinler';
import type { PuanSatiri } from '../services/maclar';
import { Tas } from './Tas';

interface Props {
  puanDurumu: PuanSatiri[];
  bitti: boolean;
}

/** İlk üç oyuncu. Kimse puan almadıysa sıralama henüz bir şey anlatmaz, gösterilmez. */
export function OneCikanlar({ puanDurumu, bitti }: Props) {
  if (!puanDurumu[0]?.puan) return null;
  return (
    <ol className="one-cikanlar" aria-label={bitti ? 'Turnuvanın ilk üçü' : 'Şu anki ilk üç'}>
      {puanDurumu.slice(0, 3).map((satir, sira) => (
        <li key={satir.oyuncuId} className="kart">
          <span className="one-cikan-sira">{bitti && sira === 0 ? 'Turnuvanın birincisi' : `${sira + 1}. sıra`}</span>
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
