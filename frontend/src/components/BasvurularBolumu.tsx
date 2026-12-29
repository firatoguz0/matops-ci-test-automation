import { TUR_UYARILARI } from '../metinler';
import { basvuruyuOnayla, type Basvuru } from '../services/basvurular';
import { turSorunu } from '../services/turSayisi';
import type { Turnuva } from '../services/turnuvalar';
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
      <div className="baslik">
        <h2 id="basvurular-baslik">Başvurular</h2>
        {basvurular.length > 0 && (
          <span className="ikincil" role="status">
            {basvurular.length} başvuru, {onayli} onaylı
          </span>
        )}
      </div>
      {sorun && (
        <p className="bilgi-kutusu" role="status" data-testid="tur-uyarisi">
          {TUR_UYARILARI[sorun](onayli, turnuva.turSayisi)}
        </p>
      )}
      {basvurular.length === 0 ? (
        <p className="ikincil">Henüz başvuru yok. Oyuncular başvurunca burada onaylarsınız.</p>
      ) : (
        <ul className="satirlar">
          {basvurular.map((basvuru) => (
            <li key={basvuru.id} data-testid={basvuru.onaylandi ? 'onayli-basvuru' : 'basvuru'}>
              <span>
                {basvuru.ad} <span className="ikincil">Elo {basvuru.elo}</span>
              </span>
              {basvuru.onaylandi ? (
                <span className="etiket">Onaylandı</span>
              ) : (
                <span className="satir-islemi">
                  <span className="ikincil">Onay bekliyor</span>
                  <button
                    type="button"
                    className="dugme-ikincil"
                    data-testid="basvuru-onayla"
                    aria-label={`${basvuru.ad}, başvuruyu onayla`}
                    disabled={suruyor}
                    onClick={() => calistir(() => basvuruyuOnayla(basvuru.id))}
                  >
                    Onayla
                  </button>
                </span>
              )}
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
