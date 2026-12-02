# Web Scraper Telegram Bot

A Java Telegram bot that searches a demo e-commerce catalog in real time. Send it a product name and it scrapes the store with **Jsoup**, then replies with the product photo, price, description, available sizes and colors, and a link to the product page.

> **Note:** The bot scrapes the [ScrapingCourse e-commerce demo](https://www.scrapingcourse.com/ecommerce/), a public sandbox store built for web-scraping practice. This is a learning and portfolio project: a Telegram bot with no web interface, database, or REST API. The bot's messages are written in Azerbaijani; product data is shown exactly as it appears on the source site.

---

## Features

| Feature | Description |
|---|---|
| `/start` | Greets the user and explains how to use the bot. |
| `/all` | Scrapes all catalog pages and sends a numbered list of every product name, split into messages of up to 94 items. |
| Product search | Any other text is treated as a search query. The bot finds the **first** product whose name contains the query (case-insensitive), opens that product's page, and extracts its details. |
| Rich reply | The result is sent as a photo with an HTML caption: name, description, colors, sizes, price, and a clickable product link. |
| Concurrent scraping | The 12 catalog pages are fetched in parallel using a fixed thread pool of 6 threads. |
| Non-blocking handling | Each search and `/all` request runs on its own background thread, so the bot keeps receiving updates. |
| Error feedback | If the site cannot be reached, the user gets an error message instead of a misleading "not found". If Telegram rejects the photo, a text fallback is sent. |

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Language level |
| Maven | 3.x | Build and dependency management |
| [Jsoup](https://jsoup.org/) | 1.18.1 | HTTP requests and HTML parsing with CSS selectors |
| [TelegramBots](https://github.com/rubenlagus/TelegramBots) | 6.9.7.1 | Telegram Bot API client (long polling) |
| `java.util.concurrent` | JDK | `ExecutorService` and `Future` for parallel scraping |

## Architecture

```mermaid
flowchart LR
    U[Telegram user] -->|message| TG[Telegram Bot API]
    TG -->|long polling| BOT[MyBot]
    BOT -->|/start| G[Greeting]
    BOT -->|/all or search text| T[Background thread]
    T --> SA[Scraper.scrapeAllProducts]
    SA -->|6 threads, pages 1-12| SITE[(scrapingcourse.com)]
    T -->|first name match| SP[Scraper.scrapeProductFromPage]
    SP -->|product page| SITE
    T -->|sendPhoto / sendMessage| TG
```

| Class | Responsibility |
|---|---|
| `App` | Entry point. Reads configuration from environment variables and registers the bot for long polling. |
| `MyBot` | Handles Telegram updates: routes commands, runs the search, formats replies, and sends messages and photos. |
| `Scraper` | Fetches and parses HTML. Catalog pages (`li.product`) give the name, price, URL and image; product pages give the title, price, description, and size and color options. |
| `Scraper.Product` | Data holder for scraped product fields. |

### How a search works

1. The user sends a product name, for example `hoodie`.
2. The bot replies that the search has started and continues on a background thread.
3. `Scraper.scrapeAllProducts()` downloads catalog pages 1–12 in parallel and collects the basic data for each product.
4. The first product whose name contains the query is selected.
5. `Scraper.scrapeProductFromPage()` opens that product's page and extracts the description, sizes, and colors.
6. The bot sends the product image with a formatted caption and a link.

## Project Structure

```
.
├── pom.xml
└── src/main/java/aze/edu/itbrains/scraper/
    ├── App.java        # Entry point and configuration
    ├── MyBot.java      # Telegram bot logic
    └── Scraper.java    # Jsoup scraping logic and Product model
```

## Getting Started

### Prerequisites

- JDK 17 or newer
- Maven 3.x
- A Telegram bot token from [@BotFather](https://t.me/BotFather)

### Configuration

The bot reads its settings from environment variables. Tokens are never stored in the source code.

| Variable | Required | Default | Description |
|---|---|---|---|
| `BOT_TOKEN` | Yes | — | Bot token from @BotFather |
| `BOT_USERNAME` | No | `L7Scraping_bot` | Your bot's username |

If `BOT_TOKEN` is not set, the application prints an error and exits.

### Build

```bash
git clone https://github.com/IlgarsCode/Web-Scraper-Telegram-Bot.git
cd Web-Scraper-Telegram-Bot
mvn compile
```

### Run

**IntelliJ IDEA**

1. Open **Run → Edit Configurations** and select the `App` configuration (`aze.edu.itbrains.scraper.App`).
2. Under *Environment variables*, add `BOT_TOKEN=<your-token>`.
3. Run `App`. The console prints `Bot işləməyə başladı...` ("Bot has started").
4. Open your bot in Telegram and send `/start`.

**Terminal** (*not yet verified; requires confirmation*)

```bash
export BOT_TOKEN=<your-token>          # Windows PowerShell: $env:BOT_TOKEN="<your-token>"
mvn compile exec:java -Dexec.mainClass=aze.edu.itbrains.scraper.App
```

> The project does not produce a standalone executable JAR yet.

## Testing

There are no automated tests yet.

## Known Limitations

- The scraper depends on the HTML structure of one specific site, and the number of catalog pages (12) is hard-coded.
- The whole catalog is scraped again on every request; nothing is cached.
- Only the first matching product is returned.
- Scraped text is inserted into HTML-formatted messages without escaping, and long descriptions may exceed Telegram's 1024-character caption limit.
- Every request starts a new thread; there is no rate limiting.
- Incoming chat IDs and messages are logged to the console.

## Roadmap

- [ ] Cache the catalog with a time-to-live
- [ ] Return several matches, for example with inline keyboard buttons
- [ ] Escape HTML and trim captions to Telegram's limits
- [ ] Unit tests with JUnit 5 using saved HTML fixtures (no network required)
- [ ] Bounded thread pool and per-user rate limiting
- [ ] Structured logging with SLF4J and Logback
- [ ] Dockerfile and an executable JAR
