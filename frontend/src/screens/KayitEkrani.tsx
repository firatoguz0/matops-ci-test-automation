import { useState } from 'react';
import { Alan } from '../components/Alan';
import { KarsilamaDuzeni } from '../components/KarsilamaDuzeni';
import { useGonderim } from '../components/useGonderim';
import { KAYIT_HATALARI, ROL_ADLARI } from '../metinler';
import { ApiHatasi } from '../services/api';
import { kayitOl, type Rol } from '../services/hesap';

const ROLLER: Rol[] = ['OYUNCU', 'MASA_HAKEMI', 'BAS_HAKEM', 'ORGANIZATOR'];

interface Props {
  kaydolunca: () => void;
  giriseDon: () => void;
}

export function KayitEkrani({ kaydolunca, giriseDon }: Props) {
  const [rol, setRol] = useState<Rol>('OYUNCU');
  const [ad, setAd] = useState('');
  const [email, setEmail] = useState('');
  const [sifre, setSifre] = useState('');
  const [elo, setElo] = useState('');
  const oyuncu = rol === 'OYUNCU';

  const { form, gonder, gonderiliyor, hata, alanHatasi } = useGonderim(async () => {
    // Sayı olmayan Elo gönderilmez. Sunucu eksik Elo'yu reddeder ama alan adını vermez, onu burada ekleriz.
    const eloGecerli = /^\d{1,9}$/.test(elo.trim());
    try {
      await kayitOl({ ad, email, sifre, rol, ...(oyuncu && eloGecerli && { elo: Number(elo) }) });
    } catch (e) {
      if (!oyuncu || eloGecerli || !(e instanceof ApiHatasi) || e.kod !== 422) throw e;
      throw new ApiHatasi(422, 'Alanları kontrol edin.', { ...e.alanlar, elo: '' });
    }
    kaydolunca();
  });

  return (
    <KarsilamaDuzeni>
      <h1>Kayıt ol</h1>
      <form ref={form} className="form" data-testid="kayit-formu" onSubmit={gonder} noValidate>
        {hata && (
          <p className="hata-kutusu" role="alert" data-testid="kayit-hatasi">
            {hata.message}
          </p>
        )}
        <fieldset className="roller">
          <legend>Rolünüz</legend>
          {ROLLER.map((secenek) => (
            <label key={secenek} data-testid={`kayit-rol-${secenek}`}>
              <input type="radio" name="rol" checked={rol === secenek} onChange={() => setRol(secenek)} />
              {ROL_ADLARI[secenek]}
            </label>
          ))}
        </fieldset>
        <Alan
          id="kayit-ad"
          etiket={rol === 'ORGANIZATOR' ? 'Ad veya kurum adı' : 'Ad soyad'}
          autoComplete="name"
          deger={ad}
          degisince={setAd}
          hataId="kayit-hatasi-ad"
          hata={alanHatasi('ad', KAYIT_HATALARI)}
        />
        {oyuncu && (
          <Alan
            id="kayit-elo"
            etiket="Elo puanı"
            inputMode="numeric"
            autoComplete="off"
            deger={elo}
            degisince={setElo}
            hataId="kayit-hatasi-elo"
            hata={alanHatasi('elo', KAYIT_HATALARI)}
          />
        )}
        <Alan
          id="kayit-eposta"
          etiket="E-posta"
          type="email"
          autoComplete="email"
          deger={email}
          degisince={setEmail}
          hataId="kayit-hatasi-email"
          hata={alanHatasi('email', KAYIT_HATALARI)}
        />
        <Alan
          id="kayit-sifre"
          etiket="Şifre (en az 8 karakter)"
          type="password"
          autoComplete="new-password"
          deger={sifre}
          degisince={setSifre}
          hataId="kayit-hatasi-sifre"
          hata={alanHatasi('sifre', KAYIT_HATALARI)}
        />
        <button type="submit" className="dugme-ana" data-testid="kayit-gonder" disabled={gonderiliyor}>
          {gonderiliyor ? 'Kaydediliyor…' : 'Kayıt ol'}
        </button>
      </form>
      <p>
        Hesabınız var mı?{' '}
        <button type="button" className="dugme-baglanti" data-testid="giris-ekranina-don" onClick={giriseDon}>
          Giriş yapın
        </button>
      </p>
    </KarsilamaDuzeni>
  );
}
