package com.soulprogress;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ProgressEvents {
    @SubscribeEvent
    public void onMobKilled(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getEntity() instanceof Mob)) return;

        int reward = 10;
        PlayerProgress.addXp(player, reward);
        SoulProgress.LOGGER.debug("{} received {} Soul XP", player.getGameProfile().getName(), reward);
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        PlayerProgress.copy(event.getOriginal(), event.getPlayer());
    }
}
