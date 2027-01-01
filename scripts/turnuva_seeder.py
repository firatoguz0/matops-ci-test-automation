"""Normal API ve rol kontrolleri üzerinden yerel örnek turnuvalar kurar."""
from contextlib import ExitStack
import json
import os
from itertools import combinations


def seed(file, request):
    local = json.loads(file.read_text())
    records = local.setdefault("turnuvalar", {})

    def save():
        temp = file.with_suffix(".tmp")
        with os.fdopen(os.open(temp, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600), "w") as out:
            json.dump(local, out, ensure_ascii=False, indent=2)
        temp.replace(file)

    with ExitStack() as sessions:
        tokens = {}

        def call(alias, method, path, body=None, status=200, raw=False):
            code, data = request(method, path, body, tokens[alias], raw=raw)
            if code != status:
                raise RuntimeError(f"{method} /api/{path} beklenen HTTP {status}, alınan {code}.")
            return data

        for account in local["hesaplar"]:
            alias = account["email"].split("@")[0]
            code, login = request("POST", "giris", {"email": account["email"], "sifre": local["sifre"]})
            if code != 200:
                raise RuntimeError(f"{alias} giriş yapamadı.")
            tokens[alias] = login["token"]
            sessions.callback(request, "POST", "cikis", token=login["token"])

        users = {u["email"].split("@")[0]: u["id"] for u in local["hesaplar"]}

        def summary(record):
            path = f"turnuvalar/{record['id']}"
            info = call("organizator", "GET", path)
            standings = call("organizator", "GET", path + "/durum")
            games = call("organizator", "GET", path + "/maclar")
            registrations = call("organizator", "GET", path + "/kayitlar")
            return dict(id=info["id"], ad=info["ad"], durum=info["durum"],
                        tur=standings["turNo"], basvuru=len(registrations),
                        onayli=sum(r["onaylandi"] for r in registrations),
                        mac=len(games), bay=sum(g["sonuc"] == "BAY" for g in games),
                        sonuc=sum(g["sonuc"] not in ("BAY", "OYNANMADI") for g in games),
                        bekleyen=sum(g["sonuc"] == "OYNANMADI" for g in games))

        # Biten örnek önce kurulur: iki örneğin hakemleri aynıdır, bitmemiş turnuvadaki hakem başka yere atanamaz.
        for kind, count, planned, completed in [
            ("DONER", 5, 5, True), ("HOLLANDA", 8, 2, False)
        ]:
            title = f"MatOps Demo {kind} {local['grup']}"
            record = records.get(kind)
            if record and record.get("hazir"):
                # Hazırlanmış örnekte kullanıcının sonradan yaptığı işlemleri değiştirme.
                print(json.dumps(summary(record), ensure_ascii=False))
                continue
            if not record:
                existing = [t for t in call("organizator", "GET", "turnuvalar")
                            if t["ad"] == title and t["organizatorId"] == users["organizator"]]
                if len(existing) > 1:
                    raise RuntimeError(f"{title} için birden fazla kayıt var.")
                tournament = existing[0] if existing else call("organizator", "POST", "turnuvalar",
                    dict(ad=title, tempo="15+10", eslestirmeTuru=kind,
                         turSayisi=planned if kind == "HOLLANDA" else None,
                         minElo=1200, maxElo=2200), status=201)
                record = records[kind] = {"id": tournament["id"]}
                save()
            path = f"turnuvalar/{record['id']}"
            info = call("organizator", "GET", path)
            if info["organizatorId"] != users["organizator"] or info["ad"] != title:
                raise RuntimeError("Kaydedilmiş örnek turnuvanın sahibi veya adı değişmiş.")
            if info["durum"] == "TASLAK":
                for role, assigned in [("bas", info["basHakemId"]), ("masa", users["masa"] if
                                       users["masa"] in info["masaHakemiIdleri"] else None)]:
                    if not assigned:
                        call("organizator", "POST", path + "/hakemler", {"hakemId": users[role]})
                registrations = call("organizator", "GET", path + "/kayitlar")
                for i in range(1, count + 1):
                    alias = f"oyuncu{i}"
                    entry = next((r for r in registrations if r["oyuncuId"] == users[alias]), None)
                    if not entry:
                        entry = call(alias, "POST", path + "/kayitlar", status=201)
                    if not entry["onaylandi"]:
                        call("organizator", "PATCH", f"kayitlar/{entry['id']}", {"onaylandi": True})

            for number in range(1, planned + 1):
                state = call("bas", "GET", path + "/durum")
                if state["turNo"] < number:
                    call("bas", "POST", path + f"/turlar?turNo={number}", status=201)
                games = [g for g in call("bas", "GET", path + "/maclar") if g["turNo"] == number]
                # Devam eden örneğin ikinci turunda iki maçı deneme için açık bırak.
                limit = 2 if not completed and number == planned else len(games)
                for index, game in enumerate(games[:limit]):
                    if game["sonuc"] == "OYNANMADI":
                        result = ("BEYAZ", "BERABERE", "SIYAH")[(number + index - 1) % 3]
                        call("masa", "PUT", f"maclar/{game['id']}/sonuc",
                             {"sonuc": result, "surum": game["surum"]})
            if completed and call("bas", "GET", path)["durum"] != "BITTI":
                call("bas", "POST", path + "/bitir")

            games = call("bas", "GET", path + "/maclar")
            players = {users[f"oyuncu{i}"] for i in range(1, count + 1)}
            pairs = [frozenset((g["beyazId"], g["siyahId"])) for g in games if g["siyahId"] is not None]
            if len(set(pairs)) != len(pairs):
                raise RuntimeError("Örnek turnuvada tekrar rakip bulundu.")
            standings = call("bas", "GET", path + "/durum")["puanDurumu"]
            expected_points = dict.fromkeys(players, 0)
            for game in games:
                white, black, result = game["beyazId"], game["siyahId"], game["sonuc"]
                if result in ("BEYAZ", "BAY"):
                    expected_points[white] += 1
                elif result == "SIYAH":
                    expected_points[black] += 1
                elif result == "BERABERE":
                    expected_points[white] += 0.5
                    expected_points[black] += 0.5
            if {p["oyuncuId"]: p["puan"] for p in standings} != expected_points:
                raise RuntimeError("Puan durumu maç sonuçlarıyla tutarlı değil.")
            registrations = call("organizator", "GET", path + "/kayitlar")
            if len(registrations) != count or not all(r["onaylandi"] for r in registrations):
                raise RuntimeError("Onaylı başvurular doğrulanamadı.")
            if completed:
                if set(pairs) != {frozenset(p) for p in combinations(players, 2)}:
                    raise RuntimeError("Döner sistemde eksik eşleşme var.")
                if sum(g["sonuc"] == "BAY" for g in games) != count:
                    raise RuntimeError("BAY dağılımı hatalı.")
                for format in ("pdf", "csv"):
                    data = call("organizator", "GET", path + "/rapor?format=" + format, raw=True)
                    if not data or (format == "pdf" and not data.startswith(b"%PDF-")):
                        raise RuntimeError("Sonuç raporu doğrulanamadı.")
            else:
                first = {frozenset((g["beyazId"], g["siyahId"])) for g in games if g["turNo"] == 1}
                expected = {frozenset((users[f"oyuncu{i}"], users[f"oyuncu{i+4}"])) for i in range(1, 5)}
                if first != expected:
                    raise RuntimeError("Hollanda ilk tur örneği doğrulanamadı.")
            record["hazir"] = True
            save()
            print(json.dumps(summary(record), ensure_ascii=False))
