import { Tas, type TasTuru } from './Tas';

const KENAR = 4;

/** Karenin sırası ve üstündeki taş. */
type Dizilis = Partial<Record<number, TasTuru>>;

const GIRIS_DIZILISI: Dizilis = { 1: 'at', 6: 'vezir', 8: 'kale', 15: 'piyon' };

interface Props {
  taslar?: Dizilis;
  satirSayisi?: number;
  boyut?: number;
}

/** Süs tahtası. */
export function Tahta({ taslar = GIRIS_DIZILISI, satirSayisi = KENAR, boyut = 48 }: Props) {
  return (
    <div className="tahta" aria-hidden="true">
      {Array.from({ length: KENAR * satirSayisi }, (_, kare) => {
        const acik = (Math.floor(kare / KENAR) + (kare % KENAR)) % 2 === 1;
        const tas = taslar[kare];
        return (
          <div key={kare} className={acik ? 'kare acik' : 'kare'}>
            {tas && <Tas tur={tas} boyut={boyut} />}
          </div>
        );
      })}
    </div>
  );
}
