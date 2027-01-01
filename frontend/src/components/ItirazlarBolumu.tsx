import { useRef, useState } from 'react';
import { ITIRAZ_DURUMLARI } from '../metinler';
import type { Hakem } from '../services/hakemler';
import { basHakemeIlet, kararBekliyor, kararVer, type Itiraz } from '../services/itirazlar';
import { oyuncuAdi, type Mac, type TurDurumu } from '../services/maclar';
import { BolumSeridi } from './BolumSeridi';
import { MetinFormu } from './MetinFormu';
import type { Islem } from './useIslem';

interface Props {
  baslik: string;
  itirazlar: Itiraz[];
  maclar: Mac[];
  tur: TurDurumu;
  hakemler: Hakem[];
  iletebilir: (itiraz: Itiraz) => boolean;
  kararVerebilir: (itiraz: Itiraz) => boolean;
  islem: Islem;
}

/** Kullanıcının görebildiği itirazlar. Karar bekleyenler üsttedir, geçmiş turda kalanı da görünür. */
export function ItirazlarBolumu(props: Props) {
  const { baslik, itirazlar, maclar, tur, hakemler, iletebilir, kararVerebilir, islem } = props;
  const bekleyenler = itirazlar.filter(kararBekliyor);
  const sirali = [...bekleyenler, ...itirazlar.filter((itiraz) => !kararBekliyor(itiraz))];

  /** "1. tur, Masa 2: Ada – Bora" */
  function macMetni(macId: number) {
    const mac = maclar.find(({ id }) => id === macId);
    // BAY geçilen maça itiraz açılamaz, iki oyuncu da vardır.
    if (!mac || mac.siyahId === null) return `Maç ${macId}`;
    return `${mac.turNo}. tur, Masa ${mac.masaNo}: ${oyuncuAdi(tur, mac.beyazId)} – ${oyuncuAdi(tur, mac.siyahId)}`;
  }

  // Değiştirilen hakem artık atanmış listede yoktur.
  const hakemAdi = (hakemId: number | null) => hakemler.find(({ id }) => id === hakemId)?.ad ?? 'Önceki hakem';

  return (
    <section className="kart bolum" aria-labelledby="itirazlar-baslik">
      <BolumSeridi
        id="itirazlar-baslik"
        baslik={baslik}
        durum={bekleyenler.length > 0 ? `${bekleyenler.length} karar bekliyor` : null}
      />
      {sirali.length === 0 ? (
        <p className="ikincil">Henüz itiraz yok. Masa hakemi, güncel turdaki maçın üstünden itiraz açar.</p>
      ) : (
        <ul className="itirazlar">
          {sirali.map((itiraz) => (
            <ItirazKarti
              key={itiraz.id}
              itiraz={itiraz}
              mac={macMetni(itiraz.macId)}
              acan={hakemAdi(itiraz.hakemId)}
              kararVeren={hakemAdi(itiraz.kararVerenId)}
              iletebilir={iletebilir(itiraz)}
              kararVerebilir={kararVerebilir(itiraz)}
              islem={islem}
            />
          ))}
        </ul>
      )}
    </section>
  );
}

interface KartProps {
  itiraz: Itiraz;
  mac: string;
  acan: string;
  kararVeren: string;
  iletebilir: boolean;
  kararVerebilir: boolean;
  islem: Islem;
}

function ItirazKarti({ itiraz, mac, acan, kararVeren, iletebilir, kararVerebilir, islem }: KartProps) {
  const { calistir, suruyor } = islem;
  const [yaziliyor, setYaziliyor] = useState(false);
  const kart = useRef<HTMLLIElement>(null);

  /** Basılan düğme iş bitince kaybolur. Klavye kullanan aynı itirazda kalsın diye odak karta geçer. */
  function yap(is: () => Promise<Itiraz>) {
    void calistir(async () => {
      await is();
      setYaziliyor(false);
      kart.current?.focus();
    });
  }

  return (
    <li ref={kart} tabIndex={-1} className="itiraz" data-testid="itiraz">
      <div className="itiraz-ust">
        <strong>{mac}</strong>
        <span className={kararBekliyor(itiraz) ? 'etiket-bekliyor' : 'etiket'} data-testid="itiraz-durumu">
          {ITIRAZ_DURUMLARI[itiraz.durum]}
        </span>
      </div>
      <p>{itiraz.aciklama}</p>
      <p className="ikincil">İtirazı açan: {acan}</p>
      {itiraz.karar && (
        <p className="bilgi-kutusu">
          <strong>Karar:</strong> {itiraz.karar} <span className="ikincil">({kararVeren})</span>
        </p>
      )}
      {(kararVerebilir || iletebilir) && (
        <div className="dugmeler">
          {kararVerebilir && (
            <button
              type="button"
              className="dugme-ikincil"
              data-testid="karar-ver"
              aria-expanded={yaziliyor}
              disabled={suruyor}
              onClick={() => setYaziliyor(!yaziliyor)}
            >
              {yaziliyor ? 'Vazgeç' : 'Karar ver'}
            </button>
          )}
          {iletebilir && !yaziliyor && (
            <button
              type="button"
              className="dugme-ikincil"
              data-testid="itiraz-ilet"
              disabled={suruyor}
              onClick={() => yap(() => basHakemeIlet(itiraz.id))}
            >
              Baş hakeme ilet
            </button>
          )}
        </div>
      )}
      {yaziliyor && kararVerebilir && (
        <MetinFormu
          testId="karar-metni"
          etiket="Karar"
          ipucu="Karar maçın sonucunu değiştirmez ve sonradan düzeltilemez."
          dugme="Kararı kaydet"
          suruyor={suruyor}
          gonder={(metin) => yap(() => kararVer(itiraz.id, metin))}
        />
      )}
    </li>
  );
}
