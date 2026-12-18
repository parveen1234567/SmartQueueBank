import json, re, uuid
from api_spec import EP
OUT = __import__("os").path.abspath(__import__("os").path.join(__import__("os").path.dirname(__import__("os").path.abspath(__file__)), "..", ".."))

# ---------- Postman collection ----------
def item(folder, name, method, path, role, desc, body, resp, status):
    url_path = path.replace("{id}", "1").replace("{serviceId}", "1").replace("{branchId}", "1")
    raw = "{{baseUrl}}" + url_path
    q = []
    if "?" in url_path:
        p, qs = url_path.split("?", 1)
        q = [{"key": k, "value": v} for k, v in (x.split("=") for x in qs.split("&"))]
        url_path = p
    parts = [s for s in url_path.strip("/").split("/")]
    req = {"method": method, "header": [{"key": "Content-Type", "value": "application/json"}],
           "url": {"raw": raw, "host": ["{{baseUrl}}"], "path": parts, "query": q}, "description": f"{role}. {desc}"}
    if body is not None:
        req["body"] = {"mode": "raw", "raw": json.dumps(body, indent=2), "options": {"raw": {"language": "json"}}}
    ev = []
    if path in ("/api/auth/login", "/api/auth/register"):
        ev = [{"listen": "test", "script": {"type": "text/javascript", "exec": [
            "const r = pm.response.json();", "if (r.token) { pm.collectionVariables.set('jwt', r.token); }"]}}]
    if role == "Public":
        req["auth"] = {"type": "noauth"}
    return {"name": name, "event": ev, "request": req}

folders = {}
for e in EP:
    folders.setdefault(e[0], []).append(item(*e))
coll = {
    "info": {"name": "Smart Queue - Bank Token & Queue Management", "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json",
             "description": "Run 'Login' first. The JWT is stored in the collection variable {{jwt}} and sent as a Bearer token. "
                            "Use the Login request body to switch between customer, staff and admin."},
    "auth": {"type": "bearer", "bearer": [{"key": "token", "value": "{{jwt}}", "type": "string"}]},
    "variable": [{"key": "baseUrl", "value": "http://localhost:8080"}, {"key": "jwt", "value": ""}],
    "item": [{"name": k, "item": v} for k, v in folders.items()],
}
# Add handy login variants
logins = [("Login as ADMIN", "admin@smartqueue.com", "Admin@123"), ("Login as STAFF (Counter 1)", "staff1@smartqueue.com", "Staff@123"),
          ("Login as CUSTOMER", "customer@smartqueue.com", "Customer@123")]
auth_items = coll["item"][0]["item"]
for n, em, pw in logins:
    auth_items.append(item("Authentication", n, "POST", "/api/auth/login", "Public", "Quick login for testing.", {"email": em, "password": pw}, {}, 200))
json.dump(coll, open(f"{OUT}/documentation/SmartQueue.postman_collection.json", "w"), indent=2)

# ---------- API documentation markdown ----------
md = ["# Smart Queue - REST API Documentation", "",
      "Base URL: `http://localhost:8080`. Send `Authorization: Bearer <JWT>` on every request except those marked *Public*.", "",
      "Errors use one JSON shape:", "", "```json",
      json.dumps({"timestamp": "2026-12-13T10:15:00", "status": 400, "error": "Bad Request", "message": "Validation failed",
                  "fieldErrors": {"email": "Enter a valid email address"}}, indent=2), "```", "",
      "| Status | Meaning |", "|---|---|", "| 400 | Validation error or invalid state change |", "| 401 | Missing/invalid JWT or bad credentials |",
      "| 403 | Role not allowed or not the owner of the resource |", "| 404 | Resource not found |",
      "| 409 | Conflict: duplicate data, active token already exists, concurrent update |", ""]
cur = None
for folder, name, method, path, role, desc, body, resp, status in EP:
    if folder != cur:
        md += [f"## {folder}", ""]; cur = folder
    md += [f"### {name}", "", f"`{method} {path}`", "", f"- **Access:** {role}", f"- **Description:** {desc}", f"- **Success status:** {status}", ""]
    if body is not None:
        md += ["Request body:", "", "```json", json.dumps(body, indent=2), "```", ""]
    md += ["Response:", "", "```json", json.dumps(resp, indent=2), "```", ""]
md += ["## WebSocket (STOMP)", "",
       "Endpoint: `ws://localhost:8080/ws` (native WebSocket). Send the JWT in the STOMP CONNECT header `Authorization: Bearer <JWT>`.", "",
       "| Destination | Who | Payload |", "|---|---|---|",
       "| `/topic/queue/{branchId}/{serviceId}` | any logged-in user | `QueueSnapshot` (waiting count, now serving, next tokens) |",
       "| `/topic/staff/{branchId}` | STAFF, ADMIN | `QueueEvent` {type, branchId, serviceId, tokenId, tokenNumber} |",
       "| `/topic/customer/{userId}` | the customer with that id only | `SocketNotification` {type, message, tokenId, tokenNumber} |", ""]
open(f"{OUT}/documentation/API_DOCUMENTATION.md", "w").write("\n".join(md))
print(len(EP), "endpoints documented")
