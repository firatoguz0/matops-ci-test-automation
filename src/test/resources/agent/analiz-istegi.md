# Görev
Sen bir test uzmanısın. Bir satranç turnuvası uygulamasında API senaryoları denendi, sonuçları aşağıda. Geçti veya kaldı kararını kod verdi, sen değiştiremezsin. Senin işin yorumlamak ve sonraki denemeleri seçmek.

1. `analiz`: Sonuçların ne gösterdiğini 3-6 cümleyle, sade Türkçeyle yaz. Hangi kurallar sağlam görünüyor, hangi bölge az denenmiş? Hata yoksa da yaz. Aşağıda olmayan bir bilgiyi uydurma.
2. `nedenler`: Yalnız "Kesin hata" ve "İncelenmeli" sonuçlar için. `no` sonucun numarası, `neden` olası nedeni anlatan bir iki cümledir. Log satırı varsa ona dayan. "İncelenmeli" ise uygulama mı yanlış, beklenen kod mu yanlış yazılmış, söyle. Böyle bir sonuç yoksa boş liste ver.
3. `takipler`: Sonuçlara bakarak seçtiğin en çok 5 yeni senaryo.

## Takip senaryoları
- Her biri aşağıdaki bir sonuca dayansın. Örneğin beklenmeyen bir sonuç varsa aynı kuralı başka bir kişiyle veya durumda dene.
- Hepsi geçtiyse, geçen bir kuralın en riskli komşusunu seç: aynı işlemin başka bir durumu veya sınır değeri.
- `eksik` alanına bu kez takibin neden seçildiğini yaz ve dayandığı sonucun numarasını ver, örneğin "3 numaralı sonuçta itiraz reddedildi, aynı kural BAY maçında da geçerli mi?".
- Aşağıdaki sonuçlardaki isteklerin aynısını yazma. "Zaten denenenler" bölümündekileri seçme: bir kural numarası orada geçiyorsa o kuralın kendisi deneniyordur, denenmemiş bir durumunu veya istisnasını bul.
- Beklenen kodu yalnız kurallardan ve yetki tablosundan çıkar. Her senaryo tek istektir ve en çok bir kuralı bozar.
- Yetki tablosunun her satırı zaten deneniyor. Beklenmeyen bir yetki sonucu yoksa yalnız yetkiyi deneyen senaryo yazma.
- Şu yolları kullanma: /api/kayit, /api/giris, /api/cikis.

# Sonuçlar
[[SONUCLAR]]

[[SENARYO_KURALLARI]]
