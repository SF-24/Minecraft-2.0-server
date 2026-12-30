package net.minecraft.entity.boss;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.util.*;

import java.util.List;

public class EntityWildfireAI {

    public static void initTasks(EntityWildfire wildfire) {
        // Movement activities
        wildfire.addBaseTask(0, new EntityAISwimming(wildfire));

        // Combat activities
        wildfire.addBaseTask(1, new EntityAIWildfireShoot(wildfire));
        wildfire.addBaseTask(2, new EntityAIWildfireMelee(wildfire));
        wildfire.addBaseTask(3, new EntityAIWildfireJump(wildfire));
        wildfire.addBaseTask(4, new EntityAIWildfireBomb(wildfire));
        wildfire.addBaseTask(5, new EntityAIWildfireSlideTowardsTarget(wildfire));

        // Idle activities
        wildfire.addBaseTask(6, new EntityAIWildfireSlideAround(wildfire, 1.0D));
        wildfire.addBaseTask(7, new EntityAIWatchClosest(wildfire, EntityPlayer.class, 8.0F));
        wildfire.addBaseTask(8, new EntityAILookIdle(wildfire));
    }

    public static class EntityAIWildfireShoot extends EntityAIBase {
        private static final int SHOOT_CHARGING_EXPIRY = 40;
        private static final int RECOVER_EXPIRY = 30;
        private static final int SHOOT_COOLDOWN_EXPIRY = 3;
        private static final int MAX_DURATION = SHOOT_CHARGING_EXPIRY + RECOVER_EXPIRY;

        private final EntityWildfire wildfire;
        private int runningTicks;
        private int chargingTicks;
        private int recoveringTicks;

        public EntityAIWildfireShoot(EntityWildfire wildfire) {
            this.wildfire = wildfire;
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            // Prevent fire if shooting or have shooting cooldown
            if (this.wildfire.wildfirePose != EntityWildfire.WildfirePose.SHOOTING || this.wildfire.shootCooldown > 0) {
                return false;
            }
            // If valid target in range, fire
            EntityLivingBase target = this.wildfire.getAttackTarget();
            return target != null && target.isEntityAlive() && this.wildfire.getDistanceSqToEntity(target) < 1024.0D;
        }

        @Override
        public void startExecuting() {
            // Update the pose, start charging and start animation
            this.wildfire.wildfirePose = EntityWildfire.WildfirePose.STANDING;
            this.runningTicks = 0;
            this.chargingTicks = SHOOT_CHARGING_EXPIRY;
            this.recoveringTicks = 0;
            this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.blaze.breathe", 1.0F, 1.0F);
            this.wildfire.setFireActive(true);
            this.wildfire.eyeOffset = -6.0F;
        }

        // Continue shooting if the target remains valid
        @Override
        public boolean continueExecuting() {
            EntityLivingBase target = this.wildfire.getAttackTarget();
            return target != null && target.isEntityAlive() && this.runningTicks < MAX_DURATION;
        }

        // When resetting, apply a cooldown and disable fire
        @Override
        public void resetTask() {
            this.wildfire.shootCooldown = 200;
            this.wildfire.setFireActive(false);
            this.wildfire.eyeOffset = -0.5F;
        }

