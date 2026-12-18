# SafeHome – Smart Home Service Management System

**Advanced Java Programming (BCS525C) – Project Based Learning**
SJC Institute of Technology · Dept. of CSE · Guide: Dr. Ajay N

| Name | USN |
|---|---|
| Anusha S | 1SJ24CS012 |
| D N Harshita | 1SJ24CS025 |
| D Athiya Firdos | 1SJ24CS030 |
| Syed Imadulla | 1SJ24CS151 |

SafeHome is a **website** built with Servlets, JSP and JDBC. Customers register, book home services
(electrical, plumbing, CCTV, smart locks, AC, etc.), track bookings, rate technicians and control their
smart devices (lights, fan, AC, door lock, camera, geyser). Admins assign technicians and manage everything.

---

## 1. Requirements

* **JDK 11 or newer** (17 or 21 recommended)
* **Apache Maven 3.6+** (or Eclipse / IntelliJ, which include Maven)
* Internet the first time (Maven downloads Jetty, H2 and the servlet API)

No database installation is needed. An embedded **H2** database is created automatically in
`~/safehome/` (your home folder) with demo data.

## 2. Run the website

```bash
cd SafeHome
mvn jetty:run
```

Open **http://localhost:9090/safehome**

| Role | Email | Password |
|---|---|---|
| Customer | `demo@safehome.com` | `demo123` |
| Admin | `admin@safehome.com` | `admin123` |

(Other demo customers: `harshita@safehome.com`, `athiya@safehome.com`, `imad@safehome.com` – password `demo123`.)

Press `Ctrl + C` to stop the server.

### 2a. Open it on any device (phone, tablet, other laptop) – Cloudflare Tunnel

Needs `cloudflared` installed. No Cloudflare account is required.

```bash
make dev
```

This starts the app **and** a Cloudflare tunnel in one terminal and prints:

```
  Local:      http://localhost:9090/safehome
  Same Wi-Fi: http://<your-lan-ip>:9090/safehome
  Public:     https://<random-words>.trycloudflare.com/safehome   <- open on any device
```

`Ctrl + C` stops both. The public URL changes every time you run `make dev`.
Logs are written to `target/dev-logs/`.

Other targets: `make run` (app only), `make tunnel` (tunnel only), `make build`, `make clean`.
Use another port with `make dev PORT=9191`.

**Fixed URL (optional):** create a named tunnel in the Cloudflare Zero Trust dashboard
(*Networks → Tunnels → Create*), point its public hostname to `http://localhost:9090`, and run
`make dev TUNNEL_TOKEN=<token>`.

## 3. Run in Eclipse with Tomcat 9 (alternative)

1. *File → Import → Maven → Existing Maven Projects* → select the `SafeHome` folder.
2. Add a server: *Window → Preferences → Server → Runtime Environments → Add → Apache Tomcat v9.0*.
3. Right-click the project → *Run As → Run on Server* → Tomcat 9.
4. Open http://localhost:8080/safehome

> Use **Tomcat 9** (javax.servlet). Tomcat 10+ uses `jakarta.servlet` – if you must use it,
> replace `javax.servlet` with `jakarta.servlet` in all Java files and use `jakarta.servlet-api 5.0` in `pom.xml`.

You can also build a WAR with `mvn package` and copy `target/safehome.war` into Tomcat's `webapps` folder.

## 4. Using MySQL instead of H2 (optional)

1. Run `sql/mysql_schema.sql` in MySQL Workbench (creates the `safehome` database).
2. In `src/main/resources/db.properties`, comment out the H2 lines and uncomment the MySQL lines
   (set your MySQL password).
3. Start the app – demo data is inserted automatically.

To reset the H2 demo data, stop everything and delete the `~/safehome` folder.

---

## 5. Advanced Java concepts used (where to find them)

