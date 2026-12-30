import { DURUM_ADLARI } from '../metinler';
import type { Turnuva, TurnuvaDurumu } from '../services/turnuvalar';

export type Filtre = TurnuvaDurumu | 'TUMU';

const SECENEKLER: Filtre[] = ['TUMU', 'DEVAM', 'TASLAK', 'BITTI'];

interface Props {
  turnuvalar: Turnuva[];
  secili: Filtre;
  sec: (filtre: Filtre) => void;
}

/** Listeyi duruma göre süzer. Hiç turnuvası olmayan durumun düğmesi görünmez. */
export function DurumFiltresi({ turnuvalar, secili, sec }: Props) {
  const sayi = (filtre: Filtre) =>
    filtre === 'TUMU' ? turnuvalar.length : turnuvalar.filter((turnuva) => turnuva.durum === filtre).length;

  return (
    <div className="filtre" role="group" aria-label="Duruma göre göster">
      {SECENEKLER.filter((filtre) => sayi(filtre) > 0).map((filtre) => (
        <button
          key={filtre}
          type="button"
          aria-pressed={filtre === secili}
          data-testid={`filtre-${filtre}`}
          onClick={() => sec(filtre)}
        >
          {filtre === 'TUMU' ? 'Tümü' : DURUM_ADLARI[filtre]} <span className="filtre-sayisi">{sayi(filtre)}</span>
        </button>
      ))}
    </div>
  );
}
