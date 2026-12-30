/** Bugünün Türkiye'deki tarihi, "2027-01-03" biçiminde. Tarihler sunucudan da böyle gelir ve yazı olarak karşılaştırılır. */
export const bugun = () => new Intl.DateTimeFormat('en-CA', { timeZone: 'Europe/Istanbul' }).format(new Date());

const UZUN_TARIH = new Intl.DateTimeFormat('tr-TR', { day: 'numeric', month: 'long', year: 'numeric', timeZone: 'UTC' });

/** "2027-01-03" yerine "3 Ocak 2027" yazar. */
export const uzunTarih = (tarih: string) => UZUN_TARIH.format(new Date(tarih));
