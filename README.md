# Whodunit (Android)

Native Jetpack Compose Android puzzle game based on [Zerocade Whodunit](https://www.zerocade.in/games/daily-whodunit).

## Features
- **500 Pre-Verified Mystery Cases** (`app/src/main/assets/cases_500.json`) — no waiting for a daily reset.
- **Unique Locations & Varied Layouts**:
  - 500 distinct venue names across 20 venue archetypes with varied room combinations and irregular cutouts.
  - Mix of square boards (**1 suspect per row & column**) and rectangular boards (**empty rows** / **empty columns**).
  - Randomized difficulty across **Casual**, **Standard**, **Tricky**, and **Master**.
- **Rolling Unlock Window**: Starts with **8 open cases** (Cases 1–8) and unlocks additional cases as you solve so you always have 8 open cases to choose from.
- **Tactile Gameplay & Animations**:
  - Hand-drawn **animated pencil cross (`×`)** strokes in Mark Mode.
  - Smooth animated **Case File Transition** between solved cases.
  - **Interactive Step-by-Step Explanation** walkthrough with a live synced mini-board showing squares ruled out and suspects placed step by step.
- **Hints & Rewarded Ads**:
  - Logical deduction hints via `WhodunitEngine.nextLogicalHint` (places a deduced suspect with reasoning).
  - Google Mobile Ads `RewardedAd` integration to earn **+2 hints** when out of hints.
- **Google Play Games Cloud Save**:
  - `PlayGamesSyncManager` using `com.google.android.gms:play-services-games-v2` (`GamesSignInClient` + `SnapshotsClient`) with automatic local/cloud merge.

## Configuration Before Play Store Release
1. **Google Play Games Services** (`app/src/main/res/values/strings.xml`):
   - Replace `game_services_project_id` (`000000000000`) with your numeric Google Play Console Game Services Project ID and enable **Saved Games** in Play Console.
2. **AdMob Rewarded Ads** (`app/src/main/res/values/strings.xml`):
   - Replace `admob_app_id` and `admob_rewarded_hint_id` (currently Google's official test IDs) with your production AdMob App ID and Rewarded Ad Unit ID.
