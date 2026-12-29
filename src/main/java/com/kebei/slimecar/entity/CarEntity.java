package com.kebei.slimecar.entity;

import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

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

    public CarEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
        this.setStepHeight(1.0f); // 车不跳，但能自己爬上 1 格台阶
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.fuel = nbt.getInt("fuel");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("fuel", this.fuel);
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof LivingEntity living ? living : null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return !this.hasPassengers();
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater mover) {
        super.updatePassengerPosition(passenger, mover);
        // 0.3 = 车身内部地板高度（渲染车身 y 0.25~0.87 世界坐标）。
        // 原来 +1.0 会让乘客脚踩到车顶上方，看起来"坐在车顶"。
        mover.accept(passenger, this.getX(), this.getY() + 0.3, this.getZ());
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(ModItems.FUEL_CAN) || held.isOf(ModItems.OIL_BUCKET)) {
            if (!this.getWorld().isClient) {
                boolean oil = held.getItem() == ModItems.OIL_BUCKET;
                this.fuel += oil ? FUEL_PER_OIL : FUEL_PER_CAN;
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                    if (oil) { // 石油用完还空桶
                        ItemStack bucket = new ItemStack(net.minecraft.item.Items.BUCKET);
                        if (!player.getInventory().insertStack(bucket)) {
                            player.dropItem(bucket, false);
                        }
                    }
                }
                player.sendMessage(Text.translatable("slimecar.msg.refueled", this.fuel / 20), true);
            }
            return ActionResult.success(this.getWorld().isClient);
        }

        if (!this.getWorld().isClient) {
            if (player.startRiding(this)) {
                if (this.fuel <= 0) {
                    player.sendMessage(Text.translatable("slimecar.msg.nofuel"), true);
                }
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        }
        return ActionResult.SUCCESS;
    }

    public void setInputMask(byte mask) {
        this.inputMask = mask;
    }

    public int getFuel() {
        return this.fuel;
    }

    /**
     * 是否压在提速路面上：粘液块马路/公路，或已安装“终极汽车”（可选模组，modid=car）时它的柏油路。
     * 终极汽车为可选模组，未安装时该判断自动跳过，不影响任何功能。
     */
    private boolean slimecar$isOnBoostRoad() {
        net.minecraft.block.Block below = this.getWorld().getBlockState(this.getBlockPos().down()).getBlock();
        if (below instanceof com.kebei.slimecar.block.SlimeRoadBlock) {
            return true;
        }
        net.minecraft.util.Identifier id = net.minecraft.registry.Registries.BLOCK.getId(below);
        if ("car".equals(id.getNamespace())) {
            String path = id.getPath();
            return path.contains("road") || path.contains("asphalt");
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        Vec3d vel = this.getVelocity();
        boolean onGround = this.isOnGround();

        Entity controller = this.getControllingPassenger();
        if (controller instanceof PlayerEntity) {
            if (this.fuel > 0 && (this.inputMask & (FORWARD | BACK)) != 0) {
                float throttle = (this.inputMask & FORWARD) != 0 ? 1.0f : -0.5f;
                Vec3d dir = Vec3d.fromPolar(0, this.getYaw());
                double accel = this.slimecar$isOnBoostRoad() ? 0.075 : 0.05;
                vel = vel.add(dir.x * accel * throttle, 0, dir.z * accel * throttle);
                this.fuel--;
            }

            // A/D 转向：A 左转（yaw 减小）、D 右转（yaw 增大），与原版视角方向一致；
            // 关键修复：速度向量同步按转向角旋转，车头转到哪车就往哪开（之前只转头不拐弯）。
            float turn = 0f;
            if ((this.inputMask & LEFT) != 0) {
                turn -= 1f;
            }
            if ((this.inputMask & RIGHT) != 0) {
                turn += 1f;
            }
            if (turn != 0f) {
                double speed = Math.hypot(vel.x, vel.z);
                float factor = (float) Math.min(1.0, Math.max(0.5, speed / 0.2));
                float delta = turn * 3.0f * factor;
                this.setYaw(this.getYaw() + delta);
                double rad = Math.toRadians(delta);
                double cos = Math.cos(rad);
                double sin = Math.sin(rad);
                vel = new Vec3d(vel.x * cos - vel.z * sin, vel.y, vel.x * sin + vel.z * cos);
            }

        }

        // 粘液块马路 / 终极汽车（可选模组）路面提速
        double maxSpeed = this.slimecar$isOnBoostRoad() ? 0.85 : 0.55;
        double horizontalSpeed = Math.hypot(vel.x, vel.z);
        if (horizontalSpeed > maxSpeed) {
            double scale = maxSpeed / horizontalSpeed;
            vel = new Vec3d(vel.x * scale, vel.y, vel.z * scale);
        }

        if (!onGround) {
            vel = vel.add(0, -0.05, 0);
        }
        vel = vel.multiply(onGround ? 0.82 : 0.96, 0.98, onGround ? 0.82 : 0.96);

        this.setVelocity(vel);
        this.move(MovementType.SELF, this.getVelocity());

        if (this.horizontalCollision && !onGround) {
            Vec3d after = this.getVelocity();
            this.setVelocity(0, after.y, 0);
        }
    }
}
