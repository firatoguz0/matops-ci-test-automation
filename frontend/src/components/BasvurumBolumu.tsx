import { eloMetni } from '../metinler';
import { basvur, basvurumuGeriCek } from '../services/basvurular';
import type { BasvuruDurumu } from '../services/izinler';
import { turnuvadanCekil } from '../services/maclar';
import type { Turnuva } from '../services/turnuvalar';
import { BolumSeridi } from './BolumSeridi';
import { OnayliIslem } from './OnayliIslem';
import type { Islem } from './useIslem';

interface Props {
  turnuva: Turnuva;
  durum: BasvuruDurumu;
  elo: number | null;
  /** Oyuncu turnuvadan çekildi. */
  cekildi: boolean;
  islem: Islem;
}

/** Oyuncunun kendi başvurusu. Turnuva başlamadan geri çekebilir, sürerken turnuvadan çekilebilir. */
export function BasvurumBolumu({ turnuva, durum, elo, cekildi, islem }: Props) {
  const { calistir, suruyor } = islem;
  const basvurdu = durum === 'ONAYLANDI' || durum === 'BEKLIYOR';

  return (
    <section className="kart bolum" aria-labelledby="basvurum-baslik">
      <BolumSeridi id="basvurum-baslik" baslik="Başvurunuz" />
      <div className="bolum" role="status">
        {cekildi && (
          <>
            <Etiket yazi="Çekildi" />
            <p>Bu turnuvadan çekildiniz. Puanınız ve sıranız kalır.</p>
          </>
        )}
        {durum === 'ONAYLANDI' && !cekildi && (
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
      {basvurdu && turnuva.durum === 'TASLAK' && (
        <OnayliIslem
          testId="basvuruyu-geri-cek"
          dugme="Başvurumu geri çek"
          uyari="Başvurunuz silinir. Turnuva başlamadan yeniden başvurabilirsiniz, organizatörün yeniden onaylaması gerekir."
          onay="Evet, geri çek"
          is={() => basvurumuGeriCek(turnuva.id)}
          islem={islem}
        />
      )}
      {durum === 'ONAYLANDI' && turnuva.durum === 'DEVAM' && !cekildi && (
        <OnayliIslem
          testId="turnuvadan-cekil"
          dugme="Turnuvadan çekil"
          uyari="Oynanmamış maçınızı rakibiniz kazanır ve yeni maç oynamazsınız. Puanınız kalır. Bu işlem geri alınamaz."
          onay="Evet, turnuvadan çekil"
          is={() => turnuvadanCekil(turnuva.id)}
          islem={islem}
        />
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
