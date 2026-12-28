import { guncelOturum, oturumuSil } from './oturum';

/** Sunucunun hata yanıtı. Alanlar yalnız 422'de doludur: hatalı alanın adı ve sunucunun açıklaması. */
export class ApiHatasi extends Error {
  readonly kod: number;
  readonly alanlar: Record<string, string>;

  constructor(kod: number, mesaj: string, alanlar: Record<string, string> = {}) {
    super(mesaj);
    this.kod = kod;
    this.alanlar = alanlar;
  }
}

interface HataGovdesi {
  message?: string;
  errors?: Record<string, string>;
}

interface Secenekler {
  govde?: object;
  token?: string;
  /** Sayfa hemen kapansa veya yenilense de istek tamamlanır. */
  kapanincaSurer?: boolean;
}

/** Bütün API istekleri buradan geçer. */
export async function istek<T>(yontem: string, yol: string, { govde, token, kapanincaSurer }: Secenekler = {}): Promise<T> {
  const basliklar = new Headers();
  if (govde) basliklar.set('Content-Type', 'application/json');
  if (token) basliklar.set('Authorization', `Bearer ${token}`);

  let yanit: Response;
  try {
    yanit = await fetch(`/api${yol}`, {
      method: yontem,
      headers: basliklar,
      body: govde && JSON.stringify(govde),
      keepalive: kapanincaSurer,
    });
  } catch {
    throw new ApiHatasi(0, 'Sunucuya ulaşılamadı. Bağlantınızı kontrol edip yeniden deneyin.');
  }

  if (yanit.ok) return (yanit.status === 204 ? undefined : await yanit.json()) as T;

  // Oturum geçersizse giriş ekranı açılır (FR-02.4). Bu arada yeni oturum açıldıysa ona dokunulmaz.
  if (yanit.status === 401 && token && token === guncelOturum()?.token) oturumuSil();

  const hata = (await yanit.json().catch(() => ({}))) as HataGovdesi;
  throw new ApiHatasi(yanit.status, hata.message ?? 'Sunucu yanıt veremedi. Biraz sonra yeniden deneyin.', hata.errors);
}

/** Giriş yapmış kullanıcının istekleri. */
export function oturumluIstek<T>(yontem: string, yol: string, govde?: object): Promise<T> {
  return istek<T>(yontem, yol, { govde, token: guncelOturum()?.token });
}
