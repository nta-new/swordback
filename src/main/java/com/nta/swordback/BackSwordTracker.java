package com.nta.swordback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/** Phia client: nho thanh kiem sau lung cua tung nguoi choi va tien do hoat anh rut/cat kiem. */
public final class BackSwordTracker {
    public static final class Entry {
        public ItemStack stack = ItemStack.EMPTY;
        public ItemStack prevStack = ItemStack.EMPTY;
        public boolean active = false;
        public int event = 0;
        public float startAge = 0f;
    }

    private static final Map<Integer, Entry> MAP = new HashMap<>();

    private BackSwordTracker() {}

    public static void apply(SwordStatePayload payload) {
        Entry e = MAP.computeIfAbsent(payload.entityId(), k -> new Entry());
        if (payload.event() != 0) {
            MinecraftClient mc = MinecraftClient.getInstance();
            Entity entity = mc.world == null ? null : mc.world.getEntityById(payload.entityId());
            if (entity != null) {
                e.prevStack = e.stack;
                e.event = payload.event();
                e.startAge = entity.age;
                e.active = true;
            }
        }
        e.stack = payload.stack();
    }

    public static Entry get(int entityId) {
        return MAP.get(entityId);
    }

    private static float progress(Entry e, float age) {
        return (age - e.startAge) / Math.max(1, SwordBackConfig.get().animationTicks);
    }

    /** Thanh kiem can ve sau lung o thoi diem nay (nua dau hoat anh: kiem cu, nua sau: kiem moi). */
    public static ItemStack visibleStack(Entry e, float age) {
        if (!e.active) return e.stack;
        float p = progress(e, age);
        if (p >= 1f) { e.active = false; return e.stack; }
        return p < 0.5f ? e.prevStack : e.stack;
    }

    /** 0..1..0: muc do tay dua ra sau lung. */
    public static float armFactor(int entityId, float age) {
        Entry e = MAP.get(entityId);
        if (e == null || !e.active) return 0f;
        float p = progress(e, age);
        if (p < 0f || p >= 1f) return 0f;
        return (float) Math.sin(Math.PI * p);
    }

    public static void cleanup() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) { MAP.clear(); return; }
        MAP.keySet().removeIf(id -> mc.world.getEntityById(id) == null);
    }
}
