import { oturumluIstek } from './api';
import type { Turnuva } from './turnuvalar';

export interface Hakem {
  id: number;
  ad: string;
  rol: 'BAS_HAKEM' | 'MASA_HAKEMI';
}

/** Bitmemiş hiçbir turnuvada görevi olmayan hakemler (FR-06.12). Yalnız organizatör görebilir. */
export const musaitHakemleriGetir = () => oturumluIstek<Hakem[]>('GET', '/hakemler?musait=true');

/** Turnuvaya atanmış hakemler. Giriş yapan herkes görebilir (FR-06.11). */
export const atananHakemleriGetir = (turnuvaId: number) =>
  oturumluIstek<Hakem[]>('GET', `/turnuvalar/${turnuvaId}/hakemler`);

/** Hakem, kendi rolündeki göreve atanır. */
export const hakemAta = (turnuvaId: number, hakemId: number) =>
  oturumluIstek<Turnuva>('POST', `/turnuvalar/${turnuvaId}/hakemler`, { hakemId });

/** Yalnız taslakta yapılabilir. */
export const hakemCikar = (turnuvaId: number, hakemId: number) =>
  oturumluIstek<Turnuva>('DELETE', `/turnuvalar/${turnuvaId}/hakemler/${hakemId}`);

/** Yeni hakem aynı rolde olmalıdır. Turnuva sürerken de yapılabilir. */
export const hakemDegistir = (turnuvaId: number, eskiId: number, yeniId: number) =>
  oturumluIstek<Turnuva>('PUT', `/turnuvalar/${turnuvaId}/hakemler/${eskiId}`, { hakemId: yeniId });
