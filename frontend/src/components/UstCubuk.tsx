import { LISTE_ADRESI } from '../services/adres';
import { Logo } from './Logo';

interface Props {
  ad: string;
  rol: string;
  cikis: () => void;
}

export function UstCubuk({ ad, rol, cikis }: Props) {
  return (
    <header className="ust-cubuk">
      <a href={LISTE_ADRESI} aria-label="MatOps, turnuva listesi">
        <Logo />
      </a>
      <span className="ust-cubuk-kisi">
        <span>
          <strong data-testid="kullanici-adi">{ad}</strong> · <span data-testid="kullanici-rolu">{rol}</span>
        </span>
        <button type="button" className="dugme-sade" data-testid="cikis" onClick={cikis}>
          Çıkış
        </button>
      </span>
    </header>
  );
}
