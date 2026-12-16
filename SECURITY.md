# Security status and deployment gate

## Current status

This repository is a development prototype. It is **not approved for public production deployment** and does not currently establish decentralized consensus, cryptographic node identity, immutable evidence storage, or payment settlement.

The security branch disables the exposed shell-test and source-export HTTP routes, protects Express job creation and ledger reads with a bearer token, removes seeded/default administrator credentials, uses PBKDF2 for registered-user passwords, fails closed on solution/payment release, and reports node identity as UNVERIFIED until a real verifier exists.

## Required runtime configuration

- `SOLVEX_ADMIN_TOKEN`: high-entropy secret required by Express administrative endpoints.
- `SOLVEX_MASTER_NODE_KEY`: high-entropy API key required for FastAPI administrative access.
- `SOLVEX_ALLOWED_ORIGINS`: explicit comma-separated browser origins; empty means no cross-origin browser access.
- `GEMINI_API_KEY`: server-side provider credential. The Gemini integration is cloud-hosted and must not be described as air-gapped.

Never commit actual values. Store them in the deployment provider's secret manager and rotate any credential that may have appeared in repository history or logs.

## Explicit limitations

1. The JSON-lines ledger is local application logging. It is not immutable, externally witnessed, replicated, or a cryptographic chain.
2. A SHA-256 payload fingerprint is an integrity identifier, not a digital signature or proof that the recorded claim is true.
3. The 380-byte framing rule is not a general API body-size rule. It must be enforced only by a dedicated protocol verifier with canonical serialization, signature verification, nonce/replay protection, key registration, rotation, and revocation.
4. Node identity remains UNVERIFIED. A text file, hardcoded signature string, or successful health response is not identity proof.
5. Payment and solution-key release are disabled until a provider webhook or equivalent trusted settlement verifier validates final settlement, amount, currency, recipient, and transaction identity.
6. Shell-based diagnostic tests and project export endpoints return HTTP 410 until a separate authenticated, sandboxed job runner is implemented.
7. The Android UI contains demonstration behavior. Demo packet generation is not a network security test or forensic audit.
8. The two Android build workflows are intentionally no longer both triggered on every push; use the manual workflow only when the additional build is required.

## Before production

- Provision and test secrets using a secret manager; rotate any previously exposed credentials.
- Implement and independently test a real node identity trust registry and signature verifier.
- Replace local JSONL logging with a durable, access-controlled, tamper-evident evidence service and external checkpoints.
- Add rate limits, request-size limits, structured validation, CSRF protections where cookie auth is used, and security headers.
- Implement provider-verified payments before enabling solution release.
- Add authenticated, isolated execution for any administrative diagnostics.
- Complete dependency, mobile permission, Android network-security, and API authorization reviews.
- Run independent penetration testing and verify backup, incident response, key revocation, and recovery procedures.

A green build or passing static smoke test is not a security certification or production-readiness approval.
