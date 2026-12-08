package dev.lumenmc.autoshulker;

import dev.lumenmc.autoshulker.logic.ShulkerStore;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShulkerStoreTest {
    @BeforeAll
    static void boot() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        DataComponentMap plain = DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 64).build();
        BuiltInRegistries.ITEM.listElements().forEach(h -> {
            if (!h.areComponentsBound()) h.bindComponents(plain);
        });
    }

    private static int total(ItemStack box, ItemStack like) {
        int n = 0;
        for (ItemStack s : ShulkerStore.read(box)) if (ItemStack.isSameItemSameComponents(s, like)) n += s.getCount();
        return n;
    }

    @Test
    void insertFillsPartialThenEmpty() {
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        ItemStack in = new ItemStack(Items.STONE, 64);
        assertEquals(64, ShulkerStore.insert(box, in));
        ItemStack more = new ItemStack(Items.STONE, 100);
        assertEquals(100, ShulkerStore.insert(box, more));
        assertTrue(more.isEmpty());
        assertEquals(164, total(box, new ItemStack(Items.STONE)));
    }

    @Test
    void holdingBoxIsPreferred() {
        ItemStack empty = new ItemStack(Items.SHULKER_BOX);
        ItemStack holder = new ItemStack(Items.DYED_SHULKER_BOX.black());
        ShulkerStore.insert(holder, new ItemStack(Items.DIRT, 10));
        ItemStack in = new ItemStack(Items.DIRT, 5);
        assertEquals(5, ShulkerStore.store(List.of(empty, holder), in));
        assertEquals(15, total(holder, new ItemStack(Items.DIRT)));
        assertEquals(0, total(empty, new ItemStack(Items.DIRT)));
    }

    @Test
    void neverNestsAndIgnoresStackedBoxes() {
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        ItemStack other = new ItemStack(Items.DYED_SHULKER_BOX.red());
        assertEquals(0, ShulkerStore.insert(box, other));
        ItemStack stacked = new ItemStack(Items.SHULKER_BOX, 2);
        assertEquals(0, ShulkerStore.insert(stacked, new ItemStack(Items.STONE, 1)));
    }

    @Test
    void fullBoxTakesNothingAndRemainderStays() {
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        ItemStack fill = new ItemStack(Items.COBBLESTONE, 64 * 27);
        // insert chunks of one stack at a time like the game does
        for (int i = 0; i < 27; i++) ShulkerStore.insert(box, new ItemStack(Items.COBBLESTONE, 64));
        ItemStack in = new ItemStack(Items.DIRT, 3);
        assertEquals(0, ShulkerStore.insert(box, in));
        assertEquals(3, in.getCount());
        assertEquals(64 * 27, total(box, new ItemStack(Items.COBBLESTONE)));
    }

    @Test
    void neverRemovesAnything() {
        ItemStack box = new ItemStack(Items.SHULKER_BOX);
        ShulkerStore.insert(box, new ItemStack(Items.STONE, 30));
        ShulkerStore.insert(box, new ItemStack(Items.DIRT, 7));
        assertEquals(30, total(box, new ItemStack(Items.STONE)));
        assertEquals(7, total(box, new ItemStack(Items.DIRT)));
    }

    /** A fake box (stands in for a shulker inside a backpack): the Box interface is the only thing the store sees. */
    private static final class FakeBox implements ShulkerStore.Box {
        final ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
        final String name;
        final List<String> log;
        FakeBox(String name, List<String> log) { this.name = name; this.log = log; }
        @Override public boolean holds(ItemStack like) { return ShulkerStore.holds(shulker, like); }
        @Override public int insert(ItemStack in) { int n = ShulkerStore.insert(shulker, in); if (n > 0) log.add(name); return n; }
    }

    @Test
    void boxesAreTriedInOrderHolderFirst() {
        List<String> log = new java.util.ArrayList<>();
        FakeBox inv = new FakeBox("inv", log), bag = new FakeBox("bag", log);
        // order of preference: inventory box first, then backpack box
        assertEquals(10, ShulkerStore.storeInto(List.of(inv, bag), new ItemStack(Items.DIRT, 10)));
        assertEquals(List.of("inv"), log);
        // now the bag box holds apples: it wins over the (empty for apples) inventory box
        ShulkerStore.insert(bag.shulker, new ItemStack(Items.APPLE, 1));
        log.clear();
        assertEquals(4, ShulkerStore.storeInto(List.of(inv, bag), new ItemStack(Items.APPLE, 4)));
        assertEquals(List.of("bag"), log);
        assertEquals(5, total(bag.shulker, new ItemStack(Items.APPLE)));
    }

    @Test
    void overflowToSecondBoxConservesAndNeverNests() {
        List<String> log = new java.util.ArrayList<>();
        FakeBox a = new FakeBox("a", log), b = new FakeBox("b", log);
        for (int i = 0; i < 27; i++) ShulkerStore.insert(a.shulker, new ItemStack(Items.STONE, 64));
        ItemStack in = new ItemStack(Items.DIRT, 100);
        assertEquals(100, ShulkerStore.storeInto(List.of(a, b), in));
        assertTrue(in.isEmpty());
        assertEquals(100, total(b.shulker, new ItemStack(Items.DIRT)));
        assertEquals(64 * 27, total(a.shulker, new ItemStack(Items.STONE)));
        ItemStack box = new ItemStack(Items.DYED_SHULKER_BOX.red());
        assertEquals(0, ShulkerStore.storeInto(List.of(a, b), box));
    }
}
