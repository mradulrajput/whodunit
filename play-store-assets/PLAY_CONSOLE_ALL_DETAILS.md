# Whodunit — Complete Google Play Console Publishing Details

All details, text, technical IDs, and exact questionnaire answers needed across every page of **Google Play Console** to publish **Whodunit**.

---

## 0. Technical Identifiers & Key Files

| Field | Exact Value |
|---|---|
| **App Name** | `Whodunit` |
| **Package Name / Application ID** | `com.zerocade.whodunit` |
| **Version Code / Name** | `1` / `1.0.0` |
| **Min SDK / Target SDK** | `26` (Android 8.0) / `36` |
| **Signed Release Bundle (`.aab`)** | `app/build/outputs/bundle/release/app-release.aab` |
| **Upload Keystore (local, keep backed up)** | `whodunit-upload.jks` (alias: `whodunit-upload`) |
| **Upload Key SHA-1** | `2D:83:4C:49:A9:B3:6C:E1:7F:DB:06:C6:52:8B:0A:4B:48:3E:8E:11` |
| **Upload Key SHA-256** | `9D:DE:A0:B1:6B:45:18:87:A3:BA:E3:FC:23:3E:7A:F2:EE:20:9A:28:03:70:74:E1:B4:0F:C0:96:5B:46:2E:97` |
| **Play Games Project ID** | `524341083319` |
| **AdMob App ID** | `ca-app-pub-1174034249043279~4365397514` |
| **AdMob Rewarded Ad (Hints)** | `ca-app-pub-1174034249043279/1787335638` |
| **AdMob Rewarded Ad (Place a Person)** | `ca-app-pub-1174034249043279/2452358070` |
| **Developer Contact Email** | `rajput.mradul7@gmail.com` |
| **Website** | `https://www.zerocade.in` |

---

## 1. Create App Page

- **App name**: `Whodunit`
- **Default language**: `English (United States) – en-US`
- **App or game**: `Game`
- **Free or paid**: `Free`
- **Declarations**: Check both **Developer Program Policies** and **US export laws**.

---

## 2. Grow users → Store presence → Store settings

- **App or game**: `Game`
- **Category**: `Puzzle`
- **Tags** *(Manage tags — pick up to 5)*:
  - `Puzzle`
  - `Logic`
  - `Mystery`
  - `Single player`
  - `Offline`
- **Store listing contact details**:
  - **Email address**: `rajput.mradul7@gmail.com`
  - **Phone number**: *(leave blank or enter your support number)*
  - **Website**: `https://www.zerocade.in`
- **External marketing**: Checked (`Advertise my app outside Google Play` — standard default).

---

## 3. Grow users → Store presence → Main store listing

### Text Fields
- **App name** *(max 30 chars)*:
  ```text
  Whodunit
  ```
- **Short description** *(77 / 80 chars)*:
  ```text
  Place every suspect on the floor plan, cross out clues, and catch the killer!
  ```
- **Full description** *(max 4,000 chars)*:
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

### Graphics & Screenshots
- **App icon** (`512 × 512 px`, PNG):
  - Upload `play-store-assets/app-icon-512.png`
- **Feature graphic** (`1024 × 500 px`, PNG):
  - Upload `play-store-assets/feature-graphic-1024x500.png`
- **Phone screenshots** *(2 to 8 images, 9:16 portrait or 16:9 landscape, min 320px, max 3840px)*:
  - Suggested captures from your internal test device:
    1. Landing Page (`Start Solving`, `Settings`, `Rules`)
    2. 5-column Cases Grid
    3. Active Floor-Plan Board with suspects, furniture, and subtle in-grid room labels
    4. Cross × mode + Suspect Clues / Hint active
    5. Case Closed Verdict + Step-by-Step Case Breakdown dialog
- **7-inch Tablet & 10-inch Tablet screenshots** *(at least 2 each if showcasing tablet support)*:
  - Capture the two-pane side-by-side Tablet layout (board on the left, statements on the right) and the 8/10-column Case Grid.

---

## 4. Monitor and improve → Policy and programs → App content

Complete every card below in **App content**:

