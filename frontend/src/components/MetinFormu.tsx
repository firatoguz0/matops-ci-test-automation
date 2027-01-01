import { useId, useState, type FormEvent } from 'react';

/** Sunucunun itiraz ve karar metni sınırı (StoreAppealRequest, DecisionRequest). */
const EN_COK_HARF = 1000;

interface Props {
  testId: string;
  etiket: string;
  ipucu: string;
  dugme: string;
  suruyor: boolean;
  gonder: (metin: string) => void;
}

/** Tek yazı kutulu form. Gönderme hata verirse kapanmaz, yazılan metin kaybolmaz. */
export function MetinFormu({ testId, etiket, ipucu, dugme, suruyor, gonder }: Props) {
  const id = useId();
  const [metin, setMetin] = useState('');

  function gonderilince(olay: FormEvent) {
    olay.preventDefault();
    gonder(metin.trim());
  }

  return (
    <form className="alan" onSubmit={gonderilince}>
      <label htmlFor={id}>{etiket}</label>
      <textarea
        id={id}
        data-testid={testId}
        rows={2}
        maxLength={EN_COK_HARF}
        value={metin}
        onChange={(olay) => setMetin(olay.target.value)}
        aria-describedby={`${id}-ipucu`}
      />
      <p id={`${id}-ipucu`} className="ikincil">
        {ipucu}
      </p>
      <button
        type="submit"
        className="dugme-ana dugme-tek"
        data-testid={`${testId}-kaydet`}
        disabled={suruyor || metin.trim() === ''}
      >
        {dugme}
      </button>
    </form>
  );
}
