package com.nta.swordback;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Phia may chu: theo doi o trang bi (thanh nhanh 1-9) cua tung nguoi choi.
 * Kiem nam trong cac o nhanh nhung KHONG duoc cam se duoc vac sau lung,
 * va thong tin do duoc gui cho tat ca nguoi choi dang nhin thay ho.
 */
public class SwordBackMod implements ModInitializer {
    public static final String MOD_ID = "swordback";

    private static final Map<UUID, ItemStack> LAST_BACK = new HashMap<>();
    private static final Map<UUID, ItemStack> LAST_HELD = new HashMap<>();
    private static int tickCounter = 0;

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(SwordStatePayload.ID, SwordStatePayload.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(SwordBackMod::tick);

        // nguoi choi moi nhin thay mot nguoi choi khac -> gui trang thai kiem hien tai
        EntityTrackingEvents.START_TRACKING.register((trackedEntity, viewer) -> {
            if (trackedEntity instanceof ServerPlayerEntity tracked) {
                ItemStack back = LAST_BACK.getOrDefault(tracked.getUuid(), ItemStack.EMPTY);
                ServerPlayNetworking.send(viewer, new SwordStatePayload(tracked.getId(), back.copy(), 0));
            }
        });
    }

    private static boolean isSword(ItemStack stack) {
        return !stack.isEmpty() && stack.isIn(ItemTags.SWORDS);
    }

    private static void tick(MinecraftServer server) {
        Set<UUID> online = new HashSet<>();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();
            online.add(id);

            PlayerInventory inv = player.getInventory();
            int selected = inv.getSelectedSlot();
            ItemStack held = player.getMainHandStack();
            boolean holdingSword = isSword(held);

            // thanh kiem dau tien trong cac o nhanh (khong tinh o dang cam)
            ItemStack back = ItemStack.EMPTY;
            for (int slot = 0; slot < 9; slot++) {
                if (slot == selected) continue;
                ItemStack s = inv.getStack(slot);
                if (isSword(s)) { back = s; break; }
            }

            ItemStack prevBack = LAST_BACK.get(id);
            ItemStack prevHeld = LAST_HELD.get(id);
            int event = 0;
            if (prevHeld != null && prevBack != null) {
                boolean prevHeldSword = isSword(prevHeld);
                if (holdingSword && !prevHeldSword && ItemStack.areItemsAndComponentsEqual(prevBack, held)) {
                    event = 1;                                   // rut kiem tu sau lung
                } else if (!holdingSword && prevHeldSword && !back.isEmpty()
                        && ItemStack.areItemsAndComponentsEqual(prevHeld, back)) {
                    event = 2;                                   // cat kiem ra sau lung
                }
            }

            boolean changed = prevBack == null || !ItemStack.areEqual(prevBack, back);
            if (changed || event != 0) {
                SwordStatePayload payload = new SwordStatePayload(player.getId(), back.copy(), event);
                ServerPlayNetworking.send(player, payload);
                for (ServerPlayerEntity other : PlayerLookup.tracking(player)) {
                    ServerPlayNetworking.send(other, payload);
                }
                LAST_BACK.put(id, back.copy());
            }
            LAST_HELD.put(id, held.copy());
        }

        if (++tickCounter % 200 == 0) {
            LAST_BACK.keySet().retainAll(online);
            LAST_HELD.keySet().retainAll(online);
        }
    }
}
