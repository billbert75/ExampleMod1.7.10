package com.peemod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Mob reactions:
 *  1. Hit by the stream -> mob forgets its target and stumbles around confused.
 *  2. Once the stream stops for a few seconds -> mob targets whoever peed on it.
 *  3. Villagers get a melee attack so they can actually fight back.
 */
public class PeeEvents {

    /** Ticks a mob stays confused after the last hit (20 ticks = 1 second). */
    private static final int DIZZY_TICKS = 70;
    /** Ticks a normally-peaceful mob stays angry before calming down. */
    private static final int ANGRY_TICKS = 1200;

    private static class Soak {
        int dizzy;
        int angry;
        String player;
    }

    // Only touched from the server thread.
    private static final Map<EntityLiving, Soak> SOAKED = new WeakHashMap<EntityLiving, Soak>();

    /** Called by EntityPeeDrop when a cube hits a mob (server side). */
    public static void soak(EntityLiving mob, EntityPlayer player) {
        if (mob instanceof IBossDisplayData) return; // leave dragons and withers alone

        Soak s = SOAKED.get(mob);
        if (s == null) {
            s = new Soak();
            SOAKED.put(mob, s);
        }
        s.dizzy = DIZZY_TICKS;
        s.angry = 0;
        s.player = player.getCommandSenderName();

        mob.setAttackTarget(null);
        mob.setRevengeTarget(null);
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityLiving)) return;
        EntityLiving mob = (EntityLiving) event.entityLiving;
        if (mob.worldObj.isRemote) return;

        Soak s = SOAKED.get(mob);
        if (s == null) return;

        if (s.dizzy > 0) {
            s.dizzy--;

            // confused: can't focus on anyone
            mob.setAttackTarget(null);
            mob.setRevengeTarget(null);

            // stumble off in a random direction every half second
            if (mob.ticksExisted % 10 == 0) {
                double tx = mob.posX + (mob.getRNG().nextDouble() - 0.5D) * 12.0D;
                double tz = mob.posZ + (mob.getRNG().nextDouble() - 0.5D) * 12.0D;
                mob.getNavigator().tryMoveToXYZ(tx, mob.posY, tz, 1.2D);
            }

            if (s.dizzy == 0) {
                EntityPlayer p = mob.worldObj.getPlayerEntityByName(s.player);
                if (p == null || p.isDead) {
                    SOAKED.remove(mob);
                    return;
                }
                // now it's upset
                mob.setAttackTarget(p);
                mob.setRevengeTarget(p);
                s.angry = ANGRY_TICKS;
            }
        } else if (s.angry > 0) {
            s.angry--;
            if (s.angry == 0) {
                SOAKED.remove(mob);
                if (mob.getAttackTarget() instanceof EntityPlayer) {
                    mob.setAttackTarget(null);
                }
            }
        } else {
            SOAKED.remove(mob);
        }
    }

    /** Give villagers an attack stat and a melee goal so they can chase and hit you. */
    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent event) {
        if (event.world.isRemote || !(event.entity instanceof EntityVillager)) return;

        EntityVillager villager = (EntityVillager) event.entity;

        if (villager.getEntityAttribute(SharedMonsterAttributes.attackDamage) == null) {
            villager.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2.0D);
        }

        villager.tasks.addTask(1, new EntityAIAttackOnCollide(villager, EntityPlayer.class, 0.7D, false));
    }
}
