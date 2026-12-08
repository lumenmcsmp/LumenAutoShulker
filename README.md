# LumenAutoShulker

![LumenAutoShulker](docs/thumbnail.png)

When your inventory is full, what you pick up and what you shift-click out of a container goes into the **shulker boxes you carry**, instead of being left on the ground or in the chest. It never empties a shulker. Fabric, Minecraft 26.3. Install it on the server; install it on the client too for the options, the message and TidyUp lock support.

*Renamed from AutoShulker in 0.2.0 (config files are copied over once; update client and server together).*

**Report issues to:** https://github.com/lumenmcsmp/LumenAutoShulker/issues

An independent, from-scratch take on the idea of [Auto Shulker Inventory Loader](https://github.com/DennisTheGamer/auto-shulker-inventory) (MIT) by Dennis_thegamer. It shares no code with it.

## How it works
- **Pickup:** when vanilla cannot place an item (no free slot, no partial stack), it goes into a shulker in your inventory. A shulker that already holds that item comes first (partial stacks, then a free slot), then any shulker with room.
- **Shift-click:** shift-clicking out of a container into a full inventory sends what is left to your shulkers.
- Only inserts. Nothing is ever taken out of a shulker. Shulkers never go inside shulkers, and stacked shulkers (Carpet) are ignored. Contents are read from the vanilla container component, so Easy Shulker Boxes works.
- Everything runs on the server, so it also catches items given by other mods that call the normal inventory `add` (villager trades, rewards, etc.). Mods that move items with slot operations (TidyUp, StashRange, ChestToShulker) are not touched by this.

## Works with
- **TidyUp:** with *Skip shulkers in locked slots* on (the default), a shulker in a slot you locked with TidyUp is never filled automatically (handy for bulk storage shulkers). The lock mask is read by reflection and sent to the server when it changes.
- **StashRange / ChestToShulker:** same rule (insert only, matching shulker first), no conflicts: they use slot operations, not the inventory `add` this mod hooks.
- **LumenUI** (optional, client): options screen through Mod Menu.

## Options
- Client (`config/lumenautoshulker-client.json`, sent to the server): store pickups, store shift-click leftovers, skip locked shulkers, show message (the action bar message can be turned off), play sound.
- Server (`config/lumenautoshulker-server.json`): `enabled`, `autoPickup`, `shiftClick`, `disabledDimensions`. Operators: `/autoshulker show | reload | set <option> <true|false> | dimension add|remove <id>`. A broken config file is never overwritten.
- Players without the mod get the defaults (everything on, no locks, no message).

## Building
`./gradlew build`. Put `lumenui-<version>+26.3.jar` in `libs/` (not committed). Tests: `./gradlew test` and the headless `./gradlew runServerTest` (real inventory adds and shift-clicks, item conservation counted inside shulkers).

## License
MIT. See [LICENSE](LICENSE).
