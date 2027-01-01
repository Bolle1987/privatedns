# Changelog

Main changes compared to [Private DNS Quick Setting 3.0](https://github.com/flashsphere/private-dns-qs/tree/v3.0).

## 2027.01.01 - 2027-01-01

### Added

- Show the current DNS mode at the top of the start page
- Add ten well-known providers with one tap
- Block DNS changes by other apps if you like
- Choose the swipe actions

### Changed

- Redesign the start page, help and icons. Reorder providers from the menu and edit them beside the list in wide windows
- Set up to four shortcuts in any order
- Choose what a backup contains
- Change the supported languages; German, French, Italian and Dutch are new
- Raise the minimum version to Android 13

### Fixed

- Fix a backup made right after the start possibly containing no providers
  ([flashsphere/private-dns-qs](https://github.com/flashsphere/private-dns-qs))
- Fix the app reporting success although the backup could not be saved
  ([flashsphere/private-dns-qs](https://github.com/flashsphere/private-dns-qs))
- Fix a damaged backup deleting existing icons on restore and closing the app
  ([flashsphere/private-dns-qs](https://github.com/flashsphere/private-dns-qs))
- Fix the mode selection loading forever when no mode was turned on
  ([flashsphere/private-dns-qs](https://github.com/flashsphere/private-dns-qs))
- Fix pinned shortcuts no longer working after a restore
  ([flashsphere/private-dns-qs](https://github.com/flashsphere/private-dns-qs))
