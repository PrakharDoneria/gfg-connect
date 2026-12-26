<div align="center">

<img src="app/src/main/res/drawable/img_gfg_official_logo.png" alt="GeeksforGeeks Logo" height="64" />

# GfG Connect (Unofficial)

**A dark-mode-first native Android client for GeeksforGeeks Community, Interview Experiences, Reels-style Pulse, 1:1 Mentorship, Jobs, and Coding Profiles.**

[![Build APK](https://img.shields.io/github/actions/workflow/status/PrakharDoneria/gfg-connect/build-release-apk.yml?branch=main&label=Release%20APK&logo=githubactions&color=2F8D46)](../../actions/workflows/build-release-apk.yml)
[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024)-3EB45B?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20M3-2F8D46?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-5CE07B.svg)](LICENSE)

</div>

> **Disclaimer:** *GfG Connect* (`dev.prakhardoneria.gfg.unofficial.connect`) is an **unofficial, independent weekend side project** created by **Prakhar Doneria** (Intern at GeeksforGeeks). It is **not affiliated with, sponsored by, or currently endorsed by GeeksforGeeks**. All trademarks, logos, posts, mentor listings, and job data belong to GeeksforGeeks and their respective authors.

---

## Highlights & Features

- **Community & Interview Feed (`Feed`)**
  - Filter between **All**, **Interview Experiences**, and **Community Posts**.
  - Smart quality filter automatically removes trivial filler/test posts (`hi`, `hello`, `test`, `gm`, `asdf`, etc.) while keeping real discussions, interviews, jobs, and media posts.
  - Combines the curated `v2/post/feed/` highlights with paginated `/post/feed/?page=N` (150k+ posts) for smooth infinite scrolling.
  - Safe HTML body rendering, hashtag chips (`#016CCC`), cover image previews, pinned/moderator comment sorting, share links, and offline saving.
- **1:1 Mentorship Discovery (`Mentors`)**
  - Browse verified GeeksforGeeks mentors with live **Online** status dots, star ratings, session counts, INR/USD pricing, expertise & offering tags.
  - **Live Server-Side Search** powered by `/mentor/search/?q=...&page=N` with debouncing and infinite scroll pagination.
  - Rich Mentor Detail view with bio, availability windows, experience timeline, qualifications (including specialization), LinkedIn link, and direct link to their GfG coding activity.
- **Reels-Style Swipe Feed (`Pulse`)**
  - Full-screen vertical snapping deck (`VerticalPager`) with depth scaling and a right-side action rail (author avatar, likes, comments, local save, full-screen zoom, share).
  - Endless prefetching as you swipe, with filter chips (`All`, `Interviews`, `Community`).
- **Jobs Updates Board (`Jobs`)**
  - Powered by GeeksforGeeks' live `hire1` job feed (`post_type = 7`).
  - Filter by `Onsite`, `Remote`, `Hybrid`, `Fresher`, or `Experienced`, and search by role, company, location, or skill.
  - Full Job Detail screen with formatted HTML descriptions, locations, skills, salary, application deadline, company website, and one-tap **Apply Now**.
- **Coding Profiles & Heatmaps (`Profile` & Public Users)**
  - Save your own GfG handle locally with **DataStore Preferences** and inspect any user or mentor handle tapped from the feed, comments, or mentors list.
  - Segmented tabs for **Posts**, **Articles**, **Practice**, and **Saved** (offline bookmarks).
  - **5-Step Green Submission Heatmap** with year selector and month drill-down grid, difficulty breakdown bars (`School`, `Basic`, `Easy`, `Medium`, `Hard`), language pills, and filterable solved problems list.
- **Full-Screen Zoomable Media Viewer & Offline Saving**
  - Multi-image horizontal swipe pager with pinch-to-zoom, double-tap zoom, and explicit `+` / `-` zoom controls.
  - Zero-permission **Download to Gallery** (`Pictures/GfGConnect` via Android `MediaStore`).
  - Full offline post snapshots stored in DataStore plus local `.txt` post export from Post Detail.
