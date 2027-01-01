# 02: Gereksinimler

> Durum: **TASLAK**, onay bekliyor.

**Öncelik:** P1 zorunlu, P2 önemli, P3 zaman kalırsa.
**API / Arayüz:** *Mevcut* kodu var, *Yeni* yazılacak, *–* gerekmiyor.
**Seviye:** U unit, I integration, E e2e. Koşulun en az hangi seviyede test edileceğini gösterir.

Kabul koşulları `FR-11.2` biçiminde numaralıdır. Testler bu numarayı taşır, AI Agent da bu dosyayı okur.

## Bölüm A: Pipeline ve test altyapısı
Projenin ana bölümü.

### Pipeline
| ID | Gereksinim | Öncelik | Durum |
|---|---|---|---|
| CI-01 | Her push ve pull request pipeline'ı otomatik başlatır | P1 | Mevcut |
| CI-02 | Unit testler ayrı ve ilk test aşamasıdır | P1 | Yeni |
| CI-03 | Integration testler yalnız unit geçerse başlar ve gerçek MySQL kullanır | P1 | Yeni |
| CI-04 | E2E testler yalnız integration geçerse başlar, çalışan uygulamayı tarayıcıda dener | P1 | Yeni |
| CI-05 | AI Agent testi yalnız E2E geçerse başlar | P1 | Yeni |
| CI-06 | Deploy yalnız `main` dalında ve bütün aşamalar geçerse çalışır | P1 | Yeni |
| CI-07 | Deploy sonrası sitenin çalıştığı ve yayındaki sürümün son commit olduğu doğrulanır | P1 | Yeni |
| CI-08 | Her aşamanın raporu pipeline sayfasından indirilebilir. E2E hatasında ekran görüntüsü eklenir | P1 | Yeni |
| CI-09 | Testi olmayan P1 gereksinimi varsa pipeline durur | P1 | Yeni |

| Koşul | Durum | Beklenen |
|---|---|---|
| CI-02.1 | Bir unit test kalır | Integration, E2E, AI Agent ve Deploy başlamaz |
| CI-02.2 | Seviye etiketi (`unit`, `integration`, `e2e`, `agent`) olmayan test eklenir | Unit Test kalır, testin adı yazılır |
| CI-03.1 | Bir integration test kalır | E2E, AI Agent ve Deploy başlamaz |
| CI-04.1 | Bir E2E test kalır | AI Agent ve Deploy başlamaz, ekran görüntüsü raporda bulunur |
| CI-05.1 | AI Agent kesin hata bulur (AI-04) | Deploy başlamaz |
| CI-06.1 | Pull request'te bütün testler geçer | Deploy yine çalışmaz |
| CI-06.2 | Docker paketi canlıdaki ayarlarla ve 512 MB bellekle açılır | Yanıt verir, HTTPS arkasından gelen canlı yayın bağlantısı kabul edilir |
| CI-07.1 | Yeni sürüm açılmaz veya eski sürüm yanıt verir | Deploy başarısız sayılır |
| CI-07.2 | `/api/durum` istenir | Yanıtta çalışan paketin sürümü (`surum`) bulunur |

### AI Test Agent
| ID | Gereksinim | Öncelik |
|---|---|---|
| AI-01 | Bu dosyadaki gereksinimleri ve mevcut test adlarını okur, eksik senaryoları belirler | P1 |
| AI-02 | Senaryoları sabit bir biçimde üretir: rol, istek, beklenen durum kodu, ilgili kural | P1 |
| AI-03 | Senaryoları çalışan uygulamada gerçek isteklerle dener | P1 |
| AI-04 | Sonucu **kod** değerlendirir. Yapay zekâ geçti/kaldı kararı veremez | P1 |
| AI-05 | Her senaryo için sonuç, bulunan hata ve olası neden içeren Türkçe rapor yazar | P1 |
| AI-06 | Hata varsa uygulama loglarını inceleyip olası nedeni değerlendirir | P1 |
| AI-07 | Onaylanmış senaryolar her çalıştırmada denenir. Yapay zekâ servisine ulaşılamazsa yalnız onlar çalışır ve raporda belirtilir | P2 |
| AI-08 | İlk sonuçlara bakarak takip senaryoları yazar ve dener | P1 |

