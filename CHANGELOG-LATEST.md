### Added
- Multiversioned recipe provider, allowing recipes to be generated with the same code throughout 1.21-26.4.
- Default component modification event
- Experimental Neoforge data map provider.
- Utils for creating config files with less code.
- Modded container components can now support Immersive Overlays directly by implementing `ItemContainer` on their component.
- Resource pack registration event.
- Tracked data registration event.
- Common data attachment interface.
- Additional item tooltip modification events.
- Injected interface API for retrieving recipes from the level.

### Changed
- Minimum NeoForge requirements are now set correctly.

### Fixed
- Crash on NeoForge when multiple mods add the same items to a creative tab.

### Removed
- 1.20.1 support.