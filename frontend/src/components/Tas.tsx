const CIZIMLER = {
  piyon:
    'M20 7.3a5.2 5.2 0 1 0 0 10.4 5.2 5.2 0 0 0 0-10.4zM15 17.6h10v2.3H15zM17.4 20.6h5.2c.5 3.4 1.8 5.9 3.8 8H13.6c2-2.1 3.3-4.6 3.8-8z',
  kale: 'M11.5 7H16v3.2h2.4V7h3.2v3.2H24V7h4.5v7.2L25.6 17l1 11.6H13.4l1-11.6-2.9-2.8z',
  at: 'M13.4 28.6c0-5 4.6-7.3 5.4-11.4-1.9 1.5-3.7 1.4-5.3 3.2-.8.9-2.2.8-3-.1l-.9-1.1c-.6-.8-.5-1.8 0-2.6l3.7-5.8.3-5.3 3.7 2.9c7.7.2 11.7 7 10.2 20.2zM16.3 11.3a1.2 1.2 0 1 0 0 2.4 1.2 1.2 0 0 0 0-2.4z',
  vezir:
    'M8.6 8.1a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8zM16 4.7a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8zM24 4.7a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8zM31.4 8.1a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8zM9 12l3.6 9.6h14.8L31 12l-5.4 5.4L23.8 9 20 16.4 16.2 9l-1.8 8.4zM13.2 22.7h13.6l-.8 5.9H14z',
  sah: 'M18.7 2.6h2.6v2.6h2.6v2.5h-2.6v3.2h-2.6V7.7h-2.6V5.2h2.6zM20 13.4c2.7-3 9.6-2.7 9.6 2.1 0 2.5-1.9 4.4-3.3 6.4H13.7c-1.4-2-3.3-3.9-3.3-6.4 0-4.8 6.9-5.1 9.6-2.1zM13.6 23h12.8l-.5 5.6H14.1z',
} as const;

const TABAN = 'M9 36.5h22v-3.8H9zM12 31.8h16l-1.2-2.6H13.2z';

export type TasTuru = keyof typeof CIZIMLER;

interface Props {
  tur: TasTuru;
  boyut: number;
  /** Beyaz veya siyah taş. Verilmezse taş yazı rengini alır. */
  renk?: 'beyaz' | 'siyah';
}

/** Satranç taşı. Yalnız görseldir: yanında her zaman yazı bulunur. */
export function Tas({ tur, boyut, renk }: Props) {
  return (
    <svg
      className={renk ? `tas tas-${renk}` : 'tas'}
      width={boyut}
      height={boyut}
      viewBox="0 0 40 40"
      fill="currentColor"
      aria-hidden="true"
    >
      <path d={TABAN} />
      <path fillRule="evenodd" d={CIZIMLER[tur]} />
    </svg>
  );
}
