<!--
  Items marked TODO need real answers from the partner (or from you).
  Do NOT fill them with guesses. Privacy: no tenant names, no real prices or amounts,
  no building address. Use fake demo data in screenshots.
-->

# AptJobTracker

> A quick way for a building super to log every job as it happens, so the biweekly invoice to the owner is complete and stress-free.

**Partner:** The super of a ~62-unit apartment building · **Partner's role:** Building superintendent
**Team:** Johan Santana · **Course:** CMP 464/343 Product 2 · **Last updated:** Dec 18, 2026
**Live demo:** https://aptjobtracker.onrender.com/login (login required, see [Demo](#9-demo))

---

## 1. About the Partner

My partner is my uncle, the superintendent of an apartment building with around 62 units. He handles repairs and maintenance for the tenants (leaks, broken faucets, and similar issues). When a tenant moves out, he also renovates the apartment before the next one moves in (painting, patching walls, and so on).

He is paid every two weeks by the building's owner: a **base salary plus a per-job amount**. He also gets reimbursed for materials he buys. To get paid, he sends the owner an invoice listing every job from that pay period. What he wants to improve is getting paid fully for everything he does, without the stress of reconstructing two weeks of work from memory.

---

## 2. Discovery Log

### Background (from family knowledge, before formal interviews)
- He is the super of a ~62-unit building and is paid biweekly by the owner (base salary + per job), plus reimbursement for materials.
- He buys parts at Home Depot and a local hardware store, and keeps the receipts at home.
- He sometimes gets help from his son to cross-check the list of jobs at invoice time.

### Conversation #1 · TODO date · TODO (in person / phone / text) · with the super
- **Their goals:** Get paid for every job and every part he buys. In his words, he wants "everything he does to be tracked" *(paraphrase, TODO: confirm exact wording)*.
- **How the work happens today:**
  - An issue comes up: a tenant calls with a problem, or a tenant moves out and the apartment needs renovating.
  - He tells the owner about the work and the apartment's condition (by call or text).
  - He schedules a time, gathers parts (buys them or uses spares he has), and does the job.
  - Jobs are tracked mostly from memory, occasionally on paper. Receipts are kept at home.
  - Every two weeks he goes back through the jobs, **sets a price for each one at invoice time**, adds everything up, and sends the invoice to the owner.
  - **There are no set prices.** No two big jobs are the same. For example, one apartment may only need a fresh coat of paint, while another also needs holes in the walls patched.
  - Invoice format: **Apartment Unit · Description · Quantity · Unit Price · Total Price**
  - Because he tells the owner about the work beforehand, there are no surprise charges or disputes.
- **Pain points** (how often · what it costs):
  - Forgetting a job means **lost money**. Worse, he can't tell when he has forgotten one, because he forgot it.
  - Totaling up every two weeks is stressful ("a lot of unneeded stress").
  - TODO: How many jobs in a typical two-week period?
  - TODO: How long does building the invoice take him?
  - TODO: Roughly how often does he think something gets missed?
- **Tools they use now:** Memory, occasional paper notes, paper receipts stored at home, calls and texts with the owner, his son's help cross-checking. Phone: iPhone 15, comfortable using apps.
- **What they've tried / wish existed:** He wants everything tracked. He would log jobs at the end of the day.
- **Best quote:** TODO: a direct quote, word for word.

