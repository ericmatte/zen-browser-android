# Zen for Android

A lean GeckoView browser that syncs Zen spaces with Zen desktop.

## How sync works

Zen desktop uploads the sidebar to the `spaces` collection of your Mozilla
account (Settings → Sync → "Sync your sidebar across devices"). The record
format is defined in `src/zen/sync/ZenSpacesSyncModel.sys.mjs`. This app reads
that collection and writes tab opens, updates and closes back to it.

## What is shared with desktop

The app reuses desktop code or ports it closely:

| Desktop source | Android |
| --- | --- |
| `src/zen/sync/ZenSpacesSyncModel.sys.mjs` record format | `sync/SpacesModel.kt` |
| `src/zen/spaces/ZenGradientGenerator.mjs` gradient and text-colour math | `ui/ZenGradient.kt` |
| `src/zen/library` history section (search, filter, sort, clear) | `ui/Library.kt` |
| `src/zen/folders/ZenFolder.mjs` folder icon + open animation | `ui/FolderIcon.kt` |
| `zen-icons/common/selectable/*.svg` space/folder icons | `assets/zen-icons.json` |
| `zen-icons/nucleo/*.svg` UI icons, `common/library/library.svg` | `assets/ui-icons.json` |
| `src/zen/tokens`, `zen-theme.css`, `vertical-tabs.css` colours | `ui/Theme.kt`, `ui/SpacesDrawer.kt` |
| `configs/branding/release` logo | launcher and splash icons |

## Features

- Launch reopens the temporary tab used last (else the first one) and quietly
  reloads the two before it; with no temporary tab, the home search opens.
  The same happens when you come back after leaving the app from the search
  that back shows.
  A picture of the page taken when the app went to the background shows at
  once while the page reloads underneath, so reopening looks instant.
- Home: the bottom bar morphs into the search, docked
  above the keyboard, over a sheet that covers the whole screen (even with
  nothing to suggest). Before typing it lists recent searches and pages; while
  typing, open tabs, history and suggestions, best match nearest the bar.
  Swipe a suggestion left to uncover a remove button; removed entries never
  come back. Back on a page with no history shows this search (without the
  keyboard); back again leaves the app. Leaving the search with nothing open
  returns to the tab used last (even after a restart), else the first
  temporary tab.
- Sidebar: one view. Every space is folded to one row; tap one to open it
  (one at a time) and see its pinned tabs and folders; hold it to rename it
  (synced). Below, the "Clear" separator and the temporary tabs, each with a
  picture of its page, and "New Tab" last. History opens inside the sidebar,
  which grows full width like desktop's library; swipe sideways there to go
  between History and Downloads, each with its own button at the sidebar's bottom. The app wears the colours of
  the space used last; Settings can give temporary tabs a fixed space's colours.
  Swipe a tab right to pin it into the open space (else the space used last,
  with Undo), or to unpin it. Swipe a temporary tab left to archive it at
  once; a notice at the bottom offers Undo (so does "Clear"); a
  pinned tab swiped left is unpinned. Hold an item
  for its menu; slide onto an entry and release, or move away to drag it
  (reorder, pin, or drop into Essentials). While dragging, the rows open a
  gap where the item will land.
- Tap the address bar's favicon for the site's panel: connection, the
  permissions it was given (switch or reset them) and "Clear cookies and site
  data", which shows the space the site uses and updates once cleared. A site asking for location, notifications… asks in that same panel,
  above the bar, without blocking the page; the answer (camera and
  microphone too) is remembered for the site.
- A pinned tab keeps the address it was pinned with, like desktop. A
  link or a typed address that leads elsewhere opens in a new temporary tab, and
  back returns to the pin. Forms, and web apps that move around by themselves,
  stay in the pinned tab without syncing; its sidebar row then shows the pinned icon, a
  slash, and the page shown now; tap left of the slash to go back.
- Essentials are local to the phone (never synced) and hold up to 12 tabs.
- Only pinned tabs, folders and spaces sync. Temporary (unpinned) tabs stay
  where they were opened: desktop's never show on the phone, and the phone's
  never reach desktop. The phone keeps one temporary list shared by every
  space, fixed at the bottom under the spaces; "Clear" empties it and unused ones close the next day by default (or after a chosen time). Pinning a
  phone tab syncs it into the space shown; unpinning a synced tab takes it off
  desktop and into the phone's list.
- Sync runs on its own: at launch, on resume, when the sidebar opens, after
  each change and every 5 minutes. Pull the sidebar list down to sync now.
  Settings → Account shows when the last sync ran and how many records it
  received and sent.
- Address bar: 90% wide, shows the favicon (green/red lock) and title on the
  left; its buttons all dip and ripple the same way when pressed, and holding "+" names it. Tap it
  for the URL and a copy-link button, docked above the keyboard. Swipe it to
  slide to the previous or next tab (the title slides along), flick up for a
  new tab. Hold the sidebar button for recent tabs. Find in page is the bar
  itself. The bar steps aside while a page's own text field uses the keyboard.
- Landscape: the bar rests as a full-height strip on the left edge, painted
  in the page's colour like the status bar. Rotating
  while a video plays (silent ones too) enters fullscreen, unless the player
  already did it itself; the app uses the player's own fullscreen button when
  it has one (else the video itself); rotating back
  leaves it.
