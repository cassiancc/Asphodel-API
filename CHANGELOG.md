## [1.5.7]

### Added
- Client tick events.
- Hotbar scrolling events.
- `Platform` and `ClientPlatform` can now send payloads.
- Prep for 27.1 and potential removal of `FabricBlockEntityTypeBuilder`.
- Common code for querying global data attachments on 26.x.

### Fixed
- Common attachments can now register their stream codecs correctly.
- Common attachments can now be removed.
- Multiversioned recipe providers now properly specify their recipe type.
- Multiversioned recipe providers now properly generate arbitrarily named recipes on 26.3+.

## [1.5.1]

### Added
- World generation provider, able to generate worldgen modifiers in the Fabric, NeoForge, and Lithositched format. Supported world generation modifiers include:
  - Adding spawns.
  - Removing spawns.
  - Adding features.
  - Removing features.
- Default attribute event.

## [1.5.0]

### Added
- Additional data generator providers.
  - Multiversioned recipe provider, allowing recipes to be generated with the same code throughout 1.21-26.4.
  - Experimental Neoforge data map provider.
- Additional common events.
  - Default component modification event
  - Utils for creating config files with less code.
  - Resource pack registration event.
  - Tracked data registration event.
  - Common data attachment interface.
  - Additional item tooltip modification events.
- Modded container components can now support Immersive Overlays directly by implementing `ItemContainer` on their component.
- Injected interface API for retrieving recipes from the level.

### Changed
- Minimum NeoForge requirements are now set correctly.

### Fixed
- Crash on NeoForge when multiple mods add the same items to a creative tab.

### Removed
- 1.20.1 support.

## [1.4.5]

### Added
- Block entity renderer registration methods.
- Menu screen registration methods.
- Creative tab registration methods.
- Item tint source registration methods.
- Recipe serializers can now be registered using the same API throughout 1.21-26.4.

## [1.4.3]

### Fixed
- Casting issue with Cloth Config implementation.
- Crash on LegacyForge 1.20.1.

## [1.4.2]

### Added
- Hud overlay registration event.
- Creative mode tab builder, accessible via `CreativeTabEvent`.
- Explicit Forge compatibility in deferred register implementation. Asphodel API can now be used to register blocks and items through a deferred registry on Forge.

### Fixed
- YACL is no longer propagated to dependents on NeoForge.

## [1.4.1]

### Added
- Tooltip wrapping logic based on the implementation in Item Descriptions.
  - Users of the item tooltip API can opt-in to their tooltips being wrapped by using the new `wrapAndAdd` method rather than adding to the tooltip lines directly.
- Additional methods of retrieving what mod is responsible for what item from RRV/Item Descriptions.

## [1.4.0]

### Added
- Preferred config screens can now be changed in Asphodel API's config.
- Vanilla config screen now has a reset button.
- Vanilla config screen title can now be clicked.

### Changed
- Vanilla config screen now shows labels on all widgets.
- Vanilla config screen now indents config options and categories now have a distinct colour.
- Vanilla config screen now shows default enum values in green.
- Config screens now respect `DisplayName` annotation.
- Cloth config screen now displays enums.

### Fixed
- NeoForge client events being dispatched multiple times.
- Tooltip event not working on (Neo)Forge.

## [1.3.1]

### Changed
- Asphodel API's client register event is now dispatched from `RegisterEvent` on NeoForge, fixing issues where events were not dispatched.

## [1.3.0]

### Added
- Client event dispatcher, used for client-only events.
  - Range select item property registration.
  - Tooltip modification.
  - Key Mapping registration events.
  - Entity renderer events.
- Automatic config screens for mods using Kaleido Config.
  - On vanilla (1.21.1 and above), a basic config screen is provided.
  - With Cloth Config installed, a config screen using that API is provided.
  - With YACL installed, a config screen using that API is provided.
  - YACL is the recommended and preferred option on all versions, as it provides the most featureful and accessible view.

### Changed
- Kaleido Config is now bundled with Asphodel API.
- YACL is now recommended.
- Mod now declares minimum compatible Fabric API and NeoForge versions.
- Deferred register APIs are now available on 1.20.1 builds.
- Various methods in creative tab APIs now take `Collection`s.

## [1.2.0]

### Added
- `EventDispatcher` class, which will contain common and multiversion friendly interpretations of Fabric and NeoForge events.
    - Creative mode tab placement event.
    - Recipe sync event.
- Transitive access wideners on `SimpleParticleType` and `HeartType`.

## [1.1.4]

### Added
- Support for 26.4-snapshot-8.

### Fixes
- 1.20.1 Fabric build now works with Java 17.

## [1.1.3]

### Added
- Deferred holders can now accept callbacks that will be run when their value is registered.

## [1.1.2]

### Added
- 1.21.2+ registration helpers to deferred registry implementation.
- `Identifiable` implementation on `EntityType`.
- Updated icon.
- Item tag provider can now copy multiple `BlockItemTagId`s at once.