/** Büyük harf, Türkçe harf ve baştaki, sondaki boşluk farkını kaldırır: "Işık" ile "isik" aynı olur. */
const sade = (metin: string) =>
  metin.trim().toLocaleLowerCase('tr-TR').normalize('NFD').replace(/\p{M}/gu, '').replaceAll('ı', 'i');

/** Aranan yazı adın herhangi bir yerinde geçiyor mu? Boş arama her adla eşleşir. */
export const adEslesir = (ad: string, aranan: string) => sade(ad).includes(sade(aranan));
