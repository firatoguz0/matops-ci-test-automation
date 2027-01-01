import { DURUM_ADLARI, eloMetni, ESLESTIRME_ADLARI, GOREV_ADLARI, tarihMetni, turMetni } from '../metinler';
import { turnuvaAdresi } from '../services/adres';
import type { Gorev } from '../services/izinler';
import type { Turnuva, TurnuvaDurumu } from '../services/turnuvalar';
import { Tas, type TasTuru } from './Tas';

const DURUM_TASLARI: Record<TurnuvaDurumu, TasTuru> = { TASLAK: 'piyon', DEVAM: 'vezir', BITTI: 'kale' };

/** Listedeki turnuva. Kartın tamamı bağlantıdır, klavyeyle de açılır. */
export function TurnuvaKarti({ turnuva, gorev }: { turnuva: Turnuva; gorev: Gorev | null }) {
  return (
    <a className="kart turnuva-karti" href={turnuvaAdresi(turnuva.id)} data-testid="turnuva">
      <span className={`turnuva-karti-ust durum-${turnuva.durum}`}>
        <span className="turnuva-karti-durumu">
          <span>{DURUM_ADLARI[turnuva.durum]}</span>{' '}
          <span className="turnuva-karti-tarihi" data-testid="turnuva-tarihi">
            {tarihMetni(turnuva)}
          </span>
        </span>
        <Tas tur={DURUM_TASLARI[turnuva.durum]} boyut={36} />
      </span>
      <span className="turnuva-karti-ic">
        <strong data-testid="turnuva-adi">{turnuva.ad}</strong>
        <span className="ikincil">
          {ESLESTIRME_ADLARI[turnuva.eslestirmeTuru]} · {turMetni(turnuva)}
        </span>
        <span className="ikincil">
          {turnuva.tempo} · {eloMetni(turnuva)}
        </span>
        {gorev && <span className="turnuva-karti-gorev">{GOREV_ADLARI[gorev]}</span>}
      </span>
    </a>
  );
}
