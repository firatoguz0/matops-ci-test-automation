import { useState, useSyncExternalStore } from 'react';
import { UstCubuk } from './components/UstCubuk';
import { ROL_ADLARI } from './metinler';
import { GirisEkrani } from './screens/GirisEkrani';
import { KayitEkrani } from './screens/KayitEkrani';
import { ProfilEkrani } from './screens/ProfilEkrani';
import { TurnuvaDuzenlemeEkrani } from './screens/TurnuvaDuzenlemeEkrani';
import { TurnuvaEkrani } from './screens/TurnuvaEkrani';
import { TurnuvalarEkrani } from './screens/TurnuvalarEkrani';
import { YeniTurnuvaEkrani } from './screens/YeniTurnuvaEkrani';
import { useAdres, type Adres } from './services/adres';
import type { Kullanici } from './services/hesap';
import { guncelOturum, oturumuIzle } from './services/oturum';

/** Oturum varsa adresteki ekranı, yoksa giriş ve kayıt ekranlarını açar. */
export function App() {
  const oturum = useSyncExternalStore(oturumuIzle, guncelOturum);
  return oturum ? <OturumluEkranlar kullanici={oturum.kullanici} /> : <OturumsuzEkranlar />;
}

function OturumluEkranlar({ kullanici }: { kullanici: Kullanici }) {
  const adres = useAdres();
  return (
    <>
      <UstCubuk ad={kullanici.ad} rol={ROL_ADLARI[kullanici.rol]} profilAcik={adres.ekran === 'profil'} />
      <main className="sayfa">{ekraniSec(adres, kullanici)}</main>
    </>
  );
}

// key: başka bir turnuvaya geçilince ekran baştan açılır, önceki turnuvanın verisi görünmez.
function ekraniSec(adres: Adres, kullanici: Kullanici) {
  switch (adres.ekran) {
    case 'liste':
      return <TurnuvalarEkrani kullanici={kullanici} />;
    case 'yeni':
      return <YeniTurnuvaEkrani kullanici={kullanici} />;
    case 'profil':
      return <ProfilEkrani kullanici={kullanici} />;
    case 'turnuva':
      return <TurnuvaEkrani key={adres.id} id={adres.id} kullanici={kullanici} />;
    case 'duzenle':
      return <TurnuvaDuzenlemeEkrani key={adres.id} id={adres.id} kullanici={kullanici} />;
  }
}

function OturumsuzEkranlar() {
  const [ekran, setEkran] = useState<'giris' | 'kayit'>('giris');
  const [kayitTamamlandi, setKayitTamamlandi] = useState(false);

  function ac(yeni: 'giris' | 'kayit', kaydoldu = false) {
    setKayitTamamlandi(kaydoldu);
    setEkran(yeni);
  }

  return ekran === 'giris' ? (
    <GirisEkrani kayitTamamlandi={kayitTamamlandi} kayitEkraninaGec={() => ac('kayit')} />
  ) : (
    <KayitEkrani kaydolunca={() => ac('giris', true)} giriseDon={() => ac('giris')} />
  );
}
