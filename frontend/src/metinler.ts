import type { Rol } from './services/hesap';
import type { Gorev } from './services/izinler';
import type { Sonuc } from './services/maclar';
import type { EslestirmeTuru, Turnuva, TurnuvaDurumu } from './services/turnuvalar';

export const ROL_ADLARI: Record<Rol, string> = {
  OYUNCU: 'Oyuncu',
  MASA_HAKEMI: 'Masa hakemi',
  BAS_HAKEM: 'Baş hakem',
  ORGANIZATOR: 'Organizatör',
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

/** Soldaki beyazın, sağdaki siyahın puanıdır. */
export const SONUC_METINLERI: Record<Sonuc, string> = {
  BEYAZ: '1 – 0',
  BERABERE: '½ – ½',
  SIYAH: '0 – 1',
  BAY: '1 puan',
  OYNANMADI: 'Bekleniyor',
};

/** 1.5 yerine 1,5 yazar. */
export const puanMetni = (puan: number) => puan.toLocaleString('tr-TR');

const HAKEM_BOS_LISTE = 'Henüz turnuva yok. Atandığınız turnuvalar burada görünür.';

export const BOS_LISTE_MESAJLARI: Record<Rol, string> = {
  ORGANIZATOR: 'Henüz turnuva yok. İlk turnuvayı siz oluşturun.',
  OYUNCU: 'Henüz turnuva yok. Bir turnuva açılınca buradan başvurabilirsiniz.',
  BAS_HAKEM: HAKEM_BOS_LISTE,
  MASA_HAKEMI: HAKEM_BOS_LISTE,
};

export const turMetni = ({ turSayisi }: Turnuva) => (turSayisi ? `${turSayisi} tur` : 'Tur sayısı oyuncu sayısına göre');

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
  elo: 'Elo puanınızı tam sayı olarak yazın, örneğin 1500.',
};

export const GIRIS_HATALARI = {
  email: 'Geçerli bir e-posta adresi yazın.',
  sifre: 'Şifrenizi yazın.',
};

export const TURNUVA_HATALARI = {
  ad: 'Turnuvanın adını yazın (en çok 150 karakter).',
  tempo: 'Tempoyu yazın, örneğin 15+10 (en çok 60 karakter).',
  turSayisi: 'Tur sayısını 1 veya daha büyük bir tam sayı olarak yazın.',
  minElo: 'Tam sayı yazın, örneğin 1200. Sınır yoksa boş bırakın.',
  maxElo: 'En düşük Elo’dan küçük olmayan bir tam sayı yazın. Sınır yoksa boş bırakın.',
};
