import { oyuncuAdresi } from '../services/adres';

interface Props {
  turnuvaId: number;
  oyuncuId: number;
  ad: string;
}

/** Oyuncunun adı. Basınca bu turnuvadaki sayfası açılır. */
export function OyuncuBaglantisi({ turnuvaId, oyuncuId, ad }: Props) {
  return (
    <a className="oyuncu-baglantisi" href={oyuncuAdresi(turnuvaId, oyuncuId)} data-testid="oyuncu-sayfasi">
      {ad}
    </a>
  );
}
