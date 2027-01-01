interface Props {
  id: string;
  baslik: string;
  /** Sağdaki kısa durum, örneğin "Baş hakem eksik". */
  durum?: string | null;
  testId?: string;
}

/** Kartın koyu başlık şeridi. */
export function BolumSeridi({ id, baslik, durum, testId }: Props) {
  return (
    <div className="serit">
      <h2 id={id} tabIndex={-1} data-testid={testId}>
        {baslik}
      </h2>
      {durum && (
        <span className="etiket-parlak" role="status">
          {durum}
        </span>
      )}
    </div>
  );
}
