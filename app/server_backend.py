# ==============================================================================
# CLAIM OF INTELLECTUAL PROPERTY & ORIGINAL PROVENANCE
# AUTHOR / TRUSTEE: TODD JEFFREY ITES JR. (TJ)
# PROJECT ANCHOR: SOLVEX DECENTRALIZED PIPELINE CAAS
#
# GENESIS ENTRY TIMESTAMP: DECEMBER 25, 2025
# SECURITY PERIMETER CONSTRAINT: 380-CHARACTER CRYPTOGRAPHIC HEADER REQUIRED
# HARDWARE ROOT VALIDATION SIGNATURE: MAESTRO_AGE_2026
#
# NOTICE: THIS SOFTWARE IS AN INDEPENDENT SCRIPTURAL AND CRYPTOGRAPHIC BUILD.
# ANY UNAUTHORIZED REPLICATION, REVERSE-ENGINEERING, OR SYSTEMIC TRESPASS 
# CONSTITUTES AN IMMEDIATE INFRINGEMENT OF ORIGINAL PROVENANCE.
# ==============================================================================

import uuid
import time
import os
import hashlib
import secrets
from typing import Dict, List, Optional
from fastapi import FastAPI, Header, HTTPException, Depends, status
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from datetime import datetime

app = FastAPI(
    title="SolveX API",
    version="1.0.0",
    description="Modular Decentralized Deployment Pipeline API"
)

_allowed_origins = [x.strip() for x in os.environ.get("SOLVEX_ALLOWED_ORIGINS", "").split(",") if x.strip()]
app.add_middleware(
    CORSMiddleware,
    allow_origins=_allowed_origins,
    allow_credentials=False,
    allow_methods=["GET", "POST"],
    allow_headers=["Authorization", "Content-Type", "X-API-Key", "X-User-Token"],
)

import os
import json
import logging

def verify_successor_node():
    vault_path = os.path.expanduser("~/.solvex_node/vault/")
    handshake_file = os.path.join(vault_path, "ai_handshake.txt")
    if not os.path.exists(vault_path) or not os.path.exists(handshake_file):
        logging.warning("Node Unverified: Missing handshake file.")
        return {"status": "UNVERIFIED", "signature": None}
    try:
        with open(handshake_file, "r") as f:
            signature = f.read().strip()
        return {"status": "VERIFIED", "signature": signature}
    except Exception as e:
        return {"status": "ERROR", "message": str(e)}

NODE_STATUS = verify_successor_node()

from starlette.requests import Request
from starlette.responses import JSONResponse

PROTOCOL_START_DATE = datetime(2026, 3, 1)

@app.middleware("http")
async def forensic_middleware(request: Request, call_next):
    # Do not impose a byte-count constraint on unrelated JSON API requests.
    response = await call_next(request)
    if request.method == "POST" and response.status_code in (200, 201):
        body = await request.body()
        entry = {"timestamp": datetime.utcnow().isoformat() + "Z", "event": "POST " + request.url.path, "fingerprint_sha256": hashlib.sha256(body).hexdigest()}
        try:
            with open("consensus_memory.json", "a", encoding="utf-8") as ledger:
                ledger.write(json.dumps(entry, separators=(",", ":")) + "\n")
        except Exception:
            logging.exception("Forensic event append failed")
    return response
# --- Persistence Database ---
class TransactionDB:
    jobs: Dict[str, dict] = {}
    solutions: Dict[str, dict] = {}
    keys: Dict[str, str] = {}  # solution_id -> decryption_key

db = TransactionDB()

import os

# --- Security & User DB ---
ENV_PROD_KEY = os.environ.get("SOLVEX_MASTER_NODE_KEY", "")
VALID_API_KEYS = [ENV_PROD_KEY] if ENV_PROD_KEY else []

import hashlib
import secrets

class UserDB:
    users: Dict[str, dict] = {}
    tokens: Dict[str, str] = {}

udb = UserDB()

async def authenticate_user(x_user_token: Optional[str] = Header(None), x_api_key: Optional[str] = Header(None)):
    if x_api_key in VALID_API_KEYS:
        return {"username": "system_api", "role": "admin"}
    if x_user_token and x_user_token in udb.tokens:
        username = udb.tokens[x_user_token]
        return {"username": username, "role": udb.users[username]["role"]}
    
    raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Unauthorized: Invalid token or API key.")

def require_role(allowed_roles: List[str]):
    def role_checker(user: dict = Depends(authenticate_user)):
        if user["role"] not in allowed_roles:
            raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Forbidden: Insufficient role permissions.")
        return user
    return role_checker

# --- Models ---
class UserRegister(BaseModel):
    username: str
    password: str
    role: str = "viewer"

class UserLogin(BaseModel):
    username: str
    password: str

class RoleAssign(BaseModel):
    username: str
    new_role: str
class JobCreate(BaseModel):
    title: str
    encrypted_content: str
    target_node: str

class JobResponse(BaseModel):
    jobId: str
    title: str
    status: str
    created_at: str

class SolutionCreate(BaseModel):
    jobId: str
    payment_token: str
    amount: float

