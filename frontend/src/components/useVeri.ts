import { useEffect, useRef, useState } from 'react';
import { ApiHatasi } from '../services/api';

export interface Veri<T> {
  deger: T | null;
  hata: ApiHatasi | null;
  /** Yeni veri gelince biter. */
  yenile: () => Promise<void>;
}

/**
 * Ekranın verisini sunucudan okur. Yenilerken eski veri ekranda kalır.
 * Başka bir kaydın ekranı açılırken bileşene yeni bir key verilir, eski kaydın verisi görünmez.
 */
export function useVeri<T>(getir: () => Promise<T>): Veri<T> {
  const [deger, setDeger] = useState<T | null>(null);
  const [hata, setHata] = useState<ApiHatasi | null>(null);
  // Yalnız son okumanın yanıtı kullanılır. Geç gelen eski yanıt yenisinin üstüne yazılmaz.
  const sonOkuma = useRef(0);

  async function oku() {
    const okuma = ++sonOkuma.current;
    try {
      const yeni = await getir();
      if (okuma === sonOkuma.current) setDeger(yeni);
    } catch (e) {
      if (okuma !== sonOkuma.current) return;
      setHata(e instanceof ApiHatasi ? e : new ApiHatasi(0, 'Beklenmeyen bir hata oluştu.'));
    }
  }

  useEffect(() => {
    void oku();
    return () => {
      sonOkuma.current++;
    };
  }, []);

  function yenile() {
    setHata(null);
    return oku();
  }

  return { deger, hata, yenile };
}
