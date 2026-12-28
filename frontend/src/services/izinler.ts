import type { Kullanici } from './hesap';
import type { Turnuva } from './turnuvalar';

/**
 * Kimin ne yapabileceği yalnız burada hesaplanır. Ekranlar buna göre düğme gösterir.
 * Asıl denetim sunucudadır: düğmeyi gizlemek yetkilendirme değildir.
 */
export const turnuvaAcabilir = (kullanici: Kullanici) => kullanici.rol === 'ORGANIZATOR';

export type Gorev = 'SAHIP' | 'BAS_HAKEM' | 'MASA_HAKEMI';

/** Kullanıcının bu turnuvadaki görevi. Hakem rolü yetmez, turnuvaya atanmış olmak gerekir (BR-01). */
export function gorevi(kullanici: Kullanici, turnuva: Turnuva): Gorev | null {
  if (kullanici.rol === 'ORGANIZATOR' && turnuva.organizatorId === kullanici.id) return 'SAHIP';
  if (kullanici.rol === 'BAS_HAKEM' && turnuva.basHakemId === kullanici.id) return 'BAS_HAKEM';
  if (kullanici.rol === 'MASA_HAKEMI' && turnuva.masaHakemiIdleri.includes(kullanici.id)) return 'MASA_HAKEMI';
  return null;
}

/** Ayarlar yalnız taslakta ve yalnız sahibi tarafından değiştirilir (BR-03). */
export const duzenleyebilir = (kullanici: Kullanici, turnuva: Turnuva) =>
  gorevi(kullanici, turnuva) === 'SAHIP' && turnuva.durum === 'TASLAK';
