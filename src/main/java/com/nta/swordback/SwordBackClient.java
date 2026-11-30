package com.nta.swordback;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

public class SwordBackClient implements ClientModInitializer {
    private static int ticks = 0;

    @Override
    public void onInitializeClient() {
        SwordBackConfig.get();

        ClientPlayNetworking.registerGlobalReceiver(SwordStatePayload.ID,
                (payload, context) -> context.client().execute(() -> BackSwordTracker.apply(payload)));

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) -> {
                    if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                        registrationHelper.register(new BackSwordFeatureRenderer(playerRenderer));
                    }
                });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++ticks % 100 == 0) BackSwordTracker.cleanup();
        });
    }
}
