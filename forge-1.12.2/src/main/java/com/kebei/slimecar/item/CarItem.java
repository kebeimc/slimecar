package com.kebei.slimecar.item;

import com.kebei.slimecar.entity.CarEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CarItem extends Item {
    public CarItem() {
        this.setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return EnumActionResult.SUCCESS;
        }

        BlockPos target = pos.offset(facing);
        CarEntity car = new CarEntity(world);
        float yaw = player != null ? player.rotationYaw : 0f;
        car.setPosition(target.getX() + 0.5, target.getY(), target.getZ() + 0.5);
        car.rotationYaw = yaw;
        world.spawnEntity(car);

        if (player != null && !player.capabilities.isCreativeMode) {
            player.getHeldItem(hand).shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }
}
