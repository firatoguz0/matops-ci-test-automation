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
      {deger.trim() && (
        <p role="status" data-testid={`${id}-sonucu`}>
          {sonuc}
        </p>
      )}
    </div>
  );
}
