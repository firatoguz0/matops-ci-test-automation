import { useState } from 'react';
import { BasvurularBolumu } from '../components/BasvurularBolumu';
import { BasvurumBolumu } from '../components/BasvurumBolumu';
import { HakemlerBolumu } from '../components/HakemlerBolumu';
import { IslemHatasi } from '../components/IslemHatasi';
import { ItirazlarBolumu } from '../components/ItirazlarBolumu';
import { ListeyeDon } from '../components/ListeyeDon';
import { OneCikanlar } from '../components/OneCikanlar';
import { RaporBolumu } from '../components/RaporBolumu';
import { SilmeBolumu } from '../components/SilmeBolumu';
import { MACLAR_BASLIGI, TurBolumu } from '../components/TurBolumu';
import { TurnuvaBasligi } from '../components/TurnuvaBasligi';
import { TurYonetimiBolumu } from '../components/TurYonetimiBolumu';
import { useCanli } from '../components/useCanli';
import { useIslem } from '../components/useIslem';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import type { Kullanici } from '../services/hesap';
import { kararBekliyor } from '../services/itirazlar';
import { cekildiMi } from '../services/maclar';
import {
  basvuruDurumu,
  duzenleyebilir,
  gorevi,
  hakemAtayabilir,
  hakemDegistirebilir,
  itirazaKararVerebilir,
  itirazIletebilir,
  raporAlabilir,
  silebilir,
  sonucDuzeltebilir,
  sonucGirebilir,
  turlariYonetebilir,
} from '../services/izinler';
import { detayiGetir, type TurnuvaDetayi } from '../services/turnuvaDetayi';

export function TurnuvaEkrani({ id, kullanici }: { id: number; kullanici: Kullanici }) {
  const veri = useVeri(() => detayiGetir(id, kullanici));
  const { tur, turnuva } = veri.deger ?? {};
  // Sunucu canlı yayını maçları görebilen kişiye açar. Biten turnuvada artık bir şey değişmez.
  useCanli(id, Boolean(tur) && turnuva?.durum === 'DEVAM', veri.yenile);

  return (
    <>
      <ListeyeDon />
      {!veri.deger || veri.hata ? (
        <VeriBekleme veri={veri} yukleniyor="Turnuva yükleniyor…" />
      ) : (
        <Detay {...veri.deger} kullanici={kullanici} yenile={veri.yenile} />
      )}
    </>
  );
}

interface DetayProps extends TurnuvaDetayi {
  kullanici: Kullanici;
  yenile: () => Promise<void>;
}

function Detay({ kullanici, yenile, ...detay }: DetayProps) {
  const { turnuva, hakemler, basvurular, basvurum, tur, maclar, itirazlar } = detay;
  // Hata sayfanın üstünde durur. Bölümde dursaydı, yenilenince kapanan bölümle birlikte kaybolurdu.
  const islem = useIslem(yenile);
  // null iken güncel tur gösterilir, yeni tur başlayınca sayfa kendiliğinden ona geçer.
  const [gecmisTur, setGecmisTur] = useState<number | null>(null);
  const gorev = gorevi(kullanici, turnuva);
  const basvuru = basvuruDurumu(kullanici, turnuva, basvurum);

  /** Maçlar çizginin aşağısındadır. Sayfa oraya iner, klavye ve ekran okuyucu da oradan devam eder. */
  function turSec(turNo: number) {
    setGecmisTur(turNo === tur?.turNo ? null : turNo);
    const baslik = document.getElementById(MACLAR_BASLIGI);
    baslik?.focus({ preventScroll: true });
    baslik?.closest('section')?.scrollIntoView();
  }

  return (
    <div className="bolum" data-testid="turnuva-detayi">
      <TurnuvaBasligi
        turnuva={turnuva}
        tur={tur}
        gosterilenTur={gecmisTur ?? tur?.turNo ?? null}
        turSec={turSec}
        gorev={gorev}
        duzenlenebilir={duzenleyebilir(kullanici, turnuva)}
      />
      {islem.hata && <IslemHatasi mesaj={islem.hata} />}
      {tur && turnuva.durum === 'BITTI' && <OneCikanlar puanDurumu={tur.puanDurumu} />}
      {raporAlabilir(kullanici, turnuva) && <RaporBolumu turnuvaId={turnuva.id} islem={islem} />}
      {gorev === 'MASA_HAKEMI' && turnuva.durum === 'TASLAK' && (
        <p className="bilgi-kutusu">Baş hakem ilk turu başlatınca maçlar burada görünür, sonuçları siz girersiniz.</p>
      )}
      {turlariYonetebilir(kullanici, turnuva) && (
        <TurYonetimiBolumu
          turnuva={turnuva}
          tur={tur}
          bekleyenItiraz={itirazlar?.filter(kararBekliyor).length ?? 0}
          islem={islem}
        />
      )}
      {tur && (
        <TurBolumu
          turnuvaId={turnuva.id}
          tur={tur}
          gecmisTur={gecmisTur}
          gecmisMaclar={maclar.filter((mac) => mac.turNo === gecmisTur)}
          turSec={turSec}
          itirazlar={itirazlar ?? []}
          kullaniciId={kullanici.id}
          sonucGirebilir={sonucGirebilir(kullanici, turnuva)}
          sonucDuzeltebilir={sonucDuzeltebilir(kullanici, turnuva)}
          islem={islem}
        />
      )}
      {/* Oyuncuda bölüm yalnız itirazı varsa açılır, hakemde boşken de yerini gösterir. */}
      {tur && itirazlar && (gorev !== null || itirazlar.length > 0) && (
        <ItirazlarBolumu
          baslik={gorev === null ? 'Maçlarınızdaki itirazlar' : 'İtirazlar'}
          itirazlar={itirazlar}
          maclar={maclar}
          tur={tur}
          hakemler={hakemler}
          iletebilir={(itiraz) => itirazIletebilir(kullanici, turnuva, itiraz)}
          kararVerebilir={(itiraz) => itirazaKararVerebilir(kullanici, turnuva, itiraz)}
          islem={islem}
        />
      )}
      {basvuru && (
        <BasvurumBolumu
          turnuva={turnuva}
          durum={basvuru}
          elo={kullanici.elo}
          cekildi={tur !== null && cekildiMi(tur, kullanici.id)}
          islem={islem}
        />
      )}
      <HakemlerBolumu
        turnuva={turnuva}
        hakemler={hakemler}
        atayabilir={hakemAtayabilir(kullanici, turnuva)}
        degistirebilir={hakemDegistirebilir(kullanici, turnuva)}
        islem={islem}
      />
      {basvurular && <BasvurularBolumu turnuva={turnuva} basvurular={basvurular} islem={islem} />}
      {silebilir(kullanici, turnuva) && <SilmeBolumu turnuva={turnuva} islem={islem} />}
    </div>
  );
}
