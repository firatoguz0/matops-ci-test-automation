"""Yerel MatOps API üzerinden dört rol için tekrar kullanılabilir test hesapları kurar."""
import http.client
import json
import os
from pathlib import Path
import secrets


FILE = Path(__file__).resolve().parents[1] / "config" / "matops-test.json"


def request(method, path, body=None, token=None, raw=False):
    conn = http.client.HTTPConnection("127.0.0.1", 8080, timeout=10)
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    try:
        conn.request(method, "/api/" + path, json.dumps(body) if body else None, headers)
        response = conn.getresponse()
        data = response.read()
        return response.status, data if raw else json.loads(data) if data else {}
    finally:
        conn.close()


def credentials():
    FILE.parent.mkdir(exist_ok=True)
    if not FILE.exists():
        # Aynı dizinde yeniden çalıştırınca yeni hesaplar veya parolalar oluşturma.
        with os.fdopen(os.open(FILE, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600), "w") as out:
            json.dump({"grup": secrets.token_hex(3), "sifre": secrets.token_urlsafe(18)}, out, indent=2)
    return json.loads(FILE.read_text())


def main():
    status, service = request("GET", "durum")
    if status != 200 or (service.get("durum"), service.get("proje")) != ("AKTIF", "MatOps"):
        raise SystemExit("Yerel MatOps API doğrulanamadı.")
    key = credentials()
    accounts = [
        ("organizator", "Test Organizatör", "ORGANIZATOR", None),
        ("bas", "Test Baş Hakem", "BAS_HAKEM", None),
        ("masa", "Test Masa Hakemi", "MASA_HAKEMI", None),
        *[(f"oyuncu{i}", f"Test Oyuncu {i}", "OYUNCU", 2100 - i * 100) for i in range(1, 9)],
    ]
    verified = []
    for alias, name, role, elo in accounts:
        email = f"{alias}@{key['grup']}.matops.test"
        login = {"email": email, "sifre": key["sifre"]}
        account = dict(login, ad=name, rol=role)
        if elo is not None:
            account["elo"] = elo
        status, _ = request("POST", "kayit", account)
        if status not in (201, 409):
            raise SystemExit(f"{email} kaydedilemedi (HTTP {status}).")
        status, result = request("POST", "giris", login)
        if status != 200:
            raise SystemExit(f"{email} doğrulanamadı. Mevcut hesap değiştirilmedi.")
        try:
            user = result["kullanici"]
            if user["rol"] != role or user.get("elo") != elo or user["email"] != email:
                raise SystemExit(f"{email} için hesap bilgileri beklendiği gibi değil.")
            verified.append(user)
            print(user["id"], role, email)
        finally:
            if request("POST", "cikis", token=result["token"])[0] != 204:
                raise SystemExit("Doğrulama oturumu kapatılamadı.")
    with FILE.open("w") as out:
        json.dump(dict(key, hesaplar=verified), out, ensure_ascii=False, indent=2)
    print("Hesaplar doğrulandı. Yalnızca yerel kullanım için", FILE)
    from turnuva_seeder import seed
    seed(FILE, request)


if __name__ == "__main__":
    main()
