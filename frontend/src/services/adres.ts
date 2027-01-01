import { useSyncExternalStore } from 'react';

/** Açık ekran adresin # işaretinden sonrasında durur. Yenileyince aynı ekran açılır, geri düğmesi çalışır. */
export const LISTE_ADRESI = '#/';
export const YENI_ADRESI = '#/yeni';
export const PROFIL_ADRESI = '#/profil';
export const turnuvaAdresi = (id: number) => `#/turnuva/${id}`;
export const duzenlemeAdresi = (id: number) => `#/turnuva/${id}/duzenle`;
export const oyuncuAdresi = (id: number, oyuncuId: number) => `#/turnuva/${id}/oyuncu/${oyuncuId}`;

export type Adres =
  | { ekran: 'liste' | 'yeni' | 'profil' }
  | { ekran: 'turnuva' | 'duzenle'; id: number }
  | { ekran: 'oyuncu'; id: number; oyuncuId: number };

/** Tanınmayan adres listeyi açar. */
export function adresiCoz(adres: string): Adres {
  if (adres === YENI_ADRESI) return { ekran: 'yeni' };
  if (adres === PROFIL_ADRESI) return { ekran: 'profil' };
  const oyuncu = /^#\/turnuva\/([1-9]\d{0,14})\/oyuncu\/([1-9]\d{0,14})$/.exec(adres);
  if (oyuncu) return { ekran: 'oyuncu', id: Number(oyuncu[1]), oyuncuId: Number(oyuncu[2]) };
  const parcalar = /^#\/turnuva\/([1-9]\d{0,14})(\/duzenle)?$/.exec(adres);
  if (!parcalar) return { ekran: 'liste' };
  return { ekran: parcalar[2] ? 'duzenle' : 'turnuva', id: Number(parcalar[1]) };
}

/** Bulunulan ekranın yerine yenisini açar. Geri düğmesi kaydedilmiş forma veya kapanmış oturuma dönmez. */
export const adreseGec = (adres: string) => window.location.replace(adres);

function izle(bildir: () => void) {
  window.addEventListener('hashchange', bildir);
  return () => window.removeEventListener('hashchange', bildir);
}

export const useAdres = () => adresiCoz(useSyncExternalStore(izle, () => window.location.hash));
