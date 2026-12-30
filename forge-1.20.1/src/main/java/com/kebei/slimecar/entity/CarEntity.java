package com.kebei.slimecar.entity;

import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.item.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * 粘液汽车：W/S 油门/倒车，A/D 转向，手持燃油右键加油，潜行下车。
 */
public class CarEntity extends Entity {
    public static final int FORWARD = 1;
    public static final int BACK = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;

    private static final int FUEL_PER_CAN = 600;
    private static final int FUEL_PER_OIL = 1200;

    private byte inputMask = 0;
    private int fuel = 0;

    public CarEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override
    public float maxUpStep() {
        return 1.0f;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.fuel = tag.getInt("fuel");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("fuel", this.fuel);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof LivingEntity living ? living : null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        super.positionRider(passenger, moveFunction);
        if (passenger instanceof LivingEntity) {
            // 0.3 = 车身内部地板高度，人坐进车里而不是踩在车顶
            moveFunction.accept(passenger, this.getX(), this.getY() + 0.3, this.getZ());
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false; // 车打不坏，只当载具
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean isFuelCan = held.getItem() == ModItems.FUEL_CAN.get();
        boolean isOilBucket = held.getItem() == ModItems.OIL_BUCKET.get();

        if (isFuelCan || isOilBucket) {
            if (!this.level().isClientSide) {
                this.fuel += isOilBucket ? FUEL_PER_OIL : FUEL_PER_CAN;
                if (!player.isCreative()) {
                    held.shrink(1);
                    if (isOilBucket) {
                        ItemStack bucket = new ItemStack(Items.BUCKET);
                        if (!player.getInventory().add(bucket)) {
                            player.drop(bucket, false);
                        }
                    }
                }
                player.displayClientMessage(Component.translatable("slimecar.msg.refueled", this.fuel / 20), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (!this.level().isClientSide) {
            if (player.startRiding(this)) {
                if (this.fuel <= 0) {
                    player.displayClientMessage(Component.translatable("slimecar.msg.nofuel"), true);
                }
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    public void setInputMask(byte mask) {
        this.inputMask = mask;
    }

    public int getFuel() {
        return this.fuel;
    }

    private boolean isOnBoostRoad() {
        BlockState below = this.level().getBlockState(this.blockPosition().below());
        if (below.getBlock() instanceof ModBlocks.SlimeRoadBlock) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (id != null && "car".equals(id.getNamespace())) {
            String path = id.getPath();
            return path.contains("road") || path.contains("asphalt");
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        Vec3 velocity = this.getDeltaMovement();
        boolean onGround = this.onGround();

        if (this.getControllingPassenger() instanceof Player) {
            if (this.fuel > 0 && (this.inputMask & (FORWARD | BACK)) != 0) {
                float throttle = (this.inputMask & FORWARD) != 0 ? 1.0f : -0.5f;
                Vec3 dir = Vec3.directionFromRotation(0, this.getYRot());
                double accel = this.isOnBoostRoad() ? 0.075 : 0.05;
                velocity = velocity.add(dir.x * accel * throttle, 0, dir.z * accel * throttle);
                this.fuel--;
            }

            float turn = 0f;
            if ((this.inputMask & LEFT) != 0) {
                turn -= 1f;
            }
            if ((this.inputMask & RIGHT) != 0) {
                turn += 1f;
            }
            if (turn != 0f) {
                double speed = Math.hypot(velocity.x, velocity.z);
                float factor = (float) Math.min(1.0, Math.max(0.5, speed / 0.2));
                float delta = turn * 3.0f * factor;
                this.setYRot(this.getYRot() + delta);
                double rad = Math.toRadians(delta);
                double cos = Math.cos(rad);
                double sin = Math.sin(rad);
                velocity = new Vec3(velocity.x * cos - velocity.z * sin, velocity.y,
                        velocity.x * sin + velocity.z * cos);
            }
        }

        double maxSpeed = this.isOnBoostRoad() ? 0.85 : 0.55;
        double horizontalSpeed = Math.hypot(velocity.x, velocity.z);
        if (horizontalSpeed > maxSpeed) {
            double scale = maxSpeed / horizontalSpeed;
            velocity = new Vec3(velocity.x * scale, velocity.y, velocity.z);
        }

        if (!onGround) {
            velocity = velocity.add(0, -0.05, 0);
        }
        velocity = velocity.multiply(onGround ? 0.82 : 0.96, 0.98, onGround ? 0.82 : 0.96);

        this.setDeltaMovement(velocity);
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (this.horizontalCollision && !onGround) {
            Vec3 after = this.getDeltaMovement();
            this.setDeltaMovement(0, after.y, 0);
        }
    }
}
