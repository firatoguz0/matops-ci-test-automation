import { oturumluIstek } from './api';
import type { Kullanici } from './hesap';

export type TurnuvaDurumu = 'TASLAK' | 'DEVAM' | 'BITTI';
export type EslestirmeTuru = 'HOLLANDA' | 'DONER';

/** Organizatörün belirlediği alanlar. */
export interface TurnuvaAyarlari {
  ad: string;
  tempo: string;
  eslestirmeTuru: EslestirmeTuru;
  /** Döner sistemde ilk tur başlayana kadar boştur, sunucu oyuncu sayısından hesaplar (BR-08). */
  turSayisi: number | null;
  minElo: number | null;
  maxElo: number | null;
  /** Gün, örneğin "2027-01-03". Tarih eklenmeden önce açılmış turnuvalarda boştur. */
  baslangicTarihi: string | null;
}

export interface Turnuva extends TurnuvaAyarlari {
  id: number;
  organizatorId: number;
  durum: TurnuvaDurumu;
  basHakemId: number | null;
  masaHakemiIdleri: number[];
}

export const turnuvalariGetir = () => oturumluIstek<Turnuva[]>('GET', '/turnuvalar');
/** Kullanıcının açtığı, hakem olduğu veya başvurduğu turnuvalar. */
export const turnuvalarimiGetir = () => oturumluIstek<Turnuva[]>('GET', '/ben/turnuvalar');

export interface TurnuvaListesi {
  turnuvalar: Turnuva[];
  /** Oyuncunun başvurduğu turnuvalar. Diğer rollerde boştur, onların görevi turnuvanın içinde yazar. */
  basvurulanlar: Set<number>;
}

export async function listeyiGetir(kullanici: Kullanici): Promise<TurnuvaListesi> {
  const [turnuvalar, kendi] = await Promise.all([
    turnuvalariGetir(),
    kullanici.rol === 'OYUNCU' ? turnuvalarimiGetir() : [],
  ]);
  return { turnuvalar, basvurulanlar: new Set(kendi.map((turnuva) => turnuva.id)) };
}

export const turnuvayiGetir = (id: number) => oturumluIstek<Turnuva>('GET', `/turnuvalar/${id}`);
export const turnuvaAc = (ayarlar: TurnuvaAyarlari) => oturumluIstek<Turnuva>('POST', '/turnuvalar', ayarlar);
/** Yalnız taslak silinir, başvuruları da birlikte gider. */
export const turnuvayiSil = (id: number) => oturumluIstek<void>('DELETE', `/turnuvalar/${id}`);
export const turnuvayiDuzenle = (id: number, ayarlar: TurnuvaAyarlari) =>
  oturumluIstek<Turnuva>('PUT', `/turnuvalar/${id}`, ayarlar);