        // Update - complex task
        @Override
        public void updateTask() {
            ++this.runningTicks;
            // Progress charging
            if (this.chargingTicks > 0) --this.chargingTicks;
            if (this.recoveringTicks > 0) --this.recoveringTicks;

            EntityLivingBase target = this.wildfire.getAttackTarget();
            if (target == null) return;

            // Look at the target
            this.wildfire.getLookHelper().setLookPosition(
                    target.posX, target.posY + (double) target.getEyeHeight(), target.posZ, 30.0F, 30.0F
            );

            // Shoot when cooldown ends
            if (this.chargingTicks <= 0 && this.recoveringTicks <= 0) {
                // When blue, take less time to recover
                this.recoveringTicks = SHOOT_COOLDOWN_EXPIRY + (this.wildfire.isSoulActive() ? -1 : 0);

                double dx = target.posX - this.wildfire.posX;
                double dy = (target.posY + target.height * 0.5D) - (this.wildfire.posY + this.wildfire.height * 0.5D);
                double dz = target.posZ - this.wildfire.posZ;

                double distSq = this.wildfire.getDistanceSqToEntity(target);
                double spread = Math.sqrt(Math.sqrt(distSq)) * 0.5D;

                double accelX = dx + (this.wildfire.getRNG().nextDouble() - this.wildfire.getRNG().nextDouble()) * spread;
                double accelZ = dz + (this.wildfire.getRNG().nextDouble() - this.wildfire.getRNG().nextDouble()) * spread;

                // Shoot fireball
                EntitySmallFireball fireball = new EntitySmallFireball(this.wildfire.worldObj, this.wildfire, accelX, dy, accelZ);
                fireball.posY = this.wildfire.posY + (double) (this.wildfire.height * 0.5F) + 0.5D;
                this.wildfire.worldObj.spawnEntityInWorld(fireball);
                this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.ghast.fireball", 1.5F, 1.0F);
            }
        }
    }

    public static class EntityAIWildfireMelee extends EntityAIBase {
        private static final int MELEE_CHARGING_EXPIRY = 20;
        private static final int MELEE_EXPIRY = 120;
        private static final int MELEE_HIT_COOLDOWN_EXPIRY = 4;
        private static final int MAX_DURATION = MELEE_CHARGING_EXPIRY + MELEE_EXPIRY;

        private final EntityWildfire wildfire;
        private final BlockPos.MutableBlockPos firePos = new BlockPos.MutableBlockPos();
        private int runningTicks;
        private int chargingTicks;
        private int recoveringTicks;

        public EntityAIWildfireMelee(EntityWildfire wildfire) {
            this.wildfire = wildfire;
            this.setMutexBits(3);
        }

        // If not spin attacking and the fireball attack is on cooldown
        @Override
        public boolean shouldExecute() {
            if (this.wildfire.wildfirePose != EntityWildfire.WildfirePose.SPIN_ATTACK || this.wildfire.shootCooldown > 0) {
                return false;
            }
            EntityLivingBase target = this.wildfire.getAttackTarget();
            return target != null && target.isEntityAlive() && this.wildfire.getDistanceSqToEntity(target) < 1024.0D;
        }

        // Set the pose and start a cooldown
        @Override
        public void startExecuting() {
            this.wildfire.wildfirePose = EntityWildfire.WildfirePose.STANDING;
            this.runningTicks = 0;
            this.chargingTicks = MELEE_CHARGING_EXPIRY;
            this.recoveringTicks = 0;
            this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.blaze.breathe", 1.0F, 1.0F);
            this.wildfire.setFireActive(true);
        }

        @Override
        public boolean continueExecuting() {
            EntityLivingBase target = this.wildfire.getAttackTarget();
            return target != null && target.isEntityAlive() && this.runningTicks < MAX_DURATION;
        }

        // Reset the cooldown and disable fire
        @Override
        public void resetTask() {
            this.wildfire.shootCooldown = 200;
            this.wildfire.getNavigator().clearPathEntity();
            this.wildfire.setFireActive(false);
        }

