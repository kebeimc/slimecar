package com.kebei.slimecar;

import com.kebei.slimecar.mixin.SimpleRegistryAccessor;
import net.minecraft.registry.Registry;

import java.util.HashMap;

/**
 * 原版在不装 Fabric API 时，会在 mod 初始化前冻结注册表；冻结后方块构造函数无法创建侵入式 holder。
 * 这里在注册前把内部注册表临时解冻（仅本模组自用，不改变内容）。
 */
public final class RegistryHelper {
    private RegistryHelper() {
    }

    /**
     * 方块注册需要“侵入式 holder”表存在（Block 构造里会写进去），所以只有 BLOCK 这类注册表需要补这张表。
     */
    public static <T> void unfreezeWithIntrusive(Registry<T> registry) {
        if (registry instanceof SimpleRegistryAccessor accessor) {
            accessor.setFrozen(false);
            if (accessor.getIntrusiveValueToEntry() == null) {
                accessor.setIntrusiveValueToEntry(new HashMap<>());
            }
        }
    }

    public static <T> void unfreeze(Registry<T> registry) {
        if (registry instanceof SimpleRegistryAccessor accessor) {
            accessor.setFrozen(false);
        }
    }
}
