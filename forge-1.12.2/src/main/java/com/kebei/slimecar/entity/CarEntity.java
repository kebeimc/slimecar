package com.kebei.slimecar.entity;

import com.kebei.slimecar.block.ModBlocks;
import com.kebei.slimecar.block.SlimeRoadBlock;
import com.kebei.slimecar.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import java.util.List;

/**
 * 粘液汽车：由轮胎、引擎、变速箱（装在特殊粘液块里）用特殊的线组合，加装座位后可驾驶，需要燃油。
 * 操作：W/S 油门/倒车，A/D 转向。手持“燃油”右键加油。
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

    public CarEntity(World world) {
        super(world);
        this.setSize(2.0f, 1.4f);
        this.stepHeight = 1.0f; // 车不跳，但能自己爬上 1 格台阶
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        this.fuel = nbt.getInteger("fuel");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setInteger("fuel", this.fuel);
    }

    @Override
    public Entity getControllingPassenger() {
        List<Entity> list = this.getPassengers();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    public void updatePassenger(Entity passenger) {
        if (this.getPassengers().contains(passenger)) {
            // 0.3 = 粘液车身内部地板高度（渲染车身 y 0.25~0.87 世界坐标）。
            // 原来 +1.0 会让乘客脚踩到车顶上方，看起来"坐在车顶"。
            passenger.setPosition(this.posX, this.posY + 0.3, this.posZ);
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, net.minecraft.util.EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (held.getItem() == ModItems.FUEL_CAN || held.getItem() == ModItems.OIL_BUCKET) {
            if (!this.world.isRemote) {
                boolean oil = held.getItem() == ModItems.OIL_BUCKET;
                this.fuel += oil ? FUEL_PER_OIL : FUEL_PER_CAN;
                if (!player.capabilities.isCreativeMode) {
                    held.shrink(1);
                    if (oil) { // 石油用完还空桶
                        ItemStack bucket = new ItemStack(Items.BUCKET);
                        if (!player.inventory.addItemStackToInventory(bucket)) {
                            player.dropItem(bucket, false);
                        }
                    }
                }
                player.sendStatusMessage(new TextComponentTranslation("slimecar.msg.refueled", this.fuel / 20), true);
            }
            return true;
        }

        if (!this.world.isRemote) {
            if (player.startRiding(this)) {
                if (this.fuel <= 0) {
                    player.sendStatusMessage(new TextComponentTranslation("slimecar.msg.nofuel"), true);
                }
                return true;
            }
            return false;
        }
        return true;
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
        IBlockState down = this.world.getBlockState(new BlockPos(this.posX, this.posY, this.posZ).down());
        Block below = down.getBlock();
        if (below instanceof SlimeRoadBlock) {
            return true;
        }
        ResourceLocation id = Block.REGISTRY.getNameForObject(below);
        if (id != null && "car".equals(id.getResourceDomain())) {
            String path = id.getResourcePath();
            return path.contains("road") || path.contains("asphalt");
        }
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        double vx = this.motionX;
        double vy = this.motionY;
        double vz = this.motionZ;
        boolean onGround = this.onGround;

        Entity controller = this.getControllingPassenger();
        if (controller instanceof EntityPlayer) {
            if (this.fuel > 0 && (this.inputMask & (FORWARD | BACK)) != 0) {
                float throttle = (this.inputMask & FORWARD) != 0 ? 1.0f : -0.5f;
                double yawRad = Math.toRadians(this.rotationYaw);
                double dirX = -Math.sin(yawRad);
                double dirZ = Math.cos(yawRad);
                double accel = this.isOnBoostRoad() ? 0.075 : 0.05;
                vx += dirX * accel * throttle;
                vz += dirZ * accel * throttle;
                this.fuel--;
            }

            // A/D 转向：A 左转（yaw 减小）、D 右转（yaw 增大）；速度向量同步按转向角旋转
            float turn = 0f;
            if ((this.inputMask & LEFT) != 0) {
                turn -= 1f;
            }
            if ((this.inputMask & RIGHT) != 0) {
                turn += 1f;
            }
            if (turn != 0f) {
                double speed = Math.hypot(vx, vz);
                float factor = (float) Math.min(1.0, Math.max(0.5, speed / 0.2));
                float delta = turn * 3.0f * factor;
                this.rotationYaw += delta;
                double rad = Math.toRadians(delta);
                double cos = Math.cos(rad);
                double sin = Math.sin(rad);
                double nvx = vx * cos - vz * sin;
                double nvz = vx * sin + vz * cos;
                vx = nvx;
                vz = nvz;
            }
        }

        // 粘液块马路 / 终极汽车（可选模组）路面提速
        double maxSpeed = this.isOnBoostRoad() ? 0.85 : 0.55;
        double horizontalSpeed = Math.hypot(vx, vz);
        if (horizontalSpeed > maxSpeed) {
            double scale = maxSpeed / horizontalSpeed;
            vx *= scale;
            vz *= scale;
        }

        if (!onGround) {
            vy -= 0.05;
        }
        double friction = onGround ? 0.82 : 0.96;
        vx *= friction;
        vz *= friction;
        vy *= 0.98;

        this.motionX = vx;
        this.motionY = vy;
        this.motionZ = vz;
        this.move(MoverType.SELF, vx, vy, vz);

        if (this.collidedHorizontally && !onGround) {
            this.motionX = 0;
            this.motionZ = 0;
        }
    }
}
