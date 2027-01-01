import { LISTE_ADRESI, PROFIL_ADRESI } from '../services/adres';
import { Logo } from './Logo';

interface Props {
  ad: string;
  rol: string;
  /** Profil sayfası açıkken düğme dolu görünür. */
  profilAcik: boolean;
}

export function UstCubuk({ ad, rol, profilAcik }: Props) {
  return (
    <header className="ust-cubuk">
      <a href={LISTE_ADRESI} aria-label="MatOps, turnuva listesi">
        <Logo />
      </a>
      <span className="ust-cubuk-kisi">
        <span>
          <strong data-testid="kullanici-adi">{ad}</strong> · <span data-testid="kullanici-rolu">{rol}</span>
        </span>
        <a
          className="dugme-sade"
          href={PROFIL_ADRESI}
          aria-current={profilAcik ? 'page' : undefined}
          data-testid="profil"
        >
          Profil
        </a>
      </span>
    </header>
  );
}