| Koşul | Durum | Beklenen |
|---|---|---|
| AI-01.1 | Agent kaynakları okur | Yapay zekâya giden metinde uygulama kuralları, yetki tablosu ve bütün test adları vardır |
| AI-01.2 | Yapay zekâ senaryo yazar | Her senaryoda testlerdeki hangi eksiği kapattığı yazar, yazmayan "geçersiz" sayılır. Raporda "Testlerde bulunan eksikler" bölümü vardır |
| AI-02.1 | Yapay zekâ biçime uymayan veya var olmayan bir yola giden senaryo üretir | Senaryo çalıştırılmaz, raporda "geçersiz" görünür |
| AI-03.1 | Agent'a `localhost` dışında bir adres verilir | Hiç istek atmadan durur, aşama kalır |
| AI-03.2 | Uygulama yanıt vermez veya hazır durum kurulamaz | Aşama kalır, neden raporda yazar |
| AI-04.1 | Uygulama herhangi bir istekte 500 döner | Kesin hata, aşama kalır |
| AI-04.2 | `06` dokümanındaki yetki tablosuna göre yetkisiz bir rolün isteği kabul edilir | Kesin hata, aşama kalır |
| AI-04.3 | Dönen kod beklenenden farklıdır, ama 04.1, 04.2 ve 04.4'e girmez | "İncelenmeli" diye raporlanır, aşamayı durdurmaz |
| AI-04.4 | Onaylı senaryoda dönen kod beklenenden farklıdır | Kesin hata, aşama kalır |
| AI-04.5 | `06`'daki tablo çalışan uygulamayla karşılaştırılır (integration test) | Her yol tablodadır, yetkisiz kişi 403, oturumsuz 401 alır |
| AI-05.1 | Çalıştırma biter, hata olsa da olmasa da | Raporda yapay zekânın analizi vardır ve "yapay zekâ yorumu" diye işaretlidir |
| AI-06.1 | Bir senaryo 500 alır | O isteğe ait log satırları temizlenir ve analize eklenir |
| AI-07.1 | Asıl model yanıt vermez, sınırı dolmuştur veya cevabı yarımdır | Yedek model denenir, raporda kullanılan model yazar |
| AI-07.2 | İki model de çalışmaz veya anahtar yoktur | Yalnız onaylı senaryolar çalışır, raporda belirtilir |
| AI-08.1 | Yapay zekâ takip senaryosu ister | En çok 5'i, ilk turla aynı ayıklama ve kontrollerden geçerek denenir. İkinci turda kesin hata da aşamayı durdurur |
| AI-08.2 | Analiz isteği başarısız olur | İlk turun kararı geçerli kalır, raporda belirtilir |

AI-04.3'ün nedeni: beklenen kodu yapay zekâ yanlış yazmış olabilir. İnsan inceler; gerçek hataysa kalıcı test olarak eklenir. Onaylı senaryoyu insan incelediği için orada fark kesin hatadır (AI-04.4). Agent'ın çalışması `11`'dedir.

## Bölüm B: Uygulama

| ID | Gereksinim | Öncelik | API | Arayüz |
|---|---|---|---|---|
| FR-01 | Kayıt | P1 | Mevcut | Yeni |
| FR-02 | Giriş, çıkış ve oturum | P1 | Mevcut | Yeni |
| FR-03 | Role göre menü ve işlemler | P1 | – | Yeni |
| FR-04 | Turnuva oluşturma ve düzenleme | P1 | Mevcut | Yeni |
| FR-05 | Turnuva listesi ve detayı | P1 | Mevcut | Yeni |
| FR-06 | Hakemleri listeleme, atama, çıkarma ve değiştirme | P1 | Atama mevcut, diğerleri **yeni** | Yeni |
| FR-07 | Turnuvaya başvuru | P1 | Mevcut | Yeni |
| FR-08 | Başvuru onaylama | P1 | Mevcut | Yeni |
| FR-09 | Oyuncunun kendi başvuru durumunu görmesi | P2 | **Yeni** | Yeni |
| FR-10 | Tur başlatma ve eşleştirme | P1 | Mevcut | Yeni |
| FR-11 | Maç sonucu girme | P1 | Mevcut | Yeni |
| FR-12 | Sonucu geri alma | P1 | Mevcut | Yeni |
| FR-13 | Baş hakem düzeltmesi ve sonuç geçmişi | P2 | Mevcut | Yeni |
| FR-14 | Puan durumu | P1 | Mevcut | Yeni |
| FR-15 | Canlı güncelleme (WebSocket) | P2 | Mevcut | Yeni |
| FR-16 | Turnuvayı bitirme | P1 | Mevcut | Yeni |
| FR-17 | İtiraz açma, iletme ve karar | P2 | Mevcut | Yeni |
| FR-18 | PDF ve CSV rapor | P2 | Mevcut | Yeni |
| FR-19 | Profil: ad, Elo ve şifre değiştirme, kendi turnuvaları | P2 | **Yeni** | Yeni |
| FR-20 | Oyuncu sayfası: turnuvadaki durumu, maçları ve genel istatistiği | P2 | İstatistik **yeni**, diğerleri mevcut | Yeni |
| FR-21 | Başvuruyu geri çekme ve turnuvadan çekilme | P2 | **Yeni** | Yeni |

