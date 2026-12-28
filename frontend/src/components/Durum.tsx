import type { ReactNode } from 'react';
import { Tas, type TasTuru } from './Tas';

type DurumTuru = 'yukleniyor' | 'bos' | 'hata';

const TASLAR: Record<DurumTuru, TasTuru> = { yukleniyor: 'at', bos: 'piyon', hata: 'sah' };

interface Props {
  tur: DurumTuru;
  mesaj: string;
  /** Örneğin "Tekrar dene" düğmesi. */
  children?: ReactNode;
}

/** Her ekranın yükleniyor, boş ve hata görünümü (NFR-02). */
export function Durum({ tur, mesaj, children }: Props) {
  return (
    <div className={`durum durum-${tur}`} data-testid={`durum-${tur}`} role={tur === 'hata' ? 'alert' : 'status'}>
      <Tas tur={TASLAR[tur]} boyut={56} />
      <p>{mesaj}</p>
      {children}
    </div>
  );
}
