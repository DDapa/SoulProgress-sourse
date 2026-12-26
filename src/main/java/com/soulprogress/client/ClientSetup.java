package com.soulprogress.client;

import com.soulprogress.SoulProgress;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.soulprogress.open_menu", GLFW.GLFW_KEY_O, "key.categories.soulprogress"
    );
    public static final KeyMapping ABILITY_SLOT_1 = new KeyMapping(
            "key.soulprogress.ability_slot_1", GLFW.GLFW_KEY_F1, "key.categories.soulprogress"
    );
    public static final KeyMapping ABILITY_SLOT_2 = new KeyMapping(
            "key.soulprogress.ability_slot_2", GLFW.GLFW_KEY_F2, "key.categories.soulprogress"
    );
    public static final KeyMapping ABILITY_SLOT_3 = new KeyMapping(
            "key.soulprogress.ability_slot_3", GLFW.GLFW_KEY_F3, "key.categories.soulprogress"
    );

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            disableVanillaHotkeys();
            ClientRegistry.registerKeyBinding(OPEN_MENU);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_1);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_2);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_3);
        });
    }

    private static void disableVanillaHotkeys() {
        Minecraft mc = Minecraft.getInstance();
        for (KeyMapping mapping : mc.options.keyMappings) {
            String name = mapping.getName();
            if ("key.hideGui".equals(name)
                    || "key.screenshot".equals(name)
                    || "key.debug".equals(name)) {
                KeyMapping.setKey(mapping, net.minecraft.client.util.InputConstants.UNKNOWN);
            }
        }
        KeyMapping.resetMapping();
    }

    @Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onKeyInput(InputEvent.KeyInputEvent event) {
            Minecraft mc = Minecraft.getInstance();
            while (OPEN_MENU.consumeClick()) {
                if (mc.player != null && mc.screen == null) {
                    mc.setScreen(new ProgressScreen());
                }
            }

            // Ability slots are registered now; their activation will be connected
            // when the ability system is implemented.
            while (ABILITY_SLOT_1.consumeClick()) { }
            while (ABILITY_SLOT_2.consumeClick()) { }
            while (ABILITY_SLOT_3.consumeClick()) { }
        }
    }
}
