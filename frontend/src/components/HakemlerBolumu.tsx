import { useState } from 'react';
import { hakemAta, type Hakem } from '../services/hakemler';
import type { Turnuva } from '../services/turnuvalar';
import type { Islem } from './useIslem';

interface Props {
  turnuva: Turnuva;
  /** Adları yalnız turnuvanın sahibi görebilir, diğerlerinde null olur. */
  hakemler: Hakem[] | null;
  atayabilir: boolean;
  islem: Islem;
}

export function HakemlerBolumu({ turnuva, hakemler, atayabilir, islem: { calistir, suruyor } }: Props) {
  const { basHakemId, masaHakemiIdleri } = turnuva;
  const ata = (hakemId: number) => calistir(() => hakemAta(turnuva.id, hakemId));

  if (!hakemler) {
    const masa = masaHakemiIdleri.length;
    return (
      <section className="kart bolum" aria-labelledby="hakemler-baslik">
        <h2 id="hakemler-baslik">Hakemler</h2>
        <p>{basHakemId ? 'Baş hakem atandı.' : 'Baş hakem henüz atanmadı.'}</p>
        <p>{masa > 0 ? `${masa} masa hakemi atandı.` : 'Masa hakemi henüz atanmadı.'}</p>
      </section>
    );
  }

  const basHakem = hakemler.filter((hakem) => hakem.id === basHakemId);
  const masaHakemleri = hakemler.filter((hakem) => masaHakemiIdleri.includes(hakem.id));
  const bosMasaHakemleri = hakemler.filter(
    (hakem) => hakem.rol === 'MASA_HAKEMI' && !masaHakemiIdleri.includes(hakem.id),
  );

  return (
    <section className="kart bolum" aria-labelledby="hakemler-baslik">
      <h2 id="hakemler-baslik">Hakemler</h2>
      {atayabilir && (
        <p className="ikincil">İlk tur için bir baş hakem ve en az bir masa hakemi gerekir. Atama geri alınamaz.</p>
      )}
      <div className="yan-yana">
        <div className="bolum">
          <h3>Baş hakem</h3>
          <AtanmisHakemler gorev="bas-hakem" hakemler={basHakem} />
          {atayabilir && !basHakemId && (
            <HakemSecimi
              gorev="bas-hakem"
              etiket="Baş hakem seçin"
              hakemler={hakemler.filter((hakem) => hakem.rol === 'BAS_HAKEM')}
              bosMesaj="Kayıtlı baş hakem yok."
              suruyor={suruyor}
              ata={ata}
            />
          )}
        </div>
        <div className="bolum">
          <h3>Masa hakemleri</h3>
          <AtanmisHakemler gorev="masa-hakemi" hakemler={masaHakemleri} />
          {atayabilir && (
            <HakemSecimi
              gorev="masa-hakemi"
              etiket="Masa hakemi seçin"
              hakemler={bosMasaHakemleri}
              bosMesaj="Atanabilecek başka masa hakemi yok."
              suruyor={suruyor}
              ata={ata}
            />
          )}
        </div>
      </div>
    </section>
  );
}

type GorevAdi = 'bas-hakem' | 'masa-hakemi';

function AtanmisHakemler({ gorev, hakemler }: { gorev: GorevAdi; hakemler: Hakem[] }) {
  if (hakemler.length === 0) return <p className="ikincil">Henüz atanmadı.</p>;
  return (
    <ul className="satirlar">
      {hakemler.map((hakem) => (
        <li key={hakem.id} data-testid={`atanmis-${gorev}`}>
          <HakemAdi hakem={hakem} />
        </li>
      ))}
    </ul>
  );
}

/** Aynı adlı iki hakem ID ile ayırt edilir (FR-06.1). */
function HakemAdi({ hakem }: { hakem: Hakem }) {
  return (
    <span>
      {hakem.ad} <span className="ikincil">(ID {hakem.id})</span>
    </span>
  );
}

interface SecimProps {
  gorev: GorevAdi;
  etiket: string;
  hakemler: Hakem[];
  bosMesaj: string;
  suruyor: boolean;
  ata: (hakemId: number) => Promise<void>;
}

function HakemSecimi({ gorev, etiket, hakemler, bosMesaj, suruyor, ata }: SecimProps) {
  const [secilen, setSecilen] = useState('');

  if (hakemler.length === 0) return <p className="ikincil">{bosMesaj}</p>;

  async function gonder() {
    await ata(Number(secilen));
    setSecilen('');
  }

  return (
    <div className="hakem-secimi">
      <div className="alan">
        <label htmlFor={`${gorev}-secimi`}>{etiket}</label>
        <select id={`${gorev}-secimi`} value={secilen} onChange={(olay) => setSecilen(olay.target.value)}>
          <option value="">Seçin…</option>
          {hakemler.map((hakem) => (
            <option key={hakem.id} value={hakem.id} data-testid={`${gorev}-secenegi`}>
              {hakem.ad} (ID {hakem.id})
            </option>
          ))}
        </select>
      </div>
      <button
        type="button"
        className="dugme-ikincil"
        data-testid={`${gorev}-ata`}
        disabled={suruyor || !secilen}
        onClick={gonder}
      >
        Ata
      </button>
    </div>
  );
}
