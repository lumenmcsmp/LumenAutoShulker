package dev.lumenmc.autoshulker.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * C2S, sent on join and whenever something changes: the player's own switches plus TidyUp's slot-lock mask
 * (bit i = inventory slot i), so the server can honour locks on every pickup.
 */
public record PrefsPayload(boolean autoPickup, boolean shiftClick, boolean skipLockedBoxes, long lockMask) implements CustomPacketPayload {
    public static final Type<PrefsPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("lumenautoshulker", "prefs_v2"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PrefsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, PrefsPayload::autoPickup,
            ByteBufCodecs.BOOL, PrefsPayload::shiftClick,
            ByteBufCodecs.BOOL, PrefsPayload::skipLockedBoxes,
            ByteBufCodecs.VAR_LONG, PrefsPayload::lockMask,
            PrefsPayload::new);

    @Override
    public Type<PrefsPayload> type() { return TYPE; }
}
