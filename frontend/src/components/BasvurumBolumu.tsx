import { eloMetni } from '../metinler';
import { basvur } from '../services/basvurular';
import type { BasvuruDurumu } from '../services/izinler';
import type { Turnuva } from '../services/turnuvalar';
import { BolumSeridi } from './BolumSeridi';
import type { Islem } from './useIslem';

interface Props {
  turnuva: Turnuva;
  durum: BasvuruDurumu;
  elo: number | null;
  islem: Islem;
}

/** Oyuncunun kendi başvurusu. */
export function BasvurumBolumu({ turnuva, durum, elo, islem: { calistir, suruyor } }: Props) {
  return (
    <section className="kart bolum" aria-labelledby="basvurum-baslik">
      <BolumSeridi id="basvurum-baslik" baslik="Başvurunuz" />
      <div className="bolum" role="status">
        {durum === 'ONAYLANDI' && (
          <>
            <Etiket yazi="Onaylandı" />
            <p>Bu turnuvanın oyuncususunuz.</p>
          </>
        )}
        {durum === 'BEKLIYOR' && (
          <>
            <Etiket yazi="Onay bekliyor" />
            <p>Organizatör onaylayınca turnuvaya katılırsınız.</p>
          </>
        )}
        {durum === 'ONAYLANMADI' && <p>Başvurunuz onaylanmadan turnuva başladı.</p>}
        {durum === 'KAPANDI' && <p>Turnuva başladı, artık başvurulamaz.</p>}
        {durum === 'ELO_UYGUN_DEGIL' && (
          <p data-testid="elo-uygun-degil">
            Elo puanınız {elo}. Bu turnuvanın koşulu: {eloMetni(turnuva)}. Bu yüzden başvuramazsınız.
          </p>
        )}
        {durum === 'BASVURABILIR' && <p>Elo puanınız ({elo}) bu turnuvaya uygun.</p>}
      </div>
      {durum === 'BASVURABILIR' && (
        <button
          type="button"
          className="dugme-ana dugme-tek"
          data-testid="basvur"
          disabled={suruyor}
          onClick={() => calistir(() => basvur(turnuva.id))}
        >
          {suruyor ? 'Gönderiliyor…' : 'Turnuvaya başvur'}
        </button>
      )}
    </section>
  );
}

function Etiket({ yazi }: { yazi: string }) {
  return (
    <span className="etiket etiket-tek" data-testid="basvuru-durumu">
      {yazi}
    </span>
  );
}
