import { BasvurularBolumu } from '../components/BasvurularBolumu';
import { BasvurumBolumu } from '../components/BasvurumBolumu';
import { HakemlerBolumu } from '../components/HakemlerBolumu';
import { IslemHatasi } from '../components/IslemHatasi';
import { ListeyeDon } from '../components/ListeyeDon';
import { TurBolumu } from '../components/TurBolumu';
import { TurYonetimiBolumu } from '../components/TurYonetimiBolumu';
import { useIslem } from '../components/useIslem';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import { DURUM_ADLARI, eloMetni, ESLESTIRME_ADLARI, GOREV_ADLARI } from '../metinler';
import { duzenlemeAdresi } from '../services/adres';
import type { Kullanici } from '../services/hesap';
import {
  basvuruDurumu,
  duzenleyebilir,
  gorevi,
  hakemAtayabilir,
  hakemDegistirebilir,
  sonucGirebilir,
  turlariYonetebilir,
} from '../services/izinler';
import { detayiGetir, type TurnuvaDetayi } from '../services/turnuvaDetayi';

export function TurnuvaEkrani({ id, kullanici }: { id: number; kullanici: Kullanici }) {
  const veri = useVeri(() => detayiGetir(id, kullanici));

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

function Detay({ turnuva, hakemler, basvurular, basvurum, tur, kullanici, yenile }: DetayProps) {
  // Hata sayfanın üstünde durur. Bölümde dursaydı, yenilenince kapanan bölümle birlikte kaybolurdu.
  const islem = useIslem(yenile);
  const gorev = gorevi(kullanici, turnuva);
  const basvuru = basvuruDurumu(kullanici, turnuva, basvurum);
  return (
    <div className="bolum" data-testid="turnuva-detayi">
      <div className="baslik">
        <h1 data-testid="detay-ad">{turnuva.ad}</h1>
        <span className="etiket" data-testid="detay-durum">
          {DURUM_ADLARI[turnuva.durum]}
        </span>
      </div>
      {islem.hata && <IslemHatasi mesaj={islem.hata} />}
      {gorev && <p className="ikincil">{GOREV_ADLARI[gorev]}</p>}
      {gorev === 'MASA_HAKEMI' && turnuva.durum === 'TASLAK' && (
        <p className="bilgi-kutusu">Baş hakem ilk turu başlatınca maçlar burada görünür, sonuçları siz girersiniz.</p>
      )}
      {turlariYonetebilir(kullanici, turnuva) && <TurYonetimiBolumu turnuva={turnuva} tur={tur} islem={islem} />}
      {tur && <TurBolumu tur={tur} sonucGirebilir={sonucGirebilir(kullanici, turnuva)} islem={islem} />}
      <section className="kart" aria-label="Turnuva bilgileri">
        <dl className="bilgiler">
          <div>
            <dt>Eşleştirme</dt>
            <dd>{ESLESTIRME_ADLARI[turnuva.eslestirmeTuru]}</dd>
          </div>
          <div>
            <dt>Tur sayısı</dt>
            <dd data-testid="detay-tur-sayisi">{turnuva.turSayisi ?? 'Oyuncu sayısına göre'}</dd>
          </div>
          <div>
            <dt>Tempo</dt>
            <dd data-testid="detay-tempo">{turnuva.tempo}</dd>
          </div>
          <div>
            <dt>Katılım</dt>
            <dd>{eloMetni(turnuva)}</dd>
          </div>
        </dl>
        {duzenleyebilir(kullanici, turnuva) && (
          <a className="dugme-ikincil" href={duzenlemeAdresi(turnuva.id)} data-testid="turnuva-duzenle">
            Ayarları düzenle
          </a>
        )}
      </section>
      {basvuru && <BasvurumBolumu turnuva={turnuva} durum={basvuru} elo={kullanici.elo} islem={islem} />}
      <HakemlerBolumu
        turnuva={turnuva}
        hakemler={hakemler}
        atayabilir={hakemAtayabilir(kullanici, turnuva)}
        degistirebilir={hakemDegistirebilir(kullanici, turnuva)}
        islem={islem}
      />
      {basvurular && <BasvurularBolumu basvurular={basvurular} islem={islem} />}
    </div>
  );
}
