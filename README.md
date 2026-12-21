# Asphodel API
<a href='https://modrinth.com/mod/asphodel-api/versions?l=fabric'><img alt="Available for Fabric" height="56" src="https://raw.githubusercontent.com/intergrav/devins-badges/refs/heads/v3/assets/cozy/supported/fabric_vector.svg"></a>
<a href='https://modrinth.com/mod/asphodel-api/versions?l=neoforge&l=forge'><img alt="Available for NeoForge" height="56" src="https://raw.githubusercontent.com/cassiancc/Cassians-Badges/refs/heads/main/cozy/NeoForge.svg"></a>

Asphodel API is a multiloader/multiversion API designed by Cassian to simplify long-term maintenance of their mods.

Asphodel API does not contain any content on its own. It should only be installed if you have a mod that depends on it, [including any of these mods](https://modrinth.com/discover/mods?dep=required,embedded:ZLBHdIxU).


## Features
- Automatic config screens for mods using [Kaleido Config](https://github.com/sleepingdragoninn/kaleido-config/), optionally using [YACL](https://modrinth.com/mod/yacl) or [Cloth Config](https://modrinth.com/mod/cloth-config) for nicer looking screens with larger feature sets.
- Opt-in tooltip wrapper, as seen in [Item Descriptions](https://modrinth.com/mod/item-descriptions) and [Biome Limited Growth](https://modrinth.com/mod/biome-limited-growth).
- API for creating fluid-like Stagnants, as seen in [Toil and Trouble](https://modrinth.com/mod/toil-and-trouble).
- Code for detecting items in inventories (including inside containers and accessory mods), which powers [Immersive Overlays](<https://modrinth.com/project/immersive-overlays>) and [Immersive Minimaps](<https://modrinth.com/project/immersive-minimaps>).
  - Modded containers can implement `ItemContainer` on their data components for automatic support.
- Registration utilities.
  - Universal entrypoints that can be used on both loaders. 
  - Fabric-style static initialization implementation. 
  - NeoForge-style deferred registration implementation.
  - Universal interface for retrieving an object's `Identifier`.
- Multiversion and multiloader friendly APIs.
  - Multiversion-friendly block and item tag data generators.
  - Common code-friendly implementation of the Fabric/NeoForge conventional tags.
  - Event dispatcher system for safely dispatching multiloader/multiversioned events.

<details>
<summary>Why?</summary>
Yes, this is another moddername library. I work on over 50 mods at this point spread across a variety of versions, and every library I contribute code to keeps discontinuing versions I have to maintain or isn't available for snapshots. Having a published version allows for my mods that use universal JARs to depend on Asphodel API rather than have to unnecessarily upload two JARs with otherwise identical content, and allows users to update the mod directly.

Having cross-version registration, data generation, and rendering utilities in one project makes individual mod files more likely to work across versions and loaders and vastly removes the amount of code I'm copying between mods.

Asphodel API has already allowed:
- [Reliable Name Tags](https://modrinth.com/mod/reliable-name-tags) to support 26.x in a single JAR.
- [Permanent Paintings](<https://modrinth.com/mod/permanent-paintings>) to work as a universal JAR for both loaders.
- [Cultural Delights Refabricated](<https://modrinth.com/mod/cultural-delights>) bundles Asphodel API as it simplifies porting mods away from Forge.
- Automatic config screens for mods using Kaleido Config, including nearly all of my mods and [quite a few others](<https://modrinth.com/collection/zZVgWFum>). While [McQoy](<https://modrinth.com/mod/mcqoy>) is still recommended as it has some additional features like support for maps, Asphodel API's implementation supports YACL, Cloth Config, and even a basic vanilla settings page in a single JAR, and is available for 26.2+
- Unified accessory mod support for [Immersive Overlays](<https://modrinth.com/project/immersive-overlays>) and [Immersive Minimaps](<https://modrinth.com/project/immersive-minimaps>), even allowing the Fabric-only Immersive Minimaps to use Curios when paired with Connector, and allowing new integrations to benefit both mods.

</details>


## Credits
Common tag classes and fluid constants are based on the implementation in [Fabric API](https://github.com/FabricMC/fabric), used under Apache 2.0 License.