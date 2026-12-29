import { useState } from 'react';
import { DurumFiltresi, type Filtre } from '../components/DurumFiltresi';
import { ListeKarsilamasi } from '../components/ListeKarsilamasi';
import { TurnuvaKarti } from '../components/TurnuvaKarti';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import type { Kullanici } from '../services/hesap';
import { gorevi } from '../services/izinler';
import { turnuvalariGetir, type Turnuva } from '../services/turnuvalar';

/** Kullanıcının görevli olduğu turnuvalar önce, sonra yeniden eskiye. */
function sirala(turnuvalar: Turnuva[], kullanici: Kullanici) {
  const oncelik = (turnuva: Turnuva) => (gorevi(kullanici, turnuva) ? 0 : 1);
  return turnuvalar.toSorted((a, b) => oncelik(a) - oncelik(b) || b.id - a.id);
}

export function TurnuvalarEkrani({ kullanici }: { kullanici: Kullanici }) {
  const veri = useVeri(turnuvalariGetir);
  const [filtre, setFiltre] = useState<Filtre>('TUMU');
  const turnuvalar = veri.hata ? null : veri.deger;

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
          <ul className="turnuva-listesi">
            {sirala(turnuvalar, kullanici)
              .filter((turnuva) => filtre === 'TUMU' || turnuva.durum === filtre)
              .map((turnuva) => (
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
