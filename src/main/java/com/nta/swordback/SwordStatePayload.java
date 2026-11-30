package com.nta.swordback;

import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Server -> client: thanh kiem dang duoc vac sau lung cua nguoi choi (entityId).
 * event: 0 = chi cap nhat, 1 = vua rut kiem (tay ra sau lay kiem), 2 = vua cat kiem (tay ra sau cat kiem).
 */
public record SwordStatePayload(int entityId, ItemStack stack, int event) implements CustomPayload {
    public static final CustomPayload.Id<SwordStatePayload> ID =
            new CustomPayload.Id<>(Identifier.of(SwordBackMod.MOD_ID, "state"));

    public static final PacketCodec<RegistryByteBuf, SwordStatePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, SwordStatePayload::entityId,
            ItemStack.OPTIONAL_PACKET_CODEC, SwordStatePayload::stack,
            PacketCodecs.VAR_INT, SwordStatePayload::event,
            SwordStatePayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
