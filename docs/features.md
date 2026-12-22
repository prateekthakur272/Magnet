# Features

## Transfers
- Queue list showing download title, status badge (`ACTIVE`, `RESOLVING`, `VERIFYING`, `QUEUED`, `PAUSED`, `DONE`, `ERROR`), tabular monospace size/speed/ETA, and sharp progress bar.
- Live amber summary strip when one or more downloads are active.
- Filter rail (`ALL`, `ACTIVE`, `PAUSED`, `DONE`, `ERRORS`).
- Top-bar actions for Pause All / Resume All and quick Add (`+`).
- Clipboard link detection banner (`Copied Link` with one-tap `ADD` and dismiss).
- Governance banner when downloads are held (offline, Wi-Fi only, charging only, low battery, schedule, storage full).
- Empty state with rotated sticker-style icon badge and primary CTA.

## Add Download
- Accepts direct HTTP/HTTPS URLs, magnet links, and video URLs (prefilled when opened via share intent or clipboard).
- Optional custom title.
- `MagnetSegmentedControl` for download kind and horizontal `MagnetChip` quality picker for videos.
- Bottom-anchored full-width `ADD TO QUEUE →` action button.

## Download Detail
- Hero progress card with large tabular monospace percentage, status badge, thick progress bar, and speed/ETA line.
- Metadata rows for kind, status, bytes downloaded, pause reason, and source URL.
- Completed files offer **Open**, **Share**, and **Save Copy To...** actions.
- Active/paused/error downloads offer **Pause** / **Resume** and **Remove** (with `MagnetDialog` confirmation).

## Search
- Search bar with uppercase filter style and sharp green Search button.
- Result cards displaying title, lilac source badge, size/seed metadata, and quick Download button.

## Feeds
- RSS feed subscription list with `MagnetToggle` enable/disable switches and delete action.
- Background sync indicator (every 6 hours) and manual refresh button.
- Latest feed items with amber source badge and one-tap Download button.
- `MagnetSheet` modal for adding new RSS feeds.

## Browser
- Flat bordered address bar with IME `Go` action.
- Ad-blocker shield button with rectangular blocked-request count badge.
- Hairline navigation toolbar (Back, Forward, Reload, Bookmark toggle, Bookmarks sheet, History sheet).
- Live loading progress bar and amber detected-media strip opening a `MagnetSheet` picker.

## Settings
- **Device Status** and **Download Stats** cards.
- Governance toggles: Wi-Fi only, Charging only, Auto-resume after restart, Seed after completion, and Schedule.
- Max concurrent downloads slider with amber value badge and default video quality chips.
- Backup & Restore (JSON export/import via system document picker).
- Clear browser history.
- **About → Open source licenses**: searchable alphabetical list of third-party notices with license badges and scrollable full-text detail sheet.