        @Override
        public void updateTask() {
            // Profress cooldown
            ++this.runningTicks;
            if (this.chargingTicks > 0) --this.chargingTicks;
            if (this.recoveringTicks > 0) --this.recoveringTicks;

            EntityLivingBase target = this.wildfire.getAttackTarget();
            if (target == null) return;

            this.wildfire.getLookHelper().setLookPosition(
                    target.posX, target.posY + (double) target.getEyeHeight(), target.posZ, 30.0F, 30.0F
            );

            if (this.chargingTicks <= 0 && this.recoveringTicks <= 0) {
                this.recoveringTicks = MELEE_HIT_COOLDOWN_EXPIRY;

                // Set a fire
                if (!this.wildfire.worldObj.isRemote) {
                    BlockPos pos = new BlockPos(this.wildfire);
                    Block existing = this.wildfire.worldObj.getBlockState(pos).getBlock();
                    if (existing != Blocks.fire && existing.isReplaceable(this.wildfire.worldObj, pos)) {
                        this.wildfire.worldObj.setBlockState(pos, Blocks.fire.getDefaultState());
                    }
                }

                // Search for nearby entities and damage them also knocking back
                AxisAlignedBB area = this.wildfire.getEntityBoundingBox().expand(1.5D, 0.0D, 1.5D);
                List<EntityLivingBase> entities = this.wildfire.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area);
                float damage = this.wildfire.isSoulActive() ? 6.0F : 4.0F;
                for (EntityLivingBase entity : entities) {
                    if (!(entity instanceof EntityWildfire) && entity.isEntityAlive()) {
                        double dx = entity.posX - this.wildfire.posX;
                        double dz = entity.posZ - this.wildfire.posZ;
                        double horizSq = Math.max(dx * dx + dz * dz, 0.1D);
                        entity.addVelocity((dx / horizSq) * 2.0D, 0.2D, (dz / horizSq) * 2.0D);
                        entity.attackEntityFrom(DamageSource.causeMobDamage(this.wildfire), damage);
                    }
                }
            }

