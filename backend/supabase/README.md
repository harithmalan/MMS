# MycoTech Supabase Setup

This backend is a JHipster Spring Boot API. Let the backend create the schema with Liquibase, then import `starter_data.sql` in the Supabase SQL editor.

## 1. Supabase JDBC values

Use Supabase project settings -> Database -> Connection string -> JDBC.

PowerShell example:

```powershell
$env:SUPABASE_JDBC_URL="jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require"
$env:SUPABASE_DB_USER="postgres.your-project-ref"
$env:SUPABASE_DB_PASSWORD="your-database-password"
```

## 2. Run backend against Supabase

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=dev,supabase"
```

## 3. Import starter data

After the backend starts once and Liquibase finishes, open Supabase SQL editor and run:

```sql
-- backend/supabase/starter_data.sql
```

## 4. Run Flutter

Desktop/web:

```powershell
flutter run --dart-define=API_BASE_URL=http://localhost:8080 --dart-define=API_USERNAME=admin --dart-define=API_PASSWORD=admin
```

Android emulator:

```powershell
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080 --dart-define=API_USERNAME=admin --dart-define=API_PASSWORD=admin
```
