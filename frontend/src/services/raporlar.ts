import { dosyaGetir } from './api';

export type RaporBicimi = 'pdf' | 'csv';

/** Raporu oturum bilgisiyle ister, sonra tarayıcıya dosya olarak kaydettirir. */
export async function raporuIndir(turnuvaId: number, bicim: RaporBicimi) {
  const adres = URL.createObjectURL(await dosyaGetir(`/turnuvalar/${turnuvaId}/rapor?format=${bicim}`));
  const baglanti = document.createElement('a');
  baglanti.href = adres;
  baglanti.download = `matops-${turnuvaId}.${bicim}`;
  baglanti.click();
  // Hemen silinirse bazı tarayıcılar dosyayı kaydedemeden kaybeder.
  window.setTimeout(() => URL.revokeObjectURL(adres), 10_000);
}
