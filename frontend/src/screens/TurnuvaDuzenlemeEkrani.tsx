import { Durum } from '../components/Durum';
import { ListeyeDon } from '../components/ListeyeDon';
import { TurnuvaFormu } from '../components/TurnuvaFormu';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import { adreseGec, turnuvaAdresi } from '../services/adres';
import type { Kullanici } from '../services/hesap';
import { duzenleyebilir } from '../services/izinler';
import { turnuvayiDuzenle, turnuvayiGetir } from '../services/turnuvalar';

export function TurnuvaDuzenlemeEkrani({ id, kullanici }: { id: number; kullanici: Kullanici }) {
  const veri = useVeri(() => turnuvayiGetir(id));

  return (
    <>
      <ListeyeDon />
      {!veri.deger || veri.hata ? (
        <VeriBekleme veri={veri} yukleniyor="Ayarlar yükleniyor…" />
      ) : duzenleyebilir(kullanici, veri.deger) ? (
        <TurnuvaFormu
          baslik="Ayarları düzenle"
          kaydetYazisi="Değişiklikleri kaydet"
          vazgecAdresi={turnuvaAdresi(id)}
          ilk={veri.deger}
          kaydet={async (ayarlar) => {
            await turnuvayiDuzenle(id, ayarlar);
            adreseGec(turnuvaAdresi(id));
          }}
        />
      ) : (
        <Durum tur="hata" mesaj="Ayarları yalnız turnuvanın sahibi, turnuva taslakken değiştirebilir." />
      )}
    </>
  );
}
