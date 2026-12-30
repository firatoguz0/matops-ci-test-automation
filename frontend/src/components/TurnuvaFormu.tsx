import { useState } from 'react';
import { ESLESTIRME_ADLARI, TUR_ONERISI, TURNUVA_HATALARI } from '../metinler';
import { ApiHatasi } from '../services/api';
import { bugun } from '../services/tarih';
import type { EslestirmeTuru, TurnuvaAyarlari } from '../services/turnuvalar';
import { Alan } from './Alan';
import { useGonderim } from './useGonderim';

const YONTEMLER: EslestirmeTuru[] = ['HOLLANDA', 'DONER'];

interface Props {
  baslik: string;
  kaydetYazisi: string;
  vazgecAdresi: string;
  /** Düzenlemede kutuların ilk değerleri. */
  ilk?: TurnuvaAyarlari;
  kaydet: (ayarlar: TurnuvaAyarlari) => Promise<void>;
}

const tamSayi = (yazi: string) => /^\d{1,9}$/.test(yazi.trim());

/** Turnuva oluşturma ve düzenlemenin ortak formu. */
export function TurnuvaFormu({ baslik, kaydetYazisi, vazgecAdresi, ilk, kaydet }: Props) {
  const [ad, setAd] = useState(ilk?.ad ?? '');
  const [tarih, setTarih] = useState(ilk?.baslangicTarihi ?? bugun());
  const [tempo, setTempo] = useState(ilk?.tempo ?? '');
  const [yontem, setYontem] = useState<EslestirmeTuru>(ilk?.eslestirmeTuru ?? 'HOLLANDA');
  const [turSayisi, setTurSayisi] = useState(ilk?.turSayisi?.toString() ?? '');
  const [minElo, setMinElo] = useState(ilk?.minElo?.toString() ?? '');
  const [maxElo, setMaxElo] = useState(ilk?.maxElo?.toString() ?? '');
  const hollanda = yontem === 'HOLLANDA';

  // Sayı olmayan değer gönderilemez, eksik tur sayısında ve ters Elo aralığında da sunucu alanın adını vermez.
  // Bunlar burada bulunur. Boş ad ve tempo da eklenir, yoksa kullanıcı hataları iki seferde görürdü.
  function eksikler() {
    const hatalar: Record<string, string> = {};
    if (!ad.trim()) hatalar.ad = '';
    // Günü geçmiş taslağın diğer ayarları, tarihi değişmeden kaydedilebilir (FR-04.10).
    if (!tarih || (tarih < bugun() && tarih !== ilk?.baslangicTarihi)) hatalar.baslangicTarihi = '';
    if (!tempo.trim()) hatalar.tempo = '';
    if (hollanda && !tamSayi(turSayisi)) hatalar.turSayisi = '';
    if (minElo.trim() && !tamSayi(minElo)) hatalar.minElo = '';
    if (maxElo.trim() && !tamSayi(maxElo)) hatalar.maxElo = '';
    if (tamSayi(minElo) && tamSayi(maxElo) && Number(minElo) > Number(maxElo)) hatalar.maxElo = '';
    return hatalar;
  }

  const { form, gonder, gonderiliyor, hata, alanHatasi } = useGonderim(async () => {
    const hatalar = eksikler();
    if (Object.keys(hatalar).length > 0) throw new ApiHatasi(422, 'Alanları kontrol edin.', hatalar);
    await kaydet({
      ad,
      tempo,
      eslestirmeTuru: yontem,
      turSayisi: hollanda ? Number(turSayisi) : null,
      minElo: minElo.trim() ? Number(minElo) : null,
      maxElo: maxElo.trim() ? Number(maxElo) : null,
      baslangicTarihi: tarih,
    });
  });

  return (
    <form ref={form} className="form kart turnuva-formu" data-testid="turnuva-formu" onSubmit={gonder} noValidate>
      <h1>{baslik}</h1>
      {hata && (
        <p className="hata-kutusu" role="alert" data-testid="turnuva-hatasi">
          {hata.message}
        </p>
      )}
      <Alan
        id="turnuva-ad"
        etiket="Turnuvanın adı"
        autoComplete="off"
        deger={ad}
        degisince={setAd}
        hataId="turnuva-hatasi-ad"
        hata={alanHatasi('ad', TURNUVA_HATALARI)}
      />
      <Alan
        id="turnuva-tarih"
        etiket="Başlangıç tarihi"
        type="date"
        min={bugun()}
        deger={tarih}
        degisince={setTarih}
        hataId="turnuva-hatasi-baslangicTarihi"
        hata={alanHatasi('baslangicTarihi', TURNUVA_HATALARI)}
        ipucu="İlk tur bu günden önce başlatılamaz. Oyuncular o güne kadar başvurabilir."
      />
      <Alan
        id="turnuva-tempo"
        etiket="Tempo (dakika + hamle başına saniye)"
        placeholder="15+10"
        autoComplete="off"
        deger={tempo}
        degisince={setTempo}
        hataId="turnuva-hatasi-tempo"
        hata={alanHatasi('tempo', TURNUVA_HATALARI)}
      />
      <fieldset className="roller roller-iki">
        <legend>Eşleştirme yöntemi</legend>
        {YONTEMLER.map((secenek) => (
          <label key={secenek} data-testid={`turnuva-yontem-${secenek}`}>
            <input type="radio" name="yontem" checked={yontem === secenek} onChange={() => setYontem(secenek)} />
            {ESLESTIRME_ADLARI[secenek]}
          </label>
        ))}
      </fieldset>
      {hollanda ? (
        <Alan
          id="turnuva-tur-sayisi"
          etiket="Tur sayısı"
          inputMode="numeric"
          autoComplete="off"
          deger={turSayisi}
          degisince={setTurSayisi}
          hataId="turnuva-hatasi-turSayisi"
          hata={alanHatasi('turSayisi', TURNUVA_HATALARI)}
          ipucu={TUR_ONERISI}
        />
      ) : (
        <p className="ikincil">Herkes herkesle oynar. Tur sayısı, ilk tur başlarken oyuncu sayısından hesaplanır.</p>
      )}
      <div className="yan-yana">
        <Alan
          id="turnuva-min-elo"
          etiket="En düşük Elo (isteğe bağlı)"
          inputMode="numeric"
          autoComplete="off"
          deger={minElo}
          degisince={setMinElo}
          hataId="turnuva-hatasi-minElo"
          hata={alanHatasi('minElo', TURNUVA_HATALARI)}
        />
        <Alan
          id="turnuva-max-elo"
          etiket="En yüksek Elo (isteğe bağlı)"
          inputMode="numeric"
          autoComplete="off"
          deger={maxElo}
          degisince={setMaxElo}
          hataId="turnuva-hatasi-maxElo"
          hata={alanHatasi('maxElo', TURNUVA_HATALARI)}
        />
      </div>
      <div className="dugmeler">
        <button type="submit" className="dugme-ana" data-testid="turnuva-kaydet" disabled={gonderiliyor}>
          {gonderiliyor ? 'Kaydediliyor…' : kaydetYazisi}
        </button>
        <a className="dugme-ikincil" href={vazgecAdresi}>
          Vazgeç
        </a>
      </div>
    </form>
  );
}
