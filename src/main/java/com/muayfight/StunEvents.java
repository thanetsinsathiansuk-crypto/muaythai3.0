package com.muayfight;

import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MuayFight.ID)
public class StunEvents {
    private static final String FROZEN = "muayfight_frozen";
    private static final String FREE_UNTIL = "muayfight_free_until";

    private static boolean stunned(Object o) {
        return o instanceof LivingEntity e && e.hasEffect(MuayFight.STUN.get());
    }

    /** เรียกก่อนตี: ปลดแช่แข็งชั่วคราวให้ตัวที่โดนกระเด็นได้ */
    static void release(LivingEntity e) {
        if (!(e instanceof Mob mob)) return;
        if (mob.getPersistentData().getBoolean(FROZEN)) {
            mob.setNoAi(false);
            mob.getPersistentData().remove(FROZEN);
        }
        mob.getPersistentData().putLong(FREE_UNTIL, mob.level().getGameTime() + 8);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof Mob mob)) return;
        if (stunned(mob)) {
            mob.getNavigation().stop();
            mob.setXxa(0);
            mob.setZza(0);
            mob.setSpeed(0);
            if (mob instanceof Creeper creeper) creeper.setSwellDir(-1);
            boolean settled = mob.onGround() || mob.isInWater() || mob.isNoGravity() || mob instanceof FlyingMob;
            if (settled && !mob.isNoAi() && mob.level().getGameTime() >= mob.getPersistentData().getLong(FREE_UNTIL)) {
                mob.getPersistentData().putBoolean(FROZEN, true);
                mob.setNoAi(true);
                mob.setDeltaMovement(0, 0, 0);
            }
        } else if (mob.getPersistentData().getBoolean(FROZEN)) {
            mob.setNoAi(false);
            mob.getPersistentData().remove(FROZEN);
        }
    }

    @SubscribeEvent
    public static void onMelee(LivingAttackEvent event) {
        if (stunned(event.getSource().getEntity())
                && event.getSource().getDirectEntity() == event.getSource().getEntity()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onProjectile(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && !event.loadedFromDisk()
                && event.getEntity() instanceof Projectile p && stunned(p.getOwner())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTeleport(EntityTeleportEvent.EnderEntity event) {
        if (stunned(event.getEntityLiving())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onUse(LivingEntityUseItemEvent.Start event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onArrow(ArrowLooseEvent event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightItem(PlayerInteractEvent.RightClickItem event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightBlock(PlayerInteractEvent.RightClickBlock event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeftBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityUse(PlayerInteractEvent.EntityInteract event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }
}
