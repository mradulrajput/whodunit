# Google Play Console Copy & Questionnaire Guide — Whodunit

## 1. Main Store Listing
- **App name** (max 30 chars):
  `Whodunit`
- **Short description** (77 / 80 chars max):
  `Place every suspect on the floor plan, cross out clues, and catch the killer!`
- **Full description**:
```text
500 handcrafted logic mysteries — no waiting until midnight for your next case!

A crime has occurred inside a manor, express train, lighthouse, gallery, conservatory, or submarine. Every suspect gave a statement about where they stood: which room they were in, what furniture they were beside, whether they were alone, or who shared a room with them.

Your job as detective: place every suspect on the floor plan so every single statement is true. The victim ended up in a room with exactly one other person—unmask the murderer!

HOW IT WORKS
• Every suspect stands in a different row and a different column. On square boards every line holds someone; on rectangular boards some rows or columns stay empty.
• Tables, plants, and bookshelves block their square. Chairs and 2-square beds can be stood on.
• "Beside" means touching orthogonally (not diagonal) inside the same room—walls block adjacency.
• Tap Cross × to mark out impossible squares with smooth animations.

FEATURES
• 500 Unique Cases: Explore 500 distinct locations with randomized difficulties (Casual, Standard, Tricky, Master) and irregular floor plans.
• Always Open Choices: Start with multiple unlocked cases and keep up to 8 open unsolved cases available to pick from as you progress.
• Smart Hints & Place Power-Up: Start with 5 Hints (to narrow clues and rule out squares) and 2 Place charges (to place a suspect directly). Earn +1 Hint every 5 solved cases and +1 Place every 10 solved cases—or watch an optional ad for extras.
• Interactive Case Breakdown: Step through every logical deduction visually on the board after finishing a case.
• Cloud Save & Cross-Device Sync: Connect Google Play Games to back up and merge your solved cases, streak, and hints.
• Relaxing Noir Audio: Original royalty-free noir mystery lounge soundtrack (toggleable anytime in Settings).
• Built for Phones & Tablets: Responsive single-column phone view and side-by-side two-pane layout on tablets.
```
- **Release notes (`1.0.0`, versionCode `1`)**:
```text
Initial release of Whodunit!
• 500 unique logic mystery cases across varied locations and difficulty tiers
• Interactive Cross × marks, Hints, Place a Person, and step-by-step Case Breakdown
• Google Play Games Cloud Save and optional rewarded ads for extra hints
• Full phone and tablet support with original noir mystery background music
```

---

## 2. App Content & Compliance Answers

### Privacy Policy
- Upload `privacy-policy.html` (in this same `play-store-assets` folder) to your website (for example `https://zerocade.in/whodunit-privacy`) and paste that URL under **Policy and programs -> App content -> Privacy policy**.

### Ads Declaration
- **Does your app contain ads?**: **Yes, my app contains ads.**

### Advertising ID Declaration
- **Does your app use an advertising ID?**: **Yes** (`com.google.android.gms:play-services-ads` includes `AD_ID`).
- **Why does your app use an advertising ID?**: Select **Advertising or marketing** and **Analytics** (used by Google Mobile Ads SDK for optional rewarded video ads).

### Data Safety Form
- **Does your app collect or share any of the required user data types?**: **Yes**
- **Is all of the user data collected by your app encrypted in transit?**: **Yes** (Google Mobile Ads & Google Play Games Services communicate over HTTPS/TLS).
- **Do you provide a way for users to request that their data is deleted?**: **No** (no custom Zerocade account/server exists; local progress can be cleared in Android Settings, and Play Games cloud saves are managed via the user's Google Play Games profile).
- **Data types to declare**:
  1. **Device or other IDs** (Advertising ID — collected & shared with Google AdMob):
     - Collected: Yes · Shared: Yes · Optional or Required: Required for ad delivery · Purpose: Advertising or marketing, Fraud prevention & security.
  2. **App activity -> App interactions / Ad interactions** (Google Mobile Ads telemetry):
     - Collected: Yes · Shared: Yes · Purpose: Analytics, Advertising or marketing.
  3. **Personal info -> User IDs / Player ID & App info (Saved game progress)** *(if using Google Play Games Cloud Save)*:
     - Collected: Yes · Shared: No (stored in the user's Google Play Games / Google Drive app-data cloud) · Optional: Yes (player chooses whether to sign in to Google Play Games) · Purpose: App functionality.

### Target Audience & Content Rating (IARC)
- **Target age group**: `13–15`, `16–17`, `18 and over` (do **not** select under-13 unless you configure AdMob tagForChildDirectedTreatment).
- **Category**: `Game -> Puzzle`
- **IARC Content Rating**:
  - Violence: Text-only classic detective/murder-mystery theme ("victim", "murderer"), no graphic violence, blood, or realistic depictions -> choose **No** to graphic/realistic violence (or **Mild/Fantasy** if prompted about implied crime theme; review each prompt truthfully).
  - User interaction / sharing personal info: **No** (no chat or multiplayer).
  - Digital purchases: **No** (free with optional rewarded ads).

---

## 3. Google Play Games Services Credentials Checklist
1. Open **Play Console -> Whodunit -> Grow users -> Play Games Services -> Setup and management -> Configuration**.
2. Confirm **Saved Games** is **ON** under **Properties** (Project ID: `524341083319`).
3. Go to **Credentials -> Add credential** (`Android`, package `com.zerocade.whodunit`):
   - Credential 1 (Upload Key SHA-1):
     `2D:83:4C:49:A9:B3:6C:E1:7F:DB:06:C6:52:8B:0A:4B:48:3E:8E:11`
   - Credential 2 (Google Play App Signing SHA-1):
     After uploading `app-release.aab` to **Internal testing** or **Closed testing**, go to **Test and release -> Setup -> App integrity -> Play App Signing**, copy the **App signing key certificate SHA-1**, and add it as a second Android credential in **Play Games Services -> Credentials**.
4. In **Play Games Services -> Publishing**, click **Publish** when you are ready for testers/players to sign in.
