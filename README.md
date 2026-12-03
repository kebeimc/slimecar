# 粘液车工坊 SlimeCar Workshop

Fabric 1.20.1 模组，**零依赖版：不需要 Fabric API**，只要 Fabric Loader 就能跑。
用特殊的粘液块装载汽车零件，用特殊的线组合，装上座位、加满油就能开。

## 玩法

1. 工作台合成 **轮胎 x2 / 引擎 / 变速箱 / 特殊的线 x4**（配方见下表）
2. 把零件装进**特殊的粘液块**（对特殊粘液块右键零件：轮胎→引擎→变速箱，依次替换）
3. 工作台把**3 个装好零件的特殊粘液块 + 特殊的线**组合成**组合车身**
4. 组合车身 + **座位** 合成 **粘液汽车**，对它右键即可驾驶
5. 用 **燃油** 右键汽车加油
6. 本模组可选搭配 **Ultimate Car Mod**（modid: `car`），安装后本车开上它的柏油路自动提速

### 控制

| 按键 | 作用 |
|---|---|
| W / S | 加速 / 倒车 |
| A / D | 转向 |
| Shift | 下车 |

## 合成

| 产物 | 材料 |
|---|---|
| 轮胎 x2 | 黑色羊毛 2 + 铁锭 |
| 引擎 | 铁锭 3 + 红石 3 + 熔炉 |
| 变速箱 | 铁锭 2 + 玻璃板 2 + 红石 2 + 铁块 |
| 特殊的线 x4 | 线 x2 + 红石 + 铁粒（无序） |
| 座位 | 白色羊毛 2 + 橡木台阶 3 |
| 燃油 x2 | 岩浆膏 + 玻璃瓶 x2（无序） |
| 石油桶 | 不用合成：地下（y -20~20）稀有黑色油块，空铁桶右键装取 |
| 粘液块马路 x8 | 粘液球 x4 + 石头 x4（无序）——车上路面自动提速，限速 0.85 |
| 粘液块公路 x8 | 粘液球 x4 + 石头 x4 + 白色染料 x1（无序）——终极汽车式白线标线（两边实线+中央虚线），同样提速 |

> 特殊的粘液块会被活塞推动（`sticky_blocks` 标签），并能粘住相邻方块。可选：终极汽车 1.20.1 只有 Forge/NeoForge 版，与 Fabric 不兼容。

## 特殊配方：组合车身

工作台摆放：第一行 `[装零件的粘液块] [装零件的粘液块] [装零件的粘液块]`，第二行 `[特殊的线] [特殊的线] [特殊的线]`。中间产物 `slimecar:car_body` 不直接提供，只有配方能合成。

**可选模组：终极汽车（Ultimate Car Mod）**
slimecar 不依赖任何模组；终极汽车为**可选**搭配——若安装了它（modid: car），本车开上它的柏油路面同样自动提速；未安装完全不影响。
| 组合车身 | 3 个装好零件（轮胎/引擎/变速箱各一）的粘液块 + 3 根以上特殊的线 |
| 粘液汽车 | 组合车身 + 座位 x2 + 特殊的线 x2（摆成车身样子） |

## 构建

```bash
python3 tools/gen_textures.py   # 先生成全部贴图（需 Pillow）——PNG 不入库，脚本可复现
gradle build                    # 需要 JDK 17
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
  - 注册表解冻：原版初始化后注册表已冻结，`RegistryHelper` 通过 `@Accessor` 临时解冻 BLOCK/ITEM/ENTITY_TYPE（并补 `intrusiveValueToEntry` 表），否则 `Block`/`Item`/`EntityType` 构造函数会抛 `can't create intrusive holders`，需同步补 `owner` 字段才能通过 `Registry.register`

已知无害提示：启动日志里的 `No data fixer registered for car` 是自定义实体常见提示，不影响运行。

## 开源协议

**GPL-3.0**（GNU General Public License v3.0），详见 [LICENSE](LICENSE)。

衍生作品必须同样以 GPL-3.0 开源并附带源码；保留版权与协议声明即可自由使用、修改、分发（含商用），但不得闭源。
