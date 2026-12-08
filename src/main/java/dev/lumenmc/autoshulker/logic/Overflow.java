package dev.lumenmc.autoshulker.logic;

import dev.lumenmc.autoshulker.net.PrefsPayload;
import dev.lumenmc.autoshulker.server.Notices;
import dev.lumenmc.autoshulker.server.PlayerPrefs;
import dev.lumenmc.autoshulker.server.ServerConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Glue between the mixins and {@link ShulkerStore}: what to do with a stack that does not fit. */
public final class Overflow {
    private Overflow() {}

    public static boolean active(ServerPlayer p) {
        return !p.isSpectator() && ServerConfig.get().activeIn(p.level().dimension().identifier().toString());
    }

    /**
     * Stores {@code stack} into the shulkers of the player's main inventory. Returns the count moved; {@code stack} shrinks.
     * With the player's "skip locked shulkers" switch on, shulkers in TidyUp-locked slots are left alone.
     */
    public static int toShulkers(ServerPlayer p, ItemStack stack) {
        if (!ShulkerStore.storable(stack)) return 0;
        Inventory inv = p.getInventory();
        PrefsPayload prefs = PlayerPrefs.of(p);
        if (!prefs.filter().allows(stack)) return 0;
        List<ShulkerStore.Box> boxes = new ArrayList<>();
        for (int i = 0; i < 36; i++) {
            ItemStack s = inv.getItem(i);
            if (!ShulkerStore.isShulker(s)) continue;
            if (prefs.skipLockedBoxes() && (prefs.lockMask() & (1L << i)) != 0) continue;
            boxes.add(ShulkerStore.boxOf(s));
        }
        // Shulkers inside the worn LumenBackpacks backpack (optional mod): after the inventory ones unless backpackFirst.
        if (ServerConfig.get().useBackpackShulkers && net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("lumenbackpacks")) {
            List<ShulkerStore.Box> bag = BackpackShulkers.boxes(p);
            if (!bag.isEmpty()) boxes.addAll(ServerConfig.get().backpackFirst ? 0 : boxes.size(), bag);
        }
        if (boxes.isEmpty()) return 0;
        ItemStack like = stack.copy();
        int moved = ShulkerStore.storeInto(boxes, stack);
        if (moved > 0) {
            inv.setChanged();
            Notices.record(p, like, moved);
        }
        return moved;
    }

    /** No free slot and no partial stack of this item: vanilla cannot take it. */
    public static boolean full(Inventory inv, ItemStack stack) {
        return inv.getFreeSlot() == -1 && inv.getSlotWithRemainingSpace(stack) == -1;
    }
}
