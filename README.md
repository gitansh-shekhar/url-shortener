# Linklytics

The React app runs on Vite and proxies API calls and short links to Spring Boot. Use Node 22.19 or newer and a JDK that supports Java 21. The Maven wrapper is included.

## Start locally on Windows

Run these commands in separate PowerShell terminals from the repository root.

**API**

```powershell
Set-Location url-shortener-sb
.\mvnw.cmd spring-boot:run
```

**Web app**

```powershell
Set-Location url-shortener-react
npm ci
npm run dev -- --host 127.0.0.1 --strictPort
```

Open [Linklytics](http://127.0.0.1:5173/). Paste an HTTP or HTTPS URL, then create an account or log in. The dashboard lists your links. Open a short link in a new tab, then return to the dashboard or click **Refresh** to update the charts.

The default H2 database persists in `url-shortener-sb/data/`. Without `JWT_SECRET`, the API generates a new signing key at startup. Restarting the API signs users out but retains their links. Local addresses work only on the machine running the app.

## Configuration

Set environment variables before starting Spring Boot. To use MySQL, create the schema first, then set `DB_URL` (for example `jdbc:mysql://localhost:3306/url_shortener_db`), `DB_USERNAME` and `DB_PASSWORD`. Hibernate updates the schema at startup. Back up existing databases first and check for duplicate email addresses or short codes before applying unique constraints.

For a shared deployment, set `JWT_SECRET` to a stable random secret of at least 32 bytes. Set `FRONTEND_ORIGIN` to the web app origin when using a separate API host. Keep credentials out of Vite variables.

Vite development and preview servers forward `/api/` and `/s/` to port 8080. For production, proxy both paths to Spring Boot before the SPA fallback, or set `VITE_BACKEND_URL` to the public API origin at build time. A dedicated short domain can optionally be configured with `VITE_REACT_SUBDOMAIN` and must route `/{code}` to the redirect service.

## Checks

- In `url-shortener-sb`, run `.\mvnw.cmd test`. The HTTP integration tests use an isolated in-memory database.
- In `url-shortener-react`, run `npm run lint` and `npm run build`. Run `npm run preview` to serve the build locally with the API running.
