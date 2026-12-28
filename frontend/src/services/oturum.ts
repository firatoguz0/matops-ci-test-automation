import type { Kullanici } from './hesap';

export interface Oturum {
  token: string;
  kullanici: Kullanici;
}

const ANAHTAR = 'matops.oturum';
const dinleyiciler = new Set<() => void>();
let oturum = oku();

/** Oturum yalnız sessionStorage'da durur: yenileyince kalır, sekme kapanınca silinir (FR-02.5). */
function oku(): Oturum | null {
  try {
    return JSON.parse(sessionStorage.getItem(ANAHTAR) ?? 'null') as Oturum | null;
  } catch {
    return null;
  }
}

function degistir(yeni: Oturum | null) {
  oturum = yeni;
  if (yeni) sessionStorage.setItem(ANAHTAR, JSON.stringify(yeni));
  else sessionStorage.removeItem(ANAHTAR);
  dinleyiciler.forEach((bildir) => bildir());
}

export const guncelOturum = () => oturum;
export const oturumuKaydet = (yeni: Oturum) => degistir(yeni);
export const oturumuSil = () => degistir(null);

/** Oturum değişince haber verir. App bununla doğru ekranı açar. */
export function oturumuIzle(bildir: () => void) {
  dinleyiciler.add(bildir);
  return () => {
    dinleyiciler.delete(bildir);
  };
}
