package dev.zyphervision.armourhudplus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ArmourHudPlusClient implements ClientModInitializer {
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("armourhudplus", "main"));
    private static KeyBinding toggleKey;
    private static boolean enabled = true;

    @Override public void onInitializeClient() {
        toggleKey = new KeyBinding("key.armourhudplus.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, CATEGORY);
        net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(toggleKey);
        ClientTickEvents.END_CLIENT_TICK.register(client -> { while (toggleKey.wasPressed()) enabled = !enabled; });
        HudRenderCallback.EVENT.register((draw, tickCounter) -> render(draw));
    }

    private static void render(DrawContext draw) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!enabled || client.player == null || client.options.hudHidden) return;
        ItemStack[] armor = {
            client.player.getEquippedStack(EquipmentSlot.HEAD),
            client.player.getEquippedStack(EquipmentSlot.CHEST),
            client.player.getEquippedStack(EquipmentSlot.LEGS),
            client.player.getEquippedStack(EquipmentSlot.FEET)
        };
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        int startX = screenW / 2 - 36;
        int y = screenH - 58;
        for (int i = 0; i < armor.length; i++) {
            ItemStack stack = armor[i];
            int x = startX + i * 18;
            // Vanilla inventory slot texture keeps the slot appearance resource-pack compatible.
            draw.drawGuiTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED,
                    Identifier.ofVanilla("container/slot"), x, y, 18, 18);
            if (!stack.isEmpty()) {
                draw.drawItem(stack, x + 1, y + 1);
                if (stack.isDamageable()) {
                    int remaining = stack.getMaxDamage() - stack.getDamage();
                    int colour = durabilityColour(stack);
                    String value = Integer.toString(remaining);
                    int textX = x + (18 - client.textRenderer.getWidth(value)) / 2;
                    draw.drawText(client.textRenderer, value, textX, y - 9, colour, true);
                }
            }
        }
    }

    private static int durabilityColour(ItemStack stack) {
        double ratio = (double) (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
        if (ratio <= 0.10) return 0xFFFF5555;
        if (ratio <= 0.25) return 0xFFFFAA00;
        if (ratio <= 0.50) return 0xFFFFFF55;
        return 0xFF55FF55;
    }
}