- **Adaptive Dark-Mode UI & Reliable Image Loading**
  - GeeksforGeeks dark design palette (`#0B1210` canvas, `#131E19` cards, `#1B2B24` elevated chips, `#24382F` hairline borders, `#2F8D46` emerald primary).
  - Bundled static **Plus Jakarta Sans**, **Inter**, and **JetBrains Mono** fonts (`tabular-nums` for counters).
  - Custom Coil `ImageLoader` with zero-copy `peekBody(16)` magic-byte MIME sniffing so GfG `auth/profile/*` photos served as `application/octet-stream` load reliably, plus graceful fallback on unsupported default `.svg` placeholders.
  - Responsive `NavigationBar` on phones and `NavigationRail` on tablets/foldables (`>= 600dp`), full edge-to-edge insets.

---

## Architecture & Tech Stack

| Layer | Technology |
| --- | --- |
| **Language** | Kotlin `2.4.21` |
| **UI Framework** | Jetpack Compose + Material Design 3 |
| **Navigation** | Navigation Compose (`Feed`, `Mentors`, `Pulse`, `Jobs`, `Profile`, `About`, `MediaViewer`, Details) |
| **State Management** | MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) |
| **Networking** | Retrofit `2.12` + OkHttp `4.10` + Moshi `1.15` (KSP codegen) |
| **Image Loading** | Coil Compose `2.7` with custom MIME-sniffing `ImageLoader` & `RGB_565` caching |
| **Local Storage** | Jetpack DataStore Preferences (handle & full offline post/mentor snapshots) |
| **Concurrency** | Kotlin Coroutines & Flow |
| **Build System** | Gradle `9.3.1` (Kotlin DSL) + Android Gradle Plugin `9.1.1` |

### Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Edge-to-edge setup & global Coil ImageLoader
├── di/AppContainer.kt            # Lightweight manual DI container
├── data/
│   ├── local/PreferencesStore.kt # DataStore for saved handle & offline bookmarks
│   ├── model/GfgModels.kt        # Moshi models for all GfG APIs & JobDetails
│   ├── remote/
│   │   ├── GfgApiService.kt      # Retrofit interface for all endpoints
│   │   └── NetworkClient.kt      # OkHttp, Moshi & MIME-sniffing ImageLoader
│   └── repository/GfgRepository.kt
├── ui/
│   ├── about/AboutScreen.kt      # Creator credits, socials & disclaimer
│   ├── components/               # Reusable cards, centered top bar, heatmap, skeletons
│   ├── feed/                     # Classic Feed screen & ViewModel
│   ├── jobs/                     # Jobs feed, JobDetailScreen & ViewModel
│   ├── media/                    # Full-screen zoomable MediaViewerScreen
│   ├── mentor/                   # MentorDetailScreen & ViewModel
│   ├── mentors/                  # Mentors list + live server search
│   ├── navigation/GfgNavHost.kt  # Adaptive NavigationBar / NavigationRail host
│   ├── post/                     # PostDetailScreen with comments & local export
│   ├── profile/                  # Own Profile, Public User & segmented tabs
│   ├── pulse/                    # Reels-style VerticalPager Pulse screen
│   └── theme/                    # GfG dark color tokens, shapes & typography
└── util/
    ├── HtmlUtils.kt              # Safe capped HTML rendering, hashtags & URL helpers
    ├── MediaSaver.kt             # MediaStore gallery downloads & local text export
    └── PostQualityFilter.kt      # Noise/greeting/test post filter