- A tapped link that an installed app (YouTube, Maps…) claims opens in that
  app. Typed addresses and private tabs stay in Zen. "Open in <app>" in the
  ⋮ menu does the same for the page shown.
- First launch: a welcome screen to sign in, make Zen the default browser and
  set up Obtainium; each step is optional.
- Cookie banners are refused for you (Settings → Privacy, on by default):
  through the consent platform's own API when it is a known one (OneTrust,
  Didomi, Cookiebot, Usercentrics, Axeptio, Osano…), else by clicking the
  banner's own refuse or "necessary only" button. A banner that only informs
  (OK / Customize, nothing to refuse) is dismissed with its OK; one with only
  "accept all" stays for you to answer.
- Ads blocked by uBlock Origin, installed from addons.mozilla.org and kept up
  to date (Settings → Privacy → Block ads turns it off).
- Downloads: saved from Gecko's own response (signed-in and blob: files
  work) to the Downloads folder. The library's Downloads section (also in the
  ⋮ menu) shows progress; tap to open, hold to share, copy the link, remove
  or delete.
- Pages laid out for the phone's width never scroll sideways onto nothing.
- Tabs come back where they were left: each tab's history and scroll position
  are saved on the phone (never for private tabs), so a tab reloaded after
  being dropped from memory, or after Android stopped the app, returns to the
  same spot with its back button intact.
- Updates: new versions are GitHub releases tagged `vX.Y.Z` (`android-vX.Y.Z` up to 0.7.21). The app
  asks GitHub at most weekly, when Settings opens; when a newer version is out, the ⋮ button gets an
  orange dot and its menu an "Update" entry that opens
  [Obtainium](https://github.com/ImranR98/Obtainium) (or the release page).
  Settings → Updates adds Zen to Obtainium. Hold the app icon for an "Updates"
  shortcut that opens Obtainium.
- "Set as default browser" sits in the ⋮ menu until Zen is the default.
- Search with Google or DuckDuckGo. Tracking protection is one choice
  (Standard or Strict); both also strip tracking parameters from links and
  send Global Privacy Control.
- Every menu works like iOS: hold, slide onto an entry, release. Lifting the
  finger without moving leaves the menu open, to tap an entry like a normal
  menu. Each entry the finger reaches ticks the vibration motor
  (Settings → Haptic feedback, on by default).
- The sidebar opens from the bar's sidebar button; the screen edges keep
  Android's back gesture.
- The first private page of a session (a search or a link) sets the media
  volume to 0;
  leaving puts it back (unless you changed it meanwhile). Ad blocking and
  cookie-banner refusal work in private tabs too.
- Private mode is only left with "Back to spaces": closing its search or its
  last tab stays there. The keyboard is asked not to learn from what is typed.
- In private mode the bar and its menus are pitch black, with the private icon
  on a purple disc, so it never passes for the normal dark bar. Its search
  wears the same disc around the magnifier; while nothing is suggested, a
  large faint private icon fills the empty space, and it fades out as
  suggestions arrive.
- Private tabs: near-black, sidebar on the right (tabs at the bottom, like
  spaces), never synced, no history. Swipe a private tab left to close it at
  once (red trail and trash icon, like the spaces sidebar).
  Google shows its own dark theme. Entering private mode with no tab opens the
  search; otherwise the private
  sidebar lets you pick. Launcher shortcut
  "New private tab". In private mode the link menu has no Glance, and "Open in
  new private tab" opens it right after the current tab, newest nearest: the
  link menu turns into a small preview of the page and slides off to the
  right, where the next tab is.
- Pull a page down from its top to reload (only where Gecko allows overscroll,
  like Firefox for Android).
- Sign-in popups ("Sign in with Google") stay linked to the page that opened
  them, then close and return to it.
- Back on a tab that a page opened, once it has no history left, closes it and
  returns to that page.
- The page ends above the keyboard, so the field being typed in stays in view.
- Glance, link menu, find in page, desktop site, downloads, file uploads,
  site permissions, full-screen video, default-browser setting.

## Build

Requirements: JDK 17, Android SDK platform 37.2, NDK 30.

```sh
cd android
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```

The APKs are in `app/build/outputs/apk/release/`. Release signing reads
`keystore.properties` (never committed). Without it, the release falls back
to the debug key. Every release must use the same key, or Android refuses
to update the installed app.

Publish a release (Obtainium and the in-app check read these): bump
`versionCode` and `versionName` in `app/build.gradle.kts`, write
`RELEASE_NOTES.md`, then push to `android-app`. The `Android release`
workflow tests, builds, signs, checks the certificate and publishes
`vX.Y.Z` with its APK. Older GitHub Releases stay for rollbacks. Each
release also takes the newest stable GeckoView (see `CLAUDE.md`).

Manual fallback, when the workflow cannot run (needs `keystore.properties`):

```sh
./gradlew :app:testDebugUnitTest :app:assembleRelease
gh release create vX.Y.Z ~/Documents/Projects/zen/release/zen-android-X.Y.Z-arm64.apk \
  --repo ericmatte/zen-browser-android --title "Zen Android X.Y.Z" --notes-file RELEASE_NOTES.md
```
