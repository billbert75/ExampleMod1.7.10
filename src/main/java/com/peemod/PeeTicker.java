package com.peemod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Server side: spawns the stream of cubes for every player currently holding the key. */
public class PeeTicker {
    /** player UUID -> player.ticksExisted when the last packet arrived */
    public static final Map<UUID, Integer> PEEING = new ConcurrentHashMap<UUID, Integer>();

    private static final int DROPS_PER_TICK = 2;
    private static final double SPEED = 0.45D;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END) return;

        EntityPlayer player = event.player;
        Integer last = PEEING.get(player.getUniqueID());
        if (last == null) return;

        if (player.isDead || player.ticksExisted - last > 3) {
            PEEING.remove(player.getUniqueID());
            return;
        }

        World world = player.worldObj;
        Vec3 look = player.getLookVec();

        for (int i = 0; i < DROPS_PER_TICK; i++) {
            EntityPeeDrop drop = new EntityPeeDrop(world, player);
            drop.setPosition(
                    player.posX + look.xCoord * 0.3D,
                    player.boundingBox.minY + 0.85D,
                    player.posZ + look.zCoord * 0.3D);
            drop.motionX = look.xCoord * SPEED + world.rand.nextGaussian() * 0.02D;
            drop.motionY = look.yCoord * SPEED + 0.10D + world.rand.nextGaussian() * 0.02D;
            drop.motionZ = look.zCoord * SPEED + world.rand.nextGaussian() * 0.02D;
            world.spawnEntityInWorld(drop);
        }

        // splashy sound every few ticks (change the name if you want something else)
        if (player.ticksExisted % 4 == 0) {
            world.playSoundAtEntity(player, "liquid.water", 0.4F, 1.4F);
        }
    }
}
