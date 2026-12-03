# 粘液车工坊 SlimeCar Workshop

Fabric 1.20.1 模组，**零依赖版：不需要 Fabric API**，只要 Fabric Loader 就能跑。
用特殊的粘液块装载汽车零件，用特殊的线组合，装上座位、加满油就能开。

## 玩法

1. 工作台合成零件：**轮胎 / 引擎 / 变速箱 / 特殊的线 / 特殊的粘液块 / 座位 / 燃油**
2. 手持零件**右键特殊的粘液块**安装（潜行+空手右键拆下）。装了零件的粘液块依然像普通粘液块一样粘东西。
3. 工作台里把装好**轮胎+引擎+变速箱**的 3 个粘液块和 **3 根以上特殊的线**放在一起 → **组合车身**（形状随意）。
4. 组合车身 + 2 座位 + 2 特殊的线 → **粘液汽车**，右键地面生成。
5. **右键上车**驾驶：W/S 油门/倒车，A/D 转向。车不能跳，但能自动爬 1 格台阶。手持**燃油**右键车加油（1 罐 ≈ 30 秒），或用**空铁桶**右键地下**石油**装成**石油桶**再右键车加油（≈60 秒，用完还空桶）。
6. 玩家首次进服会收到《汽车使用指南》《汽车制造指南》两本书。

## 合成表速查

| 物品 | 配方 |
| --- | --- |
| 轮胎 x2 | 黑色羊毛 4 + 铁锭 1（四角羊毛、中间铁锭） |
| 引擎 | 铁锭 4 + 红石 4 + 熔炉 1（十字摆法） |
| 变速箱 | 铁锭 4 + 玻璃板 4 + 红石 2 + 铁块 1 |
| 特殊的粘液块 x2 | 粘液球 4 + 玻璃 4 + 铁锭 1 |
| 特殊的线 x4 | 线 x2 + 红石 + 铁粒（无序） |
| 座位 | 白色羊毛 2 + 橡木台阶 3 |
| 燃油 x2 | 岩浆膏 + 玻璃瓶 x2（无序） |
| 组合车身 | 3 个装好零件（轮胎/引擎/变速箱各一）的粘液块 + 3 根以上特殊的线 |
| 粘液汽车 | 组合车身 + 座位 x2 + 特殊的线 x2（摆成车身样子） |
| 石油桶 | 不用合成：地下（y -20~20）稀有黑色油块，空铁桶右键装取 |
| 粘液块马路 x8 | 粘液球 x4 + 石头 x4（无序）——车上路面自动提速，限速 0.85 |
| 粘液块公路 x8 | 粘液球 x4 + 石头 x4 + 白色染料 x1（无序）——终极汽车式白线标线（两边实线+中央虚线），同样提速 |

**v1.6.2 修复**：车放大到终极汽车尺寸（模型 x1.4、碰撞箱 2.0x1.4）；修复车只会平移不转向；补上马路/石油方块的物品注册（之前创造栏和配方里拿不到）。

**v1.6.1 修复**：A/D 转向方向反了已纠正；车头与行驶方向现在同步（之前只转车头、轨迹不拐弯）。

**可选模组：终极汽车（Ultimate Car Mod）**
slimecar 不依赖任何模组；终极汽车为**可选**搭配——若安装了它（modid: car），本车开上它的柏油路面同样自动提速；未安装完全不影响。

## 构建

```bash
gradle build   # 需要 JDK 17
# 产物：build/libs/slimecar-1.6.2.jar
```

## 依赖说明

- 运行依赖：**Fabric Loader >= 0.14.21**（仅此一项，`fabric.mod.json` 里没有 `fabric-api`）
- 客户端/网络/物品栏/渲染注册全部用原版机制 + Mixin 自实现：
  - 物品栏标签页：自建 `ItemGroup` 注册到 `Registries.ITEM_GROUP`（`slimecar:main`，粘液车工坊）
  - 客户端发包：`CustomPayloadC2SPacket` + `PacketByteBuf`，服务端在 `ServerPlayNetworkHandler#onCustomPayload` 里拦截
  - 载具渲染：在 `EntityRenderers.reloadEntityRenderers` 返回值里塞入 `CarEntityRenderer`
  - 按键采集：`MinecraftClient#tick` 尾部读 keybinding
  - 活塞黏性：`PistonHandler#isBlockSticky` Mixin
  - 注册表解冻：原版初始化后注册表已冻结，`RegistryHelper` 通过 `@Accessor` 临时解冻 BLOCK/ITEM/ENTITY_TYPE（并补 `intrusiveValueToEntry` 表），否则 `Block`/`Item`/`EntityType` 构造函数会抛 `can't create intrusive holders`

已知无害提示：启动日志里的 `No data fixer registered for car` 是自定义实体常见提示，不影响运行。

## 从源码构建

1. 先生成贴图：`python3 tools/gen_textures.py`（需 Pillow）
2. JDK 17 + Gradle 8.x 执行 `gradle build`，产物在 `build/libs/`
3. 模组零 Fabric API 依赖，仅需 Fabric Loader >= 0.14.21

## 开源协议

MIT License，详见 [LICENSE](LICENSE)。
