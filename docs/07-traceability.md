# 07: İzlenebilirlik

> Durum: **TASLAK**, onay bekliyor.

Hangi kabul koşulunu hangi test deniyor? Koşulların tanımı `02`'dedir. Son karşılaştırma: 27.12.2026, MatOps'tan gelen 25 test.

**Var:** koşul tam denenmiş. **Yarım:** bir kısmı denenmiş. **Unit yok:** integration'da var, `02`'nin istediği hızlı unit testi yok. **Yok:** test yok.

| Özet | Sayı |
|---|---|
| Unit veya integration testi gereken koşul | 56 |
| Var | 35 |
| Yarım | 10 |
| Unit yok | 4 |
| Yok | 7 |

Yalnız arayüzde denenecek FR-03.1, FR-05.1 ve FR-15.1 bu sayıma girmez, adım 6 ve sonrasında yazılır.

## Tamamlanacak koşullar
Bu tablo adım 4'ün iş listesidir (`prompts/04-mysql-ve-eksik-testler.md`).

| Koşul | Durum | Bugün denenen | Eksik olan | Seviye |
|---|---|---|---|---|
| FR-01.2 | Yok | – | Aynı e-posta, büyük harfle | I |
| FR-01.3 | Yarım | Boş gövde 422 | Kısa şifre (7 ve 8 karakter), hatalı alanın adı | I |
| FR-01.4 | Yok | – | Elo'suz oyuncu, Elo'lu hakem | U |
| FR-02.2 | Yarım | Yanlış şifre 401 | Kayıtsız e-posta, iki durumda aynı mesaj | I |
| FR-02.4 | Yarım | Tokensız istek 401 | Süresi dolmuş token | I |
| FR-04.2 | Unit yok | API'de 422 | Eşit alt ve üst sınır kabul edilir | U |
| FR-04.3 | Yok | – | Hollanda ve döner sistemde tur sayısı | U |
| FR-06.1, FR-06.2 | Yok | API de yok | Hakem listesi ve yetkisi | I |
| FR-06.3 | Yarım | Aynı baş hakem ikinci kez | Farklı ikinci baş hakem, aynı masa hakemi | U |
| FR-06.4 | Unit yok | API'de 422 | – | U |
| FR-07.2 | Unit yok | API'de 1399, 1400, 1800, 1801 | Sınırsız turnuva | U |
| FR-09.1 | Yok | API de yok | Oyuncunun başvuru durumu | I |
| FR-10.1 | Yarım | Elo ve ad sırası | Türkçe harf sırası (Ç, Ş), aynı ad ve Elo'da ID sırası (BR-05) | I |
| FR-10.3 | Yok | – | 0 ve 1 oyuncu; turnuva `TASLAK` kalır | U, I |
| FR-10.6 | Unit yok | Döner sistemde 409 | Hollanda sisteminde son tur | U |
| FR-12.2 | Yarım | Geçmiş tur 409 | Baş hakem düzeltmesini geri alma | I |
| FR-13.2 | Yarım | Eski sürüm 409 | Sürümsüz düzeltme 422 | I |
| FR-14.1 | Yarım | API'de galibiyet ve beraberlik | Dört sonucun puanı ayrı ayrı | U |
| FR-17.1 | Yarım | 201 | Durumun `ACIK` olması | I |
| FR-18.1 | Yarım | Türkçe harfler ve maç | Sıralamanın doğru yazılması | U |

İş kurallarından ikisi de eksik:

| Kural | Durum | Eksik olan | Seviye |
|---|---|---|---|
| BR-08 | Yarım | Döner sistemde çift oyuncu sayısı (4 oyuncu, 3 tur) | U |
| BR-10 | Yok | İtiraz kararı maç sonucunu değiştirmez | I |

## Testi olan koşullar
| Koşul | Test |
|---|---|
| FR-01.1, FR-02.1, FR-02.3 | `MatOpsApiTest.tokenRequiredAndRevocable` |
| FR-03.2, FR-07.1, FR-07.3, FR-07.4, FR-08.1, FR-08.2 | `MatOpsApiTest.onlyOwnerCanAssignAndApprove` |
| FR-04.1, FR-04.4, FR-04.5 | `MatOpsApiTest.inclusiveEloAndRollback` |
| FR-05.2 | `MatOpsApiTest.malformedAndInvalidRequests` |
| FR-10.2 | `PairingTest.dutchSplitsEightAndSwapsRepeatedOpponents` |
| FR-10.4, FR-10.5, FR-11.2, FR-11.3, FR-11.4, FR-13.1, FR-14.2, FR-14.3 | `MatOpsApiTest.seedsScoresUndoCorrectionAndPermissions` |
| FR-11.5 | `MatOpsApiTest.concurrentScoresOnlyCommitOnceAndImpossibleRoundRollsBack` |
| FR-11.6 | `MatOpsApiTest.roundRobinByeAndLimit` |
| FR-12.1 | `MatOpsApiTest.seedsScoresUndoCorrectionAndPermissions`, `RestartUndoTest` |
| FR-17.2, FR-17.3, FR-17.4 | `MatOpsApiTest.appealEscalationAndReadOnlyTournament` |
| FR-11.1, FR-15.2, FR-16.1, FR-16.2, FR-16.3, FR-18.2, FR-18.3 | `TournamentFlowTest` |
| BR-03 | `MatOpsApiTest.closedStatesRejectWrites` |
| BR-06, BR-07 | `PairingTest` |

`DeveloperApiTest` yerel geliştirici girişini dener, `02`'de karşılığı olan bir koşulu yoktur.
