import type { ReactNode } from 'react';
import { Tas, type TasTuru } from './Tas';

type DurumTuru = 'yukleniyor' | 'hata';

const TASLAR: Record<DurumTuru, TasTuru> = { yukleniyor: 'at', hata: 'sah' };

interface Props {
  tur: DurumTuru;
  mesaj: string;
  /** Örneğin "Tekrar dene" düğmesi. */
  children?: ReactNode;
}

/** Her ekranın yükleniyor ve hata görünümü (NFR-02). Boş liste ListeKarsilamasi'ndadır. */
export function Durum({ tur, mesaj, children }: Props) {
  return (
    <div className={`durum durum-${tur}`} data-testid={`durum-${tur}`} role={tur === 'hata' ? 'alert' : 'status'}>
      <Tas tur={TASLAR[tur]} boyut={56} />
      <p>{mesaj}</p>
      {children}
    </div>
  );
}
