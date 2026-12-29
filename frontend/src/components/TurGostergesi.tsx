import { Tas } from './Tas';

interface Props {
  turNo: number;
  turSayisi: number;
  bitti: boolean;
}

/** Turnuvanın nerede olduğunu gösteren çizgi. Son turun yerinde vezir vardır. */
export function TurGostergesi({ turNo, turSayisi, bitti }: Props) {
  const turlar = Array.from({ length: turSayisi }, (_, sira) => sira + 1);
  const gecti = (tur: number) => tur < turNo || (bitti && tur === turNo);
  return (
    <div className="tur-gostergesi">
      <strong>
        Tur {turNo} / {turSayisi}
      </strong>
      <div className="tur-cizgisi" aria-hidden="true">
        {turlar.map((tur) => (
          <span key={tur} className={gecti(tur) ? 'tur gecti' : tur === turNo ? 'tur guncel' : 'tur'}>
            {tur === turSayisi ? <Tas tur="vezir" boyut={24} /> : tur}
          </span>
        ))}
      </div>
    </div>
  );
}
