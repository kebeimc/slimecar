# 粘液车工坊 SlimeCar Workshop

Fabric 1.20.1 模组，**零依赖版：不需要 Fabric API**，只要 Fabric Loader 就能跑。
用特殊的粘液块装载汽车零件，用特殊的线组合，装上座位、加满油就能开。

另有 **Minecraft 26.4.1 Fabric 版**（源码在 `fabric-26.4.1/`，需要 Fabric API）与 **Minecraft 1.12.2 Forge 移植版**（源码在 `forge-1.12.2/`），见下方对应章节。

**当前版本：v0.0.2-alpha**（Fabric 1.20.1 / Fabric 26.4.1 / Forge 1.12.2 三端统一版本号）。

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
| 轮胎 x2 | 黑色羊毛 2 + 铁锰 |
| 引擎 | 铁锰 3 + 红石 3 + 熔炉 |
| 变速箱 | 铁锰 2 + 玻璃板 2 + 红石 2 + 铁块 |
| 特殊的线 x4 | 线 x2 + 红石 + 铁粒（无序） |
| 座位 | 白色羊毛 2 + 橡木台阶 3 |
| 燃油 x2 | 岩浆膏 + 玻璃瓶 x2（无序） |
| 石油桶 | 不用合成：地下（y -20~20）稀有黑色油块，空铁桶右键装取 |
| 粘液块马路 x8 | 粘液球 x4 + 石头 x4（无序）——车上路面自动提速，限速 0.85 |
| 粘液块公路 x8 | 粘液球 x4 + 石头 x4 + 白色染料 x1（无序）——终极汽车式白线标线（两边实线+中央虚线），同样提速 |

> 特殊的粘液块会被活塞推动（1.20.1 用 `sticky_blocks` 标签，26.4.1 用 Mixin 覆写活塞黏性判定），并能粘住相邻方块。可选：终极汽车 1.20.1 只有 Forge/NeoForge 版，与 Fabric 不兼容。

**v0.0.2-alpha（26.4.1）**：新增对 Minecraft 26.4.1 的支持。26.x 起 Minecraft 不再混淆（Fabric 取消 yarn/intermediary），模组直接按 Mojang 名编译，因此这是一次按新 API 的重写：渲染管线（`EntityRenderer<T,S>` + `SubmitNodeCollector`）、同步数据（`SynchedEntityData.Builder`）、NBT（`ValueInput/ValueOutput`）、数据组件（`CustomData`、`WrittenBookContent`）、配方（`CustomRecipe` + `CraftingInput`，数据目录 `recipe/`，物品模型改 `items/*.json`）全部换成新版写法；原先 6 个 Mixin 里 5 个改用 Fabric API 官方事件或注册表入口，只保留活塞黏性 Mixin。玩法、配方、手感与原版一致。

**v0.0.2-alpha**：版本号统一——Fabric 主线由 1.6.3、Forge 移植版由 0.0.1-A 一起改为 `0.0.2-alpha`（语义化预发布写法，等价于原 `0.0.2-A`）；功能无改动（含 v1.6.3 的坐姿修复）。

**v1.6.3 修复**：乘客高度偏移 +1.0→+0.3，人坐进车内而不是站在车顶（1.12.2 Forge 版同步修复）。

**v1.6.2 修复**：车放大到终极汽车尺寸（模型 x1.4、碰撞箱 2.0x1.4）；修复车只会平移不转向；补上马路/石油方块的物品注册（之前创造栏和配方里拿不到）。

