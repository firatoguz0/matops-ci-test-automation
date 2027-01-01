import { Durum } from '../components/Durum';
import { GenelIstatistik } from '../components/GenelIstatistik';
import { KoyuBaslik } from '../components/KoyuBaslik';
import { OyuncuMaclari } from '../components/OyuncuMaclari';
import { useCanli } from '../components/useCanli';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import { puanMetni } from '../metinler';
import { turnuvaAdresi } from '../services/adres';
import type { Kullanici } from '../services/hesap';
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
        <Oyuncu {...veri.deger} oyuncuId={oyuncuId} kendisi={oyuncuId === kullanici.id} />
      )}
    </>
  );
}

interface OyuncuProps extends OyuncuSayfasi {
  oyuncuId: number;
  kendisi: boolean;
}

function Oyuncu({ turnuva, tur, maclar, istatistik, oyuncuId, kendisi }: OyuncuProps) {
  const sira = tur.puanDurumu.findIndex((satir) => satir.oyuncuId === oyuncuId);
  const satir = tur.puanDurumu[sira];
  if (!satir) return <Durum tur="hata" mesaj="Bu oyuncu bu turnuvada oynamıyor." />;

  const oyuncuMaclari = oyuncununMaclari(maclar, oyuncuId);
  const say = (sonuc: OyuncuSonucu) => oyuncuMaclari.filter((mac) => mac.sonuc === sonuc).length;

  return (
    <div className="bolum">
      <KoyuBaslik>
        <h1 data-testid="oyuncu-adi">
          {satir.ad} {kendisi && <span className="siz">Siz</span>}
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
      <dl className="sayilar">
        <Sayi ad="Sıra" deger={`${sira + 1}.`} testId="oyuncu-sirasi" />
        <Sayi ad="Puan" deger={puanMetni(satir.puan)} testId="oyuncu-puani" />
        <Sayi ad="Galibiyet" deger={say('KAZANDI')} testId="oyuncu-galibiyet" />
        <Sayi ad="Beraberlik" deger={say('BERABERE')} testId="oyuncu-beraberlik" />
        <Sayi ad="Yenilgi" deger={say('KAYBETTI')} testId="oyuncu-yenilgi" />
      </dl>
      <OyuncuMaclari turnuvaId={turnuva.id} tur={tur} maclar={oyuncuMaclari} />
      {istatistik && <GenelIstatistik istatistik={istatistik} />}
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
