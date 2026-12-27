package com.soulprogress;

import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class MightyStrike {
    public static final float MANA_COST = 20.0F;
    public static final int COOLDOWN_TICKS = 100;
    public static final int CAST_TICKS = 6;
    public static final double RANGE = 4.0D;
    private static final float DAMAGE_MULTIPLIER = 2.0F;
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Long> PENDING_CASTS = new HashMap<>();

    public MightyStrike() {}

    public static void activate(ServerPlayer player) {
        UUID id = player.getUUID();
        long gameTime = player.level.getGameTime();
        long cooldownUntil = COOLDOWNS.getOrDefault(id, 0L);
        if (gameTime < cooldownUntil) {
            sendState(player, (int) (cooldownUntil - gameTime), 0);
            actionBar(player, "Мощный удар перезаряжается");
            return;
        }
        if (PENDING_CASTS.containsKey(id)) {
            actionBar(player, "Вы уже готовите удар");
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof SwordItem)) {
            actionBar(player, "Для мощного удара нужен меч в основной руке");
            return;
        }
        if (!PlayerProgress.consumeMana(player, MANA_COST)) {
            actionBar(player, "Недостаточно маны: нужно 20");
            return;
        }

        COOLDOWNS.put(id, gameTime + COOLDOWN_TICKS);
        PENDING_CASTS.put(id, gameTime + CAST_TICKS);
        sendState(player, COOLDOWN_TICKS, CAST_TICKS);
        // Broadcast the actual sword-arm swing to the owner and nearby players.
        player.swing(InteractionHand.MAIN_HAND, true);
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8F, 0.85F);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer)) return;
        ServerPlayer player = (ServerPlayer) event.player;
        UUID id = player.getUUID();
        Long finishAt = PENDING_CASTS.get(id);
        if (finishAt == null || player.level.getGameTime() < finishAt) return;

        PENDING_CASTS.remove(id);
        performStrike(player);
        sendState(player, (int) Math.max(0L,
                COOLDOWNS.getOrDefault(id, 0L) - player.level.getGameTime()), 0);
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getPlayer().getUUID();
        COOLDOWNS.remove(id);
        PENDING_CASTS.remove(id);
    }

    private static void performStrike(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level;
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(direction.scale(RANGE));
        AABB searchBox = player.getBoundingBox()
                .expandTowards(direction.scale(RANGE)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end, searchBox,
                entity -> entity instanceof LivingEntity && entity.isAlive()
                        && entity != player && !entity.isSpectator(), 0.0D);

        // A short particle trail makes the strike visible even when it misses.
        for (int i = 1; i <= 8; i++) {
            Vec3 point = player.position().add(direction.scale(i * 0.42D)).add(0.0D, 0.9D, 0.0D);
            level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z,
                    2, 0.07D, 0.08D, 0.07D, 0.015D);
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK,
                player.getX() + direction.x * 1.2D,
                player.getY() + 1.0D,
                player.getZ() + direction.z * 1.2D,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0F, 0.75F);

        if (hit == null || !(hit.getEntity() instanceof LivingEntity)) return;
        LivingEntity target = (LivingEntity) hit.getEntity();
        float attackDamage = (float) player.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        float damage = Math.max(1.0F, attackDamage * DAMAGE_MULTIPLIER);
        if (target.hurt(DamageSource.playerAttack(player), damage)) {
            target.knockback(0.55D, -direction.x, -direction.z);
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.55D,
                    target.getZ(), 12, 0.35D, 0.35D, 0.35D, 0.15D);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(),
                    target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    2, 0.25D, 0.2D, 0.25D, 0.0D);
        }
    }

    private static void sendState(ServerPlayer player, int cooldownTicks, int castTicks) {
        NetworkHandler.CHANNEL.send(
                net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                new AbilitySyncPacket(Math.max(0, cooldownTicks), Math.max(0, castTicks)));
    }

    private static void actionBar(ServerPlayer player, String message) {
        player.connection.send(new ClientboundSetActionBarTextPacket(new TextComponent(message)));
    }
}
