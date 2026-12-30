# 1.20.1 Forge 版（0.0.2-alpha）

Minecraft **1.20.1** + **Forge 47.2.0+**，Java 17。玩法、配方与 Fabric 1.20.1 线完全一致。

## 与 Fabric 线的差异（都是版本适配，玩法不变）

- 注册全部改用 `DeferredRegister`（方块/物品/实体类型/配方序列化器/创造标签）
- 活塞黏性：覆写 Forge 的 `Block.isStickyBlock()` 与 `canStickTo()`，不需要 Mixin
- 进服送两本指南书：`PlayerEvent.PlayerLoggedInEvent` + 命令标签 `slimecar.guide_given` 去重
- 客户端按键上报：`SimpleChannel`（`slimecar:main`，PLAY_TO_SERVER）；渲染器在 `EntityRenderersEvent.RegisterRenderers` 注册；每 tick 在 `TickEvent.ClientTickEvent` 采样
- 石油：标准矿物生成（`worldgen/configured_feature` + `placed_feature` + `forge:add_features` 生物群系修改器，1/12 区块，y -20~20），不再用区块事件 Mixin
- 车体渲染 1.20.1 管线：`EntityRenderer#render(PoseStack, MultiBufferSource, packedLight)` + `VertexConsumer.vertex(...).endVertex()`

## 资源说明

- `assets/slimecar/**`（blockstates / models / lang / textures）与 1.20.1 线条目相同，可直接复制本仓库根目录 `src/main/resources/assets/slimecar`。
- 配方与石油生成已在本目录 `src/main/resources/data/slimecar` 内。

## 构建

```bash
cd forge-1.20.1
export JAVA_HOME=/path/to/jdk-17
gradle build          # 需要 Gradle 8.x + ForgeGradle 6
# 产物：build/libs/slimecar-1.20.1-0.0.2-alpha.jar
```

已在 Forge 47.2.0 开发服务端实测启动（`Done`），无注册/数据包错误。
