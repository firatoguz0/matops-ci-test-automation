import { useEffect, useRef } from 'react';
import { turnuvayiIzle } from '../services/canli';

/**
 * Açık turnuva sayfasını canlı tutar. Olayın içindeki veri kullanılmaz, sayfa sunucudan yeniden okunur:
 * maç, puan ve durum hep aynı kaynaktan gelir.
 */
export function useCanli(turnuvaId: number, acik: boolean, yenile: () => Promise<void>) {
  const sonYenile = useRef(yenile);
  useEffect(() => {
    sonYenile.current = yenile;
  });

  useEffect(() => {
    if (!acik) return;
    let okunuyor = false;
    let yeniOlay = false;

    // Okuma sürerken gelen olaylar tek bir okumada toplanır. Aynı anda 20 sonuç girilse de 20 kez okunmaz.
    async function oku() {
      yeniOlay = true;
      if (okunuyor) return;
      okunuyor = true;
      while (yeniOlay) {
        yeniOlay = false;
        await sonYenile.current();
      }
      okunuyor = false;
    }

    return turnuvayiIzle(turnuvaId, () => void oku());
  }, [turnuvaId, acik]);
}
