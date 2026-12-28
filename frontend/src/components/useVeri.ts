import { useEffect, useState } from 'react';
import { ApiHatasi } from '../services/api';

export interface Veri<T> {
  deger: T | null;
  hata: ApiHatasi | null;
  yenile: () => void;
}

/**
 * Ekranın verisini sunucudan okur. Yenilerken eski veri ekranda kalır.
 * Başka bir kaydın ekranı açılırken bileşene yeni bir key verilir, eski kaydın verisi görünmez.
 */
export function useVeri<T>(getir: () => Promise<T>): Veri<T> {
  const [deger, setDeger] = useState<T | null>(null);
  const [hata, setHata] = useState<ApiHatasi | null>(null);
  const [okuma, setOkuma] = useState(1);

  useEffect(() => {
    let gecerli = true;
    getir().then(
      (yeni) => gecerli && setDeger(yeni),
      (e: unknown) => gecerli && setHata(e instanceof ApiHatasi ? e : new ApiHatasi(0, 'Beklenmeyen bir hata oluştu.')),
    );
    return () => {
      gecerli = false;
    };
  }, [okuma]);

  function yenile() {
    setHata(null);
    setOkuma((onceki) => onceki + 1);
  }

  return { deger, hata, yenile };
}