            double moveSpeed = this.wildfire.isSoulActive() ? 1.3D : 1.0D;
            this.wildfire.getNavigator().tryMoveToEntityLiving(target, moveSpeed);
        }
    }

    public static class EntityAIWildfireJump extends EntityAIBase {
        private static final int JUMP_INHALING_EXPIRY = 20;
        private static final int MAX_DURATION = 120;

        private final EntityWildfire wildfire;
        private BlockPos jumpTarget;
        private int runningTicks;
        private int inhalingTicks;

        public EntityAIWildfireJump(EntityWildfire wildfire) {
            this.wildfire = wildfire;
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            if (this.wildfire.wildfirePose != EntityWildfire.WildfirePose.LONG_JUMPING || this.wildfire.shootCooldown > 0) {
                return false;
            }
            // If has no target, return
            EntityLivingBase target = this.wildfire.getAttackTarget();
            if (target == null || !target.isEntityAlive()) {
                return false;
            }

            // Can jump to the spawn pos
            BlockPos candidate = (this.wildfire.getSpawnPos() != null ? this.wildfire.getSpawnPos() : new BlockPos(this.wildfire)).up(3);
            if (candidate.distanceSq(new BlockPos(this.wildfire)) > 225.0D) {
                candidate = new BlockPos(target).up(4);
            }

            Block below = this.wildfire.worldObj.getBlockState(candidate.down()).getBlock();
            if (below == Blocks.lava || below == Blocks.flowing_lava || below == Blocks.cactus) {
                return false;
            }

            Vec3 center = new Vec3(candidate.getX() + 0.5D, candidate.getY() + 0.5D, candidate.getZ() + 0.5D);
            Vec3 aboveCenter = new Vec3(candidate.getX() + 0.5D, candidate.getY() + 4.5D, candidate.getZ() + 0.5D);
            if (EntityWildfireMovementUtil.cantMoveTo(this.wildfire, center) && EntityWildfireMovementUtil.cantMoveTo(this.wildfire, aboveCenter)) {
                return false;
            }

            this.jumpTarget = candidate;
            return true;
        }

        @Override
        public void startExecuting() {
            this.runningTicks = 0;
            this.inhalingTicks = JUMP_INHALING_EXPIRY;
            this.wildfire.wildfirePose = EntityWildfire.WildfirePose.DIGGING; // Hands off to EntityAIWildfireBomb when jump finishes
            this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.blaze.breathe", 1.0F, 1.2F);
            if (this.jumpTarget != null) {
                this.wildfire.getLookHelper().setLookPosition(
                        this.jumpTarget.getX() + 0.5D, this.jumpTarget.getY() + 0.5D, this.jumpTarget.getZ() + 0.5D, 30.0F, 30.0F
                );
            }
        }

        @Override
        public boolean continueExecuting() {
            return this.wildfire.jumpCooldown <= 0 && this.runningTicks < MAX_DURATION;
        }

        @Override
        public void resetTask() {
            this.jumpTarget = null;
            this.inhalingTicks = 0;
            this.wildfire.shootCooldown = 200;
            this.wildfire.discardFriction = false;
        }

        @Override
        public void updateTask() {
            ++this.runningTicks;
            if (this.inhalingTicks > 0) --this.inhalingTicks;

            if (this.inhalingTicks <= 0 && this.wildfire.leavingWaterTimer <= 0) {
                if (this.jumpTarget == null) return;
                Vec3 vel = this.getJumpingVelocity(
                        new Vec3(this.jumpTarget.getX() + 0.5D, this.jumpTarget.getY(), this.jumpTarget.getZ() + 0.5D)
                );
                if (vel == null) return;

                this.wildfire.leavingWaterTimer = 60;
                this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.ghast.fireball", 1.0F, 1.3F);
                this.wildfire.rotationYaw = this.wildfire.renderYawOffset;
                this.wildfire.discardFriction = true;
                this.wildfire.motionX = vel.xCoord;
                this.wildfire.motionY = vel.yCoord;
                this.wildfire.motionZ = vel.zCoord;
            } else if (this.wildfire.motionY < 0.0D && this.inhalingTicks <= 0) {
                this.wildfire.motionX = 0.0D;
                this.wildfire.motionY = 0.0D;
                this.wildfire.motionZ = 0.0D;
                this.wildfire.eyeOffset = -3.0F;
                this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.irongolem.hit", 1.0F, 1.0F);
                this.wildfire.discardFriction = false;
                this.wildfire.jumpCooldown = this.wildfire.hurtTime > 0 ? 2 : 10;
            }
        }

        private Vec3 getJumpingVelocity(Vec3 target) {
            double dx = target.xCoord - this.wildfire.posX;
            double dz = target.zCoord - this.wildfire.posZ;
            double horiz = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (horiz < 1.0E-4D) return null;

            double adjX = target.xCoord - (dx / horiz) * 0.5D - this.wildfire.posX;
            double adjY = target.yCoord - this.wildfire.posY;
            double adjZ = target.zCoord - (dz / horiz) * 0.5D - this.wildfire.posZ;
            double adjHoriz = MathHelper.sqrt_double(adjX * adjX + adjZ * adjZ);

            if (adjY <= 0.0D || adjHoriz < 1.0E-4D) return null;

            double g = 0.08D;
            double vy = Math.sqrt(2.0D * g * adjY);
            double vx = (g * adjHoriz) / vy;

            if (vy / vx < 0.3D) return null;

            double yaw = Math.atan2(adjZ, adjX);
            return new Vec3(vx * Math.cos(yaw) * 0.95D, vy * 0.95D, vx * Math.sin(yaw) * 0.95D);
        }
    }

    public static class EntityAIWildfireBomb extends EntityAIBase {
        private static final int SHOOT_CHARGING_EXPIRY = 20;
        private static final int RECOVER_EXPIRY = 39;
        private static final int SHOOT_COOLDOWN_EXPIRY = 4;
        private static final int MAX_DURATION = SHOOT_CHARGING_EXPIRY + RECOVER_EXPIRY;

        private final EntityWildfire wildfire;
        private int runningTicks;
        private int chargingTicks;
        private int recoveringTicks;
        private int bombIndex;

        public EntityAIWildfireBomb(EntityWildfire wildfire) {
            this.wildfire = wildfire;
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            if (this.wildfire.wildfirePose != EntityWildfire.WildfirePose.DIGGING) return false;
            if (this.wildfire.shootCooldown <= 0 || this.wildfire.leavingWaterTimer <= 0) return false;
            EntityLivingBase target = this.wildfire.getAttackTarget();
            return target != null && target.isEntityAlive() && this.wildfire.getDistanceSqToEntity(target) < 1024.0D;
        }

        @Override
        public void startExecuting() {
            this.wildfire.wildfirePose = EntityWildfire.WildfirePose.STANDING;
            this.runningTicks = 0;
            this.chargingTicks = SHOOT_CHARGING_EXPIRY;
            this.recoveringTicks = 0;
            this.bombIndex = -1;
            this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.blaze.breathe", 1.0F, 1.0F);
            this.wildfire.setFireActive(true);
        }

        @Override
        public boolean continueExecuting() {
            EntityLivingBase target = this.wildfire.getAttackTarget();
            return target != null && target.isEntityAlive() && this.runningTicks < MAX_DURATION;
        }

        @Override
        public void resetTask() {
            this.wildfire.shootCooldown = 200;
            this.bombIndex = -1;
            this.wildfire.setFireActive(false);
            this.wildfire.eyeOffset = -0.5F;
        }

        @Override
        public void updateTask() {
            ++this.runningTicks;
            if (this.chargingTicks > 0) --this.chargingTicks;
            if (this.recoveringTicks > 0) --this.recoveringTicks;

            EntityLivingBase target = this.wildfire.getAttackTarget();
            if (target == null) return;

            this.wildfire.getLookHelper().setLookPosition(
                    target.posX, target.posY + (double) target.getEyeHeight(), target.posZ, 30.0F, 30.0F
            );

            if (this.chargingTicks <= 0 && this.recoveringTicks <= 0) {
                this.recoveringTicks = SHOOT_COOLDOWN_EXPIRY;
                float angleDeg = this.wildfire.getRNG().nextInt(10) + 45.0F;
                Vec3 jumpVec = this.calculateBallisticVector(target, 1.11F, angleDeg);

                if (jumpVec != null) {
                    int i = this.bombIndex++;
                    if (i < 5 || this.wildfire.isSoulActive()) {
                        int j = (int) (i / 2.0F + 0.5F + (i % 2 == 0 ? -i + 15.5F : 0.0F));
                        float yawRad = (float) (22.5D * j * Math.PI / 180.0D);
                        Vec3 v = this.rotateYaw(jumpVec, yawRad);
                        if (i == -1) v = new Vec3(0.0D, 0.0D, 0.0D);

                        double speed = MathHelper.sqrt_double(v.xCoord * v.xCoord + v.yCoord * v.yCoord + v.zCoord * v.zCoord);
                        float velocity = (float) speed * (1.0F - i / 20.0F);

                        EntitySnowball fireBomb = new EntitySnowball(this.wildfire.worldObj, this.wildfire, 11);
                        fireBomb.setPosition(
                                this.wildfire.posX,
                                this.wildfire.posY + (double) (this.wildfire.height * 0.5F) + 0.5D,
                                this.wildfire.posZ
                        );
                        if (speed > 1.0E-5D) {
                            fireBomb.setThrowableHeading(v.xCoord / speed, v.yCoord / speed, v.zCoord / speed, velocity, 0.0F);
                        }
                        this.wildfire.worldObj.spawnEntityInWorld(fireBomb);
                        this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.ghast.fireball", 1.5F, 1.0F);
                    }
                }
            }
        }

        private Vec3 calculateBallisticVector(EntityLivingBase target, float maxVelocity, float angleDeg) {
            double dx = target.posX - this.wildfire.posX;
            double dy = target.posY - this.wildfire.posY;
            double dz = target.posZ - this.wildfire.posZ;
            double horizDist = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (horizDist < 1.0E-4D) return null;

            double angleRad = angleDeg * (Math.PI / 180.0D);
            double cosTheta = Math.cos(angleRad);
            double denom = horizDist * Math.tan(angleRad) - dy;
            if (denom <= 0.0D) return null;

            double vSq = (0.08D * horizDist * horizDist) / (2.0D * cosTheta * cosTheta * denom);
            if (vSq <= 0.0D) return null;

            double v = Math.min(Math.sqrt(vSq), maxVelocity);
            return new Vec3((dx / horizDist) * v * cosTheta, v * Math.sin(angleRad), (dz / horizDist) * v * cosTheta);
        }

        private Vec3 rotateYaw(Vec3 vec, float yawRad) {
            float cos = MathHelper.cos(yawRad);
            float sin = MathHelper.sin(yawRad);
            return new Vec3(vec.xCoord * cos + vec.zCoord * sin, vec.yCoord, vec.zCoord * cos - vec.xCoord * sin);
        }
    }

    public static class EntityAIWildfireSlideTowardsTarget extends EntityAIBase {
        private static final int MAX_DURATION = 200;

        private final EntityWildfire wildfire;
        private final BlockPos.MutableBlockPos currentPos = new BlockPos.MutableBlockPos();
        private int runningTicks;
        private int touchCooldown;
        private int sniffCooldown;
        private Vec3 fireDest;

        public EntityAIWildfireSlideTowardsTarget(EntityWildfire wildfire) {
            this.wildfire = wildfire;
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase target = this.wildfire.getAttackTarget();
            return target != null
                    && target.isEntityAlive()
                    && this.wildfire.wildfirePose == EntityWildfire.WildfirePose.STANDING
                    && this.wildfire.leavingWaterTimer <= 0;
        }

        @Override
        public void startExecuting() {
            this.runningTicks = 0;
            this.sniffCooldown = 0;
            this.touchCooldown = 60;
            this.fireDest = null;
            this.wildfire.eyeOffset = -0.5F;

            Vec3 fire = EntityWildfireMovementUtil.findFirePos(this.wildfire, false);
            if (fire != null) {
                this.fireDest = fire;
                this.wildfire.getNavigator().tryMoveToXYZ(fire.xCoord, fire.yCoord, fire.zCoord, 1.2D);
                this.wildfire.leavingWaterTimer = 200;
            }
            this.wildfire.setFireActive(false);
        }

        @Override
        public boolean continueExecuting() {
            EntityLivingBase target = this.wildfire.getAttackTarget();
            if (target == null || !target.isEntityAlive() || this.wildfire.hurtTime >= 9 || this.runningTicks >= MAX_DURATION) {
                return false;
            }
            if (this.touchCooldown > 0) {
                return true;
            }
            if (this.sniffCooldown > 0) {
                this.updateCurrentPos();
                return this.sniffCooldown >= 5
                        && this.sniffCooldown <= 50
                        && this.wildfire.worldObj.getBlockState(this.currentPos).getBlock() == Blocks.fire;
            }
            return true;
        }

        @Override
        public void resetTask() {
            EntityLivingBase target = this.wildfire.getAttackTarget();
            if (target != null && target.isEntityAlive()) {
                int i = this.wildfire.getRNG().nextInt(this.wildfire.getShieldsCount() > 1 ? 3 : 2);
                if (i == 0) this.wildfire.wildfirePose = EntityWildfire.WildfirePose.SHOOTING;
                else if (i == 1) this.wildfire.wildfirePose = EntityWildfire.WildfirePose.LONG_JUMPING;
                else if (i == 2) this.wildfire.wildfirePose = EntityWildfire.WildfirePose.SPIN_ATTACK;
            } else {
                this.wildfire.wildfirePose = EntityWildfire.WildfirePose.STANDING;
            }

            this.wildfire.getNavigator().clearPathEntity();
            this.fireDest = null;
            this.sniffCooldown = 0;
            this.touchCooldown = 0;
            this.wildfire.shootCooldown = 0;
            this.wildfire.leavingWaterTimer = 0;
        }

        @Override
        public void updateTask() {
            ++this.runningTicks;
            if (this.touchCooldown > 0) --this.touchCooldown;
            if (this.sniffCooldown > 0) --this.sniffCooldown;

            if (!this.wildfire.getNavigator().noPath() && this.fireDest != null) {
                this.wildfire.getLookHelper().setLookPosition(this.fireDest.xCoord, this.fireDest.yCoord, this.fireDest.zCoord, 30.0F, 30.0F);
            } else {
                this.fireDest = null;
                this.updateCurrentPos();
                if (this.touchCooldown > 0) {
                    if (this.wildfire.worldObj.getBlockState(this.currentPos).getBlock() != Blocks.fire) {
                        Vec3 fire = EntityWildfireMovementUtil.findFirePos(this.wildfire, false);
                        if (fire != null) {
                            this.fireDest = fire;
                            this.wildfire.getNavigator().tryMoveToXYZ(fire.xCoord, fire.yCoord, fire.zCoord, 1.2D);
                            this.wildfire.leavingWaterTimer = 200;
                        }
                    }
                } else {
                    if (this.wildfire.leavingWaterTimer <= 0) {
                        Vec3 fire = EntityWildfireMovementUtil.findFirePos(this.wildfire, true);
                        if (fire != null) {
                            this.fireDest = fire;
                            this.wildfire.getNavigator().tryMoveToXYZ(fire.xCoord, fire.yCoord, fire.zCoord, 1.2D);
                            this.wildfire.leavingWaterTimer = 200;
                        }
                    } else if (this.sniffCooldown <= 0) {
                        this.sniffCooldown = 65;
                    }
                }

                EntityLivingBase target = this.wildfire.getAttackTarget();
                if (target != null) {
                    this.wildfire.getLookHelper().setLookPosition(
                            target.posX, target.posY + (double) target.getEyeHeight(), target.posZ, 30.0F, 30.0F
                    );
                }
            }
        }

        private void updateCurrentPos() {
            this.currentPos.set(
                    MathHelper.floor_double(this.wildfire.posX),
                    MathHelper.floor_double(this.wildfire.posY),
                    MathHelper.floor_double(this.wildfire.posZ)
            );
        }
    }

    public static class EntityAIWildfireSlideAround extends EntityAIBase {
        private final EntityWildfire wildfire;
        private final double speed;
        private double targetX;
        private double targetY;
        private double targetZ;
        private int slideDuration;

        public EntityAIWildfireSlideAround(EntityWildfire wildfire, double speedIn) {
            this.wildfire = wildfire;
            this.speed = speedIn;
            this.setMutexBits(1); // Movement mutex
        }

        @Override
        public boolean shouldExecute() {
            // When idle
            if (this.wildfire.getAttackTarget() != null) {
                return false;
            }
            if (this.wildfire.getRNG().nextInt(40) != 0) {
                return false;
            }

            Vec3 dest = RandomPositionGenerator.findRandomTarget(this.wildfire, 8, 4);
            if (dest == null) {
                return false;
            }

            this.targetX = dest.xCoord;
            this.targetY = dest.yCoord;
            this.targetZ = dest.zCoord;
            return true;
        }

        @Override
        public void startExecuting() {
            this.slideDuration = 20 + this.wildfire.getRNG().nextInt(20);
            this.wildfire.getNavigator().tryMoveToXYZ(this.targetX, this.targetY, this.targetZ, this.speed);
            // 1.8.9 has no BREEZE_SLIDE sound; "mob.blaze.breathe" or "fire.fire" fits
            this.wildfire.worldObj.playSoundAtEntity(this.wildfire, "mob.blaze.breathe", 0.8F, 1.4F);
        }

        @Override
        public boolean continueExecuting() {
            return !this.wildfire.getNavigator().noPath() && --this.slideDuration > 0;
        }

        @Override
        public void resetTask() {
            this.wildfire.getNavigator().clearPathEntity();
            EntityLivingBase target = this.wildfire.getAttackTarget();
            if (target != null && target.isEntityAlive()) {
                // Replaces: mobEntity.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT, Unit.INSTANCE, 60L)
                this.wildfire.shootCooldown = 60;
            }
        }
    }
}
