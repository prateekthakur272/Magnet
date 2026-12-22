# Magnet — UI Flow & Download Flow

> Documents Magnet's Kotlin/Compose UI navigation graph, download admission flow, link refresh flow, and transfer governance rules.

---

## 1. App & UI Navigation Flow

### Cold Start & Entry Guards
1. **Engine / DB Init:** Resolve local Room DB, DataStore preferences, and download service.
   - If already onboarded with cached list → show **Transfers** immediately (never block on network).
   - If cold deep link (`ACTION_SEND`, notification tap) → anchor **Transfers** underneath so pressing **Back** lands inside the app, not the launcher.
2. **Onboarding Gate:** First-launch welcome flow (brand wordmark, feature strip, `GET STARTED →`) shown once before entering the main tab shell.
3. **Main Tab Shell (`MagnetBottomBar`):**
   - `TRANSFERS` (start destination / anchor)
   - `SEARCH`
   - `FEEDS` (with optional new-item badge count)
   - `BROWSER`
   - `SETTINGS`

```mermaid
flowchart TD
    Launch["App Launch / Deep Link"] --> Init{"Engine Ready?"}
    Init -- "No (cached)" --> Transfers["Transfers (Cached)"]
    Init -- "Error" --> EngineErr["Engine Error Screen"]
    Init -- "First Launch" --> Onboard["Onboarding"]
    Onboard --> Transfers
    Init -- "Yes" --> Transfers

    Share["Share Intent / Clipboard Link"] --> AddDl["Add Download"]
    Notif["Notification Tap"] --> Detail["Download Detail"]

    subgraph Tabs["Main Tab Shell"]
        Transfers
        Search
        Feeds
        Browser
        Settings
    end

    Transfers -- "+ Add" --> AddDl
    Transfers -- "Tap row" --> Detail
    Search -- "Download" --> Transfers
    Feeds -- "Add RSS" --> AddFeed["Add Feed Sheet"]
    Feeds -- "Download item" --> Transfers
    Browser -- "Media Detected" --> MediaSheet["Detected Media Sheet"]
    MediaSheet -- "Save" --> Transfers
    Detail -- "Update Link / Find on Page" --> Browser
    Browser -- "Use this link" --> Detail
```

### Add & Detail User Flows
- **Add Download (`AddDownloadScreen`):**
  - Pre-filled from share intent or clipboard banner on `TRANSFERS`.
  - Choose kind (`HTTP` / `MAGNET` / `VIDEO` + quality).
  - **Two distinct actions**:
    1. **Download Now** → Probes & queues immediately.
    2. **Add to Queue (Not Started)** → Saves paused with a persistent `notStarted` mark; waits until the user taps **Resume**, **Try again**, or **Start all** on the **Not started** group.
- **Browser Relink Hand-off:**
  - From `DownloadDetailScreen` → tap **Find new link on page** → opens `BrowserScreen` with a relink context (in-memory only, dropped on tab close/exit).
  - When the browser sniffs the matching file, offers **Use this link for `<title>`** and carries page headers/cookies directly into the refresh probe.

---

## 2. Download Lifecycle & State Machine

Core state transitions for queue admission, link refresh, and transfer rules:

```mermaid
stateDiagram-v2
    state "Checking / Probe" as Checking
    state "Not Started (Manual Hold)" as NotStarted
    state "Queued" as Queued
    state "Downloading" as Downloading
    state "Paused by User" as UserPaused
    state "Held by Rule / Storage" as Held
    state "Needs New Link" as NeedsLink
    state "File Changed" as Changed
    state "Error" as Error
    state "Verifying" as Verifying
    state "Completed / Seeding" as Done

    [*] --> Checking: Download Now
    [*] --> Checking: Add to Queue (hold set)
    Checking --> Queued: probe OK (normal add)
    Checking --> NotStarted: probe OK (Add to Queue hold)
    Checking --> NotStarted: rule blocks during Add to Queue
    Checking --> Error: server / network error

    NotStarted --> Queued: Resume, Try again, or Start all (clear mark first)
    Queued --> Downloading: concurrency slot free + storage fits

    Downloading --> UserPaused: user taps Pause (wins over rules)
    Downloading --> Held: rule or storage reserve triggers
    Downloading --> NeedsLink: 401/403/404/410 or HTML/JSON page on resume
    Downloading --> Error: network break / timeout / 5xx

    UserPaused --> Queued: Resume or Resume all (if space fits)
    UserPaused --> Held: Resume while rule on or space insufficient
    Held --> Queued: rule clears or free space recovers (re-check room)
    Held --> Downloading: Resume anyway (non-safety rules only)

    Error --> Checking: Retry / auto-retry (keeps hold if Not Started)
    NeedsLink --> Checking: paste new link / browser relink
    Checking --> Changed: different size, ETag/date, or bytes mismatch
    Changed --> Checking: Start over (wipes part file under lock)

    Downloading --> Verifying: all bytes written (multi-response check)
    Verifying --> Done: verified OK
    Verifying --> Changed: bytes differ on server
    Verifying --> NeedsLink: final check refused (401/403/404/410 or page)
```

