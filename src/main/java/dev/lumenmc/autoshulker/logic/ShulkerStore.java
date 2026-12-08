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

    /**
     * A shulker this mod may fill: a single box that is not an unopened loot container (container_loot would be rolled into the
     * remaining free slots on first open and the overflow lost) and whose contents fit our 27 slots (rewriting a longer
     * contents list would drop the items past slot 27).
     */
    public static boolean usable(ItemStack s) {
        return isShulker(s) && !s.has(DataComponents.CONTAINER_LOOT)
                && s.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).size() <= SLOTS;
    }

    /** Can this stack go into a shulker at all (no shulkers inside shulkers, no backpacks, respects vanilla's nesting rule). */
    public static boolean storable(ItemStack s) {
        return !s.isEmpty() && s.getItem().canFitInsideContainerItems()
                && !(s.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock)
                && !SpecialItems.carriesBackpack(s);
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

    /** Holds the ordinary version of {@code like}'s item (e.g. real compasses, for a mirror). */
    private static boolean holdsPlain(ItemStack box, ItemStack like) {
        for (ItemStack s : read(box)) if (!s.isEmpty() && s.is(like.getItem()) && !SpecialItems.isOwnType(s)) return true;
        return false;
    }

    /** Moves as much of {@code in} as fits into {@code box} (partial stacks first, then empty slots). Returns the count moved; {@code in} shrinks. */
    public static int insert(ItemStack box, ItemStack in) {
        if (!usable(box) || !storable(in)) return 0;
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

    /** A place that can take items: a shulker stack in the inventory, or a shulker inside a backpack (see BackpackShulkers). */
    public interface Box {
        /** Already holds this item (same item and components). */
        boolean holds(ItemStack like);

        /** Holds ordinary items of the same base as {@code like} (see {@link SpecialItems#isOwnType}). */
        boolean holdsPlain(ItemStack like);

        /** Moves as much of {@code in} as fits, shrinking it. Returns the count moved. Must never create or destroy items. */
        int insert(ItemStack in);
    }

    public static Box boxOf(ItemStack box) { return new StackBox(box); }

    private record StackBox(ItemStack box) implements Box {
        @Override public boolean holds(ItemStack like) { return usable(box) && ShulkerStore.holds(box, like); }
        @Override public boolean holdsPlain(ItemStack like) { return ShulkerStore.holdsPlain(box, like); }
        @Override public int insert(ItemStack in) { return ShulkerStore.insert(box, in); }
    }

    /**
     * Stores {@code in} into {@code boxes}: boxes that already hold the item first, then any box with room.
     * Returns the count moved; {@code in} shrinks by that much.
     */
    public static int store(List<ItemStack> boxes, ItemStack in) {
        return storeInto(boxes.stream().<Box>map(StackBox::new).toList(), in);
    }

    /** Same as {@link #store} over any {@link Box}es, in the given order of preference. */
    public static int storeInto(List<? extends Box> boxes, ItemStack in) {
        if (!storable(in)) return 0;
        int before = in.getCount();
        if (SpecialItems.isOwnType(in)) { // a mirror must not disappear into the compass box
            ItemStack like = in.copy();
            boxes = boxes.stream().filter(b -> !b.holdsPlain(like)).toList();
        }
        for (Box b : boxes) {
            if (in.isEmpty()) break;
            if (b.holds(in)) b.insert(in);
        }
        for (Box b : boxes) {
            if (in.isEmpty()) break;
            b.insert(in);
        }
        return before - in.getCount();
    }
}