### Kabul koşulları: hesap
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| FR-01.1 | Geçerli bilgilerle oyuncu kaydı | 201, yanıtta şifre bilgisi yok | I, E |
| FR-01.2 | Aynı e-posta, büyük/küçük harf farklı olsa da | 409 "Bu e-posta zaten kayıtlı." | I |
| FR-01.3 | Şifre 8 karakterden kısa veya zorunlu alan boş | 422, hatalı alan belirtilir | I, E |
| FR-01.4 | Oyuncu Elo göndermez veya hakem Elo gönderir | 422 | U |
| FR-01.5 | Elo 0 veya 3500 / -1 veya 3501 | 201 / 422, hatalı alan belirtilir | I |
| FR-01.6 | Kayıtta organizatör seçilir / başka rol seçilir | Ad kutusunda "Ad veya kurum adı" / "Ad soyad" yazar | E |
| FR-02.1 | Doğru e-posta ve şifre | Turnuva listesi açılır. Adreste eski bir turnuva kalmışsa da liste açılır | I, E |
| FR-02.2 | Yanlış şifre veya kayıtsız e-posta | 401 "E-posta veya şifre hatalı." (hangisinin yanlış olduğu belli edilmez) | I, E |
| FR-02.3 | Çıkıştan sonra eski token kullanılır | 401 | I |
| FR-02.4 | Token olmadan veya süresi (12 saat) dolmuş tokenla istek | 401, arayüz girişe döner | I |
| FR-02.5 | Giriş yapan kullanıcı sayfayı yeniler | Oturum açık kalır | E |
| FR-02.6 | Kullanıcı çıkış yapar | Giriş ekranı gelir, yenileyince de liste açılmaz | E |
| FR-03.1 | Oyuncu giriş yapar | "Turnuva oluştur" görünmez | E |
| FR-03.2 | Oyuncu turnuva oluşturma isteğini doğrudan API'ye gönderir | 403 | I |
| FR-19.1 | Kullanıcı adını, oyuncu Elo'sunu da değiştirir | Kaydolur, üst çubukta yeni ad yazar. Başlamış turnuvada eski ad ve Elo kalır | I, E |
| FR-19.2 | Yeni Elo, oyuncunun başvurduğu taslak turnuvanın aralığı dışındadır | 409, eski Elo kalır | I |
| FR-19.3 | Oyuncu Elo göndermez veya oyuncu olmayan Elo gönderir | 422, bilgiler değişmez | U |
| FR-19.4 | Eski şifre yanlış veya yeni şifre 8 karakterden kısa | 422, şifre değişmez. 401 dönmez, çünkü arayüz 401'de oturumu kapatır | I, E |
| FR-19.5 | Şifre değişir | Eski şifreyle girilemez, diğer oturumlar 401 alır, bu oturum açık kalır | I, E |
| FR-19.6 | Giriş yapan kullanıcı sağ üstteki "Profil" düğmesine basar | Profil sayfası açılır. Çıkış düğmesi yalnız oradadır | E |
| FR-19.7 | Kullanıcı kendi turnuvalarını ister | Yalnız açtığı, hakem olduğu veya başvurduğu turnuvalar gelir, yeniden eskiye. Görevden alınanın ve başvurusu silinenin listesinden çıkar | I, E |

