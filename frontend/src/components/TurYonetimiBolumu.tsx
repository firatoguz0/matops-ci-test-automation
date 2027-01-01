import { useState } from 'react';
import { turBaslat, turnuvayiBitir, type TurDurumu } from '../services/maclar';
import { bugun, uzunTarih } from '../services/tarih';
import type { Turnuva } from '../services/turnuvalar';
import { BolumSeridi } from './BolumSeridi';
import type { Islem } from './useIslem';

interface Props {
  turnuva: Turnuva;
  /** Taslakta henüz tur yoktur. */
  tur: TurDurumu | null;
  /** Karar bekleyen itiraz varken turnuva bitmez (FR-16.2). */
  bekleyenItiraz: number;
  islem: Islem;
}

/** Baş hakemin işleri: tur başlatma ve turnuvayı bitirme. */
export function TurYonetimiBolumu({ turnuva, tur, bekleyenItiraz, islem }: Props) {
  return (
    <section className="kart bolum" aria-labelledby="tur-yonetimi-baslik">
      <BolumSeridi id="tur-yonetimi-baslik" baslik="Tur yönetimi" />
      {tur ? (
        <SurenTurnuva turnuva={turnuva} tur={tur} bekleyenItiraz={bekleyenItiraz} islem={islem} />
      ) : (
        <IlkTur turnuva={turnuva} islem={islem} />
      )}
    </section>
  );
}

function IlkTur({ turnuva, islem: { calistir, suruyor } }: Pick<Props, 'turnuva' | 'islem'>) {
  const masaHakemiVar = turnuva.masaHakemiIdleri.length > 0;
  const { baslangicTarihi } = turnuva;
  const gunuGelmedi = baslangicTarihi !== null && baslangicTarihi > bugun();
  return (
    <>
      {gunuGelmedi && (
        <p data-testid="baslama-gunu">
          Bu turnuva <strong>{uzunTarih(baslangicTarihi)}</strong> günü başlatılabilir.
        </p>
      )}
      <p>
        {masaHakemiVar
          ? 'Tur başlayınca başvuru ve hakem ataması kapanır.'
          : 'İlk tur için en az bir masa hakemi gerekir. Organizatör atayınca turu başlatabilirsiniz.'}
      </p>
      <button
        type="button"
        className="dugme-ana dugme-tek"
        data-testid="tur-baslat"
        disabled={suruyor || !masaHakemiVar || gunuGelmedi}
        onClick={() => calistir(() => turBaslat(turnuva.id, 1))}
      >
        1. turu başlat
      </button>
    </>
  );
}

function SurenTurnuva({ turnuva, tur, bekleyenItiraz, islem }: Props & { tur: TurDurumu }) {
  const { calistir, suruyor } = islem;
  const [bitiriliyor, setBitiriliyor] = useState(false);
  const { turNo, turSayisi } = tur;
  const bekleyen = tur.maclar.filter((mac) => mac.sonuc === 'OYNANMADI').length;
  // Çekilmelerden sonra tek oyuncu kaldıysa yeni tur açılamaz (FR-21.6).
  const oyuncuKalmadi = tur.puanDurumu.filter((satir) => !satir.cekildi).length < 2;
  const sonTur = oyuncuKalmadi || (turSayisi !== null && turNo >= turSayisi);
  const kapali = suruyor || bekleyen > 0;
  const bitirmeKapali = kapali || bekleyenItiraz > 0;

  return (
    <>
      <p role="status" data-testid="tur-durumu">
        {bekleyen > 0
          ? `${bekleyen} maçın sonucu bekleniyor. Hepsi girilince ${sonTur ? 'turnuvayı bitirebilirsiniz' : 'sıradaki turu başlatabilirsiniz'}.`
          : sonTur
            ? `${oyuncuKalmadi ? 'Yeni tur için en az iki oyuncu gerekir, diğerleri çekildi.' : 'Bütün turlar oynandı.'}${bekleyenItiraz > 0 ? '' : ' Turnuvayı bitirebilirsiniz.'}`
            : `${turNo}. turun bütün sonuçları girildi.`}
        {bekleyenItiraz > 0 && ` ${bekleyenItiraz} itiraz karar bekliyor. Karar verilmeden turnuva bitirilemez.`}
      </p>
      {bekleyen > 0 && (
        <p className="ikincil">Gelmeyen oyuncuyu, puan durumunda adına basıp turnuvadan çekebilirsiniz.</p>
      )}
      <div className="dugmeler">
        {!sonTur && (
          <button
            type="button"
            className="dugme-ana"
            data-testid="tur-baslat"
            disabled={kapali}
            onClick={() => {
              setBitiriliyor(false);
              void calistir(() => turBaslat(turnuva.id, turNo + 1));
            }}
          >
            {turNo + 1}. turu başlat
          </button>
        )}
        {/* Tek düğmedir, yalnız yazısı değişir. Böylece klavye odağı kaybolmaz ve güvenli seçenekte durur. */}
        <button
          type="button"
          className="dugme-ikincil"
          data-testid={bitiriliyor ? 'bitirmekten-vazgec' : 'turnuvayi-bitir'}
          aria-expanded={bitiriliyor}
          disabled={bitirmeKapali}
          onClick={() => setBitiriliyor(!bitiriliyor)}
        >
          {bitiriliyor ? 'Vazgeç' : 'Turnuvayı bitir'}
        </button>
      </div>
      {bitiriliyor && (
        <div className="bilgi-kutusu bolum" role="alert">
          <p data-testid="bitirme-uyarisi">
            Oynanan tur: {turNo}
            {turSayisi !== null && ` / ${turSayisi}`}. Bitince yeni tur açılamaz ve sonuçlar değiştirilemez. Bu işlem geri
            alınamaz.
          </p>
          <button
            type="button"
            className="dugme-ana dugme-tek"
            data-testid="bitirmeyi-onayla"
            disabled={bitirmeKapali}
            onClick={() => calistir(() => turnuvayiBitir(turnuva.id))}
          >
            Evet, turnuvayı bitir
          </button>
        </div>
      )}
    </>
  );
}
