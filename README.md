# Block Boom

A fair, medium-difficulty block-breaker for Android, with a fully playable web/PWA version and a small PHP backend for accounts, leaderboards, tickets and notifications.

**Current public version:** `1.1.0` (`versionCode 22`)

- Landing / APK: <https://blockboomapi.amiraligrr.ir/>
- Play in the browser: <https://blockboomapi.amiraligrr.ir/play/>
- Made by **Amiraligrr, for everyone, everywhere.**

## What is in 1.1

- Rebalanced difficulty: medium, fair, and survivable with a few mistakes.
- Boss fight every 10 levels, with a visible progress preview.
- Lucky blocks and power-ups: nuke, shield, freeze, double damage, rapid fire, ghost and magnet.
- Light/dark theme selection and a clearer, higher-contrast UI.
- Live leaderboard, account sync, daily snapshots and progress restore after reinstalling.
- In-game support tickets and player notifications.
- Web/PWA build that runs the same game in a browser and works offline after the first load.
- Admin panel for players, versions, ads, tickets, notifications, integrity checks and leaderboard moderation.
- Server-side run tokens and score validation instead of shipping a signing secret in the APK.

## Repository layout

| Path | Purpose |
|---|---|
| `app/` | Android app (Kotlin + Jetpack Compose) |
| `api/` | PHP JSON API and database schema |
| `admin/` | PHP admin panel |
| `web-next/` | Next.js static-export landing page and browser game |
| `tools/` | Read-only API, UI and anti-cheat checks |
| `gradle/` | Gradle wrapper |

## Build the Android app

Requirements: JDK 17, Android SDK with API 36 build tools.

```bash
cp gradle.properties.example gradle.properties
# Put your release keystore at app/blockboom-release.jks and fill in the
# BLOCKBOOM_* signing values in gradle.properties.
./gradlew assembleRelease
```

The release APK is written to `app/build/outputs/apk/release/`.

The debug build uses the normal Android debug signing and does not need the
release keystore.

## Build the web app

Requirements: Node.js 20+.

```bash
cd web-next
npm install
npm run build
```

`next.config.mjs` uses `output: 'export'`, so the static site is written to
`web-next/out/`. Serve that directory at the web root, and put the built APK at
`download/BlockBoom-1.1.0.apk` if you want the landing download button to work.

## Set up the API

1. Create a MySQL/MariaDB database.
2. Import `api/init_db.sql`. Apply the statements in its migration section if
   you are upgrading an existing database.
3. Copy `api/config.example.php` to `api/config.php` and fill in the database
   credentials and secrets, or define the `BB_*` environment variables.
4. Make sure `api/config.php` is not web-accessible. The included `.htaccess`
   denies it, but the file should also live outside a public backup path.
5. Check `GET /health.php`; it should report `"healthy": true`.

The API sets the PHP and MySQL session timezone to `Asia/Tehran`. The host clock
itself can stay UTC; all player-facing dates and daily buckets are Iran time.

## Set up the admin panel

Copy `admin/config.example.php` to `admin/config.php`, fill in the database
details, set `API_BASE` to the API URL, set `ADMIN_API_KEY` to the same value as
the API, and set a real `ADMIN_PASS_HASH` (or a bootstrap `ADMIN_PASS` for the
first login). Change the bootstrap password after the first login.

## Secrets

This repository intentionally contains **no** live credentials:

- `api/config.php` and `admin/config.php` are ignored.
- `gradle.properties`, `local.properties`, the release keystore, `.env*`,
  deployment scripts and FTP credentials are ignored.
- Use the `.example` files as templates.
- Never put an FTP password, database password, signing password or private
  key in a commit, issue, screenshot or log.

## Verification

```bash
python3 tools/check_api_endpoints.py
python3 tools/verify_anticheat.py
cd web-next && npm run build
```

The API check is read-only against production except for throwaway smoke-test
accounts, which it deletes afterwards.
**made by Amiraligrr , for everyone , everywhere**
# MASTER PROMPT — ایده، مسئله، راهکار: «تدبیر فردا» با هوش مصنوعی و اینترنت اشیا

## ROLE
You are a senior solution architect and public-sector innovation consultant. Produce a complete, structured proposal document (Persian, RTL) describing the Tadbir-e-Farda system as an AI + IoT powered decision-support platform for a provincial governor. The document must clearly answer: What is the problem? What is the solution? Why AI? Why IoT? How do smart devices feed our servers? What is the value?

