package dev.lumenmc.autoshulker.logic;

import dev.lumenmc.backpacks.WornBackpack;
import dev.lumenmc.backpacks.api.ItemContainerView;
import dev.lumenmc.backpacks.api.ItemContainers;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The ONLY class that touches LumenBackpacks classes. Callers must check {@code FabricLoader.isModLoaded("lumenbackpacks")}
 * first, so without that mod this class is never loaded. Only the WORN backpack counts (not ones carried in the inventory).
 * The container API never creates or destroys items and saves the shulker and its backpack by itself.
 */
public final class BackpackShulkers {
    private BackpackShulkers() {}

    public static List<ShulkerStore.Box> boxes(ServerPlayer p) {
        List<ShulkerStore.Box> out = new ArrayList<>();
        try {
            List<ItemContainerView> bags = ItemContainers.backpacksOf(p);
            // backpacksOf puts the worn one first; skip it when nothing is worn (then the first is a carried one).
            if (bags.isEmpty() || bags.get(0).owner() != WornBackpack.get(p)) return out;
            for (ItemContainerView child : ItemContainers.childrenOf(bags.get(0))) {
                if (ShulkerStore.usable(child.owner())) out.add(new ViewBox(child));
            }
        } catch (RuntimeException | LinkageError e) {
            dev.lumenmc.autoshulker.LumenAutoShulker.LOGGER.warn("LumenBackpacks API failed, ignoring backpack shulkers", e);
            out.clear();
        }
        return out;
    }

    private record ViewBox(ItemContainerView view) implements ShulkerStore.Box {
        @Override
        public boolean holds(ItemStack like) {
            return view.count(s -> ItemStack.isSameItemSameComponents(s, like)) > 0;
        }

        @Override
        public boolean holdsPlain(ItemStack like) {
            return view.count(s -> s.is(like.getItem()) && !SpecialItems.isOwnType(s)) > 0;
        }

        @Override
        public int insert(ItemStack in) {
            if (!ShulkerStore.storable(in)) return 0;
            ItemStack rest = view.insert(in); // does not modify "in", returns what did not fit
            int moved = in.getCount() - rest.getCount();
            if (moved > 0) in.shrink(moved);
            return moved;
        }
    }
}
