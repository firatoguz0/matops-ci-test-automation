import { adreseGec, LISTE_ADRESI } from './adres';
import { istek, oturumluIstek } from './api';
import { guncelOturum, oturumuKaydet, oturumuSil, type Oturum } from './oturum';

export type Rol = 'OYUNCU' | 'MASA_HAKEMI' | 'BAS_HAKEM' | 'ORGANIZATOR';

export interface Kullanici {
  id: number;
  ad: string;
  email: string;
  rol: Rol;
  elo: number | null;
}

export interface KayitBilgileri {
  ad: string;
  email: string;
  sifre: string;
  rol: Rol;
  /** Yalnız oyuncuda gönderilir. */
  elo?: number;
}

export async function kayitOl(bilgiler: KayitBilgileri): Promise<void> {
  await istek<Kullanici>('POST', '/kayit', { govde: bilgiler });
}

/** Adreste eski bir turnuva kalmış olabilir, girişten sonra her zaman liste açılır (FR-02.1). */
export async function girisYap(email: string, sifre: string): Promise<void> {
  const { token, kullanici } = await istek<Oturum>('POST', '/giris', { govde: { email, sifre } });
  adreseGec(LISTE_ADRESI);
  oturumuKaydet({ token, kullanici });
}

/** Elo yalnız oyuncuda gönderilir. Oturumdaki bilgiler de yenilenir, üst çubukta yeni ad yazar. */
export async function bilgileriDegistir(bilgiler: { ad: string; elo?: number }): Promise<Kullanici> {
  const kullanici = await oturumluIstek<Kullanici>('PUT', '/ben', bilgiler);
  const oturum = guncelOturum();
  if (oturum) oturumuKaydet({ ...oturum, kullanici });
  return kullanici;
}

/** Kişinin diğer oturumları kapanır, bu oturum açık kalır (FR-19.5). */
export const sifreDegistir = (eskiSifre: string, yeniSifre: string) =>
  oturumluIstek<void>('PUT', '/ben/sifre', { eskiSifre, yeniSifre });

/** Tarayıcıdaki oturum hemen silinir, sonraki kullanıcı listeden başlar. Sunucuya ulaşılamazsa oradaki token en geç 12 saatte dolar. */
export async function cikisYap(): Promise<void> {
  const token = guncelOturum()?.token;
  oturumuSil();
  adreseGec(LISTE_ADRESI);
  await istek<void>('POST', '/cikis', { token, kapanincaSurer: true }).catch(() => undefined);
}