## OUTPUT FORMAT
- A single Markdown document `TADBIR-FARDA-VISION.md` (Persian, RTL-friendly).
- Also produce a matching PowerPoint deck `TADBIR-FARDA-VISION.pptx` (16:9, Persian, RTL) using python-pptx, plus a PDF export.
- Both must be self-consistent: every claim in the deck appears in the document.
- Tone: formal, evidence-based, respectful toward the governor; no hype, no buzzwords without explanation.
- Use Jalali dates. Render numbers in Persian digits.

## CORE NARRATIVE (must be respected)
Traditional closure decisions rely on fragmented, late, human-reported data (phone calls, WhatsApp, meetings). By the time the governor decides, conditions have changed or the public has already lost trust. The solution is a unified, real-time, evidence-based platform that:
1) Collects weather and environmental data continuously from IoT smart devices deployed across the province, plus structured reports from specialist authorities.
2) Sends all data to a central server over secure HTTPS.
3) Uses AI to fuse data, detect anomalies, forecast short-term risk, and produce a transparent composite risk score.
4) Lets managers vote and the final decider (governor or deputy) issue a decision.
5) Broadcasts the decision instantly to all citizens via the Bale bot.
6) Keeps all raw data, votes, and reports confidential; only the final decision is public.
7) Maintains a full audit trail for accountability and annual reporting.

## DOCUMENT STRUCTURE (18 sections, each 1–3 paragraphs)

### 1. خلاصه اجرایی (Executive Summary)
5–7 sentences covering: problem, solution, AI role, IoT role, expected outcome, ask.

### 2. مسئله امروز (The Problem)
- Fragmented data sources: meteorology, medical sciences, energy, crisis management, education, traffic, environment each report independently.
- Late and asynchronous reporting: one at 9am, one at noon, one missing.
- Manual fusion: no single composite risk number; decisions based on intuition and phone calls.
- Late public notification: citizens learn from TV or rumors.
- No audit trail: after the fact, nobody can reconstruct why a decision was made.
- Consequences: inconsistent closures, public distrust, economic cost, safety risk.

### 3. هزینه‌های پنهان تصمیم دیرهنگام (Hidden costs)
Bullet list of costs: uncoordinated school/office closures, traffic chaos, parental confusion, economic loss per day, erosion of institutional trust, risk to student safety during floods or severe cold. Mark figures as illustrative examples.

### 4. راهکار در یک نگاه (Solution at a glance)
One-line pitch:
«شبکه‌ای از دستگاه‌های هوشمند پایش آب‌وهوا + گزارش‌های مراجع تخصصی → یک عدد ریسک شفاف با هوش مصنوعی → یک تصمیم سریع و قابل ممیزی → اطلاع‌رسانی لحظه‌ای به همه شهروندان.»

### 5. اجزای سامانه (System components)
Five layers described simply:
1) لایه حس‌گری (Sensing): IoT devices — air quality sensors, temperature/humidity, wind speed, rainfall, pressure, flood-level sensors.
2) لایه انتقال (Transport): secure HTTPS/MQTT gateway; devices push to server; no inbound access to devices.
3) لایه پردازش (Processing): Laravel API receives, validates, stores in MySQL; anomaly detection; AI risk fusion service.
4) لایه تصمیم (Decision): case management, manager voting, final decider approval.
5) لایه اطلاع‌رسانی (Notification): Bale bot broadcast; public status endpoint.
Add a simple ASCII or python-pptx diagram: Devices → Gateway → Server → AI → Decision → Bot.

### 6. دستگاه‌های هوشمند (IoT smart devices) — detailed
For each device type, specify: what it measures, sampling frequency, communication method, placement, power, cost tier (illustrative).
- ایستگاه کیفیت هوا: PM2.5, PM10, NO2, SO2, O3, CO — every 5 min — HTTPS POST — schools, municipalities, main squares — solar+battery.
- ایستگاه هواشناسی محلی: temperature, humidity, wind speed/direction, rainfall, pressure — every 10 min — HTTPS — distributed across province.
- حسگر سطح آب: water level in flood-prone canals and streets — every 1 min during alerts — HTTPS — battery.
- حسگر دما و یخبندان جاده: surface temperature, ice risk — every 10 min — HTTPS — main intercity roads.
- حسگر کیفیت هوای داخل مدارس (اختیاری): CO2, PM2.5 — every 15 min — HTTPS — for future expansion.
Explain that the platform is vendor-agnostic: any device that can POST signed JSON over HTTPS can join.

