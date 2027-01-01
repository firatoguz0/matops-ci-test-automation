import { basvurulariGetir, kendiBasvurumuGetir, type Basvuru } from './basvurular';
import { atananHakemleriGetir, musaitHakemleriGetir, type Hakem } from './hakemler';
import type { Kullanici } from './hesap';
import { itirazlariGetir, kendiItirazlarimiGetir, type Itiraz } from './itirazlar';
import { basvurulariYonetebilir, hakemDegistirebilir, itirazlariGorebilir, maclariGorebilir } from './izinler';
import { maclariGetir, turDurumunuGetir, type Mac, type TurDurumu } from './maclar';
import { turnuvayiGetir, type Turnuva } from './turnuvalar';

/** Detay ekranının bütün verisi. Kullanıcının göremeyeceği kısım istenmez ve null kalır. */
export interface TurnuvaDetayi {
  turnuva: Turnuva;
  /** Atanmış hakemler. Hakem seçebilen kişide müsait hakemler de bulunur. */
  hakemler: Hakem[];
  basvurular: Basvuru[] | null;
  basvurum: Basvuru | null;
  tur: TurDurumu | null;
  /** Bütün turların maçları. Geçmiş tur seçilince buradan gösterilir. */
  maclar: Mac[];
  /** Hakemde turnuvanın bütün itirazları, oyuncuda yalnız kendi maçlarındakiler. */
  itirazlar: Itiraz[] | null;
}

async function itirazlariOku(kullanici: Kullanici, turnuva: Turnuva) {
  if (itirazlariGorebilir(kullanici, turnuva)) return itirazlariGetir(turnuva.id);
  return kullanici.rol === 'OYUNCU' ? kendiItirazlarimiGetir(turnuva.id) : null;
}

export async function detayiGetir(id: number, kullanici: Kullanici): Promise<TurnuvaDetayi> {
  const turnuva = await turnuvayiGetir(id);
  const [atananlar, musaitler, basvurular, basvurum] = await Promise.all([
    atananHakemleriGetir(id),
    hakemDegistirebilir(kullanici, turnuva) ? musaitHakemleriGetir() : [],
    basvurulariYonetebilir(kullanici, turnuva) ? basvurulariGetir(id) : null,
    kullanici.rol === 'OYUNCU' ? kendiBasvurumuGetir(id) : null,
  ]);
  // Oyuncunun yetkisi başvurusuna bağlıdır, bu yüzden maçlar ondan sonra istenir.
  const [tur, maclar, itirazlar] = maclariGorebilir(kullanici, turnuva, basvurum)
    ? await Promise.all([
        turDurumunuGetir(id),
        maclariGetir(id),
        itirazlariOku(kullanici, turnuva),
      ])
    : [null, [], null];
  // Turnuva okuma sürerken biterse hakemleri boşa çıkar ve iki listede birden gelir. Her hakem bir kez yazılır.
  const atananIdleri = new Set(atananlar.map(({ id: hakemId }) => hakemId));
  const digerleri = musaitler.filter((hakem) => !atananIdleri.has(hakem.id));
  return { turnuva, hakemler: [...atananlar, ...digerleri], basvurular, basvurum, tur, maclar, itirazlar };
}
