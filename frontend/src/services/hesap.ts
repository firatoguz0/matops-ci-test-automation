import { istek } from './api';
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

export async function girisYap(email: string, sifre: string): Promise<void> {
  const { token, kullanici } = await istek<Oturum>('POST', '/giris', { govde: { email, sifre } });
  oturumuKaydet({ token, kullanici });
}

/** Tarayıcıdaki oturum hemen silinir. Sunucuya ulaşılamazsa oradaki token en geç 12 saatte dolar. */
export async function cikisYap(): Promise<void> {
  const token = guncelOturum()?.token;
  oturumuSil();
  await istek<void>('POST', '/cikis', { token, kapanincaSurer: true }).catch(() => undefined);
}
