import { basvurulariGetir, kendiBasvurumuGetir, type Basvuru } from './basvurular';
import { hakemleriGetir, type Hakem } from './hakemler';
import type { Kullanici } from './hesap';
import { basvurulariYonetebilir, hakemAdlariniGorebilir, maclariGorebilir } from './izinler';
import { turDurumunuGetir, type TurDurumu } from './maclar';
import { turnuvayiGetir, type Turnuva } from './turnuvalar';

/** Detay ekranının bütün verisi. Kullanıcının göremeyeceği kısım istenmez ve null kalır. */
export interface TurnuvaDetayi {
  turnuva: Turnuva;
  hakemler: Hakem[] | null;
  basvurular: Basvuru[] | null;
  basvurum: Basvuru | null;
  tur: TurDurumu | null;
}

export async function detayiGetir(id: number, kullanici: Kullanici): Promise<TurnuvaDetayi> {
  const turnuva = await turnuvayiGetir(id);
  const [hakemler, basvurular, basvurum] = await Promise.all([
    hakemAdlariniGorebilir(kullanici, turnuva) ? hakemleriGetir() : null,
    basvurulariYonetebilir(kullanici, turnuva) ? basvurulariGetir(id) : null,
    kullanici.rol === 'OYUNCU' ? kendiBasvurumuGetir(id) : null,
  ]);
  // Oyuncunun yetkisi başvurusuna bağlıdır, bu yüzden maçlar ondan sonra istenir.
  const tur = maclariGorebilir(kullanici, turnuva, basvurum) ? await turDurumunuGetir(id) : null;
  return { turnuva, hakemler, basvurular, basvurum, tur };
}
