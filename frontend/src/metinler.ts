import type { Rol } from './services/hesap';
import type { TurnuvaDurumu } from './services/turnuvalar';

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

// Hangi alanın hatalı olduğunu sunucu söyler, metin buradan gelir. Sunucunun metni tarayıcının diline göre
// değişir. Sınırlar RegisterRequest ve LoginRequest'ten gelir, orada değişirse burası da değişir.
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
