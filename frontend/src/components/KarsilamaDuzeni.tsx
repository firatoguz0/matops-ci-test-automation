import type { ReactNode } from 'react';
import { TANITIM } from '../metinler';
import { Logo } from './Logo';
import { Tahta } from './Tahta';
import { Tas } from './Tas';

// Alt sıralar ekranın boyuna göre kesilir. Yarım taş görünmesin diye taşlar ilk iki sıradadır.
const DIZILIS = { 1: 'at', 4: 'kale', 6: 'vezir' } as const;

/** Giriş ve kayıt ekranlarının ortak düzeni: solda tahta ve tanıtım, sağda form. */
export function KarsilamaDuzeni({ children }: { children: ReactNode }) {
  return (
    <div className="karsilama">
      <header className="karsilama-tanitim">
        <Logo />
        <p>Satranç turnuvası yönetimi</p>
        <div className="karsilama-tahta">
          <Tahta taslar={DIZILIS} satirSayisi={10} />
        </div>
        <ul className="tanitim">
          {TANITIM.map(({ tas, baslik, aciklama }) => (
            <li key={baslik}>
              <Tas tur={tas} boyut={40} />
              <span>
                <strong>{baslik}</strong>
                <span>{aciklama}</span>
              </span>
            </li>
          ))}
        </ul>
      </header>
      <main className="karsilama-icerik">{children}</main>
    </div>
  );
}
