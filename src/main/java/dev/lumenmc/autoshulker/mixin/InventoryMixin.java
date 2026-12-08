package dev.lumenmc.autoshulker.mixin;

import dev.lumenmc.autoshulker.logic.Overflow;
import dev.lumenmc.autoshulker.server.PlayerPrefs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    /** "Always" mode: eligible items go to shulkers first, even with room in the inventory; the rest continues as vanilla. */
    @Inject(method = "add(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void lumenautoshulker$always(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot != -1 || stack.isEmpty()) return;
        Inventory inv = (Inventory) (Object) this;
        if (!(inv.player instanceof ServerPlayer sp) || !PlayerPrefs.pickup(sp) || !PlayerPrefs.of(sp).always() || !Overflow.active(sp)) return;
        if (Overflow.toShulkers(sp, stack) > 0 && stack.isEmpty()) cir.setReturnValue(true);
    }

    /** add(ItemStack) delegates here with slot -1 (automatic placement): whatever vanilla could not place goes to shulkers. */
    @Inject(method = "add(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"), cancellable = true)
    private void lumenautoshulker$overflow(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot != -1 || stack.isEmpty()) return; // fast path: everything fit
        Inventory inv = (Inventory) (Object) this;
        if (!(inv.player instanceof ServerPlayer sp) || !PlayerPrefs.pickup(sp) || !Overflow.active(sp)) return;
        if (Overflow.toShulkers(sp, stack) > 0) cir.setReturnValue(true);
    }
}
