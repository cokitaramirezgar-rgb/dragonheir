package com.dragonheir.logic;

import com.dragonheir.DragonHeirMod;
import com.dragonheir.data.DragonData;
import com.dragonheir.data.ModAttachments;
import com.dragonheir.net.SyncPayload;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = DragonHeirMod.MODID)
public class DragonLogic {
    private static final int BREATH_COST = 20;
    private static final int MIN_CHI_TO_FLY = 40;

    public static void toggle(ServerPlayer p) {
        DragonData d = p.getData(ModAttachments.DRAGON_DATA);
        boolean now = !d.active();
        p.setData(ModAttachments.DRAGON_DATA, d.withActive(now));
        if (!now) {
            disableFlight(p);
        }
        p.displayClientMessage(Component.translatable(
                now ? "message.dragonheir.transform_on" : "message.dragonheir.transform_off"), true);
        p.level().playSound(null, p.blockPosition(),
                now ? SoundEvents.ENDER_DRAGON_GROWL : SoundEvents.BEACON_DEACTIVATE,
                SoundSource.PLAYERS, 0.6f, 1.2f);
        sync(p);
    }

    public static void breathe(ServerPlayer p) {
        DragonData d = p.getData(ModAttachments.DRAGON_DATA);
        if (!d.active() || d.chi() < BREATH_COST) return;

        ServerLevel level = p.serverLevel();
        Vec3 look = p.getLookAngle();
        SmallFireball fb = new SmallFireball(level, p, look.scale(0.8));
        fb.setPos(p.getX() + look.x, p.getEyeY() - 0.2 + look.y, p.getZ() + look.z);
        level.addFreshEntity(fb);
        level.sendParticles(ParticleTypes.FLAME, p.getX() + look.x, p.getEyeY() - 0.2 + look.y,
                p.getZ() + look.z, 12, 0.15, 0.15, 0.15, 0.03);
        level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1f, 0.8f);

        p.setData(ModAttachments.DRAGON_DATA, d.withChi(d.chi() - BREATH_COST));
        sync(p);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        DragonData d = p.getData(ModAttachments.DRAGON_DATA);
        int chi = d.chi();

        if (d.active()) {
            boolean flying = p.getAbilities().flying;
            if (p.tickCount % 2 == 0) {
                chi += flying ? -1 : 1;
            }
            chi = Math.max(0, Math.min(DragonData.MAX_CHI, chi));

            boolean mayfly = p.getAbilities().mayfly;
            if (chi <= 0 && mayfly && !p.isCreative() && !p.isSpectator()) {
                disableFlight(p);
            } else if (!mayfly && chi >= MIN_CHI_TO_FLY) {
                p.getAbilities().mayfly = true;
                p.onUpdateAbilities();
            }
            if (p.tickCount % 20 == 0) {
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, false));
            }
            if (flying && p.tickCount % 4 == 0) {
                p.serverLevel().sendParticles(ParticleTypes.SMALL_FLAME,
                        p.getX(), p.getY() + 0.2, p.getZ(), 2, 0.2, 0.1, 0.2, 0.01);
            }
        }

        if (chi != d.chi()) {
            p.setData(ModAttachments.DRAGON_DATA, d.withChi(chi));
            if (p.tickCount % 5 == 0) sync(p);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) sync(p);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) sync(p);
    }

    private static void disableFlight(ServerPlayer p) {
        if (!p.isCreative() && !p.isSpectator()) {
            p.getAbilities().mayfly = false;
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
    }

    private static void sync(ServerPlayer p) {
        DragonData d = p.getData(ModAttachments.DRAGON_DATA);
        PacketDistributor.sendToPlayer(p, new SyncPayload(d.active(), d.chi()));
    }
}
