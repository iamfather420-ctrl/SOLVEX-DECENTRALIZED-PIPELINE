#!/usr/bin/env python3
"""Static safety smoke checks for the current prototype security boundary."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
server = (ROOT / "server.ts").read_text(encoding="utf-8")
backend = (ROOT / "app/server_backend.py").read_text(encoding="utf-8")
mobile = (ROOT / "app/main.py").read_text(encoding="utf-8")

checks = {
    "Express health is not a hardcoded verification": 'status: "UNVERIFIED"' in server and 'HSD-MK2-0x992B1' not in server,
    "Shell and export routes are disabled": 'ENDPOINT_DISABLED' in server and 'app.get("/api/v1/test_trespass"' not in server,
    "Express admin routes require a configured bearer token": "SOLVEX_ADMIN_TOKEN" in server and "requireAdminToken" in server,
    "Express ledger is protected": 'app.get("/api/v1/ledger", requireAdminToken' in server,
    "Bearer token parser accepts standard whitespace": 'replace(/^Bearer\\s+/i' in server and 'replace(/^Bearer\\\\s+/i' not in server,
    "JSONL ledger writes real record separators": 'JSON.stringify(entry) + "\\n"' in server and 'JSON.stringify(entry) + "\\\\n"' not in server,
    "No wildcard credentialed CORS": 'allow_origins=["*"]' not in backend and "allow_credentials=True" not in backend,
    "No default API credentials": "SX-PROD-992837465" not in backend and "SX-ADMIN-110293847" not in backend,
    "No seeded default administrator": 'udb.users["admin"]' not in backend and 'hashlib.sha256("admin".encode())' not in backend,
    "Self-registration cannot grant admin": 'data.role not in ["user", "viewer"]' in backend,
    "Password hashing uses PBKDF2": "pbkdf2_hmac" in backend and "compare_digest" in backend,
    "Payment release fails closed": "Payment verification is not configured" in backend,
    "Mobile simulation is labelled": "SIMULATED DATA — NOT A SECURITY AUDIT" in mobile,
}
failed = [name for name, passed in checks.items() if not passed]
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + " " + name)
if failed:
    raise SystemExit(1)
print(f"All {len(checks)} static safety checks passed.")
