import { Tas, type TasTuru } from './Tas';

const KENAR = 4;
const TASLAR: Partial<Record<number, TasTuru>> = { 1: 'at', 6: 'vezir', 8: 'kale', 15: 'piyon' };

/** Karşılama ekranındaki süs tahtası. */
export function Tahta() {
  return (
    <div className="tahta" aria-hidden="true">
      {Array.from({ length: KENAR * KENAR }, (_, kare) => {
        const acik = (Math.floor(kare / KENAR) + (kare % KENAR)) % 2 === 1;
        const tas = TASLAR[kare];
        return (
          <div key={kare} className={acik ? 'kare acik' : 'kare'}>
            {tas && <Tas tur={tas} boyut={48} />}
          </div>
        );
      })}
    </div>
  );
}