class SolutionResponse(BaseModel):
    solutionId: str
    jobId: str
    decryption_key: str
    status: str
    timestamp: str

# --- Endpoints ---

@app.post("/api/v1/users/register")
async def register_user(data: UserRegister):
    if not data.username or len(data.username) > 80 or len(data.password) < 12 or len(data.password) > 1024:
        raise HTTPException(status_code=400, detail="Username and password policy not satisfied")
    if data.username in udb.users:
        raise HTTPException(status_code=409, detail="Username already exists")
    if data.role not in ["user", "viewer"]:
        raise HTTPException(status_code=400, detail="Self-registration role must be user or viewer")
    salt = secrets.token_bytes(16)
    digest = hashlib.pbkdf2_hmac("sha256", data.password.encode(), salt, 310000)
    udb.users[data.username] = {"password_salt": salt.hex(), "password_hash": digest.hex(), "role": data.role}
    return {"message": "User registered successfully"}
@app.post("/api/v1/users/login")
async def login_user(data: UserLogin):
    user = udb.users.get(data.username)
    if not user or "password_salt" not in user:
        raise HTTPException(status_code=401, detail="Invalid credentials")
    candidate = hashlib.pbkdf2_hmac("sha256", data.password.encode(), bytes.fromhex(user["password_salt"]), 310000).hex()
    if not secrets.compare_digest(user["password_hash"], candidate):
        raise HTTPException(status_code=401, detail="Invalid credentials")
    token = secrets.token_hex(16)
    udb.tokens[token] = data.username
    return {"token": token, "role": user["role"]}

@app.post("/api/v1/users/assign-role", dependencies=[Depends(require_role(["admin"]))])
async def assign_role(data: RoleAssign):
    if data.username not in udb.users:
        raise HTTPException(status_code=404, detail="User not found")
    if data.new_role not in ["admin", "user", "viewer"]:
        raise HTTPException(status_code=400, detail="Invalid role")
    udb.users[data.username]["role"] = data.new_role
    return {"message": f"Role updated to {data.new_role}"}

@app.get("/api/v1/health")
async def get_health():
    return {
        "status": "online",
        "timestamp": datetime.utcnow().isoformat(),
        "version": "1.0.0",
        "layer": "SOLVEX-TRANSACTION",
        "node_status": NODE_STATUS
    }

@app.get("/api/v1/jobs", response_model=List[JobResponse], dependencies=[Depends(require_role(["admin", "user", "viewer"]))])
async def get_all_jobs():
    return [
        JobResponse(
            jobId=jid,
            title=j["title"],
            status=j["status"],
            created_at=j["created_at"]
        ) for jid, j in db.jobs.items()
    ]

@app.get("/api/v1/jobs/{jobId}", response_model=JobResponse, dependencies=[Depends(require_role(["admin", "user", "viewer"]))])
async def get_job_by_id(jobId: str):
    if jobId not in db.jobs:
        raise HTTPException(status_code=404, detail="Job entry not found")
    job = db.jobs[jobId]
    return JobResponse(
        jobId=jobId,
        title=job["title"],
        status=job["status"],
        created_at=job["created_at"]
    )

@app.post("/api/v1/jobs", response_model=JobResponse, dependencies=[Depends(require_role(["admin", "user"]))])
async def create_job(data: JobCreate):
    job_id = f"JOB-{uuid.uuid4().hex[:8].upper()}"
    new_job = {
        "title": data.title,
        "encrypted_content": data.encrypted_content,
        "target_node": data.target_node,
        "status": "PENDING",
        "created_at": datetime.utcnow().isoformat()
    }
    db.jobs[job_id] = new_job
    return JobResponse(
        jobId=job_id,
        title=new_job["title"],
        status=new_job["status"],
        created_at=new_job["created_at"]
    )

@app.post("/api/v1/solutions", dependencies=[Depends(require_role(["admin", "user"]))])
async def create_solution(_data: SolutionCreate):
    # A token prefix is not payment proof. Fail closed until a provider webhook
    # verifies final settlement, amount, currency, recipient, and intent.
    raise HTTPException(status_code=503, detail="Payment verification is not configured; solution release is fail-closed.")
@app.get("/api/v1/solutions/{solutionId}", response_model=SolutionResponse, dependencies=[Depends(require_role(["admin", "user", "viewer"]))])
async def get_solution(solutionId: str):
    if solutionId not in db.solutions:
        raise HTTPException(status_code=404, detail="Solution record not found")
    return SolutionResponse(**db.solutions[solutionId])

@app.get("/api/v1/ledger", dependencies=[Depends(require_role(["admin", "user", "viewer"]))])
async def get_ledger():
    try:
        entries = []
        with open("consensus_memory.json", "r") as f:
            for line in f:
                if line.strip():
                    entries.append(json.loads(line))
        return {"ledger": entries[::-1]}
    except FileNotFoundError:
        return {"ledger": []}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

# No default accounts, passwords, API keys, or privileged seed users are created.
# Provision the first administrator out-of-band through a controlled bootstrap.

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8081)
