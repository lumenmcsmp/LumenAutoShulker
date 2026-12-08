# Changelog

## 0.4.4
- Fixed: opening the item filter list from Mod Menu on the title screen (no world loaded) with a non-empty list crashed with "Components not bound yet". Without a world the rows now show names without icons.
- Tests: headless regression test (the unit tests now use one JVM per class).

## 0.4.3
No network or config format change.
- Fixed: a LumenBackpacks backpack (or a chest item or bundle carrying one) could be stored inside a shulker on pickup, in "always" mode and on shift-click. It now stays out of shulkers. Detected by `custom_data` only, LumenBackpacks is not needed.
- LumenMirror mirrors and markers and LumenBackpacks power items are now their own type: an allow list with `minecraft:compass` (etc.) no longer picks them up (a deny list still protects them), and they never go into a shulker that holds the ordinary base item.
- Tests: both cases in the server test.

## 0.4.2
Bug pass (no network or config format change; 0.4.x clients and servers keep working).
- Fixed: when only part of a pickup fitted into the shulkers, `Inventory.add` still answered "all added", so callers that drop the leftover on failure (extra items from using an item, `/loot give`, ...) lost it, and item pickups double counted the stat. It now answers like vanilla (false while items are left).
- Fixed: shulkers with an unopened loot table (`container_loot`) are skipped (the loot is rolled into the free slots on first open and would be cut), and so are shulkers whose contents list is longer than 27 slots (rewriting it dropped the extra items).
- Fixed: a broken `lumenautoshulker-server.json` was overwritten by `/autoshulker set|dimension` and `/autoshulker reload` reported success while resetting the running settings to defaults. Now save is refused, reload keeps the current settings and says the file is broken. A broken client config is copied to `.broken` before the first save.
- Fixed: a hand-edited filter entry longer than 128 characters made the client fail to send its preferences; such entries are now ignored.
- Tests: partial store, loot and oversized shulkers, named/different-component stacks, broken config, long entries, backup of a broken file.

## 0.4.1
- Works with LumenBackpacks 0.4.0 (27/54/81/108 slots, scrolling): shulkers in any storage slot, including above slot 54, are used, with the backpack worn and its window open and scrolled. Now requires LumenBackpacks >=0.4.0 for the integration (`recommends` updated).
- Keybinds are now unbound by default: this mod registers no key (checked), nothing to change.
- Tests: 108-slot backpack with shulkers in slots 60-61 (closed, window open and scrolled, config lowered, item conservation by count). Server test port 25817.

## 0.4.0
- Shulkers inside the worn LumenBackpacks backpack are used too (optional mod, server side, through its container API). Same rules as inventory shulkers: insert only, never nested, player filter and when-full/always mode apply, a shulker already holding the item goes first, then any with room
- Order: inventory shulkers before backpack ones by default. A backpack shulker that already holds the item still beats an empty inventory shulker
- Only the WORN backpack counts, not backpacks carried in the inventory
- Server config: `useBackpackShulkers` (default true) and `backpackFirst` (default false); both in `/autoshulker set`. Without LumenBackpacks nothing changes (the API is only touched by `logic/BackpackShulkers`, loaded only when the mod is present)
- New tests: fake-box unit tests; headless server test with both mods (worn backpack with shulkers: pickup, order, holder first, filter, always mode, carried backpack ignored, full shulker, conservation, saved in the backpack)
- No client or network change: 0.3.x clients keep working

## 0.3.0
- New per-player option "Store pickups": only when the inventory is full (default, as before) or always (eligible items go to your shulkers first, even with free slots)
- New item filter: off, allow list (only listed) or deny list (all but listed). Entries are items or item tags. Edit it from the options screen: add from the item picker, add the item in your hand, add a tag by typing it, remove with the X button
- The filter applies to pickups and shift-click leftovers. Shift-click still only stores leftovers when the inventory is full
- Prefs payload (`prefs_v2`) carries the new fields; clients without them (0.2.x) keep the old behaviour. Update server and clients together: a 0.2.x server rejects the longer packet
- Server cuts filter lists to `maxFilterEntries` (default 200, max 1000) and tells the player
- New tests: filter rules, codec compat, size limit, always mode (unit + headless server)

## 0.2.1
- TidyUp lock support now looks for LumenTidyUp (`lumentidyup`) first and falls back to the old TidyUp 0.3.x

## 0.2.0
- Renamed from AutoShulker to LumenAutoShulker (mod id `lumenautoshulker`, package `dev.lumenmc.autoshulker`, jar `lumenautoshulker-<version>+26.3.jar`)
- Network channels moved to the `lumenautoshulker` namespace: old 0.1.0 clients and servers no longer talk to this version, update both sides
- Configs are now `config/lumenautoshulker-server.json` and `config/lumenautoshulker-client.json`; on first start the old `autoshulker-*.json` is copied once (the old file is kept)
- Now uses LumenUI 0.3.0 (renamed from LumenUI) for the options screen
- The `/autoshulker` command keeps its name

## 0.1.0
- First version: pickups and shift-click leftovers go into shulkers when the inventory is full, insert only
- Per-player switches synced to the server, optional TidyUp lock support, action bar message and sound
- Server config, `/autoshulker` commands, LumenUI options screen (optional)