### Conversation #2 · Dec 1, 2026 · In person · with the super (feedback on the first version)
- Showed him the first working version (log a job + job list).
- **Key finding:** he wants to set a price **when he logs a job**, not only at invoice time, even though prices vary from job to job. See [Partner Feedback](#10-partner-feedback).

**Still-open questions for him:**
- What does **Quantity** mean on his invoice? (For example, 3 faucets = qty 3. Is painting always qty 1?)
- How do **materials** appear on the invoice: as their own line items, or as separate receipts?
- How does he send the invoice: printed, emailed, texted?
- Is the hardest part remembering everything from the two weeks? (Get his answer in his own words.)

---

## 3. Workflow Map (today)

🔴 slow · 🔁 repetitive · ❌ error-prone · 🕳️ falls through the cracks

```mermaid
flowchart TD
  A["Issue comes up<br/>(tenant calls OR move-out renovation)"] --> B["Super tells the owner<br/>(call / text)"]
  B --> C["Schedules a time to fix it"]
  C --> D{"Needs parts?"}
  D -- "Buy" --> E["Buys at Home Depot / local store<br/>Receipt kept at home 🕳️"]
  D -- "Spares on hand" --> F["Uses spare parts"]
  E --> G["Does the job"]
  F --> G
  G --> H["Job remembered, rarely written down 🕳️"]
  H --> I["Repeat for 2 weeks 🔁"]
  I --> A
  I --> J["Invoice time: tries to recall every job ❌🔴<br/>(son helps cross-check)"]
  J --> K["Sets a price for each job from memory ❌"]
  K --> L["Adds up jobs + receipts 🔴"]
  L --> M["Sends invoice to owner"]
  M --> N["Forgotten job = lost money,<br/>and he never knows 🕳️"]
```

---

## 4. Problem Statement

> **When** it's time to send the biweekly invoice to the building's owner,
> **the super struggles to** remember every job he did and what each one involved over the past two weeks,
> **which costs him** money for any job he forgets, plus a lot of stress every pay period *(TODO: add numbers: jobs per period, time spent, how often things get missed)*.
> **This happens because** jobs are tracked mostly from memory, and each job's price depends on details (what was done, how much work) that fade over two weeks.
> **Right now he** relies on memory, occasional paper notes, a pile of receipts at home, and his son's help cross-checking, **but** nothing records a job when it happens, so a forgotten job is invisible.

**He'll know this is solved when:** at invoice time he can see every job from the two weeks already listed, and he only has to set prices and send it, without reconstructing anything from memory.

---

## 5. Existing vs Desired Solutions

| Area | Today (existing) | Desired | Gap |
|---|---|---|---|
| Recording jobs | Memory, occasional paper | Every job recorded the same day | Nothing captures a job when it happens |
| Remembering job details | Memory | Description of what was done, saved with the job | Details needed for pricing fade over 2 weeks |
| Repeat jobs | Rewritten from scratch each time | Reuse a past job's description | No shortcut for common jobs |
| Pricing | Set from memory at invoice time | Set on the spot when logging (optional), or at invoice time, with last price as a starting point | No record of what he charged before |
| Catching mistakes | Son cross-checks from memory | Warning when the same job/unit appears twice | No reliable check for doubles or misses |
| Building the invoice | Done by hand, added up manually | Totals calculated in his existing format | Manual adding is slow and error-prone |

**Solution type:** Custom app (phone-friendly web app). He is comfortable with apps on his iPhone and wants to log jobs at the end of the day. A simple app built around his existing invoice format fits his process better than a generic spreadsheet or form.

---

## 6. Features & Benefits

| Feature (what it does) | Benefit for the partner | MVP or Later? |
|---|---|---|
| **Quick job log:** date, unit, description, quantity | Every job is recorded the same day, nothing to recall later | **MVP** ✅ built |
| **Optional price on the spot:** price per unit when logging; list shows totals and flags "No price yet" | Prices a job while the details are fresh, without forcing it *(added from partner feedback)* | **MVP** ✅ built |
| **Invoices:** tick the unbilled jobs to put on an invoice; it's laid out in his format (Unit / Description / Qty / Unit Price / Total) with the total calculated, flags jobs with no price, and a job can't be billed twice | Invoice is ready without adding by hand, and nothing gets billed twice | **MVP** ✅ built |
| **Edit a job later:** open any job to change it or add the price | He can still price at invoice time, the way he does today | **MVP** ✅ built |
| **Login:** one account, "keep me logged in" on his phone | His job and price history stays private | **MVP** ✅ built |
| **Job photo:** attach a photo when logging (shrunk on the phone before upload) | Easier to remember what each job involved when pricing it | ✅ built |
| **Buildings view:** both buildings (307: A–F, 309: G–L, 5 floors each) as a grid; shows jobs per apartment and which have unbilled work; tap to see that apartment's jobs | See at a glance where work was done and what's still unbilled | ✅ built |
| **Search** the job list by unit or description | Find a past job quickly | ✅ built |
| **Print / Save as PDF** for an invoice | A clean copy to send the owner | ✅ built |
| **Repeat a recent job:** copies the description, he only changes the date and unit | Common jobs (e.g. faucet replacement) take seconds to log | Next |
| **Last-price suggestion:** shows what he charged last time for that job, editable | A starting point for pricing, without forcing a fixed price | Next |
| **Duplicate warning:** warns if the same job for the same unit is logged within 14 days | Prevents double-charging by mistake | Next |
| Materials / receipt amounts per job | Reimbursements are tracked alongside jobs | Later (TODO: confirm how materials go on the invoice) |
| Receipt photos | No more pile of receipts at home | Later |
| Shared access for his son | Son can help review without relying on memory | Later |

**MVP (built):**
- Quick job log with an optional price, editable later
- Invoices in his format, with totals and "no price yet" warnings
- Login so his data is private

**Next:**
- Repeat a recent job, with the last price as a suggestion
- Duplicate warning (same job + same unit within 14 days)

**Later:**
- Materials and receipt amounts, receipt photos
- Access for his son

**Not doing:**
- Tenant names or contact info (privacy, and not needed for the invoice)
- Tracking his base salary or payroll
- A request portal for tenants, or approvals from the owner
- Taxes or accounting

---

## 7. Tech Stack & Architecture

### Surface
- **Surface:** Web app, mobile-first (can be added to his iPhone home screen)
- **Why:** He uses an iPhone 15 and will log jobs at the end of the day, wherever he is. A web app works on his phone without an App Store install, and it can be demoed with a live link.

### Stack
| Piece | Choice | Why |
|---|---|---|
| Front end / interface | Server-rendered HTML with **Thymeleaf**, plain CSS (dark, Notion-style), a small vanilla JS file | Pages load fast on a phone with no build step; JS only adds extras (show password, photo shrinking, tick-all) |
| Back end | **Java 21, Spring Boot 4** (Spring MVC, Spring Data JPA, Bean Validation, Spring Security) | Forms, validation, database access and login are built in |
| Data | **PostgreSQL on Neon** in production; an H2 file database for local development | Data lives on a server, not his phone, so it survives a lost phone or cleared browser. Photos are stored in the database because Render's free disk is wiped on every restart |
| Outside services / APIs | None | Nothing to pay for or break |
| Hosting | **Render** (Docker web service, free plan) | Builds straight from GitHub on every push. The free plan sleeps after 15 idle minutes, so the first visit can take up to a minute |

Secrets (database password, login, remember-me key) are environment variables set in Render, never in the repo. See [.env.example](.env.example).

### Architecture

```mermaid
flowchart LR
  U["Super on his iPhone"] -->|HTTPS| R["Render: Spring Boot app<br/>(Docker)"]
  R --> S["Spring Security<br/>login + remember-me"]
  S --> C["Controllers<br/>Jobs · Invoices · Buildings · Photos"]
  C --> T["Thymeleaf pages"]
  C --> J["Spring Data JPA"]
  J --> N[("Neon Postgres<br/>job · invoice · job_photo")]
```

**Data model:** a `Job` (date, unit, description, quantity, optional unit price, optional photo) can belong to one `Invoice`. Totals are calculated from the jobs, never stored, so editing a price updates the invoice too.

---

## 8. Solution Brief (for your partner)

**The problem we heard:** Every two weeks you have to remember every job you did to put the invoice together for the owner. Anything you forget is money you don't get paid, and adding it all up is stressful.

**What we're building:** A simple app on your phone where you write down each job at the end of the day. When it's time for the invoice, all your jobs are already listed. You just set the prices and it adds everything up.

**How it will help:**
- No more trying to remember two weeks of work
- Fewer forgotten jobs, which means less lost money
- Jobs you do often (like a faucet) take seconds to log
- It shows what you charged last time, so pricing is quicker
- It warns you if you log the same job twice

**What you'll need to do:** At the end of each day, take a minute to log the jobs you did. Every two weeks, open the invoice, set the prices, and send it.

**What it won't do (yet):** Store receipts, track your salary, or send the invoice for you (you can print it or save it as a PDF and send that).

---

## 9. Demo

**Live app:** https://aptjobtracker.onrender.com/login

It needs a login because it holds his real job and price history, so the login isn't posted here. TODO: share demo access with the instructor privately, or demo it live in class.

> The app runs on Render's free plan, which sleeps when nobody uses it. The first visit can take up to a minute to load.

**What you can do in it:**
1. **Log a job:** date, unit (suggestions 1A–5L), what was done, quantity, an optional price, and an optional photo.
2. **All jobs:** every job in a table, newest first, with its total, whether it's been billed, and a search box. Tap a job to edit it or add a price.
3. **Invoices:** tick the unbilled jobs, create the invoice, then print it or save it as a PDF. Jobs without a price are flagged before sending.
4. **Buildings:** a grid of both buildings showing which apartments have had work and which have work not billed yet.

**Screenshots:** TODO: add screenshots taken with **fake demo data** (no real units or amounts).

**Run it locally:**
```powershell
copy .env.example .env   # then fill in APP_USERNAME, APP_PASSWORD, REMEMBER_ME_KEY
.\mvnw spring-boot:run   # open http://localhost:8080
```

---

## 10. Partner Feedback

### Round 1: first working version
**Date and format:** Dec 1, 2026 · In person · Shown on my laptop

**What I showed him:** The job log form (date, unit, description, quantity) and the job list.

**What he said** *(paraphrased, TODO: replace with his exact words)*:
- Even though there are no set prices for jobs, he wants to be able to **set a price on the spot** when he logs a job.
- TODO: "Quote 1" (word for word)
- TODO: "Quote 2" (word for word)

**What worked:** TODO (what did he like or find easy?)
**What didn't / was confusing:** Prices could only be set later (at invoice time), but he wants to price a job while it's fresh.
**What they'd want next:** An optional price field when logging a job.

**What I changed because of it:**
- Added an optional **price per unit** to the log form. He can fill it in on the spot or leave it empty and price it later.
- The job list now shows each job's total (quantity × unit price), and unpriced jobs are marked **"No price yet"** so they don't get missed before the invoice.

---

## 12. What We Learned

- **I assumed pricing only happened at invoice time.** In discovery he said he sets prices when he builds the invoice, so the first version had no price field. When he actually used it, he said he wants to set a price on the spot. What someone describes about their process isn't always what they'd want from a tool, and showing him a working version is how I found out.

TODO: Keep adding as you go: what else you didn't know at first, how you figured it out, where AI tools got it wrong, and what you'd do differently.
