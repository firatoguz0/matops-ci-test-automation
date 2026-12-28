import { ListeyeDon } from '../components/ListeyeDon';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import { DURUM_ADLARI, eloMetni, ESLESTIRME_ADLARI, GOREV_ADLARI } from '../metinler';
import { duzenlemeAdresi } from '../services/adres';
import type { Kullanici } from '../services/hesap';
import { duzenleyebilir, gorevi } from '../services/izinler';
import { turnuvayiGetir, type Turnuva } from '../services/turnuvalar';

export function TurnuvaEkrani({ id, kullanici }: { id: number; kullanici: Kullanici }) {
  const veri = useVeri(() => turnuvayiGetir(id));

  return (
    <>
      <ListeyeDon />
      {!veri.deger || veri.hata ? (
        <VeriBekleme veri={veri} yukleniyor="Turnuva yükleniyor…" />
      ) : (
        <TurnuvaDetayi turnuva={veri.deger} kullanici={kullanici} />
      )}
    </>
  );
}

function TurnuvaDetayi({ turnuva, kullanici }: { turnuva: Turnuva; kullanici: Kullanici }) {
  const gorev = gorevi(kullanici, turnuva);
  return (
    <div className="bolum" data-testid="turnuva-detayi">
      <div className="baslik">
        <h1 data-testid="detay-ad">{turnuva.ad}</h1>
        <span className="etiket" data-testid="detay-durum">
          {DURUM_ADLARI[turnuva.durum]}
        </span>
      </div>
      {gorev && <p className="ikincil">{GOREV_ADLARI[gorev]}</p>}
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
    </div>
  );
}
