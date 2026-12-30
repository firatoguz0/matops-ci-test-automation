interface Props {
  id: string;
  etiket: string;
  deger: string;
  /** Kutunun altındaki yazı. Arama yapılmadıkça görünmez. */
  sonuc: string;
  degisince: (deger: string) => void;
}

/** Yazdıkça listeyi daraltan kutu. Altında kaç sonuç kaldığı yazar, ekran okuyucu da bunu okur. */
export function AramaKutusu({ id, etiket, deger, sonuc, degisince }: Props) {
  return (
    <div className="alan arama">
      <div className="arama-kutusu">
        <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
          <circle cx="10.5" cy="10.5" r="6.5" />
          <path d="M15.5 15.5 21 21" />
        </svg>
        <input
          type="search"
          id={id}
          data-testid={id}
          aria-label={etiket}
          placeholder={etiket}
          autoComplete="off"
          spellCheck={false}
          value={deger}
          onChange={(olay) => degisince(olay.target.value)}
        />
      </div>
      {deger.trim() && (
        <p role="status" data-testid={`${id}-sonucu`}>
          {sonuc}
        </p>
      )}
    </div>
  );
}