### Kabul koşulları: turnuva ve başvuru
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| FR-04.1 | Organizatör geçerli bilgi girer | 201, durum `TASLAK` | I, E |
| FR-04.2 | En düşük Elo en yüksekten büyük | 422 | U |
| FR-04.3 | Hollanda sisteminde tur sayısı yok veya döner sistemde tur sayısı var | 422 | U |
| FR-04.4 | Başka bir organizatör düzenler | 403 | I |
| FR-04.5 | Yeni Elo aralığı mevcut bir başvuruyu dışarıda bırakır | 409, eski ayar korunur | I |
| FR-04.6 | Organizatör taslak turnuvasının ayarını değiştirir | Detayda yeni ayar görünür | E |
| FR-04.7 | Taslakta onaylı oyuncu sayısı tur sayısına uymuyor (Hollanda) | Organizatör öneriyi görür, turnuva yine de başlatılabilir | E |
| FR-04.8 | Organizatör bugünü veya ileri bir günü başlangıç tarihi seçer | Tarih kaydolur, listede ve turnuva sayfasında yazar. Tarihsiz eski turnuvada "Tarih belirtilmedi" yazar | U, I, E |
| FR-04.9 | Geçmiş, 5 yıldan uzak veya anlamsız tarih gönderilir | 422 (tarih olmayan yazıda 400), eski tarih kalır | U, I |
| FR-04.10 | Günü geçmiş taslağın başka bir ayarı değişir | Tarih aynı kalabilir, başka bir geçmiş tarih seçilemez | U |
| FR-04.11 | Turnuva sahibi taslak turnuvasını siler | 204. Turnuva ve başvuruları silinir, detayı 404 döner | I, E |
| FR-04.12 | Başlamış veya bitmiş turnuva silinir / sahibi olmayan biri siler | 409 / 403, turnuva kalır | I |
| FR-05.1 | Hiç turnuva yok | Liste yerine role göre boş durum mesajı | E |
| FR-05.2 | Olmayan turnuva açılır | 404, arayüzde anlaşılır mesaj | I |
| FR-05.3 | Turnuva detayı açıkken sayfa yenilenir | Aynı turnuva açılır | E |
| FR-05.4 | Turnuva listesinde ad yazılır | Yalnız eşleşen turnuvalar görünür. Büyük harf ve Türkçe harf farkı aranmaz, durum filtresiyle birlikte çalışır. Kaç turnuva bulunduğu veya bulunamadığı yazar | E |
| FR-05.5 | Oyuncu turnuva listesini açar | Başvurduğu turnuvaların kartında "Bu turnuvaya başvurdunuz" yazar ve bunlar başta durur | E |
| FR-06.1 | Organizatör hakem listesini açar | Yalnız hakemler; ad, ID ve rol görünür, e-posta görünmez | I |
| FR-06.2 | Organizatör olmayan biri listeyi ister | 403 | I |
| FR-06.3 | İkinci baş hakem veya aynı masa hakemi ikinci kez atanır | 409 | U |
| FR-06.4 | Hakem olmayan biri atanır | 422 | U |
| FR-06.5 | Turnuva sahibi, taslakta atanmış hakemi çıkarır | Görev boşalır, yerine başkası atanabilir | U, I, E |
| FR-06.6 | Turnuva sürerken gelmeyen hakem, aynı roldeki başka hakemle değiştirilir | Yeni hakem işlem yapar, eskisi 403 alır. Eskisinin girdiği sonuç kalır | U, I, E |
| FR-06.7 | Başlamış turnuvadan hakem çıkarılır / bitmiş turnuvada hakem değiştirilir | 409 | U, I |
| FR-06.8 | Atanmamış hakem çıkarılır veya değiştirilir / yeni hakem başka roldedir / zaten atanmıştır | 404 / 422 / 409 | U |
| FR-06.9 | Turnuva sahibi olmayan biri hakem çıkarır veya değiştirir | 403 | I |
| FR-06.10 | Görevi biten hakem turnuvayı canlı izliyor | Canlı bağlantısı kesilir | I |
| FR-06.11 | Giriş yapmış herhangi biri turnuvanın atanmış hakemlerini açar | Hakemlerin adı ve görevi görünür, e-posta görünmez | I, E |
| FR-06.12 | Organizatör atamak için hakem seçer | Bitmemiş bir turnuvada görevli hakem seçeneklerde yoktur | I, E |
| FR-06.13 | Bitmemiş başka bir turnuvada görevli hakem atanır veya birinin yerine geçirilir | 409. İki turnuva aynı hakemi aynı anda isterse yalnız biri alır | I |
| FR-06.14 | Hakemin turnuvası biter, taslağı silinir veya hakem görevden çıkar | Hakem yeniden atanabilir. Açık sayfada "Listeyi yenile" ile seçeneklere gelir | I, E |
| FR-07.1 | Oyuncu uygun turnuvaya başvurur | 201, onay bekliyor | I, E |
| FR-07.2 | Elo tam sınırda / sınırın 1 dışında | 201 / 422 | U, I |
| FR-07.3 | Aynı turnuvaya ikinci başvuru | 409 | I |
| FR-07.4 | Oyuncu olmayan biri başvurur | 403 | I |
| FR-08.1 | Turnuva sahibi onaylar | Başvuru onaylı görünür | I, E |
| FR-08.2 | Turnuva sahibi olmayan biri onaylar | 403 | I |
| FR-09.1 | Oyuncu başvurduğu turnuvayı açar | "Onay bekliyor" veya "Onaylandı" | I, E |
| FR-09.2 | Başvurmamış oyuncu durumunu ister / oyuncu olmayan biri ister | 404 / 403 | I |