```

---

## Integrated GeeksforGeeks Endpoints

| Feature | Method | Endpoint |
| --- | --- | --- |
| **Curated Community Feed** | `GET` | `https://communityapi.geeksforgeeks.org/v2/post/feed/?comment=1` |
| **Paginated Community Feed** | `GET` | `https://communityapi.geeksforgeeks.org/post/feed/?page={n}` |
| **Post Comments** | `GET` | `https://commentapi.geeksforgeeks.org/api/v1/5/comment/community_post_{id}?fetch_by=post_id` |
| **Mentors Explore Feed** | `GET` | `https://connectapi.geeksforgeeks.org/explorefeed/?page={n}` |
| **Live Mentor Search** | `GET` | `https://connectapi.geeksforgeeks.org/mentor/search/?q={query}&page={n}` |
| **Jobs Updates Feed** | `GET` | `https://communityapi.geeksforgeeks.org/post/user/hire1/?fetch_type=posts&page={n}` |
| **User Community Posts** | `GET` | `https://communityapi.geeksforgeeks.org/post/user/{handle}/?fetch_type=posts&page={n}` |
| **User Published Articles** | `GET` | `https://authapi.geeksforgeeks.org/api-get/user-articles/?handle={handle}&ordering=desc&article_type=articles&page_num=1&page_size=20` |
| **Solved Practice Problems** | `POST` | `https://practiceapi.geeksforgeeks.org/api/v1/user/problems/submissions/` (`requestType: ""`) |
| **Yearwise / Monthwise Heatmap** | `POST` | `https://practiceapi.geeksforgeeks.org/api/v1/user/problems/submissions/` (`getYearwiseUserSubmissions` / `getMonthwiseUserSubmissions`) |

---

## Getting Started (Local Build)

### Prerequisites
- Android Studio (latest stable supporting AGP `9.1.1`)
- JDK **17**
- Android SDK **37** (`minSdk 24`)

### Build Commands

```bash
# Clone the repository
git clone https://github.com/PrakharDoneria/gfg-connect.git
cd gfg-connect

# Restore debug keystore (if not auto-generated)
base64 -d debug.keystore.base64 > debug.keystore

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (requires signing env vars)
KEYSTORE_PATH=my-upload-key.jks \
STORE_PASSWORD=your_store_password \
KEY_PASSWORD=your_key_password \
./gradlew assembleRelease
```

---

## Automated APK Builds (GitHub Actions)

The repository includes [`.github/workflows/build-release-apk.yml`](.github/workflows/build-release-apk.yml), which automatically builds and uploads downloadable APKs on every push, pull request, version tag (`v*`), or manual run (`Actions → Build & Release APK → Run workflow`).

### Enabling Signed Release APKs

1. Generate an upload keystore locally (keep it private!):
   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks -alias upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Base64-encode the keystore:
   ```bash
   base64 -w 0 my-upload-key.jks
   ```
3. Add these **Repository Secrets** under **Settings → Secrets and variables → Actions**:

| Secret Name | Value |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | Base64 output of `my-upload-key.jks` |
| `RELEASE_STORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_PASSWORD` | Key password for alias `upload` |

> **Note:** If those secrets are not set yet, the workflow automatically falls back to building a signed **Debug APK** artifact so you can still download and install the app directly from the **Actions** tab.

### Creating a Release

Every push to `main`/`master` and manual workflow run automatically publishes the built APK to **GitHub Releases** tagged with the first 7 characters of the commit SHA (e.g., `a1b2c3d`). Pull requests still upload a downloadable APK artifact without publishing a release.

To publish a named version release instead:

```bash
git tag v1.0.0
git push origin v1.0.0
```
GitHub Actions will compile the APK and attach it automatically to the **GitHub Release** with its SHA-256 checksum.

---

## Creator

Made with caffeine and curiosity as a weekend project by **Prakhar Doneria** (Intern at GeeksforGeeks).

- Instagram: [@prakhardoneria](https://www.instagram.com/prakhardoneria)
- LinkedIn: [in/prakhar-doneria](https://www.linkedin.com/in/prakhar-doneria)
- GitHub: [@PrakharDoneria](https://github.com/PrakharDoneria)

---

## License

This project is licensed under the [MIT License](LICENSE). GeeksforGeeks name, logo, and platform content remain the property of GeeksforGeeks.
