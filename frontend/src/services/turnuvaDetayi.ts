import { basvurulariGetir, kendiBasvurumuGetir, type Basvuru } from './basvurular';
import { hakemleriGetir, type Hakem } from './hakemler';
import type { Kullanici } from './hesap';
import { basvurulariYonetebilir, hakemAdlariniGorebilir } from './izinler';
import { turnuvayiGetir, type Turnuva } from './turnuvalar';

/** Detay ekranının bütün verisi. Kullanıcının göremeyeceği kısım istenmez ve null kalır. */
export interface TurnuvaDetayi {
  turnuva: Turnuva;
  hakemler: Hakem[] | null;
  basvurular: Basvuru[] | null;
  basvurum: Basvuru | null;
}

export async function detayiGetir(id: number, kullanici: Kullanici): Promise<TurnuvaDetayi> {
  const turnuva = await turnuvayiGetir(id);
  const [hakemler, basvurular, basvurum] = await Promise.all([
    hakemAdlariniGorebilir(kullanici, turnuva) ? hakemleriGetir() : null,
    basvurulariYonetebilir(kullanici, turnuva) ? basvurulariGetir(id) : null,
    kullanici.rol === 'OYUNCU' ? kendiBasvurumuGetir(id) : null,
  ]);
  return { turnuva, hakemler, basvurular, basvurum };
}