### 4.1 Privacy policy
- Host `play-store-assets/privacy-policy.html` on your site (e.g. `https://www.zerocade.in/whodunit-privacy`) and paste that URL here.

### 4.2 App access
- Select: **`All functionality in my app is available without any access restrictions`**
  *(Note: Google Play Games sign-in is optional; every puzzle and screen works immediately without logging in.)*

### 4.3 Ads
- Select: **`Yes, my app contains ads`**
  *(Rewarded video ads via Google AdMob for optional extra Hints and Place a Person charges.)*

### 4.4 Content ratings (IARC)
- **Email address**: `rajput.mradul7@gmail.com`
- **Category**: **`Game`** *(All other types of games / Puzzle)*
- **Questionnaire Answers**:
  - **Violence**: Does the game depict any violence (blood, gore, fighting, weapons)? -> **`No`** *(It is a text-based logic puzzle referencing "victim" and "murderer" with cartoon avatars and no depictions of violence.)*
  - **Fear / Horror**: **`No`**
  - **Sexuality / Nudity**: **`No`**
  - **Simulated Gambling**: **`No`**
  - **Offensive Language**: **`No`**
  - **Controlled Substances (Alcohol, Tobacco, Drugs)**: **`No`**
  - **User interaction (chat, voice, sharing user content)**: **`No`**
  - **Shares user's physical location with other users**: **`No`**
  - **Digital purchases (in-app purchases)**: **`No`**
  - **Contains Nazi/swastika symbols or unrestricted web access**: **`No`**
- Save and click **Submit** to generate and apply the IARC rating.

### 4.5 Target audience and content
- **Target age groups**: Check **`13–15`**, **`16–17`**, **`18 and over`**.
  *(Do NOT check under-13 unless you configure AdMob child-directed tagging.)*
- **Appeal to children**: **`No`** *(Unlikely to appeal primarily to children under 13).*

### 4.6 News apps
- **Is your app a news app?**: **`No`**

### 4.7 COVID-19 contact tracing and status apps
- Select: **`My app is not a publicly available COVID-19 contact tracing or status app`**

