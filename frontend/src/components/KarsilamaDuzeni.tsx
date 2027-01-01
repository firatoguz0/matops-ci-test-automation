import type { ReactNode } from 'react';
import { TANITIM } from '../metinler';
import { Logo } from './Logo';
import { Tahta } from './Tahta';
import { Tas } from './Tas';

/** Giriş ve kayıt ekranlarının ortak düzeni: solda tahta, sağda form. */
export function KarsilamaDuzeni({ children }: { children: ReactNode }) {
  return (
    <div className="karsilama">
      <header className="karsilama-tanitim">
        <Logo />
        <p>Satranç turnuvası yönetimi</p>
        <Tahta />
        <ul className="tanitim">
          {TANITIM.map(({ tas, yazi }) => (
            <li key={yazi}>
              <Tas tur={tas} boyut={32} />
              {yazi}
            </li>
          ))}
        </ul>
      </header>
      <main className="karsilama-icerik">{children}</main>
    </div>
  );
}
