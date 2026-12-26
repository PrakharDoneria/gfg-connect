# Contributing to GfG Connect (Unofficial)

Thanks for checking out **GfG Connect**! Contributions, bug reports, and ideas that make the app faster, cleaner, or more helpful for GeeksforGeeks learners are warmly welcome.

## Project Scope
Please keep in mind that this is an **unofficial, read-only community client** built for educational and convenience purposes. Avoid submitting changes that:
- Hardcode API keys, credentials, or signing keystores.
- Scrape private/authenticated endpoints or violate GeeksforGeeks terms.
- Break the dark GeeksforGeeks design tokens defined in `ui/theme/Color.kt`.

## Development Workflow
1. Fork the repository and create a feature branch:
   ```bash
   git checkout -b feat/your-feature-name
   ```
2. Follow standard **Kotlin + Jetpack Compose + Material 3** conventions:
   - Keep state inside `ViewModel` + `StateFlow` (`collectAsStateWithLifecycle`).
   - Use `MaterialTheme.colorScheme` / `ui/theme/Color.kt` tokens instead of ad-hoc hex strings.
   - Maintain at least `48.dp` touch targets and meaningful `contentDescription` values.
   - Deduplicate list items by stable key (`distinctBy`) before passing them to `LazyColumn` or `Pager`.
3. Verify the project builds cleanly before opening a PR:
   ```bash
   ./gradlew assembleDebug
   ```
4. Open a Pull Request describing **what** changed and **why**, attaching screenshots for UI updates.

## Reporting Issues
Use the GitHub Issue templates for **Bug Reports** and **Feature Requests**, including your Android version, device model, and steps to reproduce.
