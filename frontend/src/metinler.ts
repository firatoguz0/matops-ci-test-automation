import type { TasTuru } from './components/Tas';
import { enAzTur, enCokTur, type TurSorunu } from './services/turSayisi';
import { uzunTarih } from './services/tarih';
import type { Rol } from './services/hesap';
import type { ItirazDurumu } from './services/itirazlar';
import type { Gorev } from './services/izinler';
import type { Sonuc } from './services/maclar';
import type { EslestirmeTuru, Turnuva, TurnuvaDurumu } from './services/turnuvalar';

export const ROL_ADLARI: Record<Rol, string> = {
  OYUNCU: 'Oyuncu',
  MASA_HAKEMI: 'Masa hakemi',
  BAS_HAKEM: 'Baş hakem',
  ORGANIZATOR: 'Organizatör',
};

/** Giriş ve kayıt ekranının sol tarafı. */
export const TANITIM: Adim[] = [
  { tas: 'piyon', baslik: 'Başvuru ve hakem atama', aciklama: 'Oyuncular başvurur, organizatör onaylar ve hakemleri atar.' },
  { tas: 'at', baslik: 'Otomatik eşleştirme', aciklama: 'Hollanda ve döner sistemde maçlar kendiliğinden hazırlanır.' },
  { tas: 'vezir', baslik: 'Canlı puan durumu', aciklama: 'Sonuç girilince puanlar sayfa yenilenmeden değişir.' },
];

export const TURNUVAM_YOK: Record<Rol, string> = {
  OYUNCU: 'Henüz bir turnuvaya başvurmadınız.',
  MASA_HAKEMI: 'Henüz bir turnuvada görevli değilsiniz.',
  BAS_HAKEM: 'Henüz bir turnuvada görevli değilsiniz.',
  ORGANIZATOR: 'Henüz bir turnuva açmadınız.',
};

export const DURUM_ADLARI: Record<TurnuvaDurumu, string> = {
  TASLAK: 'Taslak',
  DEVAM: 'Devam ediyor',
  BITTI: 'Bitti',
};

export const ESLESTIRME_ADLARI: Record<EslestirmeTuru, string> = {
  HOLLANDA: 'Hollanda sistemi',
  DONER: 'Döner sistem',
};

export const GOREV_ADLARI: Record<Gorev, string> = {
  SAHIP: 'Bu turnuvayı siz açtınız',
  BAS_HAKEM: 'Bu turnuvada baş hakemsiniz',
  MASA_HAKEMI: 'Bu turnuvada masa hakemisiniz',
};

export const BASVURDUNUZ = 'Bu turnuvaya başvurdunuz';

/** Soldaki beyazın, sağdaki siyahın puanıdır. */
export const SONUC_METINLERI: Record<Sonuc, string> = {
  BEYAZ: '1 – 0',
  BERABERE: '½ – ½',
  SIYAH: '0 – 1',
  BAY: '1 puan',
  OYNANMADI: 'Bekleniyor',
};

export const ITIRAZ_DURUMLARI: Record<ItirazDurumu, string> = {
  ACIK: 'Açık',
  BAS_HAKEMDE: 'Baş hakemde',
  COZULDU: 'Karar verildi',
};

/** "Işık Su Demir" için "ID". Tek kelimelik adda tek harf döner. */
export function basHarfler(ad: string) {
  const [ilk = '', ...digerleri] = ad.trim().split(/\s+/);
  const son = digerleri.at(-1) ?? '';
  return (ilk.charAt(0) + son.charAt(0)).toLocaleUpperCase('tr-TR');
}

/** Taslakta ilk tur için hangi hakemin eksik olduğu. */
export function hakemDurumu({ durum, basHakemId, masaHakemiIdleri }: Turnuva) {
  if (durum !== 'TASLAK') return null;
  if (basHakemId === null) return masaHakemiIdleri.length === 0 ? 'Hakemler eksik' : 'Baş hakem eksik';
  return masaHakemiIdleri.length === 0 ? 'Masa hakemi eksik' : 'Hakemler tamam';
}

/** 1.5 yerine 1,5 yazar. */
export const puanMetni = (puan: number) => puan.toLocaleString('tr-TR');

const HAKEM_BOS_LISTE = 'Henüz turnuva yok. Atandığınız turnuvalar burada görünür.';

export const BOS_LISTE_MESAJLARI: Record<Rol, string> = {
  ORGANIZATOR: 'Henüz turnuva yok. İlk turnuvayı siz oluşturun.',
  OYUNCU: 'Henüz turnuva yok. Bir turnuva açılınca buradan başvurabilirsiniz.',
  BAS_HAKEM: HAKEM_BOS_LISTE,
  MASA_HAKEMI: HAKEM_BOS_LISTE,
};

interface Adim {
  tas: TasTuru;
  baslik: string;
  aciklama: string;
}

