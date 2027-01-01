import { Tas } from './Tas';

interface Props {
  turNo: number;
  turSayisi: number;
  bitti: boolean;
  gosterilenTur: number | null;
  turSec: (turNo: number) => void;
}

/** Turnuvanın nerede olduğunu gösteren çizgi. Açılmış tura basılınca onun maçları gelir. Son turda vezir vardır. */
export function TurGostergesi({ turNo, turSayisi, bitti, gosterilenTur, turSec }: Props) {
  const turlar = Array.from({ length: turSayisi }, (_, sira) => sira + 1);
  const gecti = (tur: number) => tur < turNo || (bitti && tur === turNo);
  return (
    <div className="tur-gostergesi">
      <strong>
        Tur {turNo} / {turSayisi}
      </strong>
      <div className="tur-cizgisi" role="group" aria-label="Turlar">
        {turlar.map((tur) => {
          const yazi = tur === turSayisi ? <Tas tur="vezir" boyut={24} /> : tur;
          // Açılmamış turun maçı yoktur, basılamaz.
          if (tur > turNo) {
            return (
              <span key={tur} className="tur" aria-hidden="true">
                {yazi}
              </span>
            );
          }
          return (
            <button
              key={tur}
              type="button"
              className={gecti(tur) ? 'tur gecti' : 'tur guncel'}
              data-testid={`tur-sec-${tur}`}
              aria-label={`${tur}. turun maçlarını göster`}
              aria-pressed={tur === gosterilenTur}
              onClick={() => turSec(tur)}
            >
              {yazi}
            </button>
          );
        })}
      </div>
      {turNo > 1 && <span className="tur-ipucu">Maçlarını görmek için bir tura basın.</span>}
    </div>
  );
}
