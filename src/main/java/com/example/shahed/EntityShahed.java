package com.example.shahed;

import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityShahed extends Entity {

    private int lifeTicks = 0;
    private int maxLifeTicks = 200;
    private float explosionPower = 3.0F;
    private boolean exploded = false;

    public EntityShahed(World worldIn) {
        super(worldIn);
        this.setSize(1.2F, 0.6F);
    }

    public EntityShahed(World worldIn, double x, double y, double z) {
        this(worldIn);
        this.setPosition(x, y, z);
    }

    @Override
    protected void entityInit() {
        // DataParameter'ы пока не требуются
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.lifeTicks++;

        if (!this.world.isRemote) {
            Vec3d look = this.getLookVec();
            double speed = 0.85D;
            this.motionX = look.x * speed;
            this.motionY = look.y * speed - 0.02D;
            this.motionZ = look.z * speed;

            this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);

            if (this.collided || this.lifeTicks >= this.maxLifeTicks) {
                explodeAndRemove();
                return;
            }
        }
    }

    private void explodeAndRemove() {
        if (this.exploded) {
            return;
        }
        this.exploded = true;

        if (!this.world.isRemote) {
            // В 1.12.2 нет Explosion.Mode: (entity, x, y, z, strength, isFlaming, isSmoking)
            this.world.newExplosion(this, this.posX, this.posY, this.posZ, this.explosionPower, false, false);
            this.setDead();
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        this.lifeTicks = compound.getInteger("LifeTicks");
        this.maxLifeTicks = compound.getInteger("MaxLifeTicks");
        this.explosionPower = compound.hasKey("ExplosionPower") ? compound.getFloat("ExplosionPower") : 3.0F;
        this.exploded = compound.getBoolean("Exploded");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("LifeTicks", this.lifeTicks);
        compound.setInteger("MaxLifeTicks", this.maxLifeTicks);
        compound.setFloat("ExplosionPower", this.explosionPower);
        compound.setBoolean("Exploded", this.exploded);
    }
}
