import type { Basvuru } from './basvurular';
import type { Kullanici } from './hesap';
import type { Itiraz } from './itirazlar';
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

/** Hakem atama, çıkarma, başvuru onayı ve turnuvayı silme de ayarlar gibi yalnız taslakta, sahibine açıktır (BR-03). */
export const hakemAtayabilir = duzenleyebilir;
export const basvurulariYonetebilir = duzenleyebilir;
export const silebilir = duzenleyebilir;

/** Gelmeyen hakem turnuva sürerken de değiştirilebilir (FR-06.6). */
export const hakemDegistirebilir = (kullanici: Kullanici, turnuva: Turnuva) =>
  gorevi(kullanici, turnuva) === 'SAHIP' && turnuva.durum !== 'BITTI';

/** Rapor, sonuçlar kesinleşince yalnız turnuvanın sahibine açılır (FR-18). */
export const raporAlabilir = (kullanici: Kullanici, turnuva: Turnuva) =>
  gorevi(kullanici, turnuva) === 'SAHIP' && turnuva.durum === 'BITTI';

/** Maçları ve puanları turnuvanın görevlileri ve onaylı oyuncuları görür. Taslakta henüz maç yoktur. */
export const maclariGorebilir = (kullanici: Kullanici, turnuva: Turnuva, basvurum: Basvuru | null) =>
  turnuva.durum !== 'TASLAK' && (gorevi(kullanici, turnuva) !== null || basvurum?.onaylandi === true);

/** Turu atanmış baş hakem başlatır, turnuvayı da o bitirir. */
export const turlariYonetebilir = (kullanici: Kullanici, turnuva: Turnuva) =>
  gorevi(kullanici, turnuva) === 'BAS_HAKEM' && turnuva.durum !== 'BITTI';

export const sonucGirebilir = (kullanici: Kullanici, turnuva: Turnuva) =>
  gorevi(kullanici, turnuva) === 'MASA_HAKEMI' && turnuva.durum === 'DEVAM';

/** Girilmiş sonucu, geçmiş turda da olsa, yalnız baş hakem düzeltir (BR-09). */
export const sonucDuzeltebilir = (kullanici: Kullanici, turnuva: Turnuva) =>
  gorevi(kullanici, turnuva) === 'BAS_HAKEM' && turnuva.durum === 'DEVAM';

/** Gelmeyen oyuncuyu turnuva sürerken baş hakem çeker (FR-21.7). */
export const oyuncuCekebilir = sonucDuzeltebilir;

/** Bütün itirazları yalnız atanmış hakemler görür (FR-17.6). Oyuncu kendi maçındakileri ayrı adresten okur. */
export const itirazlariGorebilir = (kullanici: Kullanici, turnuva: Turnuva) => {
  const gorev = gorevi(kullanici, turnuva);
  return turnuva.durum !== 'TASLAK' && (gorev === 'BAS_HAKEM' || gorev === 'MASA_HAKEMI');
};

/** Açık itirazı masa hakemi baş hakeme iletebilir. */
export const itirazIletebilir = (kullanici: Kullanici, turnuva: Turnuva, itiraz: Itiraz) =>
  turnuva.durum === 'DEVAM' && itiraz.durum === 'ACIK' && gorevi(kullanici, turnuva) === 'MASA_HAKEMI';

/** Açık itiraza masa hakemi, iletilene yalnız baş hakem karar verir (FR-17.2). */
export const itirazaKararVerebilir = (kullanici: Kullanici, turnuva: Turnuva, itiraz: Itiraz) =>
  itirazIletebilir(kullanici, turnuva, itiraz) ||
  (turnuva.durum === 'DEVAM' && itiraz.durum === 'BAS_HAKEMDE' && gorevi(kullanici, turnuva) === 'BAS_HAKEM');

export type BasvuruDurumu = 'ONAYLANDI' | 'BEKLIYOR' | 'ONAYLANMADI' | 'BASVURABILIR' | 'ELO_UYGUN_DEGIL' | 'KAPANDI';

/** Oyuncunun bu turnuvadaki durumu. Oyuncu olmayanlar başvuramaz, onlarda null döner. */
export function basvuruDurumu(kullanici: Kullanici, turnuva: Turnuva, basvurum: Basvuru | null): BasvuruDurumu | null {
  if (kullanici.rol !== 'OYUNCU') return null;
  const taslak = turnuva.durum === 'TASLAK';
  if (basvurum?.onaylandi) return 'ONAYLANDI';
  if (basvurum) return taslak ? 'BEKLIYOR' : 'ONAYLANMADI';
  if (!taslak) return 'KAPANDI';
  const elo = kullanici.elo ?? 0;
  const uygun = elo >= (turnuva.minElo ?? 0) && elo <= (turnuva.maxElo ?? Infinity);
  return uygun ? 'BASVURABILIR' : 'ELO_UYGUN_DEGIL';
}
