import { useEffect, useRef, useState, type SubmitEvent } from 'react';
import { ApiHatasi } from '../services/api';

/** Formların ortak davranışı: gönderirken bekler, hatayı saklar ve ilk hatalı kutuya gider. */
export function useGonderim(islem: () => Promise<void>) {
  const form = useRef<HTMLFormElement>(null);
  const [gonderiliyor, setGonderiliyor] = useState(false);
  // Düğme ancak ekran çizilince kapanır. Bu değer hemen değişir, çok hızlı ikinci basışı da durdurur.
  const mesgul = useRef(false);
  const [hata, setHata] = useState<ApiHatasi | null>(null);

  useEffect(() => {
    if (hata) form.current?.querySelector<HTMLInputElement>('[aria-invalid="true"]')?.focus();
  }, [hata]);

  async function gonder(olay: SubmitEvent<HTMLFormElement>) {
    olay.preventDefault();
    if (mesgul.current) return;
    mesgul.current = true;
    setGonderiliyor(true);
    setHata(null);
    try {
      await islem();
    } catch (e) {
      setHata(e instanceof ApiHatasi ? e : new ApiHatasi(0, 'Beklenmeyen bir hata oluştu. Yeniden deneyin.'));
    } finally {
      mesgul.current = false;
      setGonderiliyor(false);
    }
  }

  /** Alan hatalıysa gösterilecek metni verir. */
  function alanHatasi<A extends string>(alan: A, metinler: Record<A, string>) {
    return hata && alan in hata.alanlar ? metinler[alan] : undefined;
  }

  return { form, gonder, gonderiliyor, hata, alanHatasi };
}
