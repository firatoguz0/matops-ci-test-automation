import { useState } from 'react';
import { hakemAta, hakemCikar, hakemDegistir, type Hakem } from '../services/hakemler';
import type { Turnuva } from '../services/turnuvalar';
import type { Islem } from './useIslem';

interface Props {
  turnuva: Turnuva;
  /** Atanmışlar. Hakem seçebilen kişide müsait hakemler de bulunur, başka turnuvada görevli olan bulunmaz. */
  hakemler: Hakem[];
  /** Atama ve çıkarma yalnız taslakta, değiştirme turnuva sürerken de yapılır. */
  atayabilir: boolean;
  degistirebilir: boolean;
  islem: Islem;
}

export function HakemlerBolumu({ turnuva, hakemler, atayabilir, degistirebilir, islem }: Props) {
  const ortak = { turnuva, hakemler, atayabilir, degistirebilir, islem };

  return (
    <section className="kart bolum" aria-labelledby="hakemler-baslik">
      <h2 id="hakemler-baslik">Hakemler</h2>
      {atayabilir && <p className="ikincil">İlk tur için bir baş hakem ve en az bir masa hakemi gerekir.</p>}
      {degistirebilir && !atayabilir && (
        <p className="ikincil">
          Gelmeyen hakemin yerine başkasını koyabilirsiniz. Eski hakemin yetkisi hemen biter, girdiği sonuçlar kalır.
        </p>
      )}
      <div className="yan-yana">
        <div className="bolum">
          <h3>Baş hakem</h3>
          <HakemGorevi {...ortak} ad="bas-hakem" rol="BAS_HAKEM" />
        </div>
        <div className="bolum">
          <h3>Masa hakemleri</h3>
          <HakemGorevi {...ortak} ad="masa-hakemi" rol="MASA_HAKEMI" />
        </div>
      </div>
    </section>
  );
}

type GorevAdi = 'bas-hakem' | 'masa-hakemi';

interface GorevProps extends Props {
  ad: GorevAdi;
  rol: Hakem['rol'];
}

/** Bir görevin atanmış hakemleri, yanlarında Değiştir ve Çıkar, altında yeni atama. */
function HakemGorevi({ turnuva, hakemler, atayabilir, degistirebilir, islem, ad, rol }: GorevProps) {
  const [degisenId, setDegisenId] = useState<number | null>(null);
  const atanmisMi = ({ id }: Hakem) => id === turnuva.basHakemId || turnuva.masaHakemiIdleri.includes(id);
  const ayniRoldekiler = hakemler.filter((hakem) => hakem.rol === rol);
  const atanmislar = ayniRoldekiler.filter(atanmisMi);
  const bostakiler = ayniRoldekiler.filter((hakem) => !atanmisMi(hakem));

  async function degistir(yeniId: number) {
    if (degisenId === null) return;
    await islem.calistir(() => hakemDegistir(turnuva.id, degisenId, yeniId));
    setDegisenId(null);
  }

  return (
    <>
      {atanmislar.length === 0 ? (
        <p className="ikincil">Henüz atanmadı.</p>
      ) : (
        <ul className="satirlar">
          {atanmislar.map((hakem) => (
            <li key={hakem.id} data-testid={`atanmis-${ad}`}>
              <span>
                <strong>{hakem.ad}</strong>
                {/* Hakem seçen kişi aynı adlı iki hakemi ID ile ayırt eder (FR-06.1). */}
                {degistirebilir && <span className="ikincil"> (ID {hakem.id})</span>}
              </span>
              <span className="satir-islemi">
                {degistirebilir && (
                  <button
                    type="button"
                    className="dugme-baglanti"
                    data-testid={`${ad}-degistir`}
                    aria-label={`${hakem.ad}, hakemi değiştir`}
                    aria-expanded={degisenId === hakem.id}
                    onClick={() => setDegisenId(degisenId === hakem.id ? null : hakem.id)}
                  >
                    {degisenId === hakem.id ? 'Vazgeç' : 'Değiştir'}
                  </button>
                )}
                {atayabilir && (
                  <button
                    type="button"
                    className="dugme-baglanti"
                    data-testid={`${ad}-cikar`}
                    aria-label={`${hakem.ad}, hakemi çıkar`}
                    disabled={islem.suruyor}
                    onClick={() => islem.calistir(() => hakemCikar(turnuva.id, hakem.id))}
                  >
                    Çıkar
                  </button>
                )}
              </span>
              {degistirebilir && degisenId === hakem.id && (
                <HakemSecimi
                  id={`yeni-${ad}`}
                  etiket={`${hakem.ad} yerine`}
                  dugme="Değiştir"
                  hakemler={bostakiler}
                  bosMesaj="Yerine geçebilecek müsait hakem yok."
                  suruyor={islem.suruyor}
                  sec={degistir}
                />
              )}
            </li>
          ))}
        </ul>
      )}
      {atayabilir && (ad === 'masa-hakemi' || atanmislar.length === 0) && (
        <HakemSecimi
          id={ad}
          etiket={ad === 'bas-hakem' ? 'Baş hakem seçin' : 'Masa hakemi seçin'}
          dugme="Ata"
          hakemler={bostakiler}
          bosMesaj={ad === 'bas-hakem' ? 'Müsait baş hakem yok.' : 'Müsait başka masa hakemi yok.'}
          suruyor={islem.suruyor}
          sec={(hakemId) => islem.calistir(() => hakemAta(turnuva.id, hakemId))}
        />
      )}
    </>
  );
}

interface SecimProps {
  id: string;
  etiket: string;
  dugme: string;
  hakemler: Hakem[];
  bosMesaj: string;
  suruyor: boolean;
  sec: (hakemId: number) => Promise<void>;
}

function HakemSecimi({ id, etiket, dugme, hakemler, bosMesaj, suruyor, sec }: SecimProps) {
  const [secilen, setSecilen] = useState('');

  if (hakemler.length === 0) return <p className="ikincil">{bosMesaj}</p>;

  async function gonder() {
    await sec(Number(secilen));
    setSecilen('');
  }

  return (
    <div className="hakem-secimi">
      <div className="alan">
        <label htmlFor={`${id}-secimi`}>{etiket}</label>
        <select id={`${id}-secimi`} value={secilen} onChange={(olay) => setSecilen(olay.target.value)}>
          <option value="">Seçin…</option>
          {hakemler.map((hakem) => (
            <option key={hakem.id} value={hakem.id} data-testid={`${id}-secenegi`}>
              {hakem.ad} (ID {hakem.id})
            </option>
          ))}
        </select>
      </div>
      <button
        type="button"
        className="dugme-ikincil"
        data-testid={`${id}-ata`}
        disabled={suruyor || !secilen}
        onClick={gonder}
      >
        {dugme}
      </button>
    </div>
  );
}
