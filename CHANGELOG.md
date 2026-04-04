# Changelog

All notable changes to this addon are documented in this file.

## [1.0.1]

### Added
- Added an addon-owned `Kill Cards` cosmetics tab, including kill-card frame browsing, rarity-colored entries, frame preview, and JSON-driven frame registration.
- Added an addon-owned `Name Tags` cosmetics tab for permanent gun renaming through FrontCore's nametag service.
- Added kill-card frame display-name and rarity support to the addon JSON content format.
- Added addon release documentation through a dedicated README and changelog.

### Changed
- Cosmetics addon screens now use the same FrontCore-style GUI-scale fit behavior and screen lifecycle handling as core FrontCore UIs.
- Addon cosmetics layouts now keep the list and preview lanes side-by-side and centered as a single content block instead of left-biasing the usable screen space.

### Fixed
- Fixed kill-card frame preview scaling so full-card frame textures render at the correct aspect ratio in the addon preview.
- Fixed kill-card frame preview/layout behavior across larger GUI scales, including centered placement, footer-safe spacing, and preview panel alignment.
- Fixed `Name Tags` screen layout across larger GUI scales, including preview spacing, button placement, footer overlap, and preview text positioning.
- Fixed `Name Tags` preview so the final renamed gun-name preview no longer overlaps the text field and the `Available Tags` readout stays on the preview header line.

## [1.0.0]

### Added
- Initial FrontCore Cosmetics addon release with custom cosmetic provider content, addon tab registration, and starter cosmetic assets.