### Kabul koşulları: tur, maç ve puan
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| FR-10.1 | Atanmış baş hakem ilk turu başlatır | 201, durum `DEVAM`, başlangıç sırası BR-05'e uyar | I, E |
| FR-10.2 | 8 oyunculu Hollanda ilk turu | 1–5, 2–6, 3–7, 4–8 | U |
| FR-10.3 | 2'den az onaylı oyuncu | 409 | U |
| FR-10.4 | Önceki turda sonuçsuz maç var | 409, tur açılmaz | I |
| FR-10.5 | Atanmamış baş hakem veya organizatör başlatır | 403 | I |
| FR-10.6 | Planlanan son turdan sonra tur açılır | 409 | U, I |
| FR-10.7 | Masa hakemi atanmadan ilk tur başlatılır | 409, turnuva `TASLAK` kalır | U, I |
| FR-10.8 | Bir eşleştirme yönteminin stratejisi yok veya iki tane | Uygulama açılmaz, hata yöntemin adını yazar | U |
| FR-10.9 | Tur başlar, maçlar listelenir | Her maçta masa numarası yazar. BAY geçen oyuncuda masa numarası değil "BAY", 1 puan ve "Rakip yok" yazar | E |
| FR-10.10 | Oyuncu sayısı tekken tur eşleştirilir | İki yöntemde de BAY son sıradadır, maçlar Masa 1'den başlar | U |
| FR-10.11 | Başlangıç günü gelmeden ilk tur başlatılır | 409, turnuva `TASLAK` kalır. Baş hakem hangi gün başlatabileceğini görür. Gün Türkiye saatine göredir | U, I, E |
| FR-10.12 | Oyuncu, oynadığı turnuvanın maçlarını açar | Kendi maçı listenin başındadır ve "Sizin maçınız" yazar. Masa numaraları değişmez | E |
| FR-11.1 | Atanmış masa hakemi sonuç girer | Sonuç kaydolur, puan durumu değişir | I, E |
| FR-11.2 | Atanmamış hakem, baş hakem veya oyuncu bu yoldan sonuç girer | 403 | I |
| FR-11.3 | Girilmiş sonucun yerine geri almadan farklı sonuç girilir | 409 | I |
| FR-11.4 | Aynı sonuç ikinci kez gönderilir | 200, geçmişe yeni kayıt eklenmez | I |
| FR-11.5 | İki istek aynı maça aynı anda farklı sonuç girer | Biri 200, diğeri 409 | I |
| FR-11.6 | BAY geçilen maça sonuç girilir | 409 | I |
| FR-11.7 | Sonuç olarak `BAY` veya `OYNANMADI` gönderilir | 422, maç değişmez | I |
| FR-12.1 | Masa hakemi güncel turdaki girişi geri alır | Maç `OYNANMADI` olur, puan geri düşer | I, E |
| FR-12.2 | Geçmiş turdaki sonuç veya baş hakem düzeltmesi geri alınır | 409 | I |
| FR-13.1 | Baş hakem geçmiş turdaki sonucu düzeltir | Puanlar yeniden hesaplanır, açılmış eşleşmeler değişmez | I |
| FR-13.2 | Sürüm gönderilmez / eski sürüm gönderilir | 422 / 409 | I |
| FR-13.3 | Sonucu girilmemiş maça düzeltme yapılır | 409 | I |
| FR-13.4 | Baş hakem geçmiş turdaki sonucu ekrandan düzeltir | Puan değişir, güncel turun eşleşmeleri aynı kalır | E |
| FR-14.1 | Galibiyet, BAY, beraberlik, yenilgi | 1 / 1 / 0,5 / 0 puan | U |
| FR-14.2 | İki oyuncunun puanı eşit | Başlangıç sırası küçük olan üstte | I |
| FR-14.3 | Turnuvada olmayan oyuncu puan durumunu ister | 403 | I |
| FR-14.4 | Puan durumunda oyuncu adı yazılır | Yalnız eşleşen oyuncular, turnuvadaki gerçek sıralarıyla görünür. Kaç oyuncu bulunduğu veya bulunamadığı yazar | E |
| FR-14.5 | Oyuncu, oynadığı turnuvanın puan durumunu açar | Kendi satırında "Siz" yazar | E |
| FR-14.6 | Onaylı oyuncu, ilk tur başlamadan puan durumunu veya maç listesini ister | 403, ilk tur başlayınca görür | I |
| FR-14.7 | Tur çizgisinde açılmış bir tura basılır | O turun maçları ve sonuçları gelir. Geçmiş turda sonuç düğmesi yoktur, puan durumu güncel kalır. "Son tura dön" güncel turu getirir | E |
| FR-20.1 | Puan durumunda bir oyuncunun adına basılır | Oyuncunun sayfası açılır: sırası, puanı, turnuva başındaki Elo'su ve tur tur maçları (renk, rakip, sonuç, puan). Rakibin adı da kendi sayfasını açar | E |
| FR-20.2 | Oyuncunun sonuçsuz maçı veya BAY'ı var | Sonuçsuz maçta "Bekleniyor" yazar. İkisi de galibiyet sayılmaz, BAY'ın 1 puanı turnuva puanında kalır | E |
| FR-20.3 | Hakem sonuç girer, oyuncu sayfası açık | Sayfa yenilenmeden sonuç, puan ve sayılar değişir | E |
| FR-20.4 | Turnuvada oynamayan birinin sayfası adresten açılır | "Bu oyuncu bu turnuvada oynamıyor." yazar | E |
| FR-20.5 | Turnuvanın maçlarını göremeyen biri oyuncu sayfasını adresten açar | Sunucu 403 verir (FR-14.3), sayfada yetkisi olmadığı yazar | E |
| FR-20.6 | Oyuncunun genel istatistiği istenir | Bütün turnuvalardaki galibiyet, beraberlik ve yenilgileri gelir. Sonuçsuz maç ve BAY sayılmaz | U, I |
| FR-20.7 | Genel istatistiği başka biri ister | Giriş yapmış herkes toplamı görür. Turnuva turnuva dökümde yalnız puan durumunu görebildiği turnuvalar vardır, yoksa FR-14.3 delinirdi. Oyuncu olmayan ID 404 alır | I |
| FR-20.8 | Oyuncu sayfasında genel istatistiğe bakılır | Toplam ve turnuva turnuva grafik çıkar, sayılar yazıyla da yer alır. Sonuçlanmış maçı yoksa "Henüz oynanmış maçı yok." yazar | E |
| FR-21.1 | Oyuncu, turnuva başlamadan başvurusunu geri çeker | 204, onaylanmış olsa da silinir. Yeniden başvurabilir, yine onay bekler | I, E |
| FR-21.2 | Başlamış turnuvada başvuru geri çekilir / başvurusu yoktur / oyuncu değildir | 409 / 404 / 403 | I |
| FR-21.3 | Oyuncu süren turnuvadan çekilir | Oynanmamış maçını rakibi kazanır, girilmiş sonuçlar değişmez. Puanı ve sırası kalır, adının yanında "Çekildi" yazar | I, E |
| FR-21.4 | Hollanda sisteminde çekilmeden sonra tur başlar | Çekilen oyuncu eşleşmez | I |
| FR-21.5 | Döner sistemde çekilmeden sonra tur başlar | Fikstür değişmez: sırası gelen rakip maçı kazanmış sayılır. İki oyuncu da çekildiyse veya çekilene BAY düştüyse maç açılmaz | I |
| FR-21.6 | Çekilmelerden sonra ikiden az oyuncu kalır | Yeni tur 409 alır, baş hakem turnuvayı bitirebilir ve ekranda bunu görür | I, E |
| FR-21.7 | Baş hakem, gelmeyen oyuncuyu turnuvadan çeker | Oyuncunun kendisi çekilmiş gibi olur | I, E |
| FR-21.8 | Taslakta veya biten turnuvada, ya da ikinci kez çekilme / turnuvada olmayan oyuncu çekilir / baş hakem olmayan biri başkasını çeker / baş hakem turnuvada olmayan birini çeker | 409 / 403 / 403 / 404 | I |
| FR-21.9 | Çekilmeyle kapanan maçın sonucu değiştirilir | Masa hakemi geri alamaz (409), baş hakem düzeltebilir | I |
| FR-21.10 | Oyuncu başvurusunu geri çekerken organizatör aynı anda onaylar | İkisi de anlaşılır yanıt alır (500 yok), başvuru silinmiş kalır | I |
| FR-15.1 | Hakem sonuç girer, oyuncu puan sayfası açık | Sayfa yenilenmeden puan değişir | E |
| FR-15.2 | İtiraz açılır | Olay hakemlere gider, oyuncuya gitmez | I |
| FR-15.3 | Canlı izleyen varken 20 maça aynı anda sonuç girilir | Hepsi 200, abone bağlı kalır ve 20 olayı alır | I |
| FR-15.4 | Canlı bağlantı kopar | Sayfa yeniden bağlanır ve aradaki değişikliği gösterir | E |
| FR-16.1 | Bütün sonuçlar girilmiş, açık itiraz yok | Durum `BITTI` | I, E |
| FR-16.2 | Sonuçsuz maç veya açık itiraz var ya da hiç tur açılmamış | 409 | I |
| FR-16.3 | Biten turnuvada sonuç, itiraz veya ayar değiştirilir | 409 | I |
| FR-16.4 | Baş hakem "Turnuvayı bitir"e basar, sonra vazgeçer | Turnuva devam eder | E |
| FR-16.5 | Biten turnuvada en yüksek puanda birden çok oyuncu var | Sıralamanın neye göre yapıldığı yazar (FR-14.2) | E |

