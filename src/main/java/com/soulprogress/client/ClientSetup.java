package com.soulprogress.client;

import com.soulprogress.SoulProgress;
import com.soulprogress.NetworkHandler;
import com.soulprogress.MightyStrikePacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.soulprogress.open_menu", GLFW.GLFW_KEY_O, "key.categories.soulprogress"
    );
    // On a standard Russian keyboard layout, the physical I key is the Cyrillic "Ш" key.
    public static final KeyMapping OPEN_SKILLS_MENU = new KeyMapping(
            "key.soulprogress.open_skills_menu", GLFW.GLFW_KEY_I, "key.categories.soulprogress"
    );
    // Ability hotkeys replace vanilla hotbar selection keys 1-4.
    public static final KeyMapping ABILITY_SLOT_1 = new KeyMapping(
            "key.soulprogress.ability_slot_1", GLFW.GLFW_KEY_1, "key.categories.soulprogress"
    );
    public static final KeyMapping ABILITY_SLOT_2 = new KeyMapping(
            "key.soulprogress.ability_slot_2", GLFW.GLFW_KEY_2, "key.categories.soulprogress"
    );
    public static final KeyMapping ABILITY_SLOT_3 = new KeyMapping(
            "key.soulprogress.ability_slot_3", GLFW.GLFW_KEY_3, "key.categories.soulprogress"
    );
    public static final KeyMapping ABILITY_SLOT_4 = new KeyMapping(
            "key.soulprogress.ability_slot_4", GLFW.GLFW_KEY_4, "key.categories.soulprogress"
    );

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(OPEN_MENU);
            ClientRegistry.registerKeyBinding(OPEN_SKILLS_MENU);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_1);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_2);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_3);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_4);
            disableConflictingVanillaKeys();
        });
    }

    /**
     * F1 belongs to SoulProgress (Mighty Strike), not to Minecraft's vanilla
     * hide-GUI action. Unbind the vanilla mapping entirely so it cannot toggle
     * the HUD even if the user's options.txt still contains the default F1 key.
     */
    private static void disableConflictingVanillaKeys() {
        Minecraft mc = Minecraft.getInstance();
        boolean changed = false;
        for (KeyMapping mapping : mc.options.keyMappings) {
            String name = mapping.getName();
            boolean conflicts = name.equals("key.hotbar.1")
                    || name.equals("key.hotbar.2")
                    || name.equals("key.hotbar.3")
                    || name.equals("key.hotbar.4")
                    || name.equals("key.hideGui");
            if (conflicts && !InputConstants.UNKNOWN.equals(mapping.getKey())) {
                mapping.setKey(InputConstants.UNKNOWN);
                changed = true;
            }
        }
        if (changed) {
            KeyMapping.resetMapping();
        }
    }

    @Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT)
    public static class ForgeEvents {
        // Re-apply after options/key mappings are loaded or changed: vanilla F1 must never regain control.
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.START) {
                disableConflictingVanillaKeys();
            }
        }

        @SubscribeEvent
        public static void onKeyInput(InputEvent.KeyInputEvent event) {
            Minecraft mc = Minecraft.getInstance();
            while (OPEN_MENU.consumeClick()) {
                if (mc.player != null && mc.screen == null) {
                    mc.setScreen(new ProgressScreen());
                }
            }

            while (OPEN_SKILLS_MENU.consumeClick()) {
                if (mc.player != null && mc.screen == null) {
                    mc.setScreen(new SkillTreeScreen());
                }
            }

            while (ABILITY_SLOT_1.consumeClick()) {
                if (mc.player != null && mc.level != null && mc.screen == null) {
                    NetworkHandler.CHANNEL.sendToServer(new MightyStrikePacket());
                }
            }
            while (ABILITY_SLOT_2.consumeClick()) { }
            while (ABILITY_SLOT_3.consumeClick()) { }
            while (ABILITY_SLOT_4.consumeClick()) { }
        }
    }
}
