import { useEffect, useState } from 'react';
import { Durum } from '../components/Durum';
import { UstCubuk } from '../components/UstCubuk';
import { DURUM_ADLARI, ROL_ADLARI } from '../metinler';
import { cikisYap, type Kullanici } from '../services/hesap';
import { turnuvalariGetir, type Turnuva } from '../services/turnuvalar';

export function TurnuvalarEkrani({ kullanici }: { kullanici: Kullanici }) {
  const [turnuvalar, setTurnuvalar] = useState<Turnuva[] | null>(null);
  const [hata, setHata] = useState<string | null>(null);
  const [deneme, setDeneme] = useState(1);

  useEffect(() => {
    let gecerli = true;
    turnuvalariGetir().then(
      (liste) => gecerli && setTurnuvalar(liste),
      (e: unknown) => gecerli && setHata(e instanceof Error ? e.message : 'Liste açılamadı.'),
    );
    return () => {
      gecerli = false;
    };
  }, [deneme]);

  function tekrarDene() {
    setHata(null);
    setDeneme(deneme + 1);
  }

  return (
    <>
      <UstCubuk ad={kullanici.ad} rol={ROL_ADLARI[kullanici.rol]} cikis={cikisYap} />
      <main className="sayfa" data-testid="turnuvalar">
        <h1>Turnuvalar</h1>
        {hata ? (
          <Durum tur="hata" mesaj={hata}>
            <button type="button" className="dugme-ana" onClick={tekrarDene}>
              Tekrar dene
            </button>
          </Durum>
        ) : !turnuvalar ? (
          <Durum tur="yukleniyor" mesaj="Turnuvalar yükleniyor…" />
        ) : turnuvalar.length === 0 ? (
          <Durum tur="bos" mesaj="Henüz turnuva yok." />
        ) : (
          <ul className="turnuva-listesi">
            {turnuvalar.map((turnuva) => (
              <li key={turnuva.id} data-testid="turnuva">
                <span>{turnuva.ad}</span>
                <span className="etiket">{DURUM_ADLARI[turnuva.durum]}</span>
              </li>
            ))}
          </ul>
        )}
      </main>
    </>
  );
}
