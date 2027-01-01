import { BolumSeridi } from '../components/BolumSeridi';
import { Durum } from '../components/Durum';
import { GenelIstatistik } from '../components/GenelIstatistik';
import { IslemHatasi } from '../components/IslemHatasi';
import { KoyuBaslik } from '../components/KoyuBaslik';
import { OnayliIslem } from '../components/OnayliIslem';
import { OyuncuMaclari } from '../components/OyuncuMaclari';
import { useCanli } from '../components/useCanli';
import { useIslem } from '../components/useIslem';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import { puanMetni } from '../metinler';
import { turnuvaAdresi } from '../services/adres';
import type { Kullanici } from '../services/hesap';
import { oyuncuCekebilir } from '../services/izinler';
import { oyuncuyuCek } from '../services/maclar';
import { oyuncununMaclari, oyuncuSayfasiniGetir, type OyuncuSayfasi, type OyuncuSonucu } from '../services/oyuncu';

interface Props {
  turnuvaId: number;
  oyuncuId: number;
  kullanici: Kullanici;
}

/** Bir oyuncunun turnuvadaki durumu, maçları ve genel istatistiği. Puan durumundaki ada basınca açılır. */
export function OyuncuEkrani({ turnuvaId, oyuncuId, kullanici }: Props) {
  const veri = useVeri(() => oyuncuSayfasiniGetir(turnuvaId, oyuncuId));
  useCanli(turnuvaId, veri.deger?.turnuva.durum === 'DEVAM', veri.yenile);

  return (
    <>
      <a className="geri" href={turnuvaAdresi(turnuvaId)} data-testid="turnuvaya-don">
        <span aria-hidden="true">←</span> Turnuvaya dön
      </a>
      {!veri.deger || veri.hata ? (
        <VeriBekleme veri={veri} yukleniyor="Oyuncu yükleniyor…" />
      ) : (
        <Oyuncu {...veri.deger} oyuncuId={oyuncuId} kullanici={kullanici} yenile={veri.yenile} />
      )}
    </>
  );
}

interface OyuncuProps extends OyuncuSayfasi {
  oyuncuId: number;
  kullanici: Kullanici;
  yenile: () => Promise<void>;
}

function Oyuncu({ turnuva, tur, maclar, istatistik, oyuncuId, kullanici, yenile }: OyuncuProps) {
  const islem = useIslem(yenile);
  const sira = tur.puanDurumu.findIndex((satir) => satir.oyuncuId === oyuncuId);
  const satir = tur.puanDurumu[sira];
  if (!satir) return <Durum tur="hata" mesaj="Bu oyuncu bu turnuvada oynamıyor." />;

  const oyuncuMaclari = oyuncununMaclari(maclar, oyuncuId);
  const say = (sonuc: OyuncuSonucu) => oyuncuMaclari.filter((mac) => mac.sonuc === sonuc).length;

  return (
    <div className="bolum">
      <KoyuBaslik>
        <h1 data-testid="oyuncu-adi">
          {satir.ad} {oyuncuId === kullanici.id && <span className="siz">Siz</span>}{' '}
          {satir.cekildi && <span className="cekildi">Çekildi</span>}
        </h1>
        <dl className="bilgiler">
          <div>
            <dt>Turnuva</dt>
            <dd>{turnuva.ad}</dd>
          </div>
          <div>
            <dt>Turnuva başındaki Elo</dt>
            <dd data-testid="oyuncu-elo">{satir.elo}</dd>
          </div>
        </dl>
      </KoyuBaslik>
      {islem.hata && <IslemHatasi mesaj={islem.hata} />}
      <dl className="sayilar">
        <Sayi ad="Sıra" deger={`${sira + 1}.`} testId="oyuncu-sirasi" />
        <Sayi ad="Puan" deger={puanMetni(satir.puan)} testId="oyuncu-puani" />
        <Sayi ad="Galibiyet" deger={say('KAZANDI')} testId="oyuncu-galibiyet" />
        <Sayi ad="Beraberlik" deger={say('BERABERE')} testId="oyuncu-beraberlik" />
        <Sayi ad="Yenilgi" deger={say('KAYBETTI')} testId="oyuncu-yenilgi" />
      </dl>
      <OyuncuMaclari turnuvaId={turnuva.id} tur={tur} maclar={oyuncuMaclari} />
      {istatistik && <GenelIstatistik istatistik={istatistik} />}
      {oyuncuCekebilir(kullanici, turnuva) && !satir.cekildi && (
        <section className="kart bolum" aria-labelledby="cekme-baslik">
          <BolumSeridi id="cekme-baslik" baslik="Oyuncu gelmedi mi?" />
          <p className="ikincil">Turnuvadan çekilen oyuncu sonraki turlarda oynamaz, rakipleri beklemez.</p>
          <OnayliIslem
            testId="oyuncuyu-cek"
            dugme="Oyuncuyu turnuvadan çek"
            uyari={`${satir.ad} turnuvadan çekilir ve oynanmamış maçını rakibi kazanır. Puanı kalır. Bu işlem geri alınamaz.`}
            onay="Evet, oyuncuyu çek"
            is={() => oyuncuyuCek(turnuva.id, oyuncuId)}
            islem={islem}
          />
        </section>
      )}
    </div>
  );
}

function Sayi({ ad, deger, testId }: { ad: string; deger: string | number; testId: string }) {
  return (
    <div className="kart">
      <dt>{ad}</dt>
      <dd data-testid={testId}>{deger}</dd>
    </div>
  );
}
