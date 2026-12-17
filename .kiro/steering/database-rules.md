DATABASE RULES (see docs/DATABASE-CONFIG.md)
1. Use the EXISTING PostgreSQL database "sunwai" (localhost:5432, owner sunwai_user). Do NOT create another database.
2. Connection comes ONLY from environment variables: DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD. JDBC URL pattern: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}. Never hardcode or print the password.
3. Before creating ANY table or column: show me the proposed Flyway migration SQL in the chat and WAIT for my explicit "approved". Then commit it.
4. No destructive SQL (DROP, TRUNCATE, DELETE without WHERE, ALTER that loses data) without my explicit approval.
5. Never modify database server configuration.
6. Use Flyway for every schema change. Never edit an applied migration; add a new one.
7. Least privilege: the app uses sunwai_user only. Document every schema change in docs/DATABASE-CHANGES.md.
