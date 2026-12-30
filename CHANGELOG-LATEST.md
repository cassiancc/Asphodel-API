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