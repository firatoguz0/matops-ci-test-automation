import { TUR_UYARILARI } from '../metinler';
import { basvuruyuOnayla, type Basvuru } from '../services/basvurular';
import { turSorunu } from '../services/turSayisi';
import type { Turnuva } from '../services/turnuvalar';
import { BolumSeridi } from './BolumSeridi';
import { KisiKarti } from './KisiKarti';
import type { Islem } from './useIslem';

interface Props {
  turnuva: Turnuva;
  basvurular: Basvuru[];
  islem: Islem;
}

/** Organizatörün onay listesi. */
export function BasvurularBolumu({ turnuva, basvurular, islem: { calistir, suruyor } }: Props) {
  const onayli = basvurular.filter((basvuru) => basvuru.onaylandi).length;
  const sorun = turSorunu(turnuva, onayli);

  return (
    <section className="kart bolum" aria-labelledby="basvurular-baslik">
      <BolumSeridi
        id="basvurular-baslik"
        baslik="Başvurular"
        durum={basvurular.length > 0 ? `${basvurular.length} başvuru, ${onayli} onaylı` : null}
      />
      {sorun && (
        <p className="bilgi-kutusu" role="status" data-testid="tur-uyarisi">
          {TUR_UYARILARI[sorun](onayli, turnuva.turSayisi)}
        </p>
      )}
      {basvurular.length === 0 ? (
        <p className="ikincil">Henüz başvuru yok. Oyuncular başvurunca burada onaylarsınız.</p>
      ) : (
        <ul className="kisiler">
          {basvurular.map((basvuru) => (
            <KisiKarti
              key={basvuru.id}
              ad={basvuru.ad}
              bilgi={`Elo ${basvuru.elo}${basvuru.onaylandi ? '' : ', onay bekliyor'}`}
              bekliyor={!basvuru.onaylandi}
              testId={basvuru.onaylandi ? 'onayli-basvuru' : 'basvuru'}
            >
              {basvuru.onaylandi ? (
                <span className="onay-etiketi">Onaylandı</span>
              ) : (
                <button
                  type="button"
                  className="dugme-ikincil dugme-kucuk"
                  data-testid="basvuru-onayla"
                  aria-label={`${basvuru.ad}, başvuruyu onayla`}
                  disabled={suruyor}
                  onClick={() => calistir(() => basvuruyuOnayla(basvuru.id))}
                >
                  Onayla
                </button>
              )}
            </KisiKarti>
          ))}
        </ul>
      )}
    </section>
  );
}
