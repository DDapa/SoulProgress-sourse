package com.soulprogress;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

public class ProgressEvents {
    private static final UUID AGILITY_MODIFIER = UUID.fromString("6a7c7d10-50d5-4db4-9f62-02b79c9e1101");
    private static final UUID ENDURANCE_MODIFIER = UUID.fromString("6a7c7d10-50d5-4db4-9f62-02b79c9e1102");
    private static final String CRITICAL_HIT_TAG = "SoulProgressCriticalHit";

    @SubscribeEvent
    public void onMobKilled(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer)) return;
        if (!(event.getEntity() instanceof Mob)) return;
        ServerPlayer player = (ServerPlayer) event.getSource().getEntity();
        PlayerProgress.addXp(player, 10);
        SoulProgress.LOGGER.debug("{} received 10 Soul XP", player.getGameProfile().getName());
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        PlayerProgress.copy(event.getOriginal(), event.getPlayer());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) return;
        PlayerProgress.tickMana(event.player);
        int agility = PlayerProgress.get(event.player).getInt("agility");
        int endurance = PlayerProgress.get(event.player).getInt("endurance");
        updateModifier(event.player.getAttribute(Attributes.MOVEMENT_SPEED), AGILITY_MODIFIER,
                agility * 0.005D, "SoulProgress agility");
        updateModifier(event.player.getAttribute(Attributes.MAX_HEALTH), ENDURANCE_MODIFIER,
                endurance * 0.01D, "SoulProgress endurance");
    }

    private static void updateModifier(AttributeInstance attribute, UUID id, double amount, String name) {
        if (attribute == null) return;
        AttributeModifier current = attribute.getModifier(id);
        if (current != null && Math.abs(current.getAmount() - amount) > 0.000001D) {
            attribute.removeModifier(id);
            current = null;
        }
        if (current == null && amount > 0.0D) {
            attribute.addTransientModifier(new AttributeModifier(id, name, amount,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    @SubscribeEvent
    public void onPlayerDealsDamage(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer)) return;
        if (!(event.getEntity() instanceof Mob)) return;

        ServerPlayer player = (ServerPlayer) event.getSource().getEntity();
        Mob target = (Mob) event.getEntity();
        float roll = player.getRandom().nextFloat() * 100.0F;
        if (roll >= SoulConfig.HIT_CHANCE.get()) {
            event.setCanceled(true);
            sendCombatResult(target, 0.0F, DamageNumberPacket.MISS);
            return;
        }

        int strength = PlayerProgress.get(player).getInt("strength");
        float damage = event.getAmount() * (1.0F + strength * 0.01F);
        if (player.getRandom().nextFloat() * 100.0F < SoulConfig.CRITICAL_CHANCE.get()) {
            damage *= SoulConfig.CRITICAL_MULTIPLIER.get().floatValue();
            target.getPersistentData().putBoolean(CRITICAL_HIT_TAG, true);
        }
        event.setAmount(damage);
    }

    /** Broadcasts the final damage actually applied after armor and other mitigation. */
    @SubscribeEvent
    public void onPlayerDealsFinalDamage(LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer)) return;
        if (!(event.getEntity() instanceof Mob)) return;
        Mob target = (Mob) event.getEntity();
        boolean critical = target.getPersistentData().getBoolean(CRITICAL_HIT_TAG);
        target.getPersistentData().remove(CRITICAL_HIT_TAG);
        float damage = event.getAmount();
        if (damage <= 0.0F) return;
        sendCombatResult(target, damage,
                critical ? DamageNumberPacket.CRITICAL : DamageNumberPacket.NORMAL);
    }

    private static void sendCombatResult(Mob target, float amount, int resultType) {
        NetworkHandler.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> target),
                new DamageNumberPacket(target.getId(), amount, resultType));
    }
}
