import { oturumluIstek } from './api';

export type TurnuvaDurumu = 'TASLAK' | 'DEVAM' | 'BITTI';

/** Listede gösterilen alanlar. API'nin diğer alanları adım 7'de eklenir. */
export interface Turnuva {
  id: number;
  ad: string;
  durum: TurnuvaDurumu;
}

export const turnuvalariGetir = () => oturumluIstek<Turnuva[]>('GET', '/turnuvalar');
