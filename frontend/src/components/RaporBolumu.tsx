import { raporuIndir } from '../services/raporlar';
import { BolumSeridi } from './BolumSeridi';
import type { Islem } from './useIslem';

/** Biten turnuvanın sonuç raporu. Yalnız turnuvanın sahibi görür. */
export function RaporBolumu({ turnuvaId, islem: { calistir, suruyor } }: { turnuvaId: number; islem: Islem }) {
  return (
    <section className="kart bolum" aria-labelledby="rapor-baslik">
      <BolumSeridi id="rapor-baslik" baslik="Sonuç raporu" />
      <p className="ikincil">
        Puan sıralaması ve bütün maçlar yazar. PDF yazdırmak ve paylaşmak, CSV ise verileri başka bir programa aktarmak içindir.
      </p>
      <div className="rapor-dugmeleri">
        <button
          type="button"
          className="dugme-ana"
          data-testid="pdf-indir"
          disabled={suruyor}
          onClick={() => calistir(() => raporuIndir(turnuvaId, 'pdf'))}
        >
          PDF indir
        </button>
        <button
          type="button"
          className="dugme-ikincil"
          data-testid="csv-indir"
          disabled={suruyor}
          onClick={() => calistir(() => raporuIndir(turnuvaId, 'csv'))}
        >
          CSV indir
        </button>
      </div>
    </section>
  );
}
