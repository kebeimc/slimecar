package com.kebei.slimecar.entity;

import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.item.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 粘液汽车：由轮胎、引擎、变速箱（装在特殊粘液块里）用特殊的线组合，加装座位后可驾驶，需要燃油。
 * 操作：W/S 油门/倒车，A/D 转向，空格 跳跃。手持“燃油”右键加油。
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

    public CarEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    /** 车不能跳，但能自己爬上 1 格台阶。 */
    @Override
    public float maxUpStep() {
        return 1.0f;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.fuel = input.getIntOr("fuel", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("fuel", this.fuel);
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
        // 0.3 = 车身内部地板高度（渲染车身 y 0.25~0.87 世界坐标）。
        // 兼顾原本 +1.0 会让乘客脚踩到车顶上方，看起来“坐在车顶”。
        moveFunction.accept(passenger, this.getX(), this.getY() + 0.3, this.getZ());
    }

    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level,
                              net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false; // 车打不坏，只当载具
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 hitLocation) {
        ItemStack held = player.getItemInHand(hand);
        boolean isFuelCan = held.getItem() == ModItems.FUEL_CAN;
        boolean isOilBucket = held.getItem() == ModItems.OIL_BUCKET;

        if (isFuelCan || isOilBucket) {
            if (!this.level().isClientSide()) {
                this.fuel += isOilBucket ? FUEL_PER_OIL : FUEL_PER_CAN;
                if (!player.isCreative()) {
                    held.shrink(1);
                    if (isOilBucket) { // 石油用完还空桶
                        ItemStack bucket = new ItemStack(Items.BUCKET);
                        if (!player.getInventory().add(bucket)) {
                            player.drop(bucket, false, net.minecraft.util.Prediction.SERVER_ONLY);
                        }
                    }
                }
                player.sendOverlayMessage(Component.translatable("slimecar.msg.refueled", this.fuel / 20));
            }
            return InteractionResult.SUCCESS;
        }

        if (!this.level().isClientSide()) {
            if (player.startRiding(this)) {
                if (this.fuel <= 0) {
                    player.sendOverlayMessage(Component.translatable("slimecar.msg.nofuel"));
                }
                return InteractionResult.SUCCESS;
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

    /**
     * 是否压在提速路面上：粘液块马路/公路，或已安装“终极汽车”（可选模组，modid=car）时它的柏油路。
     */
    private boolean isOnBoostRoad() {
        Block below = this.level().getBlockState(this.blockPosition().below()).getBlock();
        if (below instanceof com.kebei.slimecar.block.SlimeRoadBlock) {
            return true;
        }
        Identifier id = BuiltInRegistries.BLOCK.getKey(below);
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

        Entity controller = this.getControllingPassenger();
        if (controller instanceof Player) {
            if (this.fuel > 0 && (this.inputMask & (FORWARD | BACK)) != 0) {
                float throttle = (this.inputMask & FORWARD) != 0 ? 1.0f : -0.5f;
                Vec3 dir = Vec3.directionFromRotation(0, this.getYRot());
                double accel = this.isOnBoostRoad() ? 0.075 : 0.05;
                velocity = velocity.add(dir.x * accel * throttle, 0, dir.z * accel * throttle);
                this.fuel--;
            }

            // A/D 转向：A 左转（yaw 减小）、D 右转（yaw 增大），与原版视角方向一致；
            // 速度向量同步按转向角旋转，车头转到哪车就往哪开。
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
