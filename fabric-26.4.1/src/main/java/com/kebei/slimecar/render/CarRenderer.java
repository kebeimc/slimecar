package com.kebei.slimecar.render;

import com.kebei.slimecar.entity.CarEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

/**
 * 3D 小车渲染：用原版方块贴图（粘液块车身 + 玻璃挡风 + 煤块轮胎）拼出一辆正常小车。
 * 模型空间里车头朝 -Z，配合 (180 - yaw) 旋转与原版实体朝向一致。
 */
public class CarRenderer extends EntityRenderer<CarEntity, CarRenderState> {
    private static final Identifier SLIME = Identifier.withDefaultNamespace("textures/block/slime_block.png");
    private static final Identifier TIRE = Identifier.withDefaultNamespace("textures/block/coal_block.png");
    private static final Identifier GLASS = Identifier.withDefaultNamespace("textures/block/glass.png");
    private static final Identifier WHITE = Identifier.withDefaultNamespace("textures/block/white_concrete.png");
    private static final Identifier RED = Identifier.withDefaultNamespace("textures/block/red_concrete.png");

    private static final RenderType SOLID = RenderTypes.entitySolid(SLIME);
    private static final RenderType SOLID_TIRE = RenderTypes.entitySolid(TIRE);
    private static final RenderType SOLID_WHITE = RenderTypes.entitySolid(WHITE);
    private static final RenderType SOLID_RED = RenderTypes.entitySolid(RED);
    private static final RenderType TRANSLUCENT = RenderTypes.entityTranslucent(SLIME);
    private static final RenderType TRANSLUCENT_GLASS = RenderTypes.entityTranslucent(GLASS);

    public CarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.7f;
    }

    @Override
    public CarRenderState createRenderState() {
        return new CarRenderState();
    }

    @Override
    public void extractRenderState(CarEntity entity, CarRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.bodyYaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
    }

    @Override
    public void submit(CarRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(180.0f - state.bodyYaw));
        poseStack.scale(1.4f, 1.4f, 1.4f);

        int light = state.lightCoords;

        // 先画不透明件（轮胎、车灯）
        collector.submitCustomGeometry(poseStack, SOLID_TIRE, (pose, buffer) -> {
            box(buffer, pose, light, -0.56f, 0.0f, -0.65f, -0.38f, 0.34f, -0.4f);
            box(buffer, pose, light, 0.38f, 0.0f, -0.65f, 0.56f, 0.34f, -0.4f);
            box(buffer, pose, light, -0.56f, 0.0f, 0.4f, -0.38f, 0.34f, 0.65f);
            box(buffer, pose, light, 0.38f, 0.0f, 0.4f, 0.56f, 0.34f, 0.65f);
        });
        collector.submitCustomGeometry(poseStack, SOLID_WHITE, (pose, buffer) -> {
            box(buffer, pose, light, -0.34f, 0.3f, -0.75f, -0.16f, 0.46f, -0.7f);
            box(buffer, pose, light, 0.16f, 0.3f, -0.75f, 0.34f, 0.46f, -0.7f);
        });
        collector.submitCustomGeometry(poseStack, SOLID_RED, (pose, buffer) -> {
            box(buffer, pose, light, -0.34f, 0.3f, 0.7f, -0.16f, 0.46f, 0.75f);
            box(buffer, pose, light, 0.16f, 0.3f, 0.7f, 0.34f, 0.46f, 0.75f);
        });

        // 半透明件（粘液车身、玻璃挡风、车尾）
        collector.submitCustomGeometry(poseStack, TRANSLUCENT, (pose, buffer) -> {
            box(buffer, pose, light, -0.45f, 0.18f, -0.7f, 0.45f, 0.62f, 0.7f);
            box(buffer, pose, light, -0.4f, 0.62f, 0.4f, 0.4f, 0.88f, 0.5f);
        });
        collector.submitCustomGeometry(poseStack, TRANSLUCENT_GLASS, (pose, buffer) -> {
            box(buffer, pose, light, -0.4f, 0.62f, -0.48f, 0.4f, 0.98f, -0.4f);
        });

        poseStack.popPose();
    }

    private static void box(VertexConsumer buf, PoseStack.Pose pose, int light,
                            float x1, float y1, float z1, float x2, float y2, float z2) {
        // 下 -Y
        quad(buf, pose, light, 0, -1, 0, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        // 上 +Y
        quad(buf, pose, light, 0, 1, 0, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        // 前 -Z
        quad(buf, pose, light, 0, 0, -1, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        // 后 +Z
        quad(buf, pose, light, 0, 0, 1, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        // 左 -X
        quad(buf, pose, light, -1, 0, 0, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        // 右 +X
        quad(buf, pose, light, 1, 0, 0, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
    }

    private static void quad(VertexConsumer buf, PoseStack.Pose pose, int light, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        vertex(buf, pose, light, 0.0f, 1.0f, nx, ny, nz, ax, ay, az);
        vertex(buf, pose, light, 0.0f, 0.0f, nx, ny, nz, bx, by, bz);
        vertex(buf, pose, light, 1.0f, 0.0f, nx, ny, nz, cx, cy, cz);
        vertex(buf, pose, light, 1.0f, 1.0f, nx, ny, nz, dx, dy, dz);
    }

    private static void vertex(VertexConsumer buf, PoseStack.Pose pose, int light, float u, float v,
                               float nx, float ny, float nz, float x, float y, float z) {
        buf.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
