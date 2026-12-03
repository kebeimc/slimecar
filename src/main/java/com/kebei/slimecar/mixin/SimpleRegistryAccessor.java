package com.kebei.slimecar.mixin;

import net.minecraft.registry.SimpleRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
 * 访问注册表内部字段：让被冻结的原版注册表重新允许“侵入式 holder”（方块构造需要）。
 */
@Mixin(SimpleRegistry.class)
public interface SimpleRegistryAccessor {
    @Accessor("intrusiveValueToEntry")
    void setIntrusiveValueToEntry(Map<Object, Object> map);

    @Accessor("intrusiveValueToEntry")
    Map<Object, Object> getIntrusiveValueToEntry();

    @Mutable
    @Accessor("frozen")
    void setFrozen(boolean frozen);

    @Accessor("frozen")
    boolean isFrozen();
}
