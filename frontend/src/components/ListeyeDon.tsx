import { LISTE_ADRESI } from '../services/adres';

export function ListeyeDon() {
  return (
    <a className="geri" href={LISTE_ADRESI} data-testid="listeye-don">
      <span aria-hidden="true">←</span> Turnuvalar
    </a>
  );
}
