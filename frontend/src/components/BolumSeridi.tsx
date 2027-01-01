interface Props {
  id: string;
  baslik: string;
  /** Sağdaki kısa durum, örneğin "Baş hakem eksik". */
  durum?: string | null;
}

/** Kartın koyu başlık şeridi. */
export function BolumSeridi({ id, baslik, durum }: Props) {
  return (
    <div className="serit">
      <h2 id={id}>{baslik}</h2>
      {durum && (
        <span className="etiket-parlak" role="status">
          {durum}
        </span>
      )}
    </div>
  );
}
