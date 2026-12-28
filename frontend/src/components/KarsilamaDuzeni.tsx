import type { ReactNode } from 'react';
import { Logo } from './Logo';
import { Tahta } from './Tahta';

/** Giriş ve kayıt ekranlarının ortak düzeni: solda tahta, sağda form. */
export function KarsilamaDuzeni({ children }: { children: ReactNode }) {
  return (
    <div className="karsilama">
      <header className="karsilama-tanitim">
        <Logo />
        <p>Satranç turnuvası yönetimi</p>
        <Tahta />
      </header>
      <main className="karsilama-icerik">{children}</main>
    </div>
  );
}