---

## 3. Core Behavioral Rules

### A. "Add to Queue" (`NotStarted`) Contract
1. **Never starts by itself:** Rule clearing, storage freeing up, auto-retry, or app restart must **never** start an item added with *Add to Queue*.
2. **Resume All skips Not Started:** Only that row's own **Resume**, **Try again**, or the group's **Start all** starts it.
3. **Pause All stops Start All:** Tapping **Pause All** anywhere (app, notification, tile) immediately halts any in-progress **Start All** loop.
4. **Clear mark before starting:** Clear the `notStarted` mark *before* invoking the engine resume (restore the mark if the engine call fails).

### B. Transfer Governance & Rule Priority
| Rule Tag | Class | Bypassable with "Resume anyway"? |
| :--- | :--- | :--- |
| `wifi_only` | User preference | Yes |
| `charging_only` | User preference | Yes |
| `battery_low` | User preference | Yes |
| `schedule` | User preference | Yes |
| `seed_metered` | Seeding preference | No leak from download override |
| `vpn_required` | Safety | **Never** |
| `storage_full` | Safety / Physical | **Never** |
| `offline` | Physical (HTTP) | **Never** |
| `startup` | Engine boot hold | **Never** |

- **User Pause always wins:** A rule tick must **never** overwrite `pausedBy = USER`.
- **Single-item override:** `Resume anyway` clears automatically when the user pauses **or** when the download completes (never leaks into seeding).
- **Storage admission check:** Before starting/resuming any transfer, verify `remaining + activeWritersNeed <= freeBytes - reserveBytes`.

### C. Link Refresh & Progress Safety (HTTP Downloads)
1. **Same file check:** Keep existing bytes when size matches AND either ETag/`Last-Modified` agrees **or** byte-overlap slices (up to 6 × 64 KiB = 384 KiB) match the part file on disk.
2. **Never wipe on mismatch:** If a pasted mirror/new link points to another file, keep the old bytes and present **Keep Old Link** vs **Start Over With This Link**.
3. **Pause before editing running link:** Updating a running download's link pauses it first; leaving without applying resumes it.
4. **Auth/HTML protection:** If a resume receives a sign-in page, JSON error, or 401/403/404/410, transition to `Needs New Link` with bytes preserved — never append an HTML error page to the part file.
5. **Signed URLs:** Keep query tokens out of the plain download list DB/JSON; store secrets separately (encrypted via Android Keystore).

---

## 4. Mapping to Magnet (Current vs Recommended Next)

| Flow / Feature | Magnet Status | Where in Magnet |
| :--- | :--- | :--- |
| 5-tab flat shell (`Transfers`, `Search`, `Feeds`, `Browser`, `Settings`) | Done | `app/navigation/MagnetNavHost.kt` |
| Governance rules (`offline`, `wifi_only`, `charging_only`, `battery_low`, `schedule`, `storage_full`) | Implemented | `domain/model/PauseReason.kt`, `engine/governance/TransferGovernance.kt` |
| Probe & multi-segment HTTP download | Implemented | `engine/http/HttpDownloadEngine.kt` |
| Browser media sniffer + ad blocker | Implemented | `engine/browser/MediaSniffer.kt`, `AdBlocker.kt` |
| **Not Started (`Add to Queue`)** persistent group + **Start All** | Recommended | `AddDownloadScreen`, `TransfersScreen`, `DownloadEntity` |
| **Link Refresh (`Update Link` / `Needs New Link`)** + Keep vs Start Over dialog | Recommended | `DownloadDetailScreen`, `BrowserScreen`, `HttpDownloadEngine` |
| **Storage admission reserve check** (`remaining + activeWriters <= free - reserve`) | Recommended | `TransferGovernance.kt`, `DownloadCoordinator.kt` |
| **Resume anyway** per-item override (non-safety rules only) | Recommended | `DownloadDetailScreen`, `TransfersScreen`, `DownloadCoordinator` |
| **Undo swipe-to-remove** (skip rows in `leaving` state during `Start All`) | Recommended | `TransfersScreen`, `TransfersViewModel` |
| **First-launch Onboarding screen** | Recommended | `MagnetNavHost.kt` + new `presentation/onboarding/` |
