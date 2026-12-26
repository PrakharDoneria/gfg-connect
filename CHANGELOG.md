# Changelog

All notable changes to **GfG Connect (Unofficial)** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-26

### Added
- **Community & Interview Experiences Feed (`Feed`)** with filter tabs (`All`, `Interviews`, `Community`), quality noise filter (excluding low-effort greeting/test posts), skeleton loaders, pull-to-refresh, and endless pagination combining `/v2/post/feed/` with `/post/feed/?page=N`.
- **1:1 Mentorship Discovery (`Mentors`)** featuring verified badges, green online status dots, ratings, pricing, expertise/offering filters, full detail timelines, and **live server-side mentor search** (`/mentor/search/`).
- **Pulse Reels Feed (`Pulse`)** with full-screen vertical card snapping (`VerticalPager`), right-side action rail (avatar, likes, comments, local save, zoom media, share), and automatic prefetch pagination.
- **Jobs Updates Board (`Jobs`)** powered by `hire1` postings (`post_type = 7`) with search, work-mode/experience filters, company details, and direct **Apply Now** links.
- **Profile & Public User Inspector (`Profile`)** with DataStore-saved handle, segmented `Posts`, `Articles`, `Practice`, and `Saved` tabs, 5-step green submission heatmap (year + month drill-down), difficulty breakdown, top languages, and filterable solved problems.
- **Full-Screen Zoomable Media Viewer** with multi-image swipe pager, pinch/double-tap/button zoom controls, link sharing, and zero-permission `MediaStore` gallery downloads.
- **Offline Local Saving** storing full post snapshots in DataStore bookmarks plus `.txt` post export from Post Detail.
- **About Screen** crediting Prakhar Doneria with unofficial disclaimer and Instagram, LinkedIn, and GitHub links.
- **GitHub Actions CI/CD** workflow (`.github/workflows/build-release-apk.yml`) to build and upload downloadable APKs and attach them to GitHub Releases on `v*` tags.

### Changed
- Package ID (`applicationId`) set to `dev.prakhardoneria.gfg.unofficial.connect`.
- Bottom navigation order arranged as `Feed`, `Mentors`, `Pulse`, `Jobs`, `Profile`.
- Unified dark top bar with the transparent official GeeksforGeeks logo centered across top-level tabs.

### Fixed
- Fixed profile image loading for `media.geeksforgeeks.org/auth/profile/*` responses served as `application/octet-stream` using zero-copy `peekBody(16)` magic-byte MIME sniffing, and gracefully replaced unsupported `.svg` placeholders with monograms.
- Fixed scroll crashes by strictly deduplicating pagination keys within and across pages, guarding `VerticalPager` bounds, enabling `RGB_565` with bounded Coil memory caching, and capping HTML parsing size.
