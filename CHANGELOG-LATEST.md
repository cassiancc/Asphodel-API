### Added
- Event dispatchers can now register payload handlers. On 26.x, client handlers should be registered seperately via `ClientEventDispatcher`, and on 1.21.1 they can be registered via the same method (sidedness must be handled manually, blame NeoForge).

### Fixed
- Block entity renderers not being able to be registerd on 26.1+.
- NeoForge registry issues on 26.4.
- Thrown exception on NeoForge 26.4.
- Incorrectly registered event.