# MycoTech — Farm Intelligence System

An AI-assisted mushroom farming management system: a Flutter client, a Spring Boot
(JHipster) backend on PostgreSQL/Supabase, and a standalone Flask + TensorFlow
microservice for photo classification and demand forecasting.

The three parts are independently deployed and only ever talk to each other through
the Flutter client — the backend and the AI service never call one another directly.

```
mycotech/
├── lib/            Flutter app source (screens, state, services)
├── test/           Flutter unit / widget tests
├── android/ ios/ web/ windows/ linux/ macos/   platform shells
├── backend/        Spring Boot (JHipster) REST API
└── Training_Data/  Flask AI microservice + model training script
```

## Getting the project

If you received this as a Google Drive link rather than a git clone:

1. **Download the zip.**
   - Open **`<INSERT GOOGLE DRIVE LINK HERE>`** in a browser.
   - Click **Download** (top right, or right-click the file → Download). Drive can't
     virus-scan files this large, so you'll get an interstitial page with a plain
     **Download anyway** button — that's expected, not a warning about the file
     itself.
   - Wait for the `.zip` to finish downloading before extracting it — a partial
     download will fail to extract or extract incompletely with no clear error.

2. **Extract it.**
   - **Windows**: right-click the downloaded `.zip` → **Extract All…** → choose a
     destination → Extract.
   - **macOS**: double-click the `.zip`.
   - **Linux**: `unzip mycotech.zip`.
   - Extract somewhere with a short path (e.g. `C:\Dev\mycotech`, not deep inside
     `Documents\...\Downloads\...`) — the backend's Gradle cache and the AI
     service's Python virtual environment both create deeply nested folder names
     that can exceed Windows' default 260-character path limit if you extract
     several folders deep.
   - Avoid extracting directly inside a OneDrive/Dropbox/Google Drive–synced
     folder — those tools trying to sync `node_modules`, `.venv`, and Gradle's
     cache while you're actively building tends to cause file-lock errors.

3. **Confirm you got everything.** After extracting you should see the layout
   shown above — `lib/`, `backend/`, `Training_Data/`, and the platform folders
   all as siblings under one `mycotech/` folder. If `backend/` or `Training_Data/`
   is missing, the zip was partial — re-download it.

