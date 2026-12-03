package com.kebei.slimecar.item;

import com.kebei.slimecar.entity.CarEntity;
import com.kebei.slimecar.entity.ModEntities;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CarItem extends Item {
    public CarItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return ActionResult.PASS;
        }

        BlockPos pos = context.getBlockPos().offset(context.getSide());
        CarEntity car = ModEntities.CAR.create(serverWorld);
        if (car == null) {
            return ActionResult.FAIL;
        }

        PlayerEntity player = context.getPlayer();
        float yaw = player != null ? player.getYaw() : 0f;
        car.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0f);
        serverWorld.spawnEntity(car);

        if (player != null && !player.getAbilities().creativeMode) {
            context.getStack().decrement(1);
        }
        return ActionResult.CONSUME;
    }
}