### Kabul koşulları: itiraz ve rapor
| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| FR-17.1 | Masa hakemi güncel turdaki maça itiraz açar | 201, durum `ACIK` | I |
| FR-17.2 | İletilmiş itiraza masa hakemi karar verir | 403, kararı yalnız baş hakem verir | I |
| FR-17.3 | Karar verilmiş itiraza yeniden karar verilir | 409 | I |
| FR-17.4 | Aynı hakem aynı metinle ikinci itirazı açar | 409 | I |
| FR-17.5 | Masa hakemi itiraz açıp iletir, baş hakem karar verir | Karar iki ekranda da yazar | E |
| FR-17.6 | Turnuvanın itirazları istenir | Atanmış hakemler bütün turların itirazlarını görür, diğerleri 403 alır | I |
| FR-17.7 | Oyuncu kendi maçlarındaki itirazları ister | Yalnız kendi maçlarının itirazlarını ve kararlarını görür, oyuncu olmayan 403 alır | I, E |
| FR-18.1 | Turnuva sahibi biten turnuvanın raporunu indirir | PDF ve CSV'de Türkçe harfler, sıralama ve maçlar doğru. CSV Türkçe Excel'e göredir: sütunlar noktalı virgülle ayrılır, puan `2,5` yazılır | U, I |
| FR-18.2 | Turnuva bitmeden rapor istenir | 409 | I |
| FR-18.3 | Turnuva sahibi olmayan biri rapor ister | 403 | I |
| FR-18.4 | Turnuva sahibi biten turnuvada PDF ve CSV indirir | Dosya iner. Turnuva bitmeden ve başka rolde düğme görünmez | E |