From here, follow [Prerequisites](#prerequisites) and
[Quick start](#quick-start-all-three-services-default-local-config) below.

## ⚠️ Before you do anything else

`backend/src/main/resources/config/application-dev.yml` currently has a **real,
working Supabase database password committed in plain text**, and
`application-secret-samples.yml` (despite its name) is the **actual JWT signing
secret** the `dev` profile loads. Anyone with read access to this repository can
connect to that database or forge valid login tokens against a server using these
defaults.

Before sharing, publishing, or submitting this repository anywhere:

1. Rotate the Supabase database password from the Supabase dashboard.
2. Replace the values in `application-dev.yml` with environment-variable
   placeholders (see [Backend setup](#2-backend-spring-boot--postgresql--supabase)
   below — `application-supabase.yml` already does this correctly; `application-dev.yml`
   just needs to stop hardcoding real values).
3. Generate a fresh `jhipster.security.authentication.jwt.base64-secret` and move it
   out of a committed file (an environment variable or a secrets manager, not git).

None of this blocks running the project locally for development — it's a "before this
leaves your machine" step, not a "before you can start" step.

## Prerequisites

| Tool | Version used in this project | Needed for |
|---|---|---|
| [Flutter SDK](https://docs.flutter.dev/get-started/install) | ^3.11.5 (Dart bundled) | The client app |
| JDK | 21 | The backend |
| [Gradle](https://gradle.org/) | 8.14, via the bundled `./gradlew` wrapper — no separate install | Building/running the backend |
| PostgreSQL | any recent version, or a [Supabase](https://supabase.com/) project | Backend data storage |
| Python | 3.12 | The AI microservice |
| Git | — | Cloning, Liquibase changelog history |

Platform-specific, only if you're building for that target:

- **Android**: Android Studio + an Android SDK/emulator.
- **Windows desktop**: Visual Studio 2022 with the "Desktop development with C++"
  workload (`flutter doctor` will tell you if this is missing).
- **iOS/macOS**: Xcode, on a Mac.

## Quick start (all three services, default local config)

```bash
# 1. Backend — from mycotech/backend
./gradlew
# → runs on http://localhost:8080, dev profile, admin/admin login

# 2. AI microservice — from mycotech/Training_Data, in a second terminal
python -m venv .venv
.venv/Scripts/activate        # .venv/bin/activate on macOS/Linux
pip install -r requirements.txt
python api_server.py
# → runs on http://localhost:5001

# 3. Flutter app — from mycotech, in a third terminal
flutter pub get
flutter run -d chrome         # or: -d windows / -d <android-device-id>
```

That's enough to get the full system running against the shared dev database
already configured in `application-dev.yml` (see the security note above about why
that's a short-term-only arrangement).

---

## 1. Flutter client

```bash
cd mycotech
flutter pub get
flutter run -d chrome     # web
flutter run -d windows    # Windows desktop (needs Visual Studio, see above)
flutter run                # picks a connected/attached device or emulator
```

### Pointing it at a different backend or AI service

By default the app resolves URLs based on platform:

| Platform | Backend default | AI service default |
|---|---|---|
| Android emulator | `http://10.0.2.2:8080` | `http://10.0.2.2:5001` |
| Web / Windows / other | `http://localhost:8080` | `http://localhost:5001` |

Override any of these at launch with `--dart-define`:

```bash
flutter run -d chrome \
  --dart-define=API_BASE_URL=https://your-backend.example.com \
  --dart-define=AI_API_BASE_URL=https://your-ai-service.example.com \
  --dart-define=API_USERNAME=admin \
  --dart-define=API_PASSWORD=admin
```

`API_USERNAME` / `API_PASSWORD` default to `admin` / `admin`, matching the backend's
seeded account — change both together if you change the backend's credentials.

### Tests

```bash
flutter analyze     # static analysis
flutter test        # unit + widget tests (offline queue, restock-alert logic, app shell)
```

## 2. Backend (Spring Boot + PostgreSQL / Supabase)

Generated with JHipster 9.1.0. From `mycotech/backend`:

```bash
./gradlew                          # dev profile, default port 8080
```

The `dev` profile group automatically also activates `secret-samples` (JWT secret)
and `api-docs` (OpenAPI docs at `/v3/api-docs`).

### Using your own database

`application-supabase.yml` is a ready-made profile that reads its datasource
entirely from environment variables — layer it on top of `dev` so it overrides the
hardcoded values there:

```bash
export SUPABASE_JDBC_URL="jdbc:postgresql://<host>:5432/postgres?sslmode=require"
export SUPABASE_DB_USER="postgres"          # optional, defaults to "postgres"
export SUPABASE_DB_PASSWORD="<your-password>"
export SUPABASE_DB_POOL_SIZE=5              # optional, defaults to 5

./gradlew bootRun --args='--spring.profiles.active=dev,supabase'
```

Liquibase runs automatically on startup and creates/updates every table — no manual
migration step needed. Migration files live in
`src/main/resources/config/liquibase/changelog/`; add new ones there rather than
editing an already-applied changeset.

### Auth

- `POST /api/authenticate` with `{"username": "admin", "password": "admin", "rememberMe": true}`
  returns a JWT (`id_token`).
- Send it back as `Authorization: Bearer <token>` on every other request.
- The `admin` account is seeded by Liquibase; it's the **only** account this system
  uses — see the [user manual](#user-manual) for why.

### Tests

```bash
./gradlew test              # unit tests (excludes *IT integration tests)
./gradlew compileTestJava   # confirms the *IT tests at least compile
```

`./gradlew integrationTest` currently reports `NO-SOURCE` for every `*IT` class —
a pre-existing Gradle wiring gap in this project, not specific to any one test.
The equivalent behavior is covered by hitting the running server directly instead
(see `Training_Data/full_system_test.py` for an example of that approach).

### Building for production

```bash
./gradlew -Pprod clean bootJar
java -jar build/libs/*.jar
```

## 3. AI microservice (Flask + TensorFlow)

From `mycotech/Training_Data`:

```bash
python -m venv .venv
.venv/Scripts/activate      # .venv/bin/activate on macOS/Linux
pip install -r requirements.txt
python api_server.py        # runs on http://localhost:5001, debug reloader on
```

Needs `mushroom_model.keras` and `class_indices.json` in the same directory (both
already checked in) — the service won't start without them.

### Endpoints

| Route | Method | Body | Returns |
|---|---|---|---|
| `/scan` | POST | `multipart/form-data`, field `image` | Classification result, or `{"status": "low_quality"}` if the photo is too blurry (Laplacian variance < 15.0) |
| `/predict-demand` | POST | `{"history": [{"date": "...", "actualQuantityKg": ...}, ...]}` | `{predicted_kg, trend, confidence, data_points_used}` |

Classification confidence gates: below 50% → `not_mushroom`, 50–75% → `low_confidence`,
above 75% → `recognized` with a genus, safety label (edible/toxic/varies), and warning
text.

### Retraining the model

```bash
python train_model.py
```

Expects a `train/<Genus>/<edible|toxic>/*.jpg` folder structure (already populated)
and writes a new `mushroom_model.keras` + `class_indices.json`.

### Tests

```bash
pytest test_api_server.py -v   # blur detection + forecast math, no server needed
```

---

## Deployment

A live public demo, so it's reachable without you running anything locally:
**[Vercel](https://vercel.com)** hosts the Flutter web build (static, free),
**[Railway](https://railway.app)** hosts the backend and the AI microservice (each
needs a persistent process, which rules out pure-serverless hosts like Vercel for
these two — Spring Boot is a long-running JVM, and the AI service needs its
TensorFlow model kept loaded in memory), and **Supabase** already hosts the
database, so there's nothing new to stand up there.

Do the security fixes in **"Before you do anything else"** above *first* —
deploying with the credentials currently baked into `application-dev.yml` means a
live, internet-reachable server using them, which is a strictly worse position than
those same credentials sitting in a private repo.

### 1. Backend → Railway

`backend/Dockerfile` is already set up for this (multi-stage build, listens on
`$PORT` if the host sets one, `8080` otherwise).

1. In Railway, **New Project → Deploy from GitHub repo** (or `railway up` from the
   CLI), pointing the service's root directory at `backend/`. Railway will find the
   Dockerfile automatically.
2. Set these environment variables on the service:

   | Variable | Value |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `prod,supabase` |
   | `SUPABASE_JDBC_URL` | `jdbc:postgresql://<your-supabase-host>:5432/postgres?sslmode=require` |
   | `SUPABASE_DB_USER` | your Supabase database user (Project Settings → Database) |
   | `SUPABASE_DB_PASSWORD` | your (rotated) Supabase database password |
   | `JHIPSTER_SECURITY_AUTHENTICATION_JWT_BASE64_SECRET` | a fresh secret — generate one with `openssl rand -base64 64 \| tr -d '\n'` |
   | `MYCOTECH_ALLOWED_ORIGINS` | your Vercel URL once you have it (step 3) — leave as `http://localhost:3000` for now and come back to this |

3. Deploy. Railway gives you a public URL like `https://mycotech-backend.up.railway.app`.
   Confirm it's actually up: `curl https://<that-url>/management/health` should
   return `200`.

### 2. AI microservice → Railway

Same project, **add a second service**, root directory `Training_Data/` — it picks
up `Training_Data/Dockerfile` the same way. No environment variables are required;
the service is stateless. You'll get a second URL, e.g.
`https://mycotech-ai.up.railway.app`.

> TensorFlow needs real memory to load the model — if the service crashes or times
> out on Railway's free trial allowance, it's almost always a memory limit, not a
> code problem. Bumping the service's memory limit (a paid tier) fixes it.

### 3. Frontend → Vercel

Build locally with both URLs from above baked in, then deploy just the static
output:

```bash
cd mycotech
flutter build web --release \
  --dart-define=API_BASE_URL=https://mycotech-backend.up.railway.app \
  --dart-define=AI_API_BASE_URL=https://mycotech-ai.up.railway.app

cd build/web
vercel --prod
```

(`vercel` here is the [Vercel CLI](https://vercel.com/docs/cli) — `npm i -g vercel`,
then `vercel login`, if you don't have it yet.) Deploying the already-built
`build/web` folder directly, rather than pointing Vercel at the repo, avoids needing
the Flutter SDK inside Vercel's build environment at all. Vercel gives you a URL
like `https://mycotech.vercel.app`.

### 4. Connect them

Go back to the Railway backend service and update `MYCOTECH_ALLOWED_ORIGINS` to
your actual Vercel URL, then redeploy/restart that service — until this is set, the
browser will block every request from the deployed frontend with a CORS error, even
though the backend itself is reachable. The AI service doesn't need this step; it
already allows any origin (`CORS(app)` with no restrictions in `api_server.py` —
fine here since that endpoint doesn't touch the database or require auth).

### 5. Verify

Open the Vercel URL. It should sign in automatically and load the Dashboard. If it
instead shows "Backend connection needed", it's almost always the CORS origin from
step 4 — check the browser console for the exact blocked-origin error.

### Deploying the app itself (not just the web build)

The same `--dart-define` flags apply to any platform build, so an Android or
Windows build can point at the same deployed backend/AI service:

```bash
flutter build apk --release --dart-define=API_BASE_URL=... --dart-define=AI_API_BASE_URL=...
flutter build windows --release --dart-define=API_BASE_URL=... --dart-define=AI_API_BASE_URL=...
```

The APK can be sideloaded directly; the Windows build produces an `.exe` plus
supporting DLLs under `build/windows/x64/runner/Release/` that can be zipped and
shared as-is.

### Other hosts

Railway isn't the only option — Render and Fly.io both work the same way (point
them at `backend/Dockerfile` / `Training_Data/Dockerfile`, set the same environment
variables); the Dockerfiles here aren't Railway-specific. Render in particular
requires a Dockerfile (or a natively-supported language) to deploy a Java service at
all, which these already satisfy.

---

## Whole-system integration tests

`Training_Data/full_system_test.py` exercises both live services end to end — real
HTTP calls, real database writes (cleaned up after), no mocks. Run it with both the
backend and the AI service already up:

```bash
cd Training_Data
python full_system_test.py
```

## Troubleshooting

| Symptom | Likely cause |
|---|---|
| App shows "Backend connection needed" | Backend isn't running, or `API_BASE_URL` points somewhere unreachable |
| `MissingPluginException` on export/sync | You're on a very old checkout — export and the offline queue were moved off `path_provider` (no web support) onto `share_plus`/`shared_preferences`; make sure `flutter pub get` has run |
| Android emulator can't reach the backend | Use `10.0.2.2`, not `localhost` — the emulator has its own loopback; this is handled automatically unless you've overridden `API_BASE_URL` |
| `flutter build windows` fails with "Unable to find suitable Visual Studio toolchain" | Install Visual Studio 2022 with the C++ desktop workload |
| Backend PATCH/PUT returns 400 "Failed to read request" | Usually an invalid enum value — check `TaskStatus` (`TODO`/`IN_PROGRESS`/`DONE`/`CANCELLED`) and `BatchStatus` (`PLANNED`/`ACTIVE`/`ON_HOLD`/`COMPLETED`/`DISCARDED`) |
| Backend throws a Hikari "Connection is not available" timeout | Transient — usually the Supabase-hosted database took a moment to wake up or reconnect; retrying the same request generally succeeds |

## User manual

For how to actually use the app once it's running — every screen, every workflow —
see the [MycoTech User Manual](https://claude.ai/code/artifact/60d64585-6242-4106-94e4-3919c11e600c).
