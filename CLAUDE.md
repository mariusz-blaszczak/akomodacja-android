## Building and releasing

- GitHub Actions is the build: it compiles, runs unit tests and lint on every pull request. Do not install an Android toolchain. Open a pull request and wait for the `test` job to pass.
- Merging into `main` publishes a signed APK in Releases. The workflow creates the version and the tag, so never create or push tags.

## Agent skills

### Issue tracker

Issues and specs are tracked in GitHub Issues (`mariusz-blaszczak/akomodacja-android`) via the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.
