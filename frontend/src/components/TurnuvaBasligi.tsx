import { DURUM_ADLARI, eloMetni, ESLESTIRME_ADLARI, GOREV_ADLARI, tarihMetni } from '../metinler';
import { duzenlemeAdresi } from '../services/adres';
import type { Gorev } from '../services/izinler';
import type { TurDurumu } from '../services/maclar';
import type { Turnuva } from '../services/turnuvalar';
import { KoyuBaslik } from './KoyuBaslik';
import { TurGostergesi } from './TurGostergesi';

interface Props {
  turnuva: Turnuva;
  tur: TurDurumu | null;
  gosterilenTur: number | null;
  turSec: (turNo: number) => void;
  gorev: Gorev | null;
  duzenlenebilir: boolean;
}

/** Turnuva ekranının üstü: ad, durum, ayarlar ve hangi turda olunduğu. */
export function TurnuvaBasligi({ turnuva, tur, gosterilenTur, turSec, gorev, duzenlenebilir }: Props) {
  return (
    <KoyuBaslik>
      <div className="baslik-ustu">
        <span className="etiket-parlak" data-testid="detay-durum">
          {DURUM_ADLARI[turnuva.durum]}
        </span>
        {gorev && <span className="gorev">{GOREV_ADLARI[gorev]}</span>}
      </div>
      <h1 data-testid="detay-ad">{turnuva.ad}</h1>
      <dl className="bilgiler">
        <div>
          <dt>Başlangıç</dt>
          <dd data-testid="detay-tarih">{tarihMetni(turnuva)}</dd>
        </div>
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
      {tur !== null && tur.turSayisi !== null && (
        <TurGostergesi
          turNo={tur.turNo}
          turSayisi={tur.turSayisi}
          bitti={turnuva.durum === 'BITTI'}
          gosterilenTur={gosterilenTur}
          turSec={turSec}
        />
      )}
      {duzenlenebilir && (
        <a className="dugme-parlak" href={duzenlemeAdresi(turnuva.id)} data-testid="turnuva-duzenle">
          Ayarları düzenle
        </a>
      )}
    </KoyuBaslik>
  );
}