**v1.6.1 修复**：A/D 转向方向反了已纠正；车头与行驶方向现在同步（之前只转车头、轨迹不拐弯）。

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
# 产物：build/libs/slimecar-0.0.2-alpha.jar
```

## 26.4.1 Fabric 版（0.0.2-alpha）

`fabric-26.4.1/` 目录是 **Minecraft 26.4.1**（Mojang 2026 起的年份式版本号，Java 25、协议 779）的 Fabric 版，对应发行版 `slimecar-26.4.1-0.0.2-alpha.jar`。

- 依赖：**Fabric Loader >= 0.20.1 + Fabric API（必需）+ Java 25**。26.x 起官方不再提供 yarn/intermediary 映射，模组对着无混淆的 Mojang 名编译，因此这一版**必须依赖 Fabric API**（注册表、网络通道、客户端事件都走官方 API）。
- 与 1.20.1 线的差异（全部为版本适配，玩法不变）：
  - 方块/物品要在 `Properties` 上 `setId(ResourceKey.create(Registries.BLOCK, id))`，否则运行期 `Block id not set` 崩溃；`Block` 不再有 `codec()`
  - `Identifier`（`net.minecraft.resources`）、`Component`、`BuiltInRegistries`、`BlockSoundSets.SLIME_BLOCK`、`friction`
  - 实体：`readAdditionalSaveData(ValueInput)` / `addAdditionalSaveData(ValueOutput)`、`hurtServer` 必须实现、`maxUpStep()` 覆盖
  - 渲染：`EntityRenderer<T, S extends EntityRenderState>` + `submit(...)` + `submitCustomGeometry(...)`，注册走 `BuiltInClientRegistries.ENTITY_RENDERER`
  - 资源：数据目录改 `data/<ns>/recipe/`（单数）、配方 key/result 改字符串与 `id` 字段、新增 `assets/<ns>/items/<name>.json` 物品模型入口
  - 贴图沿用 1.20.1 线 `tools/gen_textures.py` 生成的 PNG（PNG 不入库）
- 构建：
```bash
cd fabric-26.4.1
export JAVA_HOME=/path/to/jdk-25
gradle build          # 需要 Gradle 9.x
# 产物：build/libs/slimecar-0.0.2-alpha.jar
```
- 已验证：`runServer` 启动成功（`slimecar 0.0.2-alpha` + `Done`），注册表/配方序列化/实体类型/活塞 Mixin 均正常加载。

## 1.12.2 Forge 移植版（0.0.2-alpha）

`forge-1.12.2/` 目录是 **Minecraft 1.12.2 Forge** 完整移植（Java 8、Forge 14.23.5.2847、ForgeGradle 2.3.10），功能与 Fabric 版一致：

- **无 Mixin**，全部改用 Forge 钩子：黏性覆写 `Block.isStickyBlock`、按键 `TickEvent.ClientTickEvent`、进服发书 `PlayerLoggedInEvent`、世界生成 `IWorldGenerator`、网络 `SimpleNetworkWrapper`、渲染 `RenderingRegistry` + `IRenderFactory`
- 配方 JSON 的 `type` 必须带域名（`minecraft:crafting_shaped` 等）；自定义“组合车身”配方通过 `assets/slimecar/recipes/_factories.json` 声明 `AssemblyRecipeFactory`——**不能**在 preInit 里用 `CraftingHelper.register`，会被 `loadRecipes` 开头的 `init()` 清空
- 1.12.2 差异适配：`.lang` 语言文件、`textures/blocks|items` 贴图目录、`part=none` blockstate、指南书 JSON 文本组件、潜行（Shift）下车、石油生成 y ∈ [1,21)
- 贴图复用 Fabric 版 `tools/gen_textures.py` 生成的 PNG，拷贝到 `textures/blocks/` 与 `textures/items/`（PNG 同样不入库）；特殊粘液块另复制原版 `textures/blocks/slime.png` 为 `special_slime_block.png`（1.12.2 原版没有 `slime_block` 这个名字）
- **物品模型必须调 `ModelLoader.registerItemVariants`**：只调 `setCustomModelResourceLocation` 的话 `#inventory` 模型不会被 bake，物品栏里会显示紫色 missing 方块
- **乘客坐姿高度修正**：`CarEntity.updatePassenger` 高度偏移由 `posY + 1.0` 改为 `posY + 0.3`——原值让角色双脚踩在车顶上方，看起来像“坐在车顶”；修正后人坐进车内、只有上半身露出车身（已在正式环境进游戏实测）
- 已通过服务端冒烟测试：模组加载、实体/方块/物品注册、11 个配方解析、石油世界生成均无错误
- 已在 Forge 14.23.5.2860 正式（reobf）环境实测：服务端 `Done`、客户端进世界、物品栏图标、特殊粘液块放置渲染均正常

```bash
cd forge-1.12.2
# 需要 JDK 8（FG2.3 工具链）
gradle build
# 产物：build/libs/slimecar-1.12.2-0.0.2-alpha.jar
```

## 依赖说明

- 1.20.1 线运行依赖：**Fabric Loader >= 0.14.21**（仅此一项，`fabric.mod.json` 里没有 `fabric-api`）
- 1.20.1 线客户端/网络/物品栏/渲染注册全部用原版机制 + Mixin 自实现：
  - 物品栏标签页：自建 `ItemGroup` 注册到 `Registries.ITEM_GROUP`（`slimecar:main`，粘液车工坊）
  - 客户端发包：`CustomPayloadC2SPacket` + `PacketByteBuf`，服务端在 `ServerPlayNetworkHandler#onCustomPayload` 里拦截
  - 载具渲染：在 `EntityRenderers.reloadEntityRenderers` 返回值里塞入 `CarEntityRenderer`
  - 按键采集：`MinecraftClient#tick` 尾部读 keybinding
  - 活塞黏性：`PistonHandler#isBlockSticky` Mixin
  - 注册表解冻：原版初始化后注册表已冻结，`RegistryHelper` 通过 `@Accessor` 临时解冻 BLOCK/ITEM/ENTITY_TYPE（并补 `intrusiveValueToEntry` 表），否则 `Block`/`Item`/`EntityType` 构造函数会抛 `can't create intrusive holders`
- 26.4.1 线运行依赖：**Fabric Loader >= 0.20.1 + Fabric API + Java 25**

已知无害提示：启动日志里的 `No data fixer registered for car` 是自定义实体常见提示，不影响运行。

## 开源协议

**GPL-3.0**（GNU General Public License v3.0），详见 [LICENSE](LICENSE)。

衍生作品必须同样以 GPL-3.0 开源并附带源码；保留版权与协议声明即可自由使用、修改、分发（含商用），但不得闭源。