### Uçtan uca ana senaryo
| Koşul | Akış | Seviye |
|---|---|---|
| E2E-01 | Organizatör turnuva açar ve hakem atar → oyuncular başvurur → organizatör onaylar → baş hakem tur başlatır → masa hakemi sonuç girer → puan durumu değişir → baş hakem turnuvayı bitirir | E |

## İş kuralları
Hepsi MatOps kodundan gelir. BR-04'teki en az bir masa hakemi şartını (FR-10.7) ve aynı anda tek turnuva kuralını (FR-06.13), BR-03'teki hakem değiştirmeyi (FR-06.6) turnuva silmeyi (FR-04.11) ve BR-11'i (FR-21) biz ekledik.

| ID | Kural |
|---|---|
| BR-01 | Her hesabın tek rolü vardır ve kayıtta seçilir. Hakem rolü tek başına yetki vermez, turnuvaya atanmak gerekir |
| BR-02 | Turnuva yalnız `TASLAK → DEVAM → BITTI` yönünde ilerler. İlk tur `DEVAM`'a geçirir, `BITTI` geri alınamaz |
| BR-03 | Ayar, tarih, hakem atama ve çıkarma, başvuru, başvuruyu geri çekme, onay ve turnuvayı silme yalnız `TASLAK` durumunda yapılır. Atanmış hakem `DEVAM` durumunda da değiştirilebilir |
| BR-04 | Bir turnuvada tek baş hakem, birden çok masa hakemi olabilir. İlk tur için en az bir masa hakemi gerekir. Bir hakem aynı anda yalnız bir bitmemiş turnuvada görev alır |
| BR-05 | Başlangıç sırası: azalan Elo, sonra Türkçe ada göre, sonra kullanıcı ID'si |
| BR-06 | Aynı iki oyuncu aynı turnuvada ikinci kez eşleşmez |
| BR-07 | Oyuncu sayısı tekse her turda bir kişi BAY geçer. Kimse iki kez BAY geçmez |
| BR-08 | Döner sistemde tur sayısı otomatiktir: oyuncu sayısı çiftse bir eksiği, tekse kendisi |
| BR-09 | Masa hakemi yalnız güncel turda işlem yapar. Geçmiş turu yalnız baş hakem düzeltir |
| BR-10 | İtiraz kararı maç sonucunu kendiliğinden değiştirmez |
| BR-11 | Turnuvadan çekilme yalnız `DEVAM` durumunda olur ve geri alınamaz. Oynanmamış maçı rakip kazanır, bu maç puan durumunda ve istatistikte normal galibiyet ve yenilgi sayılır |

