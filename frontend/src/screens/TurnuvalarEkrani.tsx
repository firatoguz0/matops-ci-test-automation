import { Durum } from '../components/Durum';
import { TurnuvaKarti } from '../components/TurnuvaKarti';
import { useVeri } from '../components/useVeri';
import { VeriBekleme } from '../components/VeriBekleme';
import { BOS_LISTE_MESAJLARI } from '../metinler';
import { YENI_ADRESI } from '../services/adres';
import type { Kullanici } from '../services/hesap';
import { gorevi, turnuvaAcabilir } from '../services/izinler';
import { turnuvalariGetir, type Turnuva } from '../services/turnuvalar';

/** Kullanıcının görevli olduğu turnuvalar önce, sonra yeniden eskiye. */
function sirala(turnuvalar: Turnuva[], kullanici: Kullanici) {
  const oncelik = (turnuva: Turnuva) => (gorevi(kullanici, turnuva) ? 0 : 1);
  return turnuvalar.toSorted((a, b) => oncelik(a) - oncelik(b) || b.id - a.id);
}

export function TurnuvalarEkrani({ kullanici }: { kullanici: Kullanici }) {
  const veri = useVeri(turnuvalariGetir);

  return (
    <div className="bolum" data-testid="turnuvalar">
      <div className="baslik">
        <h1>Turnuvalar</h1>
        {turnuvaAcabilir(kullanici) && (
          <a className="dugme-ana" href={YENI_ADRESI} data-testid="turnuva-olustur">
            Turnuva oluştur
          </a>
        )}
      </div>
      {!veri.deger || veri.hata ? (
        <VeriBekleme veri={veri} yukleniyor="Turnuvalar yükleniyor…" />
      ) : veri.deger.length === 0 ? (
        <Durum tur="bos" mesaj={BOS_LISTE_MESAJLARI[kullanici.rol]} />
      ) : (
        <ul className="turnuva-listesi">
          {sirala(veri.deger, kullanici).map((turnuva) => (
            <li key={turnuva.id}>
              <TurnuvaKarti turnuva={turnuva} gorev={gorevi(kullanici, turnuva)} />
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
