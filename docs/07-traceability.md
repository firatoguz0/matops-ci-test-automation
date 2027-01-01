# 07: İzlenebilirlik

> Durum: **TASLAK**, onay bekliyor.

Hangi kabul koşulunu hangi test deniyor? Koşulların tanımı `02`'dedir. Son güncelleme: 01.01.2027, prompt 08 (sürüyor).

| Özet | MatOps'tan gelen 25 testle | Bugün |
|---|---|---|
| Unit veya integration testi gereken koşul | 56 | 85 (29 yeni koşul eklendi) |
| Testi tam olan | 35 | 85 |
| Eksik veya yarım | 21 | 0 |

E2E testi gereken bütün koşullar denendi. Yalnız ekranda denenen koşullar yukarıdaki tabloya girmez. AI koşulları adım 8 bitince sayılır.

## Yeni testler
Dosyalar `src/test/java/com/yazilimtasarim/backend/` altındaki `unit/`, `integration/` ve `e2e/` klasörlerindedir. Her sınıfın, denediği kural bozukken veya henüz yokken kaldığı görüldü (27.12.2026).

| Koşul | Test |
|---|---|
| FR-01.4 | `unit/Fr01KayitKurallariTest` |
| FR-04.2, FR-04.3 | `unit/Fr04TurnuvaKurallariTest` |
| FR-06.3, FR-06.4, BR-04 | `unit/Fr06HakemAtamaTest` |
| FR-06.5 – FR-06.8 | `unit/Fr06HakemDegistirmeTest` |
| FR-07.2 | `unit/Fr07EloSiniriTest` |
| FR-10.3, FR-10.6, FR-10.7, BR-08 | `unit/Fr10TurKurallariTest` |
| FR-10.8 | `unit/Fr10StratejiDenetimiTest` |
| FR-10.10 | `unit/Fr10BaySirasiTest` |
| FR-04.8, FR-04.9, FR-04.10, FR-10.11, BR-03 (tarih) | `unit/Fr04BaslangicTarihiKurallariTest` |
| FR-04.3 (mesaj), BR-08, FR-18.1 (yöntem adı) | `unit/PairingKurallariTest` |
| FR-14.1 | `unit/Fr14PuanHesabiTest` |
| FR-18.1 (sıralama) | `unit/Fr18RaporSiralamasiTest` |
| AI-01.1, NFR-01.2 (senaryo isteği) | `unit/Ai01KaynaklarTest` |
| AI-02.1, AI-08.1 (tekrar) | `unit/Ai02SenaryoAyiklamaTest` |
| AI-03.1, AI-03.2 | `unit/Ai03AgentSinirlariTest` |
| AI-04.1 – AI-04.4 | `unit/Ai04KararTest`, `unit/Ai04YetkiSorusuTest` |
| AI-01.2, AI-05, AI-05.1, AI-08.2 (rapor) | `unit/Ai05RaporTest` |
| AI-06.1, NFR-01.2 (log) | `unit/Ai06UygulamaLoguTest` |
| AI-08 (analiz isteği), NFR-01.2 | `unit/Ai08AnalizIstegiTest` |
| AI-07.1, AI-07.2 | `unit/Ai07GeminiAdaptoruTest`, `unit/Ai07YedekModelTest`, `integration/Ai07YapayZekaliAgentTest` |
| AI-07 (onaylı liste) | `unit/Ai07OnayliListeTest`, `agent/AgentTest` |
| FR-01.2, FR-01.3, FR-01.5 | `integration/Fr01KayitTest` |
| FR-02.2, FR-02.4 | `integration/Fr02OturumTest` |
| FR-19.1, FR-19.2, FR-19.4, FR-19.5, FR-19.7 | `integration/Fr19ProfilTest` |
| FR-19.3 | `unit/Fr19ProfilKurallariTest` |
| FR-06.1, FR-06.2 | `integration/Fr06HakemListesiTest` |
| FR-06.11 | `integration/Fr06AtananHakemlerTest` |
| FR-06.12 – FR-06.14 | `integration/Fr06HakemMusaitlikTest` |
| FR-04.11, FR-04.12 | `integration/Fr04TurnuvaSilmeTest` |
| FR-06.5 – FR-06.7, FR-06.9, FR-06.10 | `integration/Fr06HakemDegistirmeTest` |
| FR-09.1, FR-09.2 | `integration/Fr09BasvuruDurumuTest` |
| FR-10.1 (Türkçe sıra, ID sırası), FR-10.3, FR-10.7 | `integration/Fr10TurBaslatmaTest` |
| FR-04.8, FR-04.9, FR-10.11 | `integration/Fr04BaslangicTarihiTest` |
| FR-11.7 | `integration/Fr11SonucGirmeTest` |
| FR-12.2 (baş hakem düzeltmesi) | `integration/Fr12GeriAlmaTest` |
| FR-13.2 (sürümsüz), FR-13.3 | `integration/Fr13DuzeltmeTest` |
| FR-13.4 | `e2e/Fr13DuzeltmeEkraniTest` |
| FR-14.6 | `integration/Fr14PuanGorunurluguTest` |
| FR-15.3 | `integration/Fr15CanliYayinTest` |
| FR-15.1, FR-15.4 (ekran) | `e2e/Fr15CanliPuanTest` |
| FR-17.1, FR-17.6, FR-17.7, BR-10 | `integration/Fr17ItirazTest` |
| FR-16.2 (ekran), FR-17.5, FR-17.7 | `e2e/Fr17ItirazEkraniTest` |
| AI-03 (hazır durumlar) | `integration/Ai03HazirDurumlarTest` |
| AI-04.5 | `integration/Ai04YetkiTablosuTest` |
| AI-05.1, AI-08.1, AI-08.2 | `integration/Ai08TakipSenaryolariTest` |
| FR-01.1, FR-01.3 (ekran), FR-01.6 | `e2e/Fr01KayitTest` |
| FR-02.1, FR-02.2 (ekran), FR-02.5, FR-02.6 | `e2e/Fr02GirisTest` |
| FR-19.1, FR-19.4, FR-19.5, FR-19.7 (ekran), FR-19.6 | `e2e/Fr19ProfilEkraniTest` |
| FR-03.1 | `e2e/Fr03RolMenusuTest` |
| FR-04.6 | `e2e/Fr04TurnuvaDuzenlemeTest` |
| FR-04.7 | `e2e/Fr04TurSayisiUyarisiTest` |
| FR-04.8, FR-10.11 (ekran) | `e2e/Fr04BaslangicTarihiTest` |
| FR-05.1, FR-05.3, FR-05.5 | `e2e/Fr05TurnuvaListesiTest` |
| FR-05.4 | `e2e/Fr05TurnuvaAramaTest` |
| FR-06.5, FR-06.6 (ekran) | `e2e/Fr06HakemDegistirmeTest` |
| FR-06.11 (ekran) | `e2e/Fr06HakemAdlariTest` |
| FR-06.12, FR-06.14 (ekran) | `e2e/Fr06HakemMusaitlikTest` |
| FR-04.11 (ekran) | `e2e/Fr04TurnuvaSilmeTest` |
| FR-10.9 | `e2e/Fr10MasaNumarasiTest` |
| FR-10.12 | `e2e/Fr10KendiMaciTest` |
| FR-10.9 (BAY yazısı), FR-14.7 | `e2e/Fr14GecmisTurTest` |
| FR-20.1 – FR-20.5, FR-20.8 | `e2e/Fr20OyuncuSayfasiTest` |
| FR-20.6 | `unit/Fr20IstatistikHesabiTest` |
| FR-20.6, FR-20.7 | `integration/Fr20OyuncuIstatistigiTest` |
| FR-21.1, FR-21.2, FR-21.10 | `integration/Fr21BasvuruGeriCekmeTest` |
| FR-21.3 – FR-21.9, BR-11 | `integration/Fr21CekilmeTest` |
| FR-21.1, FR-21.3, FR-21.6, FR-21.7 (ekran) | `e2e/Fr21CekilmeEkraniTest` |
| FR-12.1 (ekran) | `e2e/Fr12GeriAlmaTest` |
| FR-14.4, FR-14.5 | `e2e/Fr14PuanDurumuTest` |
| FR-16.4 | `e2e/Fr16BitirmeTest` |
| FR-16.5 | `e2e/Fr16EsitlikNotuTest` |
| FR-18.4 | `e2e/Fr18RaporIndirmeTest` |
| E2E-01: FR-04.1, FR-07.1, FR-08.1, FR-09.1, FR-10.1, FR-11.1, FR-16.1 (ekran) | `e2e/TurnuvaAkisiTest` |
| CI-02.2 | `unit/EtiketDenetimiTest` |
| CI-05, AI-05 (rapor sayfada) | `ci.yml`, AI Agent Test işi. Deploy bu işe bağlıdır |
| CI-06.2 | `ci.yml`, E2E Test içindeki paket adımları |
| CI-07.1 | `ci.yml`, Deploy içindeki `surum-dogrula.sh` adımı |
| CI-07.2 | `integration/Ci07SurumTest` |
| NFR-01.1, NFR-06.1 | `unit/Nfr06HataLoguTest`, `integration/Nfr01GizliBilgiTest` |

