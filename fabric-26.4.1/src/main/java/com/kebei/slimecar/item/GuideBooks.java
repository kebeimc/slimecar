package com.kebei.slimecar.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

/**
 * 开局赠送的两本指南书：汽车使用指南、汽车制造指南。
 */
public final class GuideBooks {
    private GuideBooks() {
    }

    public static ItemStack usageGuide() {
        return book("汽车使用指南", new String[]{
                "汽车使用指南",
                "1. 右键地上的汽车即可上车驾驶。",
                "2. W/S 油门/倒车，A/D 转向。车不能跳，但会自己爬上一格台阶。",
                "3. 没油了会动不了。手持燃油右键车加油（1 罐约 30 秒）。",
                "4. 也可以用空铁桶右键地下的石油装成石油桶（黑色油块），石油桶右键车能加更多油，用完还你空桶。",
                "5. 潜行（Shift）+ 跳跃下车。"
        });
    }

    public static ItemStack craftGuide() {
        return book("汽车制造指南", new String[]{
                "汽车制造指南",
                "1. 轮胎x2：黑羊毛x4 + 铁锰x1（四角羊毛中间铁）",
                "2. 引擎：铁锰x4 + 红石x4 + 熔炉x1（十字摆）",
                "3. 变速箱：铁锰x4 + 玻璃板x4 + 红石x2 + 铁块x1",
                "4. 特殊的粘液块x2：粘液球x4 + 玻璃x4 + 铁锰x1",
                "5. 特殊的线x4：线x2 + 红石x1 + 铁粒x1（无序）",
                "6. 座位：白羊毛x2 + 橡木台阶x3",
                "7. 组合车身：把轮胎、引擎、变速箱分别装到 3 个特殊粘液块上（手持零件右键），再和 3 根以上特殊的线一起放工作台。",
                "8. 粘液汽车：组合车身 + 座位x2 + 特殊的线x2，摆成车身样子。",
                "9. 粘液块马路 x8：粘液球x4 + 石头x4（无序）——车开上提速。",
                "10. 粘液块公路 x8：粘液球x4 + 石头x4 + 白色染料x1（无序）——带白线的提速公路。"
        });
    }

    private static ItemStack book(String title, String[] pages) {
        ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
        List<Filterable<Component>> list = new ArrayList<>();
        for (String page : pages) {
            list.add(Filterable.passThrough(Component.literal(page)));
        }
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
                new WrittenBookContent(Filterable.passThrough(title), "小辣条团队", 3, list, true));
        return stack;
    }
}
