package dev.lumenmc.autoshulker.mixin;

import dev.lumenmc.autoshulker.logic.Overflow;
import dev.lumenmc.autoshulker.server.PlayerPrefs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    /** Shift-click out of a container into a full inventory: what vanilla left behind goes to shulkers. */
    @Inject(method = "doClick", at = @At("RETURN"))
    private void lumenautoshulker$quickMove(int slotIndex, int button, ContainerInput input, Player player, CallbackInfo ci) {
        if (input != ContainerInput.QUICK_MOVE || !(player instanceof ServerPlayer sp)) return;
        if (!PlayerPrefs.shiftClick(sp) || !Overflow.active(sp)) return;
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (slotIndex < 0 || slotIndex >= menu.slots.size()) return;
        Slot slot = menu.slots.get(slotIndex);
        // Plain container slots only: never crafting results, backpack slots or the player's own inventory.
        if (slot.getClass() != Slot.class || slot.container instanceof Inventory) return;
        ItemStack st = slot.getItem();
        Inventory inv = sp.getInventory();
        if (st.isEmpty() || !Overflow.full(inv, st)) return;
        if (Overflow.toShulkers(sp, st) > 0) {
            slot.set(st.isEmpty() ? ItemStack.EMPTY : st);
            slot.setChanged();
        }
    }
}