## MatOps'tan gelen testler
| Koşul | Test |
|---|---|
| FR-01.1, FR-02.1, FR-02.3 | `MatOpsApiTest.tokenRequiredAndRevocable` |
| FR-03.2, FR-07.1, FR-07.3, FR-07.4, FR-08.1, FR-08.2 | `MatOpsApiTest.onlyOwnerCanAssignAndApprove` |
| FR-04.1, FR-04.4, FR-04.5, FR-07.2 | `MatOpsApiTest.inclusiveEloAndRollback` |
| FR-04.2, FR-05.2 | `MatOpsApiTest.malformedAndInvalidRequests` |
| FR-10.2 | `PairingTest.dutchSplitsEightAndSwapsRepeatedOpponents` |
| FR-10.4, FR-10.5, FR-11.2, FR-11.3, FR-11.4, FR-12.2 (geçmiş tur), FR-13.1, FR-13.2 (eski sürüm), FR-14.2, FR-14.3 | `MatOpsApiTest.seedsScoresUndoCorrectionAndPermissions` |
| FR-11.5 | `MatOpsApiTest.concurrentScoresOnlyCommitOnceAndImpossibleRoundRollsBack` |
| FR-10.6, FR-11.6 | `MatOpsApiTest.roundRobinByeAndLimit` |
| FR-12.1 | `MatOpsApiTest.seedsScoresUndoCorrectionAndPermissions`, `RestartUndoTest` |
| FR-17.2, FR-17.3, FR-17.4 | `MatOpsApiTest.appealEscalationAndReadOnlyTournament` |
| FR-11.1, FR-15.2, FR-16.1, FR-16.2, FR-16.3, FR-18.1, FR-18.2, FR-18.3 | `TournamentFlowTest` |
| BR-03 | `MatOpsApiTest.closedStatesRejectWrites` |
| BR-06, BR-07 | `PairingTest` |

`DeveloperApiTest` yerel geliştirici girişini dener, `02`'de karşılığı olan bir koşulu yoktur.
