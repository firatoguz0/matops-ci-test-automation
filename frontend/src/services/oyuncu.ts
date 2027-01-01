import { oturumluIstek } from './api';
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

/** Sonuçlanmış maçların sayısı. Sonuçsuz maç ve BAY sayılmaz. */
export interface SonucSayilari {
  galibiyet: number;
  beraberlik: number;
  yenilgi: number;
}

export interface Istatistik extends SonucSayilari {
  /** Yalnız bakan kişinin puan durumunu görebildiği turnuvalar, yeniden eskiye. Toplam ise hepsini kapsar. */
  turnuvalar: (SonucSayilari & { turnuvaId: number; ad: string })[];
}

export interface OyuncuSayfasi {
  turnuva: Turnuva;
  tur: TurDurumu;
  maclar: Mac[];
  /** Oyuncu bu turnuvada oynamıyorsa istenmez ve null kalır. */
  istatistik: Istatistik | null;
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

const istatistigiGetir = (oyuncuId: number) =>
  oturumluIstek<Istatistik>('GET', `/oyuncular/${oyuncuId}/istatistik`);

/** Maçları göremeyen kişiye sunucu 403 verir, sayfada onun mesajı yazar. */
export async function oyuncuSayfasiniGetir(turnuvaId: number, oyuncuId: number): Promise<OyuncuSayfasi> {
  const [turnuva, tur, maclar] = await Promise.all([
    turnuvayiGetir(turnuvaId),
    turDurumunuGetir(turnuvaId),
    maclariGetir(turnuvaId),
  ]);
  const oynuyor = tur.puanDurumu.some((satir) => satir.oyuncuId === oyuncuId);
  return { turnuva, tur, maclar, istatistik: oynuyor ? await istatistigiGetir(oyuncuId) : null };
}
