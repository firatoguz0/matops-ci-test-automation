interface Props {
  id: string;
  etiket: string;
  deger: string;
  degisince: (deger: string) => void;
}

/** Yazdıkça listeyi daraltan kutu. */
export function AramaKutusu({ id, etiket, deger, degisince }: Props) {
  return (
    <div className="alan arama">
      <input
        type="search"
        id={id}
        data-testid={id}
        aria-label={etiket}
        placeholder={etiket}
        autoComplete="off"
        value={deger}
        onChange={(olay) => degisince(olay.target.value)}
      />
    </div>
  );
}
