# 📚 Bookworm Sci-Fi Tracker

Monitors **https://thebookworm.co.in/category/scince-fiction** for new book additions
and sends a Telegram alert whenever the product count increases.

---

## How It Works

```
App starts → scrapes page → reads h3 inside div.layout-ProductCollection-0
           → parses "281 products" → stores as baseline
           → polls every 1 hour → if count increased → sends Telegram message
```

---

## Step 1 — Create a Telegram Bot

1. Open Telegram, search for **@BotFather**
2. Send `/newbot` → give it a name (e.g. `BookwormTracker`) and a username
3. BotFather replies with your **Bot Token** — save it
4. Start a chat with your new bot (click the link BotFather gives you)
5. Get your **Chat ID**:
   - Visit `https://api.telegram.org/bot<YOUR_BOT_TOKEN>/getUpdates`
   - Send any message to the bot first, then visit the URL
   - Look for `"chat":{"id": 123456789}` — that number is your Chat ID

---

## Step 2 — Run Locally

```bash
# Set secrets in your shell (never commit these!)
export TELEGRAM_BOT_TOKEN=123456:ABC-DEF...
export TELEGRAM_CHAT_ID=987654321

# Build and run
mvn clean spring-boot:run
```

Test endpoints:
- `GET  http://localhost:8080/api/health`       — app status + last known count
- `POST http://localhost:8080/api/check-now`    — force a scrape right now
- `POST http://localhost:8080/api/test-telegram`— verify Telegram works

---

## Step 3 — Deploy to Render (Free)

### 3a — Push to GitHub

```bash
git init
git add .
git commit -m "Initial commit"
git remote add origin https://github.com/YOUR_USERNAME/bookworm-tracker.git
git push -u origin main
```

### 3b — Create Render Web Service

1. Go to **https://render.com** → New → **Web Service**
2. Connect your GitHub repo
3. Render detects the `Dockerfile` automatically
4. Choose **Free** plan
5. Click **Create Web Service**

### 3c — Add Secrets in Render Dashboard

> **Dashboard → Your Service → Environment → Add Environment Variable**

| Key | Value |
|-----|-------|
| `TELEGRAM_BOT_TOKEN` | `123456:ABC-DEF...` |
| `TELEGRAM_CHAT_ID`   | `987654321` |

These are stored encrypted by Render and **never appear in your code or logs**.

### 3d — Keep the Free Service Alive

Render's free tier spins down after 15 min of inactivity.
Since our app has a scheduler, it stays active.  
The `/api/health` endpoint is also configured as the Render health-check
to prevent unexpected shutdowns.

> **Optional:** Use https://uptimerobot.com (free) to ping `/api/health` every 5 min
> as an extra safeguard.

---

## Configuration

| Property | Env var override | Default | Description |
|---|---|---|---|
| `bookworm.poll.interval.ms` | `BOOKWORM_POLL_INTERVAL_MS` | `3600000` (1 hr) | How often to check |
| `bookworm.poll.initial.delay.ms` | — | `5000` (5 s) | Delay before first check |
| `bookworm.scrape.url` | — | bookworm URL | Target page |
| `server.port` | `PORT` | `8080` | Render injects this |

---

## Project Structure

```
bookworm-tracker/
├── src/main/java/com/bookworm/tracker/
│   ├── BookwormTrackerApplication.java   ← Entry point
│   ├── StatusController.java             ← REST endpoints
│   ├── config/AppConfig.java             ← Config bindings
│   ├── model/TrackerState.java           ← In-memory state
│   └── service/
│       ├── ScraperService.java           ← Jsoup HTML scraper
│       ├── TelegramService.java          ← Telegram Bot API client
│       └── TrackerScheduler.java         ← @Scheduled polling logic
├── src/main/resources/application.properties
├── Dockerfile
├── render.yaml
└── pom.xml
```

---

## Sample Telegram Alert

```
📖 Science Fiction Count Update!

🆕 New books added: +5
📊 Science Fiction count: 281 → 286 products
🕐 Detected at: 08-Jun-2026 14:30

🔗 Browse the new arrivals →
```
