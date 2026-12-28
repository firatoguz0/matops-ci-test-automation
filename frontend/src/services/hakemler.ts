import { oturumluIstek } from './api';
import type { Turnuva } from './turnuvalar';

export interface Hakem {
  id: number;
  ad: string;
  rol: 'BAS_HAKEM' | 'MASA_HAKEMI';
}

/** Kayıtlı bütün hakemler. Yalnız organizatör görebilir (FR-06.2). */
export const hakemleriGetir = () => oturumluIstek<Hakem[]>('GET', '/hakemler');

/** Hakem, kendi rolündeki göreve atanır. */
export const hakemAta = (turnuvaId: number, hakemId: number) =>
  oturumluIstek<Turnuva>('POST', `/turnuvalar/${turnuvaId}/hakemler`, { hakemId });
