import type { ComponentProps } from 'react';
import { Tas } from './Tas';

const KENAR = 4;

type TahtadakiTas = Pick<ComponentProps<typeof Tas>, 'tur' | 'renk'>;

// Beyaz at aynı anda siyah şahı ve veziri tehdit ediyor ("çatal").
const TASLAR: Partial<Record<number, TahtadakiTas>> = {
  3: { tur: 'sah', renk: 'siyah' },
  5: { tur: 'at', renk: 'beyaz' },
  8: { tur: 'piyon', renk: 'beyaz' },
  14: { tur: 'vezir', renk: 'siyah' },
};

/** Karşılama ekranındaki süs tahtası. */
export function Tahta() {
  return (
    <div className="tahta" aria-hidden="true">
      {Array.from({ length: KENAR * KENAR }, (_, kare) => {
        const acik = (Math.floor(kare / KENAR) + (kare % KENAR)) % 2 === 0;
        const tas = TASLAR[kare];
        return (
          <div key={kare} className={acik ? 'kare acik' : 'kare'}>
            {tas && <Tas {...tas} boyut={64} />}
          </div>
        );
      })}
    </div>
  );
}
