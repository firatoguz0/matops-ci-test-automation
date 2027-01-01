import { ApiHatasi, oturumluIstek } from './api';

export interface Basvuru {
  id: number;
  oyuncuId: number;
  ad: string;
  elo: number;
  onaylandi: boolean;
}

export const basvur = (turnuvaId: number) => oturumluIstek<Basvuru>('POST', `/turnuvalar/${turnuvaId}/kayitlar`);

/** Başvuru silinir. Turnuva başlayınca bunun yerine turnuvadan çekilinir. */
export const basvurumuGeriCek = (turnuvaId: number) =>
  oturumluIstek<void>('DELETE', `/turnuvalar/${turnuvaId}/kayitlar/ben`);

/** Turnuvaya yapılan başvurular. Yalnız turnuvanın sahibi görebilir. */
export const basvurulariGetir = (turnuvaId: number) =>
  oturumluIstek<Basvuru[]>('GET', `/turnuvalar/${turnuvaId}/kayitlar`);

export const basvuruyuOnayla = (basvuruId: number) =>
  oturumluIstek<Basvuru>('PATCH', `/kayitlar/${basvuruId}`, { onaylandi: true });

/** Oyuncunun kendi başvurusu. Başvurmadıysa sunucu 404 verir, bu bir hata değildir (FR-09.2). */
export async function kendiBasvurumuGetir(turnuvaId: number): Promise<Basvuru | null> {
  try {
    return await oturumluIstek<Basvuru>('GET', `/turnuvalar/${turnuvaId}/kayitlar/ben`);
  } catch (e) {
    if (e instanceof ApiHatasi && e.kod === 404) return null;
    throw e;
  }
}
