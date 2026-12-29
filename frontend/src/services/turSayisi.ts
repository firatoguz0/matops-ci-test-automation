import type { Turnuva } from './turnuvalar';

/** Her turda bütün maçlarını kazananların sayısı yarıya iner. Tek kişi kalana kadar gereken tur sayısıdır. */
export const enAzTur = (oyuncu: number) => Math.ceil(Math.log2(oyuncu));

/** Aynı iki kişi ikinci kez eşleşmez. Oyuncu sayısı tekse her tur bir kişi BAY geçer, bu yüzden bir tur fazladır. */
export const enCokTur = (oyuncu: number) => (oyuncu % 2 === 0 ? oyuncu - 1 : oyuncu);

export type TurSorunu = 'AZ' | 'FAZLA';

/** Yalnız öneridir, turnuva yine de başlatılabilir. Döner sistemde tur sayısı otomatik olduğu için sorun çıkmaz. */
export function turSorunu({ turSayisi }: Turnuva, oyuncu: number): TurSorunu | null {
  if (turSayisi === null || oyuncu < 2) return null;
  if (turSayisi < enAzTur(oyuncu)) return 'AZ';
  return turSayisi > enCokTur(oyuncu) ? 'FAZLA' : null;
}
