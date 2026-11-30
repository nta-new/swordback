package com.nta.swordback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

import java.util.HashMap;
import java.util.Map;

/** Ve thanh kiem vac cheo sau lung nguoi choi. */
public class BackSwordFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private final Map<Integer, ItemRenderState> states = new HashMap<>();
    private final Map<Integer, ItemStack> lastStacks = new HashMap<>();

    public BackSwordFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        SwordBackConfig cfg = SwordBackConfig.get();
        if (!cfg.enabled || state.invisible || state.spectator) return;

        BackSwordTracker.Entry entry = BackSwordTracker.get(state.id);
        if (entry == null) return;
        ItemStack stack = BackSwordTracker.visibleStack(entry, state.age);
        if (stack.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        Entity entity = mc.world.getEntityById(state.id);
        if (!(entity instanceof LivingEntity living)) return;

        ItemRenderState itemState = states.computeIfAbsent(state.id, k -> new ItemRenderState());
        ItemStack last = lastStacks.get(state.id);
        if (last == null || !ItemStack.areEqual(last, stack)) {
            mc.getItemModelManager().updateForLivingEntity(itemState, stack, ItemDisplayContext.NONE, living);
            lastStacks.put(state.id, stack.copy());
        }
        if (itemState.isEmpty()) return;

        matrices.push();
        this.getContextModel().body.applyTransform(matrices);     // di theo than nguoi (ke ca khi cui xuong)
        matrices.translate(cfg.offsetX, cfg.offsetY, cfg.offsetZ);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) cfg.rotX));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) cfg.rotY));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) cfg.rotZ));
        float s = (float) cfg.scale;
        matrices.scale(s, s, s);
        itemState.render(matrices, queue, light, OverlayTexture.DEFAULT_UV, state.outlineColor);
        matrices.pop();
    }
}
