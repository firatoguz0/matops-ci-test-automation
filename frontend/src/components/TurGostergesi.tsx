import { Tas } from './Tas';

interface Props {
  turNo: number;
  turSayisi: number;
}

/** Tahta kareleri gibi dizilen turlar. Piyon bulunulan turda durur, son karede vezir vardır. */
export function TurGostergesi({ turNo, turSayisi }: Props) {
  const turlar = Array.from({ length: turSayisi }, (_, sira) => sira + 1);
  return (
    <div className="tur-gostergesi">
      <span className="ikincil">
        Tur {turNo} / {turSayisi}
      </span>
      <div className="tur-kareleri" aria-hidden="true">
        {turlar.map((tur) => (
          <span key={tur} className={tur === turNo ? 'tur-karesi guncel' : 'tur-karesi'}>
            {tur === turSayisi ? <Tas tur="vezir" boyut={24} /> : tur === turNo ? <Tas tur="piyon" boyut={24} /> : tur}
          </span>
        ))}
      </div>
    </div>
  );
}
