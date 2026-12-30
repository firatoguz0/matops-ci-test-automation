import { useState } from 'react';
import { AramaKutusu } from '../components/AramaKutusu';
import { DurumFiltresi, type Filtre } from '../components/DurumFiltresi';
import { ListeKarsilamasi } from '../components/ListeKarsilamasi';
import { TurnuvaKarti } from '../components/TurnuvaKarti';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import { adEslesir } from '../services/arama';
import type { Kullanici } from '../services/hesap';
import { gorevi } from '../services/izinler';
import { turnuvalariGetir, type Turnuva } from '../services/turnuvalar';

/** Kullanıcının görevli olduğu turnuvalar önce, sonra yeniden eskiye. */
function sirala(turnuvalar: Turnuva[], kullanici: Kullanici) {
  const oncelik = (turnuva: Turnuva) => (gorevi(kullanici, turnuva) ? 0 : 1);
  return turnuvalar.toSorted((a, b) => oncelik(a) - oncelik(b) || b.id - a.id);
}

function aramaSonucu(sayi: number, filtre: Filtre) {
  if (sayi > 0) return `${sayi} turnuva bulundu.`;
  return filtre === 'TUMU' ? 'Bu adla turnuva bulunamadı.' : 'Seçtiğiniz durumda bu adla turnuva yok.';
}

export function TurnuvalarEkrani({ kullanici }: { kullanici: Kullanici }) {
  const veri = useVeri(turnuvalariGetir);
  const [filtre, setFiltre] = useState<Filtre>('TUMU');
  const [aranan, setAranan] = useState('');
  const turnuvalar = veri.hata ? null : veri.deger;
  const gorunen = sirala(turnuvalar ?? [], kullanici).filter(
    (turnuva) => (filtre === 'TUMU' || turnuva.durum === filtre) && adEslesir(turnuva.ad, aranan),
  );

  return (
    <div className="bolum" data-testid="turnuvalar">
      <ListeKarsilamasi kullanici={kullanici} turnuvalar={turnuvalar} />
      {!turnuvalar && <VeriBekleme veri={veri} yukleniyor="Turnuvalar yükleniyor…" />}
      {turnuvalar && turnuvalar.length > 0 && (
        <>
          <div className="baslik">
            <h2>Turnuvalar</h2>
            <DurumFiltresi turnuvalar={turnuvalar} secili={filtre} sec={setFiltre} />
          </div>
          <AramaKutusu
            id="turnuva-ara"
            etiket="Turnuva adıyla ara"
            deger={aranan}
            sonuc={aramaSonucu(gorunen.length, filtre)}
            degisince={setAranan}
          />
          <ul className="turnuva-listesi">
            {gorunen.map((turnuva) => (
              <li key={turnuva.id}>
                <TurnuvaKarti turnuva={turnuva} gorev={gorevi(kullanici, turnuva)} />
              </li>
            ))}
          </ul>
        </>
      )}
    </div>
  );
}
