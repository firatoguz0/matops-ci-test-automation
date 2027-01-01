import { useState } from 'react';
import type { Islem } from './useIslem';

interface Props {
  /** Test adlarının başı: düğme bu adı taşır, uyarı ve onay bundan türer. */
  testId: string;
  dugme: string;
  uyari: string;
  onay: string;
  is: () => Promise<unknown>;
  islem: Islem;
}

/** Geri dönüşü olmayan iş. İlk basışta ne olacağı yazar, iş ikinci basışta yapılır. */
export function OnayliIslem({ testId, dugme, uyari, onay, is, islem }: Props) {
  const [soruluyor, setSoruluyor] = useState(false);

  return (
    <>
      {/* Tek düğmedir, yalnız yazısı değişir: odak kaybolmaz ve güvenli seçenekte durur. */}
      <button
        type="button"
        className={soruluyor ? 'dugme-ikincil dugme-tek' : 'dugme-ikincil dugme-tek tehlikeli'}
        data-testid={soruluyor ? `${testId}-vazgec` : testId}
        aria-expanded={soruluyor}
        disabled={islem.suruyor}
        onClick={() => setSoruluyor(!soruluyor)}
      >
        {soruluyor ? 'Vazgeç' : dugme}
      </button>
      {soruluyor && (
        <div className="bilgi-kutusu bolum" role="alert">
          <p data-testid={`${testId}-uyarisi`}>{uyari}</p>
          <button
            type="button"
            className="dugme-ana dugme-tek tehlikeli"
            data-testid={`${testId}-onayla`}
            disabled={islem.suruyor}
            onClick={() => islem.calistir(is)}
          >
            {onay}
          </button>
        </div>
      )}
    </>
  );
}
