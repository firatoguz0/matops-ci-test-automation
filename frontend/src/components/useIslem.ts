import { useRef, useState } from 'react';
import { ApiHatasi } from '../services/api';

export interface Islem {
  calistir: (is: () => Promise<unknown>) => Promise<void>;
  suruyor: boolean;
  hata: string | null;
}

/**
 * Düğmeyle yapılan işler: onayla, ata, başvur. İş hata verse de ekran sunucudan yeniden okunur,
 * çünkü hatanın nedeni çoğu zaman başkasının arada yaptığı değişikliktir.
 */
export function useIslem(yenile: () => Promise<void>): Islem {
  const [suruyor, setSuruyor] = useState(false);
  // Düğme ancak ekran çizilince kapanır. Bu değer çok hızlı ikinci basışı da durdurur.
  const mesgul = useRef(false);
  const [hata, setHata] = useState<string | null>(null);

  async function calistir(is: () => Promise<unknown>) {
    if (mesgul.current) return;
    mesgul.current = true;
    setSuruyor(true);
    setHata(null);
    try {
      await is();
    } catch (e) {
      setHata(e instanceof ApiHatasi ? e.message : 'Beklenmeyen bir hata oluştu. Yeniden deneyin.');
    }
    await yenile();
    mesgul.current = false;
    setSuruyor(false);
  }

  return { calistir, suruyor, hata };
}