### 4.8 Data safety
1. **Overview -> Next**
2. **Data collection and security**:
   - Does your app collect or share any of the required user data types? -> **`Yes`**
   - Is all of the user data collected by your app encrypted in transit? -> **`Yes`**
   - Do you provide a way for users to request that their data is deleted? -> **`No`** *(No custom Zerocade backend/accounts exist; local save data is cleared by uninstalling/clearing app data, and Play Games saves belong to the user's Google account).*
3. **Data types** (check these):
   - **Personal info**:
     - **`User IDs`** *(from optional Google Play Games sign-in)*
   - **App activity**:
     - **`App interactions`** *(AdMob ad impressions/clicks/telemetry)*
   - **App info and performance**:
     - **`Crash logs`** / **`Diagnostics`** *(if reported by Google Play / AdMob SDK)* — or only declare if applicable; declaring **`Diagnostics`** from Google Mobile Ads SDK is safe.
   - **Device or other IDs**:
     - **`Device or other IDs`** *(Android Advertising ID used by Google Mobile Ads)*
4. **Data usage and handling (for each checked type)**:
   - **`Device or other IDs`**:
     - Collected: **Yes** · Shared: **Yes**
     - Processed ephemerally?: **No**
     - Required or optional?: **Data collection is required** (users cannot opt out inside the app, though they can reset Ad ID in Android settings)
     - Purpose: **Advertising or marketing**, **Analytics**, **Fraud prevention, security, and compliance**
   - **`App activity -> App interactions`**:
     - Collected: **Yes** · Shared: **Yes**
     - Processed ephemerally?: **No**
     - Required or optional?: **Data collection is required**
     - Purpose: **Analytics**, **Advertising or marketing**
   - **`Personal info -> User IDs`** *(for Google Play Games Cloud Save)*:
     - Collected: **Yes** · Shared: **No**
     - Processed ephemerally?: **No**
     - Required or optional?: **Users can choose whether this data is collected** (Play Games sign-in is optional)
     - Purpose: **App functionality**
   - *(If you checked `App info and performance -> Diagnostics`: Collected: Yes, Shared: Yes, Required, Purpose: Analytics / App functionality).*
5. **Preview -> Save**.

### 4.9 Advertising ID
- **Does your app use an advertising ID?**: **`Yes`**
- **Why does your app use an advertising ID?**:
  - Check **`Advertising or marketing`**
  - Check **`Analytics`**

### 4.10 Government apps
- **Is your app developed by or on behalf of a government?**: **`No`**

### 4.11 Financial features
- Select: **`My app doesn't provide any financial features`**

### 4.12 Health
- Select: **`My app doesn't have any health features`**

---

## 5. Grow users → Play Games Services

1. **Setup and management → Configuration**:
   - **Project ID**: `524341083319`
   - **Properties → Name**: `Whodunit`
   - **Properties → Description**:
     ```text
     Whodunit is a detective logic puzzle game with 500 unique mystery cases. Cross-reference each suspect's clues, place everyone on the floor plan, and unmask who was alone with the victim—with Google Play Games Cloud Save syncing your solved cases, streak, and hints across devices.
     ```
   - **Properties → Saved Games**: **`ON`**
2. **OAuth Consent Screen (Google Cloud Console)**:
   - Audience: **`External`**, App name: `Whodunit`, Support/Contact email: `rajput.mradul7@gmail.com`
   - Scopes: `.../auth/games`, `.../auth/games_lite`, `.../auth/drive.appdata`
   - Click **Publish app** (status: **In production**), then return to Play Console and click **Confirm configuration**.
3. **Setup and management → Credentials → Add credential (`Android`)**:
   - **Package name**: `com.zerocade.whodunit`
   - **Credential 1 (Play App Signing key)**: Copy SHA-1 from **Test and release → App integrity → App signing → App signing key certificate** after publishing Internal Testing.
   - **Credential 2 (Upload key)**: `2D:83:4C:49:A9:B3:6C:E1:7F:DB:06:C6:52:8B:0A:4B:48:3E:8E:11`
4. **Setup and management → Testers**: Add your tester email list while testing.
5. **Setup and management → Publishing**: Click **Publish** so Play Games Services works for testers & live users.

---

## 6. Test and release → Releases (Internal → Closed → Production)

### Release Fields (Version `1.0.0`, Code `1`)
- **App bundle**: `app/build/outputs/bundle/release/app-release.aab`
- **Release name**: `1 (1.0.0)`
- **Release notes (`en-US`)**:
  ```text
  <en-US>
  Initial release of Whodunit!
  • 500 unique logic mystery cases across varied locations and difficulty tiers
  • Interactive Cross × marks, Hints, Place a Person, and step-by-step Case Breakdown
  • Google Play Games Cloud Save and optional rewarded ads for extra hints
  • Full phone and tablet support with original noir mystery background music
  </en-US>
  ```

### Closed Testing → Production (New Personal Developer Account Requirement)
1. **Countries / regions**: Select **All countries/regions** (or target launch countries) on the **Closed testing** track.
2. Promote your Internal Testing release (`Promote release → Closed testing`) and add **at least 12 testers** by email list.
3. Submit via **Publishing overview** and wait for Closed Testing approval.
4. Ensure **at least 12 testers opt in** via your opt-in URL and test over **14 continuous days**.
5. Once **Apply for production** unlocks on the Dashboard, complete the brief readiness questions (describing how testers played through cases, verified hints/ads/Cloud Save, and confirmed UI responsiveness across phones and tablets) and submit your **Production** release!

---

## 7. Post-Launch AdMob Checklist

1. In [Google AdMob](https://admob.google.com) → **Whodunit → App settings → App store**, link your live `com.zerocade.whodunit` Play Store listing.
2. Add an `app-ads.txt` file at `https://www.zerocade.in/app-ads.txt` containing:
   ```text
   google.com, pub-1174034249043279, DIRECT, f08c47fec0942fa0
   ```
   *(Verify your exact Publisher ID `pub-1174034249043279` in AdMob → **Apps → View all apps → app-ads.txt**).*