## API hata kodları
AI Agent'ın beklenen sonuçları bu tablodan gelir.

| Kod | Anlamı |
|---|---|
| 400 | Bozuk JSON, tanınmayan alan veya geçersiz ID |
| 401 | Oturum yok, geçersiz veya süresi dolmuş |
| 403 | Rolün veya kişinin yetkisi yok |
| 404 | Kayıt veya yol yok |
| 405 | Yol var, yöntem yanlış |
| 409 | İşlem mevcut durumla çakışıyor |
| 415 | İçerik türü JSON değil |
| 422 | Alan değeri kurala uymuyor |
| 500 | Beklenmeyen hata. **Her zaman hatadır** |

## Fonksiyonel olmayan
| ID | Gereksinim | Öncelik |
|---|---|---|
| NFR-01 | Şifre, token ve anahtar Git'te, logda veya raporda görünmez | P1 |
| NFR-02 | Her ekranda yükleniyor, hata ve boş durumu vardır | P1 |
| NFR-03 | Testler sırası değişse de aynı sonucu verir | P1 |
| NFR-04 | Arayüz 360 px genişlikten masaüstüne kadar kullanılabilir | P2 |
| NFR-05 | Uygulama Docker ile tek komutla açılır | P2 |
| NFR-06 | Beklenmeyen hata, nedeni bulunabilecek ayrıntıyla loglanır | P1 |

| Koşul | Durum | Beklenen | Seviye |
|---|---|---|---|
| NFR-01.1 | Şifre ve token taşıyan istek işlenir veya 500 alır | İkisi de logda yok | U, I |
| NFR-01.2 | Yapay zekâya metin gönderilir | İçinde şifre, token, anahtar ve e-posta yoktur | U |
| NFR-06.1 | İstek işlenirken beklenmeyen hata çıkar | Logda yöntem, yol ve yığın izi var. Yanıt 500 "İstek işlenemedi." | U, I |

## Açık sorular
| No | Soru | Öneri |
|---|---|---|
| S-01 | Kayıtta herkes organizatör veya hakem rolünü seçebiliyor. Böyle kalsın mı? | Kalsın. Mevcut davranış, sunumda dört rolü denemeyi kolaylaştırır. Gerçek kullanım için risktir |
| S-02 | Sayfa yenilenince oturum açık kalsın mı? | Kalsın, sekme kapanınca bitsin (`sessionStorage`) |
| S-03 | Organizatör başvuruyu reddedebilsin mi? API'de ret yok, yalnız onay var | Kapsam dışı. Onaylanmayan oyuncu turnuvaya giremez |
| S-04 | Ana adres (`/`) bugün API test sayfasına gidiyor. Yeni arayüz mü açılsın? | Yeni arayüz açılsın, test sayfası `/api-test` adresinde kalsın. Bunu denetleyen mevcut test de güncellenir |
