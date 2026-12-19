package com.zyphervision.armourhudplus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Standalone numerical armor durability HUD. */
public final class ArmourHudPlus implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Kept on the stable Fabric HUD callback so the same implementation can
        // be compiled for every requested 1.21.x target without version-specific mixins.
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(context));
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden || client.player.isSpectator()) return;

        int x = 8;
        int bottom = context.getScaledWindowHeight() - 58;
        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };

        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = client.player.getEquippedStack(slots[i]);
            if (stack.isEmpty()) continue;

            int y = bottom - (i * 20);
            context.drawItem(stack, x, y);
            if (stack.isDamageable()) {
                int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamage());
                int color = remaining <= 10 ? 0xFFFF5555 : remaining <= 25 ? 0xFFFFAA00 : 0xFFFFFFFF;
                String value = Integer.toString(remaining);
                int textX = x + 18;
                int textY = y + 5;
                context.drawText(client.textRenderer, value, textX + 1, textY + 1, 0xB0000000, false);
                context.drawText(client.textRenderer, value, textX, textY, color, false);
            }
        }
    }
}
