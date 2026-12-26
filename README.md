# Linklytics

**[Open the live app](https://url-shortener-bygitansh.netlify.app/)** · [Screenshots](#screenshots) · [Deployment](#deployment) · [Run locally](#run-locally)

Linklytics turns long URLs into shareable links and shows how often people open them. Anyone can follow a short link. Only its owner can see the click history.

## Try it

1. Paste an HTTP or HTTPS URL into the [shortener](https://url-shortener-bygitansh.netlify.app/) and select **Shorten URL**. Sign up or log in if prompted. The app keeps your destination through sign-in.
2. Copy the new link from **My links** and open it in another tab. The browser should land on the original page.
3. Return to the [dashboard](https://url-shortener-bygitansh.netlify.app/dashboard) and select **Refresh**. View daily clicks across all links or select **Analytics** on one link to view the last 7 or 30 days.

## Screenshots

Select any screenshot from the live app to view it at full size.

| Homepage | Login |
| :---: | :---: |
| [![Homepage with the URL shortener and three steps for sharing and tracking links](docs/screenshots/homepage.jpg)](docs/screenshots/homepage.jpg) | [![Login form with email and password fields and a sign-up link](docs/screenshots/login.jpg)](docs/screenshots/login.jpg) |
| **Dashboard** | **Per-link analytics** |
| [![My links dashboard with a seven-day click chart and saved links](docs/screenshots/dashboard.jpg)](docs/screenshots/dashboard.jpg) | [![Expanded analytics showing daily clicks for one saved link over seven days](docs/screenshots/analytics.jpg)](docs/screenshots/analytics.jpg) |

## Deployment

| Platform | Role in Linklytics |
| --- | --- |
| GitHub | Stores the [React frontend](url-shortener-react/) and [Spring Boot API](url-shortener-sb/) in one repository. Netlify builds the frontend from `main`. |
| Netlify | Builds the React app with Vite and serves the generated HTML, CSS, JavaScript, and images. |
| Docker Hub | Stores the [backend container image](https://hub.docker.com/r/gitanshshekhar/url-shortener-sb) that Render pulls. |
| Render | Runs the Java 21 Spring Boot service. It authenticates users, creates short codes, redirects visitors, and serves analytics. |
| Neon | Hosts the PostgreSQL database. Spring Data JPA stores user accounts, URL mappings, and timestamped click events there. |

### From a share to a click

When you create a link, the React app sends the destination to `POST /api/urls/shorten` with your login token. The API saves an eight-character code and the destination in PostgreSQL.

Shared links use the Render domain. When a visitor opens `/s/{code}`, Spring Boot records the click and returns an HTTP `302` redirect to the destination. The visitor can follow the link without loading the dashboard. The dashboard reads daily counts from the API and plots them with Chart.js.

### Backend deployment

1. Create a PostgreSQL database on Neon and obtain its JDBC connection details.
2. Package the Spring Boot application in a Java 21 Docker image and push it to Docker Hub. The live service uses `docker.io/gitanshshekhar/url-shortener-sb:latest`.
3. Create a Render web service from the image. The application listens on port `8080`. Set the following variables in Render, then deploy.

| Render variable | Value |
| --- | --- |
| `DATABASE_URL` | Neon JDBC URL, for example `jdbc:postgresql://<host>/<database>?sslmode=require` |
| `DATABASE_USERNAME` | Neon database role |
| `DATABASE_PASSWORD` | Password for that role |
| `DRIVER_CLASS_NAME` | `org.postgresql.Driver` |
| `jWT_SECRET` | A stable, randomly generated signing secret of at least 32 bytes |
| `FRONTEND_URL` | `https://url-shortener-bygitansh.netlify.app` |

The lowercase **j** in `jWT_SECRET` matches [application.properties](url-shortener-sb/src/main/resources/application.properties). Keep the database credentials and signing key on the server. For another deployment, set `FRONTEND_URL` to that site's exact origin without a trailing slash so Spring allows browser requests from it.

### Frontend deployment

Import the GitHub repository into Netlify and use these settings.

| Netlify setting | Value |
| --- | --- |
| Production branch | `main` |
| Base directory | `url-shortener-react` |
| Build command | `npm run build` |
| Publish directory | `dist` |
| Environment variable `VITE_BACKEND_URL` | `https://url-shortener-sb-latest-rmzr.onrender.com` |

The publish directory is relative to the base directory. Netlify serves `url-shortener-react/dist`, with `index.html` at the site root. The [redirect rule](url-shortener-react/public/_redirects) sends requests for routes such as `/register` to React Router so a page refresh works.

For frontend updates, push changes to `main`. For backend updates, push a new image to Docker Hub and deploy that image on Render. If the API address changes, update `VITE_BACKEND_URL` and rebuild the frontend.

## Run locally

Use JDK 21 and Node.js 22.19 or newer with npm. The repository includes the Maven wrapper. The following PowerShell example uses a local H2 file so you can try the app without a Neon account.

### Start the API

From the repository root, run these commands in the first terminal.

```powershell
Set-Location url-shortener-sb
$env:DATABASE_URL = 'jdbc:h2:file:./data/linklytics'
$env:DATABASE_USERNAME = 'sa'
$env:DATABASE_PASSWORD = 'local-dev-only'
$env:DRIVER_CLASS_NAME = 'org.h2.Driver'
$env:FRONTEND_URL = 'http://127.0.0.1:5173'
$key = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($key)
$rng.Dispose()
$env:jWT_SECRET = [Convert]::ToBase64String($key)
.\mvnw.cmd spring-boot:run
```

The H2 file persists under `url-shortener-sb/data/`. Use the same database password on subsequent runs. Generating a new signing key invalidates previous login tokens.

### Start the web app

Open a second terminal at the repository root. Leave `VITE_BACKEND_URL` empty in the frontend environment for local development. [Vite](url-shortener-react/vite.config.js) forwards `/api/` and `/s/` to the local API on port 8080.

```powershell
Set-Location url-shortener-react
npm ci
npm run dev -- --host 127.0.0.1 --strictPort
```

Open [Linklytics locally](http://127.0.0.1:5173/). Links generated with this local address work on your machine.

### Checks

- **Backend** — With the API environment above, run `.\mvnw.cmd test` in `url-shortener-sb`. The [integration tests](url-shortener-sb/src/test/java/com/url/shortener/UrlShortenerSbApplicationTests.java) use an in-memory database to check authentication, redirects, click counts, and access to private analytics.
- **Frontend** — Run `npm run lint` and `npm run build` in `url-shortener-react`. Check that `dist/index.html` and `dist/_redirects` exist before publishing.
