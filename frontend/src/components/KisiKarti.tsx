import type { ReactNode } from 'react';
import { basHarfler } from '../metinler';

interface Props {
  ad: string;
  /** Adın altındaki küçük yazı, örneğin "Elo 1500". */
  bilgi?: string;
  /** Henüz onaylanmamış kişi beyaz kartta durur. */
  bekliyor?: boolean;
  testId: string;
  /** Sağdaki düğmeler ve altta açılan bölüm. */
  children?: ReactNode;
}

/** Hakem veya başvuran. Liste içinde kullanılır. */
export function KisiKarti({ ad, bilgi, bekliyor = false, testId, children }: Props) {
  return (
    <li className={bekliyor ? 'kisi-karti bekliyor' : 'kisi-karti'} data-testid={testId}>
      <span className="bas-harfler" aria-hidden="true">
        {basHarfler(ad)}
      </span>
      <span className="kisi-adi">
        <strong>{ad}</strong>
        {bilgi && <span className="ikincil">{bilgi}</span>}
      </span>
      {children}
    </li>
  );
}
