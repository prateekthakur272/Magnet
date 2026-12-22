# Magnet — User Guide

Welcome to **Magnet**, an Android download manager built for direct HTTP/HTTPS files, magnet links, RSS feeds, and web media.

---

## 1. Quick Start

1. Open **Magnet** — you land on the **Transfers** tab.
2. Tap the green **+** button in the top-right corner (or **ADD LINK →** when empty).
3. Paste a direct URL (`https://...`), magnet link (`magnet:?xt=...`), or video page URL.
4. *(Optional)* Enter a custom title and choose the download type (`HTTP`, `TORRENT`, or `VIDEO` with quality).
5. Tap **ADD TO QUEUE →**. Your download appears immediately in **Transfers**.

> **Tip:** Copy a link in another app and open Magnet — a **Copied Link** banner appears at the top of **Transfers** with a one-tap **ADD** button. You can also use Android's **Share** menu from any browser to send a link directly to Magnet.

---

## 2. Managing Transfers

The **Transfers** tab shows all queued, active, paused, completed, and failed downloads.

- **Status summary strip:** When one or more downloads are active, an amber banner displays the active count and combined live speed.
- **Filter chips:** Switch between **ALL**, **ACTIVE**, **PAUSED**, **DONE**, and **ERRORS**.
- **Top-bar actions:**
  - **Pause All** (when active downloads exist)
  - **Resume All** (when paused downloads exist and no rule blocks them)
  - **+** Add a new download
- **Per-item controls:**
  - Tap the card to open **Details**.
  - Tap **Pause / Resume** to toggle a single transfer.
  - Tap the **trash icon** to remove the transfer.
- **Governance banners:** If a rule holds downloads (for example, *Waiting for Wi-Fi*, *Charging only*, *Low battery*, *Schedule*, *Offline*, or *Storage full*), a warning banner explains why transfers are paused.

---

## 3. Download Details

Tap any row in **Transfers** to view its full details:

- **Hero progress card:** Large percentage, status badge, progress bar, downloaded/total bytes, speed, and ETA.
- **Metadata list:** Kind, status, downloaded size, pause reason (if any), and source URL.
- **Actions for active / paused / error downloads:**
  - **Pause** or **Resume**
  - **Remove** (asks for confirmation before deleting downloaded files from disk)
- **Actions for completed downloads:**
  - **Open** — opens the file in a compatible app on your device
  - **Share** — shares the file via Android's share sheet
  - **Save Copy To…** — exports a copy to any folder via the system file picker

---

## 4. Search

1. Open the **Search** tab.
2. Type a keyword and tap the green search button (or press Search on your keyboard).
3. Browse results showing the source badge, file size, and seed count (when available).
4. Tap the **download icon** on any result to add it straight to **Transfers**.

---

## 5. RSS Feeds

Automate tracking releases from RSS feeds:

1. Open the **Feeds** tab and tap **+**.
2. Enter the **Feed URL** and an optional custom **Title**, then tap **ADD**.
3. Toggle a feed on or off with its switch, or tap the trash icon to unsubscribe.
4. Tap the **refresh icon** to check all feeds immediately (enabled feeds also sync in the background every 6 hours).
5. Tap the **download icon** on any feed item to queue it.

---

## 6. Built-in Browser

Browse and capture media directly inside Magnet:

- **Address bar:** Enter a URL or search query and press **Go**.
- **Ad Blocker (Shield icon):** Toggle blocking on/off; the amber badge shows how many requests were blocked on the current page.
- **Navigation bar:** Back, Forward, Reload, Bookmark toggle, Saved Bookmarks sheet, and Browsing History sheet.
- **Detected Media:** When Magnet detects downloadable media on a page, an amber bar appears below the toolbar. Tap **VIEW** to open the detected media list and tap **Save** on any item.

---

## 7. Settings & Backup

Open the **Settings** tab to view device status, stats, and preferences:

- **Device Status:** Current network (`WI-FI`, `CELLULAR`, `OFFLINE`), charging state, free storage, and any active transfer hold reason.
- **Download Stats:** Completed, active, error counts, and total bytes downloaded.
- **Downloads rules:**
  - **Wi-Fi only** — pause on cellular data
  - **Charging only** — download only while plugged in
  - **Auto-resume after restart** — resume eligible downloads when Magnet restarts
  - **Seed torrents after completion** — continue seeding finished torrents
  - **Schedule** — restrict downloads to your configured time window
  - **Max concurrent downloads** — slide from `1` to `10`
  - **Default video quality** — choose the default format for video links
- **Backup & Restore:** Tap **EXPORT** to save settings, feeds, and history to a JSON file, or **RESTORE** to import a previous backup.
- **Browser:** Tap **Clear Browser History** to wipe saved browsing history.
- **About → Open source licenses:** Search and view third-party library licenses and notices.

---

## 8. Troubleshooting

| Issue | What to check |
| :--- | :--- |
| **Downloads stay paused** | Check the amber/warning banner in **Transfers** or **Settings → Device Status** (Wi-Fi only, charging only, schedule, offline, or storage full). |
| **Error: connection reset / timeout** | Tap **Resume** on the item or check your network connection. |
| **Cannot open completed file** | Verify you have an app installed for that file type, or use **Save Copy To…** to export it. |
| **Notifications not showing** | Allow the **Notifications** permission for Magnet in Android **App info → Notifications**. |
