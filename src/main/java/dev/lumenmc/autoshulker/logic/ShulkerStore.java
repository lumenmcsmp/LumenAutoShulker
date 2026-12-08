package dev.lumenmc.autoshulker.logic;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/**
 * Insert-only access to the contents of shulker box items (vanilla {@code DataComponents.CONTAINER}, also what Easy
 * Shulker Boxes and Item Interactions use). Nothing here ever removes an item from a shulker.
 */
public final class ShulkerStore {
    private ShulkerStore() {}

    public static final int SLOTS = 27;

    /** A single shulker box item (stacked boxes, e.g. from Carpet, are left alone). */
    public static boolean isShulker(ItemStack s) {
        return s.getCount() == 1 && s.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock;
    }

    /** Can this stack go into a shulker at all (no shulkers inside shulkers, respects vanilla's nesting rule). */
    public static boolean storable(ItemStack s) {
        return !s.isEmpty() && s.getItem().canFitInsideContainerItems()
                && !(s.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock);
    }

    /** Always read from the live stack: another mod may have changed it since the last look. */
    public static NonNullList<ItemStack> read(ItemStack box) {
        NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        return items;
    }

    static void write(ItemStack box, NonNullList<ItemStack> items) {
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    public static boolean holds(ItemStack box, ItemStack like) {
        for (ItemStack s : read(box)) if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, like)) return true;
        return false;
    }

    /** Moves as much of {@code in} as fits into {@code box} (partial stacks first, then empty slots). Returns the count moved; {@code in} shrinks. */
    public static int insert(ItemStack box, ItemStack in) {
        if (!isShulker(box) || !storable(in)) return 0;
        NonNullList<ItemStack> items = read(box);
        int before = in.getCount();
        for (ItemStack s : items) {
            if (in.isEmpty()) break;
            if (s.isEmpty() || !ItemStack.isSameItemSameComponents(s, in)) continue;
            int room = s.getMaxStackSize() - s.getCount();
            if (room <= 0) continue;
            int n = Math.min(room, in.getCount());
            s.grow(n);
            in.shrink(n);
        }
        for (int i = 0; i < SLOTS && !in.isEmpty(); i++) {
            if (!items.get(i).isEmpty()) continue;
            int n = Math.min(in.getMaxStackSize(), in.getCount());
            items.set(i, in.copyWithCount(n));
            in.shrink(n);
        }
        int moved = before - in.getCount();
        if (moved > 0) write(box, items);
        return moved;
    }

    /**
     * Stores {@code in} into {@code boxes}: boxes that already hold the item first, then any box with room.
     * Returns the count moved; {@code in} shrinks by that much.
     */
    public static int store(List<ItemStack> boxes, ItemStack in) {
        if (!storable(in)) return 0;
        int before = in.getCount();
        for (ItemStack b : boxes) {
            if (in.isEmpty()) break;
            if (isShulker(b) && holds(b, in)) insert(b, in);
        }
        for (ItemStack b : boxes) {
            if (in.isEmpty()) break;
            insert(b, in);
        }
        return before - in.getCount();
    }
}
