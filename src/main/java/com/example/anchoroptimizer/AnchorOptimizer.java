package com.example.anchoroptimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Baktigin respawn anchor'u otomatik sarj edip patlatir.
 * Toggle: R tusu (Controls menusunden degistirilebilir).
 * Not: Anchor yalnizca Overworld/End'de patlar; Nether'de patlamaz.
 * Ayarlar: config/anchoroptimizer.properties
 */
public class AnchorOptimizer implements ClientModInitializer {
    /** Sarj ile patlatma arasindaki bekleme (tick). 0 = ayni tick icinde. */
    static int delayTicks = 0;
    /** Bir islem bittikten sonra yenisi icin bekleme (tick). */
    static int cooldownTicks = 2;

    private static KeyMapping toggleKey;
    private boolean enabled = false;
    private int wait = 0;
    private boolean pendingExplode = false;

    @Override
    public void onInitializeClient() {
        loadConfig();
        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.anchoroptimizer.toggle", GLFW.GLFW_KEY_R, "category.anchoroptimizer"));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void loadConfig() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("anchoroptimizer.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file)) { p.load(r); }
            }
            delayTicks = Math.max(0, Integer.parseInt(p.getProperty("delayTicks", "0").trim()));
            cooldownTicks = Math.max(0, Integer.parseInt(p.getProperty("cooldownTicks", "2").trim()));
            p.setProperty("delayTicks", Integer.toString(delayTicks));
            p.setProperty("cooldownTicks", Integer.toString(cooldownTicks));
            try (Writer w = Files.newBufferedWriter(file)) { p.store(w, "Anchor Optimizer (tick: 20 tick = 1 sn)"); }
        } catch (IOException | NumberFormatException e) {
            delayTicks = 0;
            cooldownTicks = 2;
        }
    }

    private void tick(Minecraft mc) {
        while (toggleKey.consumeClick()) {
            enabled = !enabled;
            if (mc.player != null) {
                mc.player.displayClientMessage(
                        Component.literal("Anchor Optimizer: " + (enabled ? "ACIK" : "KAPALI")), true);
            }
        }
        if (!enabled || mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) return;

        if (wait > 0) { wait--; return; }

        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            pendingExplode = false;
            return;
        }
        var state = mc.level.getBlockState(hit.getBlockPos());
        if (!state.is(Blocks.RESPAWN_ANCHOR)) { pendingExplode = false; return; }

        int charge = state.getValue(RespawnAnchorBlock.CHARGE);

        if (charge == 0 && !pendingExplode) {
            int glow = findSlot(mc, true);
            if (glow < 0) return;
            use(mc, glow, hit);
            pendingExplode = true;
            if (delayTicks > 0) { wait = delayTicks; return; }
            explode(mc, hit);
        } else {
            explode(mc, hit);
        }
    }

    private void explode(Minecraft mc, BlockHitResult hit) {
        int other = findSlot(mc, false);
        if (other < 0) return;
        use(mc, other, hit);
        pendingExplode = false;
        wait = cooldownTicks;
    }

    private void use(Minecraft mc, int slot, BlockHitResult hit) {
        mc.player.getInventory().setSelectedSlot(slot);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    /** Hotbar'da glowstone (true) veya glowstone olmayan (false) ilk slotu arar. */
    private int findSlot(Minecraft mc, boolean glowstone) {
        for (int i = 0; i < 9; i++) {
            boolean isGlow = mc.player.getInventory().getItem(i).is(Items.GLOWSTONE);
            if (isGlow == glowstone) return i;
        }
        return -1;
    }
}
