import { oturumluIstek } from './api';

export type ItirazDurumu = 'ACIK' | 'BAS_HAKEMDE' | 'COZULDU';

export interface Itiraz {
  id: number;
  macId: number;
  /** İtirazı açan masa hakemi. */
  hakemId: number;
  aciklama: string;
  durum: ItirazDurumu;
  karar: string | null;
  kararVerenId: number | null;
}

/** Turnuvanın bütün turlarındaki itirazlar. Yalnız atanmış hakemler okuyabilir (FR-17.6). */
export const itirazlariGetir = (turnuvaId: number) =>
  oturumluIstek<Itiraz[]>('GET', `/turnuvalar/${turnuvaId}/itirazlar`);

/** Oyuncunun kendi maçlarındaki itirazlar. Başkasınınkini sunucu göndermez (FR-17.7). */
export const kendiItirazlarimiGetir = (turnuvaId: number) =>
  oturumluIstek<Itiraz[]>('GET', `/turnuvalar/${turnuvaId}/itirazlar/ben`);

export const itirazAc = (macId: number, aciklama: string) =>
  oturumluIstek<Itiraz>('POST', `/maclar/${macId}/itirazlar`, { aciklama });

export const basHakemeIlet = (itirazId: number) => oturumluIstek<Itiraz>('POST', `/itirazlar/${itirazId}/ilet`);

export const kararVer = (itirazId: number, karar: string) =>
  oturumluIstek<Itiraz>('PUT', `/itirazlar/${itirazId}/karar`, { karar });

export const kararBekliyor = (itiraz: Itiraz) => itiraz.durum !== 'COZULDU';
