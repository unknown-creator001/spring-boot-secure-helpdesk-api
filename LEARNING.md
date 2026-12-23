# Study guide
1. Inspect the local realm. Decode a synthetic JWT locally (decoding is NOT verification). Identify iss, aud, sub, expiration and roles.
2. Trace the security filter chain. Distinguish 401 (authentication) and 403 (authorization). Explain why sessions are disabled for a bearer-only API.
3. Implement role claim mapping; unknown roles and missing claims must grant no permissions. Run the mapping test.
4. Implement get/resolve ownership checks. Write a test where Alice cannot see Bob's ticket even if she knows its UUID.
5. Explore validation and error responses. Why should clients never supply the owner? Exercise: return 404 rather than 403 for foreign tickets and discuss disclosure tradeoffs.
6. Run real Keycloak manually, then compare with MockMvc's jwt helper. The helper tests authorization, NOT signature or issuer verification. Add signed-token integration tests as a stretch exercise.
7. Add persistence and auditing; do not log token contents. Explain CSRF risks if authentication changes to cookie-based.
Exit criteria: explain authentication vs authorization, issuer/audience, RBAC vs ownership, and demonstrate negative security tests.
