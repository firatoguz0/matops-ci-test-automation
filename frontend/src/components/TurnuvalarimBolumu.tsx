import { TURNUVAM_YOK } from '../metinler';
import type { Kullanici } from '../services/hesap';
import { gorevi } from '../services/izinler';
import { turnuvalarimiGetir } from '../services/turnuvalar';
import { BolumSeridi } from './BolumSeridi';
import { TurnuvaKarti } from './TurnuvaKarti';
import { useVeri } from './useVeri';
import { VeriBekleme } from './VeriBekleme';

/** Profildeki liste: kişinin açtığı, hakem olduğu veya başvurduğu turnuvalar (FR-19.7). */
export function TurnuvalarimBolumu({ kullanici }: { kullanici: Kullanici }) {
  const veri = useVeri(turnuvalarimiGetir);
  const turnuvalar = veri.deger;

  return (
    <section className="kart bolum" aria-labelledby="turnuvalarim-baslik">
      <BolumSeridi id="turnuvalarim-baslik" baslik="Turnuvalarım" />
      {!turnuvalar && <VeriBekleme veri={veri} yukleniyor="Turnuvalarınız yükleniyor…" />}
      {turnuvalar?.length === 0 && (
        <p className="ikincil" data-testid="turnuvalarim-bos">
          {TURNUVAM_YOK[kullanici.rol]}
        </p>
      )}
      {turnuvalar && turnuvalar.length > 0 && (
        <ul className="turnuva-listesi" data-testid="turnuvalarim-listesi">
          {turnuvalar.map((turnuva) => (
            <li key={turnuva.id}>
              <TurnuvaKarti
                turnuva={turnuva}
                gorev={gorevi(kullanici, turnuva)}
                basvurdu={kullanici.rol === 'OYUNCU'}
              />
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
