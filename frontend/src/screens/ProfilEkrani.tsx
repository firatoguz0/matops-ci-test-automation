import { useState } from 'react';
import { Alan } from '../components/Alan';
import { BolumSeridi } from '../components/BolumSeridi';
import { KoyuBaslik } from '../components/KoyuBaslik';
import { ListeyeDon } from '../components/ListeyeDon';
import { TurnuvalarimBolumu } from '../components/TurnuvalarimBolumu';
import { useGonderim } from '../components/useGonderim';
import { KAYIT_HATALARI, ROL_ADLARI, SIFRE_HATALARI } from '../metinler';
import { ApiHatasi } from '../services/api';
import { bilgileriDegistir, cikisYap, sifreDegistir, type Kullanici } from '../services/hesap';

/** Kullanıcının kendi bilgileri ve çıkış. Üst çubuktaki Profil düğmesi açar. */
export function ProfilEkrani({ kullanici }: { kullanici: Kullanici }) {
  return (
    <div className="bolum">
      <div className="baslik">
        <ListeyeDon />
        <button type="button" className="geri cikis" data-testid="cikis" onClick={cikisYap}>
          Çıkış yap
        </button>
      </div>
      <KoyuBaslik>
        <h1>{kullanici.ad}</h1>
        <dl className="bilgiler">
          <div>
            <dt>Rol</dt>
            <dd>{ROL_ADLARI[kullanici.rol]}</dd>
          </div>
          <div>
            <dt>E-posta</dt>
            <dd>{kullanici.email}</dd>
          </div>
          {kullanici.elo !== null && (
            <div>
              <dt>Elo</dt>
              <dd>{kullanici.elo}</dd>
            </div>
          )}
        </dl>
      </KoyuBaslik>
      <div className="profil-duzeni">
        <BilgilerBolumu kullanici={kullanici} />
        <SifreBolumu email={kullanici.email} />
      </div>
      <TurnuvalarimBolumu kullanici={kullanici} />
    </div>
  );
}

function BilgilerBolumu({ kullanici }: { kullanici: Kullanici }) {
  const oyuncu = kullanici.rol === 'OYUNCU';
  const [ad, setAd] = useState(kullanici.ad);
  const [elo, setElo] = useState(kullanici.elo?.toString() ?? '');
  const [kaydedildi, setKaydedildi] = useState(false);

  const { form, gonder, gonderiliyor, hata, alanHatasi } = useGonderim(async () => {
    setKaydedildi(false);
    // Sayı olmayan Elo gönderilemez. Boş ad da burada bulunur, yoksa kullanıcı hataları iki seferde görürdü.
    const hatalar: Record<string, string> = {};
    if (!ad.trim()) hatalar.ad = '';
    if (oyuncu && !/^\d{1,9}$/.test(elo.trim())) hatalar.elo = '';
    if (Object.keys(hatalar).length > 0) throw new ApiHatasi(422, 'Alanları kontrol edin.', hatalar);
    const yeni = await bilgileriDegistir({ ad, ...(oyuncu && { elo: Number(elo) }) });
    setAd(yeni.ad);
    setElo(yeni.elo?.toString() ?? '');
    setKaydedildi(true);
  });

  return (
    <section className="kart bolum" aria-labelledby="bilgilerim-baslik">
      <BolumSeridi id="bilgilerim-baslik" baslik="Bilgilerim" />
      <form ref={form} className="form" data-testid="profil-formu" onSubmit={gonder} noValidate>
        {hata && (
          <p className="hata-kutusu" role="alert" data-testid="profil-hatasi">
            {hata.message}
          </p>
        )}
        <Alan
          id="profil-ad"
          etiket={kullanici.rol === 'ORGANIZATOR' ? 'Ad veya kurum adı' : 'Ad soyad'}
          autoComplete="name"
          deger={ad}
          degisince={setAd}
          hataId="profil-hatasi-ad"
          hata={alanHatasi('ad', KAYIT_HATALARI)}
        />
        {oyuncu && (
          <Alan
            id="profil-elo"
            etiket="Elo puanı"
            inputMode="numeric"
            autoComplete="off"
            deger={elo}
            degisince={setElo}
            hataId="profil-hatasi-elo"
            hata={alanHatasi('elo', KAYIT_HATALARI)}
            ipucu="Başlamış turnuvalarda eski adınız ve Elo puanınız kalır."
          />
        )}
        <button type="submit" className="dugme-ana dugme-tek" data-testid="profil-kaydet" disabled={gonderiliyor}>
          {gonderiliyor ? 'Kaydediliyor…' : 'Kaydet'}
        </button>
        {kaydedildi && (
          <p className="bilgi-kutusu" role="status" data-testid="profil-kaydedildi">
            Bilgileriniz kaydedildi.
          </p>
        )}
      </form>
    </section>
  );
}

