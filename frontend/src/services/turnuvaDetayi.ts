import { basvurulariGetir, kendiBasvurumuGetir, type Basvuru } from './basvurular';
import { atananHakemleriGetir, hakemleriGetir, type Hakem } from './hakemler';
import type { Kullanici } from './hesap';
import { basvurulariYonetebilir, hakemDegistirebilir, maclariGorebilir } from './izinler';
import { turDurumunuGetir, type TurDurumu } from './maclar';
import { turnuvayiGetir, type Turnuva } from './turnuvalar';

/** Detay ekranının bütün verisi. Kullanıcının göremeyeceği kısım istenmez ve null kalır. */
export interface TurnuvaDetayi {
  turnuva: Turnuva;
  /** Hakem seçebilen kişide kayıtlı bütün hakemler, diğerlerinde yalnız atanmış olanlar. */
  hakemler: Hakem[];
  basvurular: Basvuru[] | null;
  basvurum: Basvuru | null;
  tur: TurDurumu | null;
}

export async function detayiGetir(id: number, kullanici: Kullanici): Promise<TurnuvaDetayi> {
  const turnuva = await turnuvayiGetir(id);
  const [hakemler, basvurular, basvurum] = await Promise.all([
    hakemDegistirebilir(kullanici, turnuva) ? hakemleriGetir() : atananHakemleriGetir(id),
    basvurulariYonetebilir(kullanici, turnuva) ? basvurulariGetir(id) : null,
    kullanici.rol === 'OYUNCU' ? kendiBasvurumuGetir(id) : null,
  ]);
  // Oyuncunun yetkisi başvurusuna bağlıdır, bu yüzden maçlar ondan sonra istenir.
  const tur = maclariGorebilir(kullanici, turnuva, basvurum) ? await turDurumunuGetir(id) : null;
  return { turnuva, hakemler, basvurular, basvurum, tur };
}
