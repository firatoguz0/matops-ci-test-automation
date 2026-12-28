import { useState } from 'react';
import { Alan } from '../components/Alan';
import { KarsilamaDuzeni } from '../components/KarsilamaDuzeni';
import { useGonderim } from '../components/useGonderim';
import { GIRIS_HATALARI } from '../metinler';
import { girisYap } from '../services/hesap';

interface Props {
  kayitTamamlandi: boolean;
  kayitEkraninaGec: () => void;
}

/** Giriş başarılıysa oturum açılır ve App listeyi gösterir. */
export function GirisEkrani({ kayitTamamlandi, kayitEkraninaGec }: Props) {
  const [email, setEmail] = useState('');
  const [sifre, setSifre] = useState('');
  const { form, gonder, gonderiliyor, hata, alanHatasi } = useGonderim(async () => {
    try {
      await girisYap(email, sifre);
    } catch (e) {
      setSifre('');
      throw e;
    }
  });

  return (
    <KarsilamaDuzeni>
      <h1>Giriş yap</h1>
      {kayitTamamlandi && !hata && (
        <p className="bilgi-kutusu" role="status" data-testid="giris-bilgisi">
          Kayıt tamamlandı. Şimdi giriş yapabilirsiniz.
        </p>
      )}
      <form ref={form} className="form" data-testid="giris-formu" onSubmit={gonder} noValidate>
        {hata && (
          <p className="hata-kutusu" role="alert" data-testid="giris-hatasi">
            {hata.message}
          </p>
        )}
        <Alan
          id="giris-eposta"
          etiket="E-posta"
          type="email"
          autoComplete="email"
          deger={email}
          degisince={setEmail}
          hataId="giris-hatasi-email"
          hata={alanHatasi('email', GIRIS_HATALARI)}
        />
        <Alan
          id="giris-sifre"
          etiket="Şifre"
          type="password"
          autoComplete="current-password"
          deger={sifre}
          degisince={setSifre}
          hataId="giris-hatasi-sifre"
          hata={alanHatasi('sifre', GIRIS_HATALARI)}
        />
        <button type="submit" className="dugme-ana" data-testid="giris-gonder" disabled={gonderiliyor}>
          {gonderiliyor ? 'Giriş yapılıyor…' : 'Giriş yap'}
        </button>
      </form>
      <p>
        Hesabınız yok mu?{' '}
        <button type="button" className="dugme-baglanti" data-testid="kayit-ekranina-gec" onClick={kayitEkraninaGec}>
          Kayıt olun
        </button>
      </p>
    </KarsilamaDuzeni>
  );
}
