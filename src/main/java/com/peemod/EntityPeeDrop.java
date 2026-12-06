package com.peemod;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** One tiny yellow cube. Flies in an arc, vanishes on impact. */
public class EntityPeeDrop extends EntityThrowable {

    public EntityPeeDrop(World world) {
        super(world);
        setSize(0.1F, 0.1F);
    }

    public EntityPeeDrop(World world, EntityLivingBase thrower) {
        super(world, thrower);
        setSize(0.1F, 0.1F);
    }

    @Override
    protected float getGravityVelocity() {
        return 0.04F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!isDead && ticksExisted > 50) {
            setDead();
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (worldObj.isRemote) return;

        if (mop.entityHit instanceof EntityLiving && getThrower() instanceof EntityPlayer) {
            PeeEvents.soak((EntityLiving) mop.entityHit, (EntityPlayer) getThrower());
        }
        setDead();
    }
}
