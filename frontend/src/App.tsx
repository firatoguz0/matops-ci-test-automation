import { useState, useSyncExternalStore } from 'react';
import { GirisEkrani } from './screens/GirisEkrani';
import { KayitEkrani } from './screens/KayitEkrani';
import { TurnuvalarEkrani } from './screens/TurnuvalarEkrani';
import { guncelOturum, oturumuIzle } from './services/oturum';

/** Oturum varsa listeyi, yoksa giriş ve kayıt ekranlarını açar. */
export function App() {
  const oturum = useSyncExternalStore(oturumuIzle, guncelOturum);
  return oturum ? <TurnuvalarEkrani kullanici={oturum.kullanici} /> : <OturumsuzEkranlar />;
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
