import { oturumluIstek } from './api';

export type GirilenSonuc = 'BEYAZ' | 'SIYAH' | 'BERABERE';
export type Sonuc = GirilenSonuc | 'OYNANMADI' | 'BAY';

export interface Mac {
  id: number;
  turNo: number;
  masaNo: number;
  beyazId: number;
  /** BAY geçen oyuncunun rakibi yoktur. */
  siyahId: number | null;
  sonuc: Sonuc;
  /** Her sonuç değişikliğinde artar. Eski sürümle gelen istek reddedilir. */
  surum: number;
}

export interface PuanSatiri {
  oyuncuId: number;
  ad: string;
  /** Turnuva başladığı andaki Elo. */
  elo: number;
  puan: number;
  /** Turnuvadan çekildi, yeni maç oynamaz. Puanı ve sırası kalır. */
  cekildi: boolean;
}

/** Güncel turun maçları ve sıralı puan durumu. */
export interface TurDurumu {
  turNo: number;
  turSayisi: number | null;
  puanDurumu: PuanSatiri[];
  maclar: Mac[];
}

/** Maçlarda ve itirazlarda yalnız oyuncu ID'si gelir, adlar puan tablosundadır. */
export const oyuncuAdi = (tur: TurDurumu, oyuncuId: number) =>
  tur.puanDurumu.find((satir) => satir.oyuncuId === oyuncuId)?.ad ?? `Oyuncu ${oyuncuId}`;

export const cekildiMi = (tur: TurDurumu, oyuncuId: number | null) =>
  tur.puanDurumu.some((satir) => satir.oyuncuId === oyuncuId && satir.cekildi);

export const turDurumunuGetir = (turnuvaId: number) =>
  oturumluIstek<TurDurumu>('GET', `/turnuvalar/${turnuvaId}/durum`);

/** Açılmış bütün turların maçları, tur ve masa sırasıyla. */
export const maclariGetir = (turnuvaId: number) => oturumluIstek<Mac[]>('GET', `/turnuvalar/${turnuvaId}/maclar`);

/** Tur numarası da gönderilir: başkası aynı turu başlattıysa sunucu ikinci bir tur açmaz. */
export const turBaslat = (turnuvaId: number, turNo: number) =>
  oturumluIstek<TurDurumu>('POST', `/turnuvalar/${turnuvaId}/turlar?turNo=${turNo}`);

export const turnuvayiBitir = (turnuvaId: number) =>
  oturumluIstek<TurDurumu>('POST', `/turnuvalar/${turnuvaId}/bitir`);

/** Oynanmamış maçı rakip kazanır, geri alınamaz (BR-11). */
export const turnuvadanCekil = (turnuvaId: number) =>
  oturumluIstek<TurDurumu>('POST', `/turnuvalar/${turnuvaId}/cekil`);

/** Gelmeyen oyuncuyu baş hakem çeker. */
export const oyuncuyuCek = (turnuvaId: number, oyuncuId: number) =>
  oturumluIstek<TurDurumu>('POST', `/turnuvalar/${turnuvaId}/oyuncular/${oyuncuId}/cekil`);

export const sonucGir = (mac: Mac, sonuc: GirilenSonuc) =>
  oturumluIstek<Mac>('PUT', `/maclar/${mac.id}/sonuc`, { sonuc, surum: mac.surum });

/** Girilmiş sonucu baş hakem değiştirir, geçmiş turda da olsa. Açılmış eşleşmeler aynı kalır (FR-13.1). */
export const sonucuDuzelt = (mac: Mac, sonuc: GirilenSonuc) =>
  oturumluIstek<Mac>('PATCH', `/maclar/${mac.id}/sonuc`, { sonuc, surum: mac.surum });

export const sonucuGeriAl = (mac: Mac) => oturumluIstek<Mac>('POST', `/maclar/${mac.id}/geri-al?surum=${mac.surum}`);
