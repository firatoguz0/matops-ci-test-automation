# 11: AI Test Agent

> Durum: Onaylandı (01.01.2027, prompt 08 ile). Kararlar ve yapılacak iş: [prompt 08](prompts/08-ai-test-agent.md).

## Ne işe yarar?
Diğer testler **bizim düşündüğümüz** durumları dener. Agent kuralları okur, testlerdeki eksikleri bulur, bunlar için senaryo yazıp çalışan uygulamada dener. Sonuçlara bakıp sonraki denemelerini seçer ve Türkçe rapor yazar.

**Temel kural:** Yapay zekâ önerir ve analiz eder. Geçti/kaldı kararını **kod** verir (AI-04).

## Akış
```
02, 06, test adları
        │
        ▼
 1. OKU ─▶ 2. ÜRET ─▶ 3. AYIKLA ─▶ 4. DENE ─▶ 5. KARAR VER ─▶ 6. ANALİZ ET ─▶ 7. RAPOR
  kod      yapay zekâ     kod         kod          kod          yapay zekâ       kod
                           ▲                                        │
                           └───── takip senaryoları, bir kez ───────┘
```

| Adım | Ne olur |
|---|---|
| **1. Oku** | `02`'nin uygulama bölümü, `06`'daki yetki tablosu, test adları ve `07`'deki MatOps testleri okunur |
| **2. Üret** | Yapay zekâ testlerdeki eksikleri belirler ve 15 senaryo yazar. Her senaryoda hangi eksiği kapattığı yazar. Cevabın biçimi sade bir JSON şemasıyla sabitlenir, ayrıntıyı ayıklama denetler |
| **3. Ayıkla** | Biçime uymayan, `06`'da olmayan bir yola giden veya o durumda bulunmayan bir kaydı isteyen senaryo **çalıştırılmaz**, raporda "geçersiz" yazar (AI-02.1). Yolun çevresindeki yöntem, tırnak, boşluk ve fazla `{` silinir, unutulan `/api` eklenir |
| **4. Dene** | Her senaryo için ayrı bir turnuva hazırlanır ve istek gerçekten gönderilir |
| **5. Karar ver** | Dönen kod aşağıdaki kontrollerden geçer |
| **6. Analiz et** | Yapay zekâ bütün sonuçları görür, analiz yazar ve en çok 5 takip senaryosu ister. Hata varsa temizlenmiş log satırlarına da bakar |
| **7. Rapor** | Türkçe rapor pipeline sayfasına yazılır ve indirilebilir |

### İkinci tur
Takip senaryoları 3, 4 ve 5. adımlardan aynı kurallarla geçer. İlk turdan farkı, yapay zekânın bunları **sonuçları gördükten sonra** seçmesidir. Örneğin bir yetki kuralında beklenmeyen sonuç görürse aynı kuralı başka bir kişiyle veya başka bir durumda dener.

- Tur bir kez döner. Üçüncü tur yoktur, böylece süre ve istek sayısı sınırlı kalır.
- İkinci turda bulgu çıkarsa yapay zekâdan yalnız onun yorumu istenir.
- Analiz isteği başarısız olursa ilk turun sonuçları ve kararı geçerli kalır, raporda belirtilir (AI-08.2).

## Senaryo nasıl görünür?
```json
{"ad": "BAY geçilen maça itiraz açılamaz", "durum": "BAY_VAR", "kisi": "MASA_HAKEMI",
 "yontem": "POST", "yol": "/api/maclar/{mac}/itirazlar", "govde": {"aciklama": "Eşleşme hatası"},
 "beklenen": 409, "kural": "FR-17.1", "neden": "İtiraz yalnız gerçek bir maça açılır",
 "eksik": "BAY geçilen maçta yalnız sonuç girme deneniyor, itiraz denenmiyor"}
```

**Yapay zekâ olmayan bir maçı nasıl dener?** Maç numarasını bilmez, `{mac}` yazar. Kod önce `BAY_VAR` durumundaki turnuvayı kurar, sonra `{mac}` yerine gerçek numarayı koyar.

### Hazır durumlar
| Durum | İçinde ne var |
|---|---|
| `TASLAK` | Hakemleri atanmış, 4 onaylı oyuncusu ve onay bekleyen bir başvurusu olan taslak |
| `ILK_TUR` | 1. tur sürüyor, `{mac}` sonuçsuz |
| `SONUC_GIRILDI` | 1. turun bütün sonuçları girildi |
| `IKINCI_TUR` | 2. tur sürüyor, `{mac}` bu turda, `{eskiMac}` 1. turda |
| `BAY_VAR` | 3 oyuncu, `{mac}` BAY geçilen maç |
| `ITIRAZ_ACIK` / `ITIRAZ_ILETILDI` | Sonuçlar girildi, `{itiraz}` açık / baş hakeme iletilmiş |
| `BITTI` | Turnuva bitti |

