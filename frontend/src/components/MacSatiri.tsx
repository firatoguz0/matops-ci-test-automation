import { useEffect, useRef, useState } from 'react';
import { SONUC_METINLERI } from '../metinler';
import { itirazAc } from '../services/itirazlar';
import { sonucGir, sonucuDuzelt, sonucuGeriAl, type GirilenSonuc, type Mac } from '../services/maclar';
import { MetinFormu } from './MetinFormu';
import { Tas } from './Tas';
import type { Islem } from './useIslem';

interface Props {
  mac: Mac;
  beyaz: string;
  /** BAY geçen oyuncuda null olur. */
  siyah: string | null;
  /** Sayfaya bakan oyuncunun maçı. */
  kendiMaci: boolean;
  /** Maçın karar bekleyen itirazı var. */
  itirazBekliyor: boolean;
  /** Masa hakemi güncel turda hem sonuç girer hem itiraz açar. */
  sonucGirebilir: boolean;
  /** Oyunculardan biri turnuvadan çekildi. */
  cekilenVar: boolean;
  /** Baş hakem her turdaki girilmiş sonucu değiştirebilir. */
  sonucDuzeltebilir: boolean;
  islem: Islem;
}

export function MacSatiri(props: Props) {
  const { mac, beyaz, siyah, kendiMaci, itirazBekliyor, sonucGirebilir, islem } = props;
  const { calistir, suruyor } = islem;
  const [itirazYaziliyor, setItirazYaziliyor] = useState(false);
  const [aciliyor, setAciliyor] = useState(false);
  const satir = useRef<HTMLLIElement>(null);
  const islendi = useRef(false);
  const oynanmadi = mac.sonuc === 'OYNANMADI';
  // BAY puanı kuraldan gelir, düzeltilmez.
  const duzeltilebilir = props.sonucDuzeltebilir && !oynanmadi && siyah !== null;
  const seceneklerAcik = aciliyor && (duzeltilebilir || (oynanmadi && sonucGirebilir));

  // Basılan düğme sonuç değişince kaybolur. Klavye kullanan aynı maçta kalsın diye odak satıra geçer.
  useEffect(() => {
    if (islendi.current && document.activeElement === document.body) satir.current?.focus();
    islendi.current = false;
    // Sonucu başka bir hakem girip geri alırsa seçenekler kendiliğinden yeniden açılmaz.
    setAciliyor(false);
  }, [mac.surum]);

  function yap(is: () => Promise<Mac>) {
    islendi.current = true;
    setAciliyor(false);
    void calistir(is);
  }

  function itirazEt(aciklama: string) {
    void calistir(async () => {
      await itirazAc(mac.id, aciklama);
      setItirazYaziliyor(false);
      satir.current?.focus();
    });
  }

  const secenekler: { sonuc: GirilenSonuc; anlami: string }[] = [
    { sonuc: 'BEYAZ', anlami: `${beyaz} kazandı` },
    { sonuc: 'BERABERE', anlami: 'berabere' },
    { sonuc: 'SIYAH', anlami: `${siyah} kazandı` },
  ];

  return (
    <li
      ref={satir}
      tabIndex={-1}
      className={kendiMaci ? 'mac kendi-maci' : 'mac'}
      data-testid="mac"
      aria-label={siyah === null ? 'BAY' : `Masa ${mac.masaNo}`}
    >
      {/* BAY geçen oyuncu masaya oturmaz. */}
      {(siyah !== null || kendiMaci) && (
        <span className="mac-masa">
          {siyah !== null && <span data-testid="masa-no">Masa {mac.masaNo}</span>}
          {kendiMaci && <span className="siz">Sizin maçınız</span>}
          {itirazBekliyor && <span className="etiket-bekliyor">İtiraz var</span>}
          {sonucGirebilir && siyah !== null && (
            <button
              type="button"
              className="dugme-baglanti"
              data-testid="itiraz-et"
              aria-expanded={itirazYaziliyor}
              disabled={suruyor}
              onClick={() => setItirazYaziliyor(!itirazYaziliyor)}
            >
              {itirazYaziliyor ? 'Vazgeç' : 'İtiraz aç'}
            </button>
          )}
        </span>
      )}
      <span className="mac-beyaz">
        <Tas tur="piyon" boyut={24} />
        <span className="gizli-yazi">Beyaz: </span>
        <span>{beyaz}</span>
      </span>
      <span className="mac-orta">
        {siyah === null && <strong>BAY</strong>}
        <span className={oynanmadi ? 'ikincil' : 'mac-sonucu'} data-testid="mac-sonucu">
          {SONUC_METINLERI[mac.sonuc]}
        </span>
        {sonucGirebilir && oynanmadi && (
          <button
            type="button"
            className="dugme-ana dugme-kucuk"
            data-testid="sonuc-gir"
            aria-expanded={seceneklerAcik}
            disabled={suruyor}
            onClick={() => setAciliyor(!aciliyor)}
          >
            {seceneklerAcik ? 'Vazgeç' : 'Sonuç gir'}
          </button>
        )}
        {sonucGirebilir && !oynanmadi && siyah !== null && !props.cekilenVar && (
          <button
            type="button"
            className="dugme-baglanti"
            data-testid="geri-al"
            disabled={suruyor}
            onClick={() => yap(() => sonucuGeriAl(mac))}
          >
            Geri al
          </button>
        )}
        {duzeltilebilir && (
          <button
            type="button"
            className="dugme-baglanti"
            data-testid="sonuc-duzelt"
            aria-expanded={seceneklerAcik}
            disabled={suruyor}
            onClick={() => setAciliyor(!aciliyor)}
          >
            {seceneklerAcik ? 'Vazgeç' : 'Düzelt'}
          </button>
        )}
      </span>
      <span className="mac-siyah">
        {siyah !== null && <span className="gizli-yazi">Siyah: </span>}
        <span>{siyah ?? 'Rakip yok'}</span>
        {siyah !== null && <Tas tur="piyon" boyut={24} />}
      </span>
      {seceneklerAcik && (
        <div className="mac-secenekleri" data-testid="sonuc-secenekleri">
          {secenekler.map(({ sonuc, anlami }) => (
            <button
              key={sonuc}
              type="button"
              className="dugme-ikincil"
              aria-label={`${SONUC_METINLERI[sonuc]}, ${anlami}`}
              // Düzeltirken şu anki sonuç seçilemez.
              disabled={suruyor || sonuc === mac.sonuc}
              onClick={() => yap(() => (duzeltilebilir ? sonucuDuzelt(mac, sonuc) : sonucGir(mac, sonuc)))}
            >
              {SONUC_METINLERI[sonuc]}
            </button>
          ))}
        </div>
      )}
      {itirazYaziliyor && sonucGirebilir && (
        <div className="mac-itirazi">
          <MetinFormu
            testId="itiraz-metni"
            etiket="İtirazın nedeni"
            ipucu="Kaydedince aşağıdaki İtirazlar bölümüne eklenir. Orada karar verir veya baş hakeme iletirsiniz."
            dugme="İtirazı kaydet"
            suruyor={suruyor}
            gonder={itirazEt}
          />
        </div>
      )}
    </li>
  );
}
