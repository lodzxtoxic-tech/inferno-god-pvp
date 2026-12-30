package com.inferno.godpvp;

import com.google.gson.Gson;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class InfernoGodPvP implements ClientModInitializer {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("inferno_god_pvp.json");

    @Override public void onInitializeClient() {
        load();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("inferno_god_pvp", "main"));
        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.inferno_god_pvp.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));

        ClientPreAttackCallback.EVENT.register((mc, player, count) -> {
            safe(Modules.CPS, () -> Modules.CPS.add(count));
            safe(Modules.COMBAT, () -> Modules.COMBAT.attack(mc, count));
            return false; // never changes the attack
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.gui.setScreen(new MainScreen());
            if (mc.player == null) return;
            for (Module m : Modules.ALL) safe(m, () -> m.tick(mc));
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("inferno_god_pvp", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            int[] y = {6};
            for (Module m : Modules.ALL) safe(m, () -> y[0] += m.render(g, mc, 6, y[0]) + 2);
        });
    }

    /** One broken module switches itself off; the rest keep running. */
    private static void safe(Module m, Runnable action) {
        if (!m.enabled || m.error != null) return;
        try { action.run(); }
        catch (Exception | LinkageError e) {
            m.error = e.getClass().getSimpleName();
            System.err.println("[INFERNO] " + m.id + " disabled: " + e);
        }
    }

    static void save() {
        Map<String, Boolean> data = new HashMap<>();
        Modules.ALL.forEach(m -> data.put(m.id, m.enabled));
        try { Files.writeString(CONFIG, new Gson().toJson(data)); }
        catch (Exception e) { System.err.println("[INFERNO] config save failed: " + e); }
    }

    private static void load() {
        if (!Files.exists(CONFIG)) return;
        try {
            Map<?, ?> data = new Gson().fromJson(Files.readString(CONFIG), Map.class);
            for (Module m : Modules.ALL)
                if (data.get(m.id) instanceof Boolean b) m.enabled = b;
        } catch (Exception e) {
            System.err.println("[INFERNO] bad config, using defaults: " + e);
            try { Files.move(CONFIG, CONFIG.resolveSibling("inferno_god_pvp.bad.json"), StandardCopyOption.REPLACE_EXISTING); }
            catch (Exception ignored) {}
        }
    }
}
