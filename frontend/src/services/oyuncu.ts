import { maclariGetir, turDurumunuGetir, type Mac, type TurDurumu } from './maclar';
import { turnuvayiGetir, type Turnuva } from './turnuvalar';

export type Renk = 'BEYAZ' | 'SIYAH';
/** Maçın, sayfası açılan oyuncu açısından sonucu. */
export type OyuncuSonucu = 'KAZANDI' | 'BERABERE' | 'KAYBETTI' | 'BAY' | 'BEKLENIYOR';

export interface OyuncuMaci {
  id: number;
  turNo: number;
  /** BAY geçilen turda renk ve rakip yoktur. */
  renk: Renk | null;
  rakipId: number | null;
  sonuc: OyuncuSonucu;
  /** Sonuç girilmeden null olur. */
  puan: number | null;
}

export interface OyuncuSayfasi {
  turnuva: Turnuva;
  tur: TurDurumu;
  maclar: Mac[];
}

const PUANLAR: Record<OyuncuSonucu, number | null> = {
  KAZANDI: 1,
  BAY: 1,
  BERABERE: 0.5,
  KAYBETTI: 0,
  BEKLENIYOR: null,
};

function sonucu(mac: Mac, renk: Renk): OyuncuSonucu {
  if (mac.sonuc === 'BAY' || mac.sonuc === 'BERABERE') return mac.sonuc;
  if (mac.sonuc === 'OYNANMADI') return 'BEKLENIYOR';
  return mac.sonuc === renk ? 'KAZANDI' : 'KAYBETTI';
}

/** Oyuncunun bu turnuvadaki maçları, tur sırasıyla. */
export function oyuncununMaclari(maclar: Mac[], oyuncuId: number): OyuncuMaci[] {
  return maclar
    .filter((mac) => mac.beyazId === oyuncuId || mac.siyahId === oyuncuId)
    .map((mac) => {
      const renk = mac.beyazId === oyuncuId ? 'BEYAZ' : 'SIYAH';
      const sonuc = sonucu(mac, renk);
      return {
        id: mac.id,
        turNo: mac.turNo,
        renk: sonuc === 'BAY' ? null : renk,
        rakipId: renk === 'BEYAZ' ? mac.siyahId : mac.beyazId,
        sonuc,
        puan: PUANLAR[sonuc],
      };
    });
}

/** Maçları göremeyen kişiye sunucu 403 verir, sayfada onun mesajı yazar. */
export async function oyuncuSayfasiniGetir(turnuvaId: number): Promise<OyuncuSayfasi> {
  const [turnuva, tur, maclar] = await Promise.all([
    turnuvayiGetir(turnuvaId),
    turDurumunuGetir(turnuvaId),
    maclariGetir(turnuvaId),
  ]);
  return { turnuva, tur, maclar };
}