| Concept | Where |
|---|---|
| **Servlets** – `doGet`/`doPost`, `@WebServlet`, request parameters, `RequestDispatcher.forward`, `sendRedirect` | `com.safehome.web.*Servlet` |
| **HttpSession** (login state, flash messages, session timeout) | `LoginServlet`, `LogoutServlet`, `BaseServlet` |
| **Cookies** ("Remember my email") | `LoginServlet` |
| **Servlet Filter** (authentication + role check, no-cache headers) | `web/filter/AuthFilter` |
| **Listeners** – `ServletContextListener`, `HttpSessionListener` | `web/listener/*` |
| **ServletConfig init-params** & **ServletContext context-params** | `AboutServlet` (`@WebInitParam`), `web.xml` + `footer.jsp` |
| Servlet writing HTML with **PrintWriter** | `TrackServlet`, `ReportServlet` |
| **File download** (CSV, `Content-Disposition`) & **JSON** responses | `ReportServlet`, `ApiStatsServlet`, `DeviceControlServlet` |
| **JSP** – directives, scriptlets, expressions, declarations, implicit objects (`request`, `session`, `application`, `out`, `exception`), `<jsp:include>` + `<jsp:param>`, `<jsp:useBean>`/`<jsp:getProperty>`, error page | `src/main/webapp/**/*.jsp` |
| **JDBC** – `DriverManager`, `PreparedStatement`, `ResultSet`, generated keys, **batch updates**, **transactions** (commit/rollback) | `db/*`, `dao/*` |
| **Enumerations** with fields, constructors & methods; `switch` on enums | `model/ServiceType`, `RequestStatus`, `Priority`, `DeviceType` |
| **Annotations** – custom `@ModuleInfo` read via **Reflection** | `annotation/ModuleInfo`, `AppContextListener`, `about.jsp` |
| **Autoboxing / unboxing** | `ServiceRequest` (`Integer technicianId`), DAOs, JSPs |
| **Collections** – `ArrayList`, `LinkedList`, `HashMap`, `LinkedHashMap`, `TreeMap`, `EnumMap`, `Iterator`, `Comparable`, `Comparator`, `Collections.sort/unmodifiableList` | `dao/*`, `RegisterServlet`, `MyRequestsServlet` |
| **String handling** – `StringBuilder`, regex validation, `split`, `replace`, `format` | `util/ValidationUtil`, `util/RefGenerator`, `util/Html`, `util/PasswordUtil` |
| Security – SHA-256 password hashing, HTML escaping (XSS), session-fixation protection | `util/PasswordUtil`, `util/Html`, `LoginServlet` |

## 6. Dark mode / light mode

Click the moon / sun button at the top right of any page. Your choice is saved in the
browser (`localStorage`); on first visit the site follows your computer's dark-mode setting.
The palette is Indigo &rarr; Violet &rarr; Pink, with glass navigation, gradient buttons with a shine effect,
glowing switches, animated hero blobs, scroll-reveal animations and loading shimmers.
(Animations switch off automatically if your OS has "reduce motion" turned on.)

## 7. Pages and URLs

| URL | What it does |
|---|---|
| `/` | Home page with all services (JSP loop over the enum) |
| `/register`, `/login`, `/logout` | Account handling |
| `/track?ref=SH-...` | Public booking tracker (pure servlet output) |
| `/about` | Project info + module table built with reflection |
| `/app/dashboard` | Customer dashboard (stats, quick device switches, scenes, activity) |
| `/app/book` | Book a service with live cost estimate |
| `/app/requests` | My bookings: filter, cancel, rate with stars |
| `/app/devices` | Smart home control (AJAX toggles, sliders, scenes, add/remove devices) |
| `/app/profile` | Edit profile, change password |
| `/admin/dashboard` | Admin panel: assign technicians, change status, manage technicians, charts |
| `/admin/report` | Printable report, `?format=csv` downloads CSV |
| `/admin/api/stats` | JSON statistics |

## 8. Project structure

```
SafeHome/
├── pom.xml
├── sql/mysql_schema.sql
└── src/main/
    ├── java/com/safehome/
    │   ├── annotation/   ModuleInfo.java
    │   ├── model/        User, Technician, ServiceRequest, Device, ActivityLog + 4 enums
    │   ├── db/           DBConnection, DatabaseInitializer
    │   ├── dao/          UserDAO, ServiceRequestDAO, TechnicianDAO, DeviceDAO, ActivityDAO
    │   ├── util/         PasswordUtil, ValidationUtil, Html, RefGenerator
    │   └── web/          13 servlets (+ BaseServlet), filter/AuthFilter, listener/*
    ├── resources/db.properties
    └── webapp/
        ├── index.jsp, error.jsp, css/style.css, js/app.js, js/theme-init.js
        └── WEB-INF/web.xml, views/*.jsp, views/includes/header.jsp + footer.jsp
```

## 9. Troubleshooting

* **Port 9090 in use** – run `make dev PORT=9191` (or `mvn jetty:run -Djetty.http.port=9191`) and open http://localhost:9191/safehome
* **"Database may be already in use"** – make sure every connection URL keeps `AUTO_SERVER=TRUE`, or stop old Java processes.
