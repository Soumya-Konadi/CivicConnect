# CivicConnect

CivicConnect is a role-based civic issue reporting and resolution application. Citizens report issues with evidence and track progress; administrators assign and prioritize complaints; workers update progress and submit resolution evidence.

## Architecture

- **Frontend:** React, Vite, deployed as a Vercel static site.
- **Backend:** Java 21, Spring Boot, deployed as a Docker web service on Render.
- **Database:** TiDB Cloud Starter, using its MySQL-compatible protocol and required TLS.
- **Image storage:** Private Cloudflare R2 bucket. The backend returns short-lived signed image URLs after authorization.

The original Aiven MySQL target was replaced with TiDB Cloud Starter to honor the no-paid-services requirement. Aiven currently lists its MySQL Developer plan as paid. TiDB Starter is free within its monthly quota; exceeding the quota blocks new connections until it resets unless billing is enabled. Check the current [TiDB Starter limits and pricing](https://docs.pingcap.com/tidbcloud/select-cluster-tier/) before launch.

Render's Free web service sleeps after 15 minutes without traffic and its local filesystem is ephemeral. The public URL remains available, but a sleeping backend can take about a minute to wake. R2 is used so uploaded evidence survives restarts and redeploys. See [Render Free limitations](https://render.com/docs/free).

## Run locally

Requirements: Java 21, Maven 3.9+, Node.js, npm, and a MySQL-compatible database.

1. Use `.env.example` as a variable checklist and configure the values in your shell or IDE. Spring Boot does not load `.env` files automatically.
2. Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for your local database.
3. Generate a private JWT key locally (at least 32 random bytes) and set `JWT_SECRET`. Do not paste it into source files, GitHub, or chat.
4. In `frontend`, copy `.env.example` to `.env.development.local` if needed. The development Vite proxy forwards `/api` and `/uploads` to the backend.
5. Start the backend from `backend` with `mvn spring-boot:run`, then start the frontend from `frontend` with `npm ci` and `npm run dev`.

The local upload provider is the default. Cloud credentials are not required for local development.

## Configuration

| Variable | Purpose |
| --- | --- |
| `SPRING_DATASOURCE_URL` | JDBC URL; production TiDB URLs must use TLS and hostname verification. `DB_URL` is a local compatibility alias. |
| `SPRING_DATASOURCE_USERNAME` | Database user from the TiDB connection dialog. `DB_USERNAME` is a local compatibility alias. |
| `SPRING_DATASOURCE_PASSWORD` | Database password. `DB_PASSWORD` is a local compatibility alias. |
| `JWT_SECRET` | Required HMAC signing secret; never commit it. Render generates this value from `render.yaml`. |
| `CORS_ALLOWED_ORIGINS` | Comma-separated, exact frontend origins. Do not use `*`. |
| `APP_STORAGE_PROVIDER` | `local` for development or `r2` for production. |
| `APP_UPLOAD_DIR` | Local-only upload directory; defaults to `./uploads`. |
| `R2_ENDPOINT`, `R2_REGION`, `R2_BUCKET` | Private R2 endpoint, `auto` region, and bucket name. |
| `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY` | R2 bucket-scoped credentials; store only in Render's secret environment. |
| `R2_PRESIGNED_URL_TTL_SECONDS` | Lifetime of signed image URLs; defaults to one hour. |
| `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_PASSWORD` | Optional one-time admin creation or password rotation. Both must be set together. |
| `BOOTSTRAP_WORKER_EMAIL`, `BOOTSTRAP_WORKER_PASSWORD` | Optional one-time worker creation or password rotation. |
| `BOOTSTRAP_CITIZEN_EMAIL`, `BOOTSTRAP_CITIZEN_PASSWORD` | Optional citizen account creation or password rotation. |

Bootstrap credentials have no source-code defaults. If an account with the configured email already exists, its password is re-hashed with BCrypt. Remove each bootstrap email/password pair from Render after the first successful startup. Existing users and complaint records are not deleted.

## Deploy

### 1. Prepare GitHub

The repository is configured for public source hosting. The root `.gitignore` excludes environment files, build output, local uploads, database backups, and editor/plugin state. Review `git status` before pushing; never add a real `.env` file, SQL dump, or R2/API credential.

After signing in to GitHub, create a public repository and push the `main` branch. GitHub authentication and repository creation must happen in your browser/credential manager; do not send a token or password in chat.

From the project directory, review the candidate files, then commit and push after creating the empty GitHub repository:

```powershell
git status --short
git add -A
git status --short
git commit -m "Prepare CivicConnect for deployment"
git remote add origin https://github.com/<github-user>/<repository>.git
git push -u origin main
```

Confirm that environment files, uploaded images, and database dumps are absent from the staged file list before committing.

### 2. Create the free TiDB database

1. Create a **TiDB Cloud Starter, MySQL-compatible** instance in a nearby region (Singapore is a reasonable pairing with the Render region in `render.yaml`).
2. Keep the instance within the published free quota and do not enable pay-as-you-go if you require a hard $0 limit. Current Starter allowances and behavior are documented in the [TiDB plan guide](https://docs.pingcap.com/tidbcloud/select-cluster-tier/).
3. Create/select the `civicconnect` database and copy the connection host, port, user prefix, and password from TiDB's **Connect** dialog. Starter connections require TLS; Java's system trust store supports TiDB's public certificate chain. Use `sslMode=VERIFY_IDENTITY` in the JDBC URL.
4. In TiDB's public-endpoint firewall, allow the outbound CIDR ranges shown for the deployed Render service under **Connect → Outbound**. Do not open the database to all IP addresses.

### 3. Preserve existing database records

The existing local MySQL database is not changed by deployment preparation. Before deploying, take a logical backup to a location **outside this repository**, then import it into the new, empty TiDB database without `DROP` statements. Keep the local database and backup until row counts and application behavior are verified. TiDB Starter does not provide the paid-plan migration service; use a MySQL-compatible dump/import client and review any unsupported MySQL-specific statements before importing.

If existing admin or worker accounts are included in the backup, set the matching `BOOTSTRAP_*_EMAIL` and a newly generated password in Render before the first start. This rotates those existing hashes without deleting their user records. Never commit or share the dump; it may contain personal complaint data and password hashes.

### 4. Create private image storage

1. Create a **private** Cloudflare R2 bucket and a bucket-scoped API token with object read/write access. Do not enable public bucket access.
2. Use the account's R2 endpoint, bucket name, region `auto`, access key ID, and secret access key as Render environment variables.
3. Copy existing files from `backend/uploads` to the bucket prefix `uploads/` using an S3-compatible client configured with the R2 endpoint. This preserves current database image paths such as `/uploads/<filename>`; the backend signs those object keys when serving complaint DTOs.
4. Keep R2 usage within the monthly free allowance: currently 10 GB-month storage, 1 million Class A requests, and 10 million Class B requests. Check [R2 pricing and limits](https://developers.cloudflare.com/r2/pricing/) regularly; usage beyond the free allowance can be billed.

### 5. Deploy the backend to Render

1. In Render, create a **Blueprint** from the GitHub repository and select the `render.yaml` at the repository root.
2. Supply `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `CORS_ALLOWED_ORIGINS`, and the R2 settings when prompted. Use `http://localhost:5173` for the initial CORS value; replace it with the Vercel production origin after deploying the frontend. Use the JDBC URL format shown by TiDB with `sslMode=VERIFY_IDENTITY`; do not embed the database password in the URL.
3. Set `BOOTSTRAP_ADMIN_EMAIL` and a new `BOOTSTRAP_ADMIN_PASSWORD` to create the first admin or rotate a migrated admin's password. Render generates `JWT_SECRET` from the Blueprint. Remove both bootstrap values after the first successful startup. Optional worker/citizen bootstrap values can be added in Render only if needed.
4. Confirm the Render health endpoint responds at `https://<render-service>.onrender.com/api/health`.

The Blueprint uses Render Free. It has no persistent local disk; production image uploads therefore require the R2 configuration above.

### 6. Deploy the frontend to Vercel

1. Import the GitHub repository in Vercel and set **Root Directory** to `frontend`.
2. Use `npm run build` and output directory `dist`. `frontend/vercel.json` provides the React Router fallback.
3. Set the Vercel production environment variable `VITE_API_URL` to `https://<render-service>.onrender.com/api`, then deploy.
4. Copy the resulting Vercel production origin (for example, `https://<project>.vercel.app`) into Render's `CORS_ALLOWED_ORIGINS`. Redeploy the backend after changing it.

`VITE_API_URL` is public build configuration, not a secret. Do not put database, JWT, or R2 credentials in Vercel frontend variables.

## Verification

- Backend tests: `cd backend; mvn clean test`
- Frontend lint: `cd frontend; npm run lint`
- Frontend production build: `cd frontend; npm run build`
- Backend health: `GET /api/health`

After deploying, test citizen registration, complaint image upload and tracking, admin assignment/priority, worker evidence upload and resolution, feedback, and role-based access. Check Render logs, TiDB usage, and R2 usage without copying secrets into logs or issue reports.
