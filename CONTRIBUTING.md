# Contributing to MyResumeApp

First off, thank you for taking the time to contribute! MyResumeApp is an offline-first, modern Android resume generator built with Kotlin, Jetpack Compose, and Firebase.

## Code of Conduct
By participating, you are expected to uphold our guidelines. Please be respectful and constructive in all interactions.

## How Can I Contribute?

### Reporting Bugs
Before creating a bug report, please check existing issues to see if the problem has already been reported. When reporting a bug, please include:
- A clear, descriptive title.
- Steps to reproduce the issue.
- Expected vs. actual behavior.
- Android version, device model, and app version.

### Suggesting Enhancements
Feature requests are always welcome! Please open an issue using the feature request template and describe:
- The problem the feature solves.
- A clear description of the proposed solution.
- Any alternative solutions considered.

### Pull Requests
1. **Fork** the repository and clone your fork.
2. Create a new branch for your feature or bugfix (`git checkout -b feature/amazing-feature`).
3. Make your changes adhering to idiomatic Kotlin and Jetpack Compose guidelines.
4. Run unit tests (`./gradlew testDebugUnitTest`) to ensure everything passes successfully.
5. Commit your changes using conventional commit messages (e.g., `feat(editor): add new field`).
6. Push to your branch (`git push origin feature/amazing-feature`) and open a Pull Request.

## Development Setup
- **IDE**: Android Studio (Koala / Narwhal or newer recommended)
- **JDK**: Java 17
- **Min SDK**: 26 | **Compile/Target SDK**: 35
- **Architecture**: Clean Feature-Based MVVM with Offline-First Room Database & Dagger Hilt.
