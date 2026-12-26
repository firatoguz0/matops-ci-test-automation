# Prompt 04c: Hata Logu ve Strategy Düzenlemesi (v1)

**Durum:** Tamam (27.12.2026).
**Ekle:** `00-ai-working-rules.md`, `02-functional-requirements.md`, `07-traceability.md`, `tasarim-desenleri.md`
**Sıra:** 04b'den sonra, adım 4'ün C bölümünden önce. İki iş ayrı yapılır: iş 1 bitince durulur ve anlatılır, iş 2'ye onayla geçilir.

## Amaç
1. **Hata logu:** 500 hatasında logda yalnız sınıf adı var, hatanın nerede çıktığı bulunamıyor.
2. **Strategy:** Eşleştirme yöntemine bağlı kurallar üç sınıfa dağılmış (`Tournament`, `ReportData`, `RoundService`). Tek yerde toplanır, davranış değişmez.

| Yeni koşul (`02`'ye eklenir) | Beklenen | Seviye |
|---|---|---|
| **NFR-06.1:** İstek işlenirken beklenmeyen hata çıkar | Logda yöntem, yol ve yığın izi var. Yanıt yine 500 "İstek işlenemedi." | U, I |
| **NFR-01.1:** Şifre ve token taşıyan istek 500 alır | İkisi de logda yok | U, I |
| **FR-10.8:** Bir yöntemin stratejisi yok veya iki tane | Uygulama açılmaz, hata yöntemin adını yazar | U |

NFR-06 yeni gereksinimdir: "Beklenmeyen hata, nedeni bulunabilecek ayrıntıyla loglanır." AI-06 (logların incelenmesi) buna dayanır.

## Bu prompt onaylanınca izin verilen değişiklikler
1. **`Handler`:** yalnız 500 dalındaki log satırı.
2. **`Pairing`:** üç davranış eklenir (tur sayısı kuralı, tur hesabı, görünen ad). `Tournament.configure`, `Tournament.startRound` ve `ReportData.format` bunları çağırır, imzaları değişmez.
3. **`PairingStrategy`:** hangi `Pairing` için olduğunu söyleyen `type()` eklenir. `DutchStrategy` ve `RoundRobinStrategy` Spring bileşeni olur, algoritmaları değişmez.
4. **`RoundService`:** kurucusu ek olarak `List<PairingStrategy>` alır.
5. **`docs/00`:** desen tablosundaki "Yeni eşleştirme yöntemi" satırı "yeni bir `Pairing` değeri ve `PairingStrategy`" olur.

## Prompt
```text
Rolün: Java ve Spring Boot bilen kıdemli geliştirici. Ekli dokümanlar
bağlayıcıdır. test/eksik-testler dalında devam et.

İŞ 1 - Hata logu
1. NFR-06, NFR-06.1 ve NFR-01.1'i 02'ye ekle.
2. unit/Nfr06HataLoguTest: hata fırlatan bir işlemle Handler'ı çağır, log
   kaydını yakala. Yöntem, yol ve yığın izi (hatanın çıktığı metot) var mı
   bak. Yanıtın durum kodunu ve gövdesini de doğrula. İstekte Authorization
   başlığı, gövdede şifre ve adreste ?token= bulunsun, hiçbiri loga
   düşmesin.
3. integration/Nfr01GizliBilgiTest: çalışan uygulamada kayıt, giriş, yanlış
   şifre ve bilerek çıkarılan bir 500 dene. Bütün log çıktısında şifre ve
   token olmamalı, 500'ün izi olmalı.
4. Testlerin kaldığını gör. Gizlilik denetimi baştan geçebilir. Onun
   gerçekten yakaladığını, geçici kopyada loga adres sorgusunu ve Authorization
   başlığını yazdırarak göster.
5. Handler'ı düzelt: yöntem, yol ve hatanın kendisi loglanır. Adresin
   soru işaretinden sonrası, başlıklar ve gövde loglanmaz.
6. Yığın izi hata mesajlarını da içerir. src/main'de fırlatılan hataların
   mesajında istek içeriği olmadığını kontrol et.
7. Bütün testleri çalıştır, 07 ve DURUM.md'yi güncelle, tek commit at.
   DUR ve anlat.

İŞ 2 - Strategy (onaydan sonra)
1. Önce bugünkü davranışı sabitle: unit/PairingKurallariTest. CSV raporundaki
   görünen ad ("Temel Hollanda", "Döner sistem") bugün hiçbir testte yok.
   Bu test düzenlemeden önce de sonra da geçmeli.
2. Pairing'i TournamentStatus gibi yaz: her değer kendi davranışını tanımlar.
   Hata mesajları ve durum kodları aynı kalır.
3. FR-10.8'i 02'ye ekle. RoundService kurucusuna strateji listesini ver,
   eksik ve çift strateji testini yaz, kaldığını gör, sonra denetimi ekle.
   Denetim kurucuda yapılır, böylece Spring uygulamayı açmaz.
4. src/main içinde "== Pairing." karşılaştırması kalmadığını göster.
5. tasarim-desenleri.md:
   - Strategy bölümünü güncelle. Yeni yöntem eklemenin adımlarını yaz:
     Pairing değeri, strateji sınıfı ve schema.sql'deki CHECK satırı.
   - Observer bölümü gönderimin kuyruğunu anlatıyor, aboneliğin de aynı
     kuyruktan geçtiğini anlatmıyor. Ekle. Sonuç akışı çizimine kuyruğu ekle.
   - State bölümündeki "status = status.startRound()" örneği FR-10.7
     düzeltmesinden sonra eskidi. Düzelt.
   - Kayan satır bağlantılarını (#L..) düzelt.
6. Bütün testleri çalıştır, 07 ve DURUM.md'yi güncelle, tek commit at.
   DUR, anlat ve push için onay iste.

Yapma:
- schema.sql, pom.xml, API yanıtı ve mevcut testleri değiştirme.
- Yeni paket veya yeni eşleştirme yöntemi ekleme.
- İki işi aynı commit'e koyma. Commit'e imza ekleme.
```

## Kabul kriterleri
- [x] Log testi düzeltmeden önce kaldı, sonra geçti
- [x] Şifre ve token logda yok, denetim bilerek sızdırılınca kaldı
- [x] Eksik veya çift strateji uygulamayı açtırmıyor
- [x] Mevcut 76 test iki işten sonra da değişmeden geçiyor
- [x] Bütün aşamalar Actions'ta yeşil

## Uygulama kaydı
| Tarih | Sürüm | Araç/model | Sonuç | Commit |
|---|---|---|---|---|
| 27.12.2026 | v1, iş 1 | Claude Code / Opus 5.6 | Unit 47, integration 35, toplam 82 geçti. Loga bilerek şifre ve token yazdırılınca gizlilik testleri kaldı. [Actions'ta](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52025570729) MySQL ile yeşil | `19a4f53` |
| 27.12.2026 | v1, iş 2 | Claude Code / Opus 5.6 | Unit 58, integration 35, toplam 93 geçti. Sabitleme testi eski kodda da yeni kodda da geçti, kurallar bilerek bozulunca kaldı. Strateji denetimi yokken iki test kaldı. [Actions'ta](https://github.com/firatoguz0/matops-ci-test-automation/actions/runs/52025570729) MySQL ile yeşil | `dfb49a3` |
