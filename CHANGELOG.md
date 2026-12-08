# Changelog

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
