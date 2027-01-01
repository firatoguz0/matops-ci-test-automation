import { LISTE_ADRESI, PROFIL_ADRESI } from '../services/adres';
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
          <a className="profil-baglantisi" href={PROFIL_ADRESI} data-testid="profil" title="Profilim">
            <strong data-testid="kullanici-adi">{ad}</strong>
          </a>{' '}
          · <span data-testid="kullanici-rolu">{rol}</span>
        </span>
        <button type="button" className="dugme-sade" data-testid="cikis" onClick={cikis}>
          Çıkış
        </button>
      </span>
    </header>
  );
}
