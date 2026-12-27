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
            ClientRegistry.registerKeyBinding(OPEN_MENU);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_1);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_2);
            ClientRegistry.registerKeyBinding(ABILITY_SLOT_3);
            // Move the vanilla hide-HUD action away from F1 after all mod bindings exist.
            // F12 is deliberately used instead of UNKNOWN to avoid a stale F1 mapping
            // surviving in the active KeyMapping lookup table on some 1.18.2 setups.
            disableVanillaHotkeys();
        });
    }

    private static void disableVanillaHotkeys() {
        Minecraft mc = Minecraft.getInstance();
        for (KeyMapping mapping : mc.options.keyMappings) {
            String name = mapping.getName();
            if ("key.hideGui".equals(name)) {
                mapping.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_F12));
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

            while (ABILITY_SLOT_1.consumeClick()) {
                if (mc.player != null && mc.level != null && mc.screen == null) {
                    NetworkHandler.CHANNEL.sendToServer(new MightyStrikePacket());
                }
            }
            while (ABILITY_SLOT_2.consumeClick()) { }
            while (ABILITY_SLOT_3.consumeClick()) { }
        }
    }
}
