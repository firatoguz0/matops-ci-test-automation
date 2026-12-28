import type { Veri } from './useVeri';
import { Durum } from './Durum';

interface Props {
  veri: Veri<unknown>;
  yukleniyor: string;
}

/** Veri gelene kadar yükleniyor, gelmezse hata görünümü. Olmayan kayıtta yeniden denemek işe yaramaz. */
export function VeriBekleme({ veri: { hata, yenile }, yukleniyor }: Props) {
  if (!hata) return <Durum tur="yukleniyor" mesaj={yukleniyor} />;
  return (
    <Durum tur="hata" mesaj={hata.message}>
      {hata.kod !== 404 && (
        <button type="button" className="dugme-ana" onClick={yenile}>
          Tekrar dene
        </button>
      )}
    </Durum>
  );
}
