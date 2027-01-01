import { useState } from 'react';
import { adreseGec, LISTE_ADRESI } from '../services/adres';
import { turnuvayiSil, type Turnuva } from '../services/turnuvalar';
import { BolumSeridi } from './BolumSeridi';
import type { Islem } from './useIslem';

/** Organizatörün kendi taslağını silmesi. Önce ne silineceği yazar, sonra onay istenir. */
export function SilmeBolumu({ turnuva, islem }: { turnuva: Turnuva; islem: Islem }) {
  const [siliniyor, setSiliniyor] = useState(false);

  async function sil() {
    await turnuvayiSil(turnuva.id);
    adreseGec(LISTE_ADRESI);
  }

  return (
    <section className="kart bolum" aria-labelledby="silme-baslik">
      <BolumSeridi id="silme-baslik" baslik="Turnuvayı sil" />
      <p className="ikincil">Turnuva yalnız taslakken silinebilir. İlk tur başlayınca bu bölüm kapanır.</p>
      {/* Bitirme düğmesi gibi tek düğmedir: odak kaybolmaz ve güvenli seçenekte durur. */}
      <button
        type="button"
        className={siliniyor ? 'dugme-ikincil dugme-tek' : 'dugme-ikincil dugme-tek tehlikeli'}
        data-testid={siliniyor ? 'silmekten-vazgec' : 'turnuvayi-sil'}
        aria-expanded={siliniyor}
        disabled={islem.suruyor}
        onClick={() => setSiliniyor(!siliniyor)}
      >
        {siliniyor ? 'Vazgeç' : 'Turnuvayı sil'}
      </button>
      {siliniyor && (
        <div className="bilgi-kutusu bolum" role="alert">
          <p data-testid="silme-uyarisi">
            {turnuva.ad} ve bütün başvuruları silinir, hakemleri boşa çıkar. Bu işlem geri alınamaz.
          </p>
          <button
            type="button"
            className="dugme-ana dugme-tek tehlikeli"
            data-testid="silmeyi-onayla"
            disabled={islem.suruyor}
            onClick={() => islem.calistir(sil)}
          >
            Evet, turnuvayı sil
          </button>
        </div>
      )}
    </section>
  );
}
