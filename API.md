# API contract
| Method | Endpoint | Access |
|---|---|---|
| POST | /tickets | CUSTOMER, subject and description required |
| GET | /tickets | Own tickets, or all for AGENT |
| GET | /tickets/{id} | Owner or AGENT |
| POST | /tickets/{id}/resolve | AGENT only |
401 means no valid token, 403 means insufficient access, 400 invalid payload, 404 unknown ticket.

Start Keycloak and wait until http://localhost:8180/realms/helpdesk/.well-known/openid-configuration is available. Start the API. Use this **local-only** development flow:

    TOKEN=$(curl -fsS http://localhost:8180/realms/helpdesk/protocol/openid-connect/token \
      -d grant_type=password -d client_id=helpdesk-client -d username=alice -d password=demo-only | python3 -c 'import json,sys;print(json.load(sys.stdin)["access_token"])')
    curl -i -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
      -d '{"subject":"Laptop","description":"Login problem"}' http://localhost:8080/tickets
    curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8080/tickets

Use bob or agent as the username to test access; all local accounts use demo-only. Never log real tokens. Use Authorization Code + PKCE for a real interactive client.
