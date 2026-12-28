package dev.astrix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Astrix implements ClientModInitializer {
    private int age;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.astrix.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("astrix", "main"))));
        HudElementRegistry.addLast(Identifier.of("astrix", "hud"), Hud::render);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && Config.on("Hit Particles") && !player.isSpectator()) {
                MinecraftClient mc = MinecraftClient.getInstance();
                DustParticleEffect dust = new DustParticleEffect(Config.color(), 1.2f);
                for (int i = 0; i < 24; i++) {
                    mc.world.addParticleClient(dust,
                            entity.getX() + (Math.random() - .5) * entity.getWidth() * 1.5,
                            entity.getY() + Math.random() * entity.getHeight(),
                            entity.getZ() + (Math.random() - .5) * entity.getWidth() * 1.5,
                            0, 0, 0);
                }
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
            if (mc.world == null || ++age % 2 != 0 || !Config.on("Target Ring")) return;
            if (mc.targetedEntity instanceof PlayerEntity t && !t.isInvisible()) {
                DustParticleEffect dust = new DustParticleEffect(Config.color(), .7f);
                for (int i = 0; i < 3; i++) {
                    double a = age * .15 + i * Math.PI * 2 / 3;
                    mc.world.addParticleClient(dust, t.getX() + Math.cos(a) * .8,
                            t.getY() + 1 + Math.sin(age * .1) * .8, t.getZ() + Math.sin(a) * .8, 0, 0, 0);
                }
            }
        });
    }
}