### 7. پروتکل و امنیت داده IoT (IoT data protocol and security)
Define a simple, strict ingestion contract:
- Endpoint: POST https://api.<DOMAIN>/api/iot/ingest
- Headers: Content-Type: application/json, X-Device-Id, X-Signature (HMAC-SHA256 of body with device secret), X-Timestamp.
- Body: { device_id, type, location: {lat,lng}, readings: [{metric, value, unit}], observed_at, firmware_version }.
- Server validates: HMAC, timestamp within 5 min, device is registered and active, rate limit per device.
- Reject silently with 401 on signature mismatch; log to security channel.
- No device can read data; devices are write-only. All server-to-device communication is prohibited.
- Keys are rotated periodically; revocation is instant.
- TLS 1.2+ mandatory. Replay protection via timestamp + nonce.

### 8. زیرساخت دریافت داده (Ingestion infrastructure on shared hosting)
Explain how it fits on cPanel shared hosting:
- Laravel API endpoint `/api/iot/ingest` handles signed JSON.
- Each accepted reading is written to a `iot_readings` table partitioned by month.
- Aggregation jobs run every minute via cron (`schedule:run`) to compute hourly and daily summaries in `iot_aggregates`.
- No long-running worker; no Redis; queue is database-backed.
- Fallback for high volume: devices batch up to 12 readings per request; server accepts batches.

### 9. نقص داده و کیفیت (Data gaps and quality)
- Device offline detection: if no data for 3× expected interval, mark device `stale` and alert the technical operator.
- Outlier rejection: AI flags physically impossible or statistically extreme values; flagged values are stored but excluded from risk unless confirmed.
- Missing category handling: risk fusion re-normalizes weights over available categories; the final report shows which categories were missing so the governor knows the basis of the decision.

### 10. نقش هوش مصنوعی (Role of AI) — three concrete functions
1) ادغام ریسک (Risk fusion): transparent weighted model plus a learned correction layer that accounts for interactions (e.g., high AQI combined with cold + low wind is worse than the sum of parts). Model choice: gradient-boosted trees for tabular data; explainability via SHAP values surfaced as a short Persian explanation («چرا این عدد؟»).
2) پیش‌بینی کوتاه‌مدت (Short-term forecast): 6–24 hour forecast of AQI and temperature from IoT time series; used only as context, not as decisive input, to avoid over-reliance on forecasts.
3) تشخیص ناهنجاری (Anomaly detection): flags device faults, sudden pollution spikes, and unusual patterns; prevents bad data from driving decisions.
Every AI output must be accompanied by: the input values used, the top three contributing factors, and a confidence indicator.

### 11. شفافیت و قابلیت توضیح (Explainability and trust)
- The governor sees not only the composite risk but why: per-category contribution and the top drivers.
- No black-box decision: AI never issues the closure decision; it only produces a risk score and explanation. Humans decide.
- Every AI output is versioned: model version, timestamp, input snapshot, output, explanation. Auditable forever.

### 12. حریم خصوصی و محرمانگی (Privacy and confidentiality)
- IoT raw readings are environmental, not personal. Still treated as sensitive operational data.
- Reports and votes are confidential; only final decision public.
- No personal data collected by IoT devices.
- Role-based access; audit log for every read of confidential data.

### 13. جریان داده سرتاسری (End-to-end data flow)
Numbered sequence:
1) Device samples environment.
2) Device signs and POSTs to `/api/iot/ingest`.
3) Server validates, stores raw reading.
4) Aggregation cron computes hourly/daily aggregates.
5) AI risk service runs on demand when a case is opened, fusing IoT aggregates + human reports.
6) Case risk score and explanation are stored with version metadata.
7) Managers vote; final decider approves.
8) Bot broadcasts decision.
9) Archive and audit log updated.