### Yer tutucular
| Nerede | Yer tutucular |
|---|---|
| Her durumda | `{turnuva}`, `{basvuru}` (onay bekleyen), `{basHakem}`, `{masaHakemi}`, `{baskaBasHakem}`, `{baskaMasaHakemi}`, `{oyuncu}`, `{yok}` (hiçbir kayda ait olmayan numara) |
| İlk tur başlayınca | `{mac}`, `{surum}` (`{mac}`'ın güncel sürümü) |
| `{mac}` sonucu girilmişse | `{eskiSurum}` (`{mac}`'ın artık geçersiz sürümü) |
| `IKINCI_TUR` | `{eskiMac}`, `{eskiMacSurum}` |
| `ITIRAZ_ACIK`, `ITIRAZ_ILETILDI` | `{itiraz}` |

Yapay zekâ numara uyduramaz: elle yazılmış numara taşıyan senaryo geçersizdir.

Kişiler `06`'daki dokuz kişidir. Organizatör ve oyuncu hesapları bir kez açılır ve ortak kullanılır, turnuva her senaryoda ayrıdır. Şifre özeti hesaplamak yavaş olduğu için denemede bütün hesapları her senaryoda yeniden açmak dakikalar aldı. Yalnız dört hakem her senaryoda yeniden açılır, çünkü bitmemiş turnuvadaki hakem başka turnuvaya atanamaz (FR-06.13).

### Agent'ın denemediği yollar
| Yol | Neden |
|---|---|
| `/api/kayit`, `/api/giris` | Şifre taşır. Yapay zekâya şifreli istek yazdırılmaz, bu yolları diğer testler dener |
| `/api/cikis` | Ortak hesabın oturumunu kapatır, sonraki senaryolar bozulur |
| `/ws` (canlı yayın) | Tek istek ve tek yanıttan oluşmaz |

## Karar nasıl verilir?
Kontroller yukarıdan aşağıya uygulanır, ilk uyan geçerlidir.

| Sıra | Kontrol | Sonuç | Aşama |
|---|---|---|---|
| 1 | Uygulama 500 veya üstü döndü (AI-04.1) | **Kesin hata** | Kalır |
| 2 | `06`'ya göre yetkisiz kişinin isteği kabul edildi (AI-04.2) | **Kesin hata** | Kalır |
| 3 | Onaylı senaryoda dönen kod beklenenden farklı (AI-04.4) | **Kesin hata** | Kalır |
| 4 | Yapay zekânın senaryosunda dönen kod beklenenden farklı (AI-04.3) | İncelenmeli | Geçer |
| 5 | Dönen kod beklenenle aynı | Geçti | Geçer |

**4. satır neden aşamayı durdurmaz?** Beklenen kodu yapay zekâ yanlış yazmış olabilir. Denemede bunu gördük: Groq'un modeli güncel turdaki maça itiraz için 409 bekledi, doğru cevap 201'di. Uygulama doğruydu, yapay zekâ yanlıştı.

## Onaylı senaryolar
İnsanın inceleyip onayladığı senaryolardır, repoda durur. **Her çalıştırmada** denenir, yapay zekânın yenileri bunlara eklenir.

- Yapay zekâ her seferinde farklı senaryo yazabilir. Onaylı liste, aşamanın her zaman aynı en az denetimi yapmasını sağlar.
- Yapay zekâya ulaşılamazsa aşama boş kalmaz (AI-07).
- İlk liste, model denemesinde çıkan ve mevcut testlerde olmayan **10 senaryodur**. Hepsi uygulamada çalıştırıldı.
- Raporda beğenilen yeni bir senaryo listeye elle eklenir. Agent listeyi kendisi değiştirmez.

## Yapay zekâ servisi
| | Model | Denemede uygun senaryo | Ücretsiz sınır |
|---|---|---|---|
| **Asıl** | `gemini-4-hydrogen` | 7/10 | Dakikada 5, günde 20 istek |
| **Yedek** | `gemini-helium` | 8/10 | Dakikada 5, günde 20 istek |

Üç model aynı kurallarla denendi, senaryolar yerel uygulamada çalıştırıldı (31.12.2026). Groq'un `gpt-oss-120b` modeline 5 senaryoluk kısa metin verildi, yalnız 1'i uygundu. Gemini modelleri arasındaki bir senaryoluk fark tek denemeyle anlamlı değildir.

- **Bir çalıştırmada 2 istek:** senaryolar, sonra analiz ve takip senaryoları. Yalnız ikinci turda bulgu çıkarsa üçüncü istek gönderilir. Günde 20 istek, model başına 6-10 çalıştırma eder.
- **Yedeğe geçiş:** asıl model yanıt vermezse, sınırı dolmuşsa veya cevabı yarım kalmışsa yedek denenir. O da olmazsa yalnız onaylı senaryolar çalışır. Hangisinin kullanıldığı ve asıl modelin neden cevap vermediği raporda yazar.
- **Düşünme payı:** düşünme de çıktı sınırına sayılır. Sınır geniş tutulur, yarım kalan cevap kullanılmaz.
- **Düşünme düzeyi ve süre:** düzey `medium`, model başına süre 240 saniye. Varsayılan `high` ile iki model de 180 saniyede bitiremedi (01.01.2027). Cevap vermeyen model aynı çalıştırmada yeniden beklenmez, bu yüzden boşa beklenen süre toplam en çok 8 dakikadır.
- Model adları ve bu ayarlar koda değil `src/test/resources/agent/ayarlar.properties` dosyasına, yapay zekâya giden metinler aynı klasördeki `senaryo-istegi.md`, `analiz-istegi.md` ve `bulgu-istegi.md` dosyalarına yazılır.
- Modelin cevapları olduğu gibi `target/agent/cevap-1.json`, `-2` ve `-3` dosyalarına kaydedilir, Git'e girmez.

Kaynak: [Google'ın dokümanı](https://aistudio.google.com/docs/structured-output), 31.12.2026'da okundu. Adres: `POST https://generativelanguage.googleapis.com/v1beta/interactions`. Anahtar adreste değil `x-goog-api-key` başlığında gönderilir.

## Güvenlik
- **Ücretsiz planda Google, gönderilen metni ürünlerini geliştirmek için kullanır.** Bu yüzden yapay zekâya yalnız dokümanlarımız, test adları ve sonuçların özeti gider. Şifre, token, anahtar ve e-posta gitmez (NFR-01.2). Loglar temizlenmeden gönderilmez: yalnız 500 alan isteğin hatası ve kendi kodumuzun satırları alınır, e-posta, şifre ve token silinir. Log dosyasının yeri `-Dmatops.log` ile verilir, verilmezse log incelenmez.
- İstek `store: false` ile gider, Google konuşmayı API'den yeniden okunabilecek biçimde saklamaz. Bu ayar yukarıdaki ürün geliştirme kullanımını kapatmaz.
- Agent yalnız `localhost`'taki uygulamaya istek atar. Başka adres verilirse hiç başlamaz (AI-03.1).
- Yapay zekânın cevabı **veridir, komut değildir**. Yalnız `06`'daki yollara gidilir, cevaptaki hiçbir metin çalıştırılmaz.
- API anahtarı GitHub Secrets'ta durur, yalnız agent adımına verilir.

## Desenler
| Desen | Yeri | Neden |
|---|---|---|
| **Adapter** | `YapayZeka` arayüzü ve `GeminiAdaptoru` | Agent, Gemini'nin istek biçimini bilmez. Servis değişirse yalnız adaptör değişir. Testlerde yerine sahte bir servis konur |
| **Strategy** | `SonucKontrolu` arayüzü ve her kontrol için bir sınıf | Yeni kontrol eklemek `if` zincirini uzatmaz, yeni bir sınıf ekler |
| **Builder** | Mevcut `HazirTurnuva` | Hazır durumlar bununla kurulur |

## Raporda ne var?
1. **Özet:** kaç senaryo geçti, kaçı kesin hata, incelenmeli veya geçersiz. Hangi model kullanıldı.
2. **Kesin hatalar:** kişi, istek, beklenen ve dönen kod, ilgili kural, olası neden.
3. **İncelenmeli olanlar**, aynı bilgilerle.
4. **Testlerde bulunan eksikler:** hangi kural hangi durumda denenmiyordu, hangi senaryo bunu denedi.
5. **Yapay zekânın analizi:** sonuçlar ne gösteriyor, takip senaryoları neden seçildi.
6. **Bütün senaryolar:** onaylı, ilk tur ve ikinci tur ayrı ayrı.

1, 2 ve 3'teki sonuçları kod yazar. Olası neden, eksikler ve analiz yapay zekânındır, raporda "yapay zekâ yorumu" diye işaretlenir. Kesin bilgi değildir.

## Sınırlar
- Agent yalnız API'yi dener, ekranı E2E testleri dener.
- Her senaryo tek istektir. Aynı anda gelen istekler veya uzun akışlar denenmez.
- Dönen **koda** bakar, yanıtın içeriğine bakmaz. Doğru kodla dönen yanlış puanı unit ve integration testleri yakalar.
- Hata bulmaması hata olmadığını kanıtlamaz.
