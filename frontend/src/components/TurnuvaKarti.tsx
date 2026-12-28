import { DURUM_ADLARI, eloMetni, ESLESTIRME_ADLARI, GOREV_ADLARI, turMetni } from '../metinler';
import { turnuvaAdresi } from '../services/adres';
import type { Gorev } from '../services/izinler';
import type { Turnuva } from '../services/turnuvalar';

/** Listedeki turnuva. Kartın tamamı bağlantıdır, klavyeyle de açılır. */
export function TurnuvaKarti({ turnuva, gorev }: { turnuva: Turnuva; gorev: Gorev | null }) {
  return (
    <a className="kart turnuva-karti" href={turnuvaAdresi(turnuva.id)} data-testid="turnuva">
      <span className="turnuva-karti-ust">
        <strong>{turnuva.ad}</strong>
        <span className="etiket">{DURUM_ADLARI[turnuva.durum]}</span>
      </span>
      <span className="ikincil">
        {ESLESTIRME_ADLARI[turnuva.eslestirmeTuru]} · {turMetni(turnuva)} · {turnuva.tempo} · {eloMetni(turnuva)}
      </span>
      {gorev && <span className="turnuva-karti-gorev">{GOREV_ADLARI[gorev]}</span>}
    </a>
  );
}
