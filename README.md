# oic-integrations

Version history for the Oracle Integration Cloud (OIC) integrations.
Each integration is stored once under a stable file name (no version in the name);
branches and tags carry the history. See the team guide "Versioning OIC .iar Files in Git".

## Branches

| Branch | Matches OIC env | Who writes |
|---|---|---|
| `ProdBackup` | PROD as it runs today | Lead only |
| `develop` (default) | DEV | Developers |
| `release` | TEST / UAT | Pull request from develop; lead for UAT fixes |
| `main` | PROD after go-live | Pull requests only, tagged per go-live |

## Layout

`integrations/<SVC|SUB|ADD>/<Integration_Folder>/<IDENTIFIER>.iar`, with the same folder path under
`packages/`, `lookups/` and `docs/` (each integration's `CHANGELOG.md` lives under `docs/`).

- **SVC**: service events and field-service flows (SR, activities, work orders, RGA, survey, assets, locks, parts, SPO)
- **SUB**: subscription, contract billing and AR/AP finance flows between Fusion, M2M and Quickbase
- **ADD**: additional / utility / test integrations

## Commit and tag conventions

- Commit: `[<IDENTIFIER>] <oic-version> - <what changed> (<ticket>)`
- PR title: `<from> → <to>: <release name>`
- Release tag on main: `<IDENTIFIER>/v<oic-version>`
- PROD snapshot tag on ProdBackup: `prodbackup/<yyyy-mm-dd>`

OIC exports as `<IDENTIFIER>_<VERSION>.iar`; rename to `<IDENTIFIER>.iar` before committing.
# AMSEC_OIC_git_VERSIONING
