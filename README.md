# Akomodacja

A personal Android 10+ app for near-far eye accommodation exercises and divergence exercises.
Press "Ćwicz akomodację", and a short psalm passage in small print fills the screen for 3 minutes
while you alternate your gaze between it and a printed chart further away. Press "Ćwicz dywergencję",
and the phone turns to landscape and shows two ring targets for 5 minutes; pinch to scale them. The interface is in Polish. The app has no internet access.

## Install

Download `akomodacja.apk` from [Releases](../../releases) and open it on the phone.
To update, do the same: the new version installs over the old one and keeps your settings.

## Release a new version

Merge a pull request into `main`. GitHub Actions tests it, builds the signed APK and publishes it as
`v0.1.<run number>`. Do not push tags. Changes to Markdown files and `docs/` alone are not released.

First time only: in Settings → Secrets and variables → Actions add `KEYSTORE_BASE64`
(`tools/setup-signing.sh key` copies the value) and `KEYSTORE_PASSWORD`
(`tools/setup-signing.sh password`). Back up the key directory.

## Code

- `core/`: logic without Android (session clock, font size, passages), with unit tests.
- `ui/`: Jetpack Compose screens.
- `Prefs`: settings and the next passage to show.

Terms are defined in [GLOSSARY.md](GLOSSARY.md).

## Credits

Passages come from the Biblia Gdańska (1881), which is in the public domain. Roboto, Noto Serif and
Roboto Mono are under the SIL Open Font License; see `app/src/main/assets/licenses/`.
