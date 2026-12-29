import { BOS_LISTE_ADIMLARI, BOS_LISTE_MESAJLARI } from '../metinler';
import { YENI_ADRESI } from '../services/adres';
import type { Kullanici } from '../services/hesap';
import { turnuvaAcabilir } from '../services/izinler';
import type { Turnuva } from '../services/turnuvalar';
import { KoyuBaslik } from './KoyuBaslik';
import { Tas } from './Tas';

interface Props {
  kullanici: Kullanici;
  /** Liste gelene kadar null. */
  turnuvalar: Turnuva[] | null;
}

/** Listenin üstü. Hiç turnuva yokken büyür, logoyla karşılar ve ilk adımları gösterir. */
export function ListeKarsilamasi({ kullanici, turnuvalar }: Props) {
  const bos = turnuvalar?.length === 0;
  const suren = turnuvalar?.filter((turnuva) => turnuva.durum === 'DEVAM').length ?? 0;

  return (
    <>
      <KoyuBaslik buyuk={bos}>
        {bos && (
          <span className="buyuk-logo">
            <Tas tur="at" boyut={88} />
          </span>
        )}
        <h1>
          {bos ? 'MatOps’a hoş geldiniz' : 'Hoş geldiniz'}, {kullanici.ad}
        </h1>
        {bos ? (
          <p role="status" data-testid="durum-bos">
            {BOS_LISTE_MESAJLARI[kullanici.rol]}
          </p>
        ) : (
          turnuvalar && (
            <p>
              {turnuvalar.length} turnuva var{suren > 0 && `, ${suren} tanesi şu an oynanıyor`}.
            </p>
          )
        )}
        {turnuvaAcabilir(kullanici) && (
          <a className="dugme-parlak" href={YENI_ADRESI} data-testid="turnuva-olustur">
            Turnuva oluştur
          </a>
        )}
      </KoyuBaslik>
      {bos && (
        <ol className="adimlar" aria-label="Nasıl ilerler?">
          {BOS_LISTE_ADIMLARI[kullanici.rol].map(({ tas, baslik, aciklama }) => (
            <li key={baslik} className="kart adim">
              <Tas tur={tas} boyut={40} />
              <strong>{baslik}</strong>
              <span className="ikincil">{aciklama}</span>
            </li>
          ))}
        </ol>
      )}
    </>
  );
}
