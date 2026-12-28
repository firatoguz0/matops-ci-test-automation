import { useEffect, useRef } from 'react';

/** Sayfanın üstündedir. Aşağıdaki bir düğmeye basan kullanıcı da görsün diye ekran mesaja kayar. */
export function IslemHatasi({ mesaj }: { mesaj: string }) {
  const kutu = useRef<HTMLParagraphElement>(null);
  useEffect(() => kutu.current?.focus(), []);

  return (
    <p ref={kutu} tabIndex={-1} className="hata-kutusu" role="alert" data-testid="islem-hatasi">
      {mesaj}
    </p>
  );
}
