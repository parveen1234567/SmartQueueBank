import re, glob, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from api_spec import EP
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
J = f"{ROOT}/backend/src/main/java"
problems = []

# 1. Java: package matches folder, imports of com.smartqueue.* exist, one public type per file
files = glob.glob(f"{J}/**/*.java", recursive=True) + glob.glob(f"{ROOT}/backend/src/test/java/**/*.java", recursive=True)
classes = set()
for f in files:
    s = open(f).read()
    pkg = re.search(r"^package ([\w.]+);", s, re.M).group(1)
    base = f.split("/java/")[1].rsplit("/", 1)[0].replace("/", ".")
    if pkg != base: problems.append(f"package mismatch {f}: {pkg} vs {base}")
    classes.add(pkg + "." + os.path.basename(f)[:-5])
for f in files:
    for imp in re.findall(r"^import (?:static )?(com\.smartqueue\.[\w.]+);", open(f).read(), re.M):
        if imp not in classes and imp.rsplit(".", 1)[0] not in classes:
            problems.append(f"unresolved import {imp} in {os.path.basename(f)}")
print(f"[java] {len(files)} files, {len(classes)} types checked")

# 2. Spring beans: every class injected by constructor type exists (via imports above); every @Service/@Component class is used or is an entry point
# 3. Controller mappings
mappings = set()
for f in glob.glob(f"{J}/com/smartqueue/controller/*.java"):
    s = open(f).read()
    base = (re.search(r'@RequestMapping\("([^"]*)"\)', s) or [None, ""])[1]
    for m in re.finditer(r'@(Get|Post|Put|Delete)Mapping(?:\("([^"]*)"\))?', s):
        mappings.add((m.group(1).upper(), (base + (m.group(2) or "")).rstrip("/")))
def norm(p):
    p = p.split("?")[0]
    return re.sub(r"\{[^}]+\}", "{}", p).rstrip("/")
backend = {(m, norm(p)) for m, p in mappings}
spec = {(e[2], norm(e[3])) for e in EP}
for x in sorted(spec - backend): problems.append(f"documented but not implemented: {x}")
for x in sorted(backend - spec): problems.append(f"implemented but not documented: {x}")
print(f"[api] backend endpoints={len(backend)} documented={len(spec)}")

# 4. Frontend calls vs backend
api_js = open(f"{ROOT}/frontend/src/api/index.js").read()
calls = set()
for m in re.finditer(r"api\.(get|post|put|delete)\(\s*[`'\"]([^`'\"]+)[`'\"]", api_js):
    p = re.sub(r"\$\{[^}]+\}", "{}", m.group(2))
    calls.add((m.group(1).upper(), norm("/api" + p)))
for c in sorted(calls - backend): problems.append(f"frontend calls missing backend endpoint: {c}")
unused = backend - calls
print(f"[frontend] api calls={len(calls)}; backend endpoints not used by UI: {sorted(unused)}")

# 5. Pages and routes
req = ["Home","Register","Login","CustomerDashboard","SelectService","GenerateToken","MyToken","TokenHistory","StaffDashboard",
       "AdminDashboard","ManageServices","ManageCounters","ManageStaff","Analytics"]
for p in req:
    if not os.path.exists(f"{ROOT}/frontend/src/pages/{p}.jsx"): problems.append(f"missing page {p}")
for c in ["Navbar","Sidebar","Footer","ProtectedRoute"]:
    if not os.path.exists(f"{ROOT}/frontend/src/components/{c}.jsx"): problems.append(f"missing component {c}")
for f in ["context/AuthContext.jsx","api/axios.js","services/websocket.js"]:
    if not os.path.exists(f"{ROOT}/frontend/src/{f}"): problems.append(f"missing {f}")

# 6. WebSocket topics: frontend vs backend
fe = "".join(open(f).read() for f in glob.glob(f"{ROOT}/frontend/src/**/*.jsx", recursive=True))
be = open(f"{J}/com/smartqueue/websocket/QueueEventListener.java").read()
for t in ["/topic/queue/", "/topic/staff/", "/topic/customer/"]:
    if t not in fe: problems.append(f"frontend does not subscribe to {t}")
    if t not in be: problems.append(f"backend does not publish {t}")

# 7. DTO JSON fields used by pages exist in records
def record_fields(name):
    s = open(f"{J}/com/smartqueue/dto/{name}.java").read()
    head = re.search(r"record \w+\((.*?)\)\s*\{", s, re.S).group(1)
    return set(re.findall(r"(\w+)\s*(?:,|$)", re.sub(r"@\w+(\([^)]*\))?", "", head).replace("\n", " ")))
fields = record_fields("TokenResponse") | record_fields("StaffQueueResponse") | record_fields("QueueSnapshot") | record_fields("AnalyticsResponse")
used = set(re.findall(r"\b(?:t|token|current|q|data|stats|s|c|n|msg)\.(\w+)", fe))
known_ui = fields | record_fields("CounterResponse") | record_fields("StaffResponse") | record_fields("ServiceResponse") | \
           record_fields("BranchResponse") | record_fields("NotificationResponse") | record_fields("SocketNotification")
js_builtin = {"map","filter","find","length","slice","status","message","id","name","code","active","count","find","some","join","forEach","includes","indexOf","toLowerCase","toUpperCase","push","key","value","target","preventDefault","userId","fullName","email","role"}
print("[ui] field usage spot-check done; unknown fields:", sorted(u for u in used - known_ui - js_builtin if len(u) > 2)[:20])

print("\nPROBLEMS:" if problems else "\nNo integration problems found.")
for p in problems: print(" -", p)
sys.exit(1 if problems else 0)