function SifreBolumu({ email }: { email: string }) {
  const [eski, setEski] = useState('');
  const [yeni, setYeni] = useState('');
  const [tekrar, setTekrar] = useState('');
  const [degisti, setDegisti] = useState(false);

  const { form, gonder, gonderiliyor, hata, alanHatasi } = useGonderim(async () => {
    setDegisti(false);
    const hatalar: Record<string, string> = {};
    if (!eski) hatalar.eskiSifre = '';
    if (yeni.trim().length === 0 || yeni.length < 8) hatalar.yeniSifre = '';
    else if (yeni !== tekrar) hatalar.tekrar = '';
    if (Object.keys(hatalar).length > 0) throw new ApiHatasi(422, 'Alanları kontrol edin.', hatalar);
    await sifreDegistir(eski, yeni);
    setEski('');
    setYeni('');
    setTekrar('');
    setDegisti(true);
  });

  return (
    <section className="kart bolum" aria-labelledby="sifre-baslik">
      <BolumSeridi id="sifre-baslik" baslik="Şifre" />
      <form ref={form} className="form" data-testid="sifre-formu" onSubmit={gonder} noValidate>
        {hata && (
          <p className="hata-kutusu" role="alert" data-testid="sifre-hatasi">
            {hata.message}
          </p>
        )}
        {/* Tarayıcının şifre yöneticisi yeni şifreyi doğru hesaba kaydetsin diye. */}
        <input type="email" autoComplete="username" value={email} readOnly hidden />
        <Alan
          id="sifre-eski"
          etiket="Eski şifre"
          type="password"
          autoComplete="current-password"
          deger={eski}
          degisince={setEski}
          hataId="sifre-hatasi-eski"
          hata={alanHatasi('eskiSifre', SIFRE_HATALARI)}
        />
        <Alan
          id="sifre-yeni"
          etiket="Yeni şifre (en az 8 karakter)"
          type="password"
          autoComplete="new-password"
          deger={yeni}
          degisince={setYeni}
          hataId="sifre-hatasi-yeni"
          hata={alanHatasi('yeniSifre', SIFRE_HATALARI)}
        />
        <Alan
          id="sifre-tekrar"
          etiket="Yeni şifre, tekrar"
          type="password"
          autoComplete="new-password"
          deger={tekrar}
          degisince={setTekrar}
          hataId="sifre-hatasi-tekrar"
          hata={alanHatasi('tekrar', SIFRE_HATALARI)}
          ipucu="Değişince diğer cihazlardaki oturumlarınız kapanır."
        />
        <button type="submit" className="dugme-ana dugme-tek" data-testid="sifre-kaydet" disabled={gonderiliyor}>
          {gonderiliyor ? 'Değiştiriliyor…' : 'Şifreyi değiştir'}
        </button>
        {degisti && (
          <p className="bilgi-kutusu" role="status" data-testid="sifre-degisti">
            Şifreniz değişti. Bir sonraki girişte yeni şifrenizi kullanın.
          </p>
        )}
      </form>
    </section>
  );
}