/** İlk kez giren kullanıcıya rolünün işini üç adımda anlatır. */
export const BOS_LISTE_ADIMLARI: Record<Rol, Adim[]> = {
  ORGANIZATOR: [
    { tas: 'piyon', baslik: 'Turnuvayı oluşturun', aciklama: 'Adını, tarihini, tempoyu ve eşleştirme yöntemini seçin.' },
    { tas: 'kale', baslik: 'Hakemleri atayın', aciklama: 'Bir baş hakem ve en az bir masa hakemi gerekir.' },
    { tas: 'vezir', baslik: 'Oyuncuları onaylayın', aciklama: 'Onayladığınız oyuncular ilk tura katılır.' },
  ],
  OYUNCU: [
    { tas: 'piyon', baslik: 'Turnuvaya başvurun', aciklama: 'Elo puanınız turnuvanın aralığına uymalı.' },
    { tas: 'kale', baslik: 'Onayı bekleyin', aciklama: 'Organizatör başvurunuzu onaylar.' },
    { tas: 'vezir', baslik: 'Oynayın ve izleyin', aciklama: 'Maçınız ve puanınız turnuva ekranındadır.' },
  ],
  BAS_HAKEM: [
    { tas: 'piyon', baslik: 'Atanmayı bekleyin', aciklama: 'Organizatör sizi turnuvaya baş hakem olarak atar.' },
    { tas: 'kale', baslik: 'Turları başlatın', aciklama: 'Eşleşmeler kendiliğinden hazırlanır.' },
    { tas: 'vezir', baslik: 'Turnuvayı bitirin', aciklama: 'Bütün sonuçlar girilince siz kapatırsınız.' },
  ],
  MASA_HAKEMI: [
    { tas: 'piyon', baslik: 'Atanmayı bekleyin', aciklama: 'Organizatör sizi turnuvaya masa hakemi olarak atar.' },
    { tas: 'kale', baslik: 'Sonuçları girin', aciklama: 'Tur başlayınca maçlar ekranınızda açılır.' },
    { tas: 'vezir', baslik: 'Yanlışı geri alın', aciklama: 'Güncel turda girdiğiniz sonucu düzeltebilirsiniz.' },
  ],
};

/** Onaylı oyuncu sayısına uymayan tur sayısında organizatörün gördüğü öneri. */
export const TUR_UYARILARI: Record<TurSorunu, (oyuncu: number, turSayisi: number | null) => string> = {
  AZ: (oyuncu, turSayisi) =>
    `Onaylı ${oyuncu} oyuncu için en az ${enAzTur(oyuncu)} tur önerilir, bu turnuva ${turSayisi} turlu. ` +
    'Daha az turda birden çok oyuncu bütün maçlarını kazanabilir.',
  FAZLA: (oyuncu, turSayisi) =>
    `Onaylı ${oyuncu} oyuncuyla en fazla ${enCokTur(oyuncu)} tur oynanabilir, bu turnuva ${turSayisi} turlu. ` +
    'Başka oyuncu onaylamayacaksanız tur sayısını azaltın.',
};

export const TUR_ONERISI = 'Öneri: 3-4 oyuncuya 2, 5-8 oyuncuya 3, 9-16 oyuncuya 4, 17-32 oyuncuya 5 tur.';

export const turMetni = ({ turSayisi }: Turnuva) => (turSayisi ? `${turSayisi} tur` : 'Tur sayısı oyuncu sayısına göre');

export const tarihMetni = ({ baslangicTarihi }: Turnuva) =>
  baslangicTarihi ? uzunTarih(baslangicTarihi) : 'Tarih belirtilmedi';

export function eloMetni({ minElo, maxElo }: Turnuva) {
  if (minElo !== null && maxElo !== null) return `Elo ${minElo} – ${maxElo}`;
  if (minElo !== null) return `Elo en az ${minElo}`;
  if (maxElo !== null) return `Elo en çok ${maxElo}`;
  return 'Her Elo';
}

// Hangi alanın hatalı olduğunu sunucu söyler, metin buradan gelir. Sunucunun metni tarayıcının diline göre
// değişir. Sınırlar RegisterRequest, LoginRequest ve
// TournamentRequest'ten gelir, orada değişirse burası da değişir.
export const KAYIT_HATALARI = {
  ad: 'Adınızı yazın (en çok 120 karakter).',
  email: 'Geçerli bir e-posta adresi yazın.',
  sifre: 'Şifre 8 ile 128 karakter arasında olmalı.',
  elo: 'Elo puanınızı 0 ile 3500 arasında bir tam sayı olarak yazın, örneğin 1500.',
};

export const GIRIS_HATALARI = {
  email: 'Geçerli bir e-posta adresi yazın.',
  sifre: 'Şifrenizi yazın.',
};

export const SIFRE_HATALARI = {
  eskiSifre: 'Şu anki şifrenizi yazın.',
  yeniSifre: KAYIT_HATALARI.sifre,
  tekrar: 'İki yeni şifre aynı değil.',
};

export const TURNUVA_HATALARI = {
  ad: 'Turnuvanın adını yazın (en çok 150 karakter).',
  tempo: 'Tempoyu yazın, örneğin 15+10 (en çok 60 karakter).',
  baslangicTarihi: 'Bugünü veya en çok 5 yıl sonrasını seçin.',
  turSayisi: 'Tur sayısını 1 veya daha büyük bir tam sayı olarak yazın.',
  minElo: 'Tam sayı yazın, örneğin 1200. Sınır yoksa boş bırakın.',
  maxElo: 'En düşük Elo’dan küçük olmayan bir tam sayı yazın. Sınır yoksa boş bırakın.',
};