### 14. ارزش برای استاندار و شهروندان (Value)
Four quadrants:
- سرعت: از ۳ ساعت به ۳۰ دقیقه.
- شفافیت: هر تصمیم با داده، منبع، و دلیل.
- اعتماد عمومی: یک پیام واحد، به‌موقع، از منبع رسمی.
- پاسخ‌گویی: آرشیو کامل برای بازرسی و گزارش سالانه.

### 15. Pilot و مقیاس‌پذیری (Pilot and scale)
- فاز ۱ (هفته ۱–۴): ۱۰ دستگاه آزمایشی در نقاط پرتراکم؛ یک مرجع (هواشناسی) و یک مرجع (علوم پزشکی).
- فاز ۲ (ماه ۲–۳): ۵۰ دستگاه در سطح استان؛ همه مراجع؛ ربات فعال.
- فاز ۳ (ماه ۴+): افزودن شهرستان‌ها، اتصال API به سامانه‌های موجود، داشبورد مقایسه‌ای.
Each phase has measurable exit criteria.

### 16. ریسک‌ها و کاهش آن‌ها (Risks and mitigations)
Table:
- قطعی اینترنت دستگاه → ذخیره محلی + ارسال تأخیری + وضعیت stale
- داده نادرست یا خرابکارانه → HMAC + بازه مقادیر + تشخیص ناهنجاری
- وابستگی به یک تأمین‌کننده دستگاه → پروتکل باز، هر دستگاه سازگار مجاز
- مقاومت سازمانی → آموزش، شروع با یک مرجع، نمایش ارزش سریع
- بار داده بالا روی هاست اشتراکی → batch + aggregation + archive

### 17. معماری فنی خلاصه (Technical architecture summary)
Short paragraph plus a box diagram:
Devices (HTTPS) → Laravel `/api/iot/ingest` → MySQL (raw + aggregates) → AI Risk Service → Case/Decision module → Bot + Public status.
Explicitly note: shared-hosting friendly, no Redis, no Node runtime, cron-driven, all secrets in env.

### 18. اقدام درخواستی (The Ask)
- تایید پایلوت یک‌ماهه با ۱۰ دستگاه و دو مرجع.
- تعیین تصمیم‌گیرنده نهایی و قائم‌مقام.
- ابلاغ همکاری مراجع برای ثبت گزارش.
- جلسه بعدی: نمایش زنده با داده واقعی دستگاه‌های آزمایشی.

## DESIGN AND WRITING RULES
- Every technical term appears once with a one-clause plain-Persian explanation.
- No more than 6 bullets per section; each bullet ≤ 25 words.
- Every section ends with a one-line «نکته کلیدی» call-out.
- Diagrams drawn as simple shapes (python-pptx), no stock photos.
- Speaker notes for the deck: 3–5 sentences per slide, formal, ending with a transition.

## DECK STRUCTURE (14 slides) matching the document
1. Cover
2. مسئله امروز
3. هزینه تصمیم دیرهنگام
4. راهکار در یک نگاه (پنج لایه)
5. دستگاه‌های هوشمند IoT (table of device types)
6. امنیت و پروتکل دریافت داده (HMAC, TLS, write-only)
7. زیرساخت سبک روی هاست اشتراکی (cron, batching, no Redis)
8. نقش هوش مصنوعی (سه کارکرد: fusion, forecast, anomaly)
9. شفافیت: «چرا این عدد؟»
10. جریان داده سرتاسری (diagram)
11. ارزش برای استاندار و شهروندان (KPI cards)
12. پایلوت و نقشه راه
13. ریسک‌ها و کاهش آن‌ها
14. اقدام درخواستی

## DELIVERABLES
1) `TADBIR-FARDA-VISION.md` — full Persian document, all 18 sections.
2) `TADBIR-FARDA-VISION.pptx` — 14-slide Persian RTL deck.
3) `TADBIR-FARDA-VISION.pdf` — exported from the deck.
4) `python build_vision_deck.py` — reproducible deck generator.
5) `README-vision.md` — how to rebuild, font requirements, and a one-paragraph narrative arc.

## EXECUTION
- Write the Markdown first; then generate the deck from it to keep them consistent.
- Validate: 14 slides, all Persian glyphs render, no text overflow, speaker notes present on every slide.
- Label all sample numbers as «نمونه» to avoid appearing as official statistics.
- Do not invent device brands or real vendor prices; keep costs illustrative and generic.
- Final output: brief Persian summary of what was produced and file paths.
