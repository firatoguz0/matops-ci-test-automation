import type { InputHTMLAttributes } from 'react';

interface Props extends Omit<InputHTMLAttributes<HTMLInputElement>, 'onChange'> {
  id: string;
  etiket: string;
  deger: string;
  degisince: (deger: string) => void;
  hataId: string;
  hata?: string;
  /** Kutunun altında hep duran açıklama. */
  ipucu?: string;
}

/** Etiketi ve hata yazısı olan yazı kutusu. Hata, ekran okuyucuya kutuyla birlikte okutulur. */
export function Alan({ id, etiket, deger, degisince, hataId, hata, ipucu, ...kutu }: Props) {
  const ipucuId = `${id}-ipucu`;
  return (
    <div className="alan">
      <label htmlFor={id}>{etiket}</label>
      <input
        {...kutu}
        id={id}
        data-testid={id}
        value={deger}
        onChange={(olay) => degisince(olay.target.value)}
        aria-invalid={hata ? true : undefined}
        aria-describedby={[hata && hataId, ipucu && ipucuId].filter(Boolean).join(' ') || undefined}
      />
      {hata && (
        <p id={hataId} data-testid={hataId} className="hata-yazisi">
          {hata}
        </p>
      )}
      {ipucu && (
        <p id={ipucuId} className="ikincil">
          {ipucu}
        </p>
      )}
    </div>
  );
}
