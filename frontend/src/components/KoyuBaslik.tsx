import type { ReactNode } from 'react';
import { Tahta } from './Tahta';

const DIZILIS = { 2: 'kale', 5: 'vezir', 11: 'at', 12: 'piyon' } as const;

/** Sayfanın koyu yeşil üst alanı: solda içerik, sağda tahta. Tahta, alan ne kadar yüksekse o kadar görünür. */
export function KoyuBaslik({ buyuk = false, children }: { buyuk?: boolean; children: ReactNode }) {
  return (
    <header className={buyuk ? 'koyu-baslik buyuk' : 'koyu-baslik'}>
      <div className="koyu-baslik-icerik">{children}</div>
      <div className="koyu-baslik-tahta">
        <Tahta taslar={DIZILIS} satirSayisi={10} boyut={44} />
      </div>
    </header>
  );
}
