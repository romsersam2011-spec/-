package dev.astrix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

final class Hud {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;

    static void render(DrawContext g, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        countClicks(mc);
        extras(g, mc);
        if (Config.on("Top HUD")) top(g, mc);
        if (Config.on("Keystrokes")) keys(g, mc);
        if (Config.on("Target HUD") && mc.targetedEntity instanceof PlayerEntity t && !t.isInvisible()) target(g, mc, t);
    }

    private static final long START = System.currentTimeMillis();

    private static void extras(DrawContext g, MinecraftClient mc) {
        int w = g.getScaledWindowWidth(), h = g.getScaledWindowHeight();
        if (Config.on("Crosshair")) {
            int cx = w / 2, cy = h / 2, c = 0xFF000000 | Config.color();
            g.fill(cx - 6, cy, cx - 2, cy + 1, c);
            g.fill(cx + 3, cy, cx + 7, cy + 1, c);
            g.fill(cx, cy - 6, cx + 1, cy - 2, c);
            g.fill(cx, cy + 3, cx + 1, cy + 7, c);
        }
        if (Config.on("Armor Status")) {
            int y = h - 90;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS,
                    EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
                ItemStack item = mc.player.getEquippedStack(slot);
                if (item.isEmpty()) continue;
                g.drawItem(item, w - 60, y);
                if (item.isDamageable()) g.drawTextWithShadow(mc.textRenderer,
                        String.valueOf(item.getMaxDamage() - item.getDamage()), w - 40, y + 4, 0xFFFFFFFF);
                y -= 18;
            }
        }
        if (Config.on("Potion Status")) {
            int y = 30;
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                g.drawTextWithShadow(mc.textRenderer, e.getEffectType().value().getName().getString()
                        + " " + (e.getAmplifier() + 1) + "  " + time, 6, y, 0xFFFFFFFF);
                y += 11;
            }
        }
        if (Config.on("Session Timer")) {
            long sec = (System.currentTimeMillis() - START) / 1000;
            g.drawTextWithShadow(mc.textRenderer, String.format("%d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60),
                    6, h - 14, 0xFFFFFFFF);
        }
    }

    private static void countClicks(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean down = mc.currentScreen == null && GLFW.glfwGetMouseButton(
                mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();
    }

    private static void top(DrawContext g, MinecraftClient mc) {
        StringBuilder s = new StringBuilder("ASTRIX");
        if (Config.on("FPS")) s.append("  |  ").append(mc.getCurrentFps()).append(" FPS");
        if (Config.on("Ping") && mc.getNetworkHandler() != null) {
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) s.append("  |  ").append(e.getLatency()).append(" ms");
        }
        if (Config.on("CPS")) s.append("  |  ").append(CLICKS.size()).append(" CPS");
        if (Config.on("XYZ")) {
            var p = mc.player.getBlockPos();
            s.append("  |  ").append(p.getX()).append(' ').append(p.getY()).append(' ').append(p.getZ());
        }
        if (Config.on("Biome")) mc.world.getBiome(mc.player.getBlockPos()).getKey()
                .ifPresent(k -> s.append("  |  ").append(k.getValue().getPath()));
        String text = s.toString();
        int w = mc.textRenderer.getWidth(text) + 12;
        int x = (g.getScaledWindowWidth() - w) / 2;
        g.fill(x, 4, x + w, 20, 0xA0101018);
        g.fill(x, 20, x + w, 21, 0xFF000000 | Config.color());
        g.drawTextWithShadow(mc.textRenderer, text, x + 6, 8, 0xFFFFFFFF);
    }

    private static void key(DrawContext g, MinecraftClient mc, KeyBinding k, String label, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, k.isPressed() ? 0xD0000000 | Config.color() : 0x90101018);
        g.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }

    private static void keys(DrawContext g, MinecraftClient mc) {
        int y = g.getScaledWindowHeight() / 2;
        key(g, mc, mc.options.forwardKey, "W", 28, y, 20);
        key(g, mc, mc.options.leftKey, "A", 6, y + 22, 20);
        key(g, mc, mc.options.backKey, "S", 28, y + 22, 20);
        key(g, mc, mc.options.rightKey, "D", 50, y + 22, 20);
        key(g, mc, mc.options.jumpKey, "SPACE", 6, y + 44, 64);
    }

    private static void target(DrawContext g, MinecraftClient mc, PlayerEntity t) {
        int x = g.getScaledWindowWidth() / 2 + 20, y = g.getScaledWindowHeight() / 2 + 10;
        float hp = t.getHealth(), max = Math.max(1, t.getMaxHealth());
        g.fill(x, y, x + 130, y + 40, 0xB0101018);
        g.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 6, y + 5, 0xFFFFFFFF);
        g.drawTextWithShadow(mc.textRenderer, String.format("HP %.1f / %.0f   Armor %d", hp, max, t.getArmor()),
                x + 6, y + 17, 0xFFCCCCCC);
        g.fill(x + 6, y + 30, x + 124, y + 35, 0xFF333340);
        g.fill(x + 6, y + 30, x + 6 + (int) (118 * Math.min(1, hp / max)), y + 35, 0xFF000000 | Config.color());
    }
}
