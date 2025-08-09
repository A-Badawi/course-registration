# University Course Registration (Java + MySQL)

A mini real-world project demonstrating relational DB concepts with Java (JDBC):
- Normalization (3NF), M:N relationships via junction tables
- Primary/foreign keys, UNIQUE constraints, indexes
- INNER/LEFT JOIN, GROUP BY + HAVING
- Transactions (commit/rollback)
- Triggers
- “Check before insert” and idempotent upserts

## Stack
- Java 17/21, Maven
- MySQL 8 (Docker)
- IntelliJ IDEA

## Run MySQL (Docker)
```bash
docker run --name mysql8 \
  -e MYSQL_ROOT_PASSWORD=pass \
  -e MYSQL_DATABASE=university_db \
  -p 3306:3306 \
  -d mysql:8.4
