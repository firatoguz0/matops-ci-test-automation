import { Durum } from '../components/Durum';
import { ListeyeDon } from '../components/ListeyeDon';
import { TurnuvaFormu } from '../components/TurnuvaFormu';
import { adreseGec, LISTE_ADRESI, turnuvaAdresi } from '../services/adres';
import type { Kullanici } from '../services/hesap';
import { turnuvaAcabilir } from '../services/izinler';
import { turnuvaAc } from '../services/turnuvalar';

export function YeniTurnuvaEkrani({ kullanici }: { kullanici: Kullanici }) {
  return (
    <>
      <ListeyeDon />
      {turnuvaAcabilir(kullanici) ? (
        <TurnuvaFormu
          baslik="Turnuva oluştur"
          kaydetYazisi="Turnuvayı oluştur"
          vazgecAdresi={LISTE_ADRESI}
          kaydet={async (ayarlar) => adreseGec(turnuvaAdresi((await turnuvaAc(ayarlar)).id))}
        />
      ) : (
        <Durum tur="hata" mesaj="Turnuvayı yalnız organizatör oluşturabilir." />
      )}
    </>
  );
}
