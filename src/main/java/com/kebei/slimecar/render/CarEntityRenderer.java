package com.kebei.slimecar.render;

import com.kebei.slimecar.entity.CarEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 3D 小车渲染：用原版方块贴图（粘液块车身 + 玻璃挡风 + 煤块轮胎）拼出一辆正常小车，
 * 不再用物品平面贴图。模型空间里车头朝 -Z，配合 (180 - yaw) 旋转与原版实体朝向一致。
 */
public class CarEntityRenderer extends EntityRenderer<CarEntity> {
    private final Sprite slime;
    private final Sprite tire;
    private final Sprite glass;
    private final Sprite white;
    private final Sprite red;

    public CarEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        var atlas = MinecraftClient.getInstance().getSpriteAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
        slime = atlas.apply(new Identifier("minecraft", "block/slime_block"));
        tire = atlas.apply(new Identifier("minecraft", "block/coal_block"));
        glass = atlas.apply(new Identifier("minecraft", "block/glass"));
        white = atlas.apply(new Identifier("minecraft", "block/white_concrete"));
        red = atlas.apply(new Identifier("minecraft", "block/red_concrete"));
        this.shadowRadius = 0.7f;
    }

    @Override
    public void render(CarEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        matrices.push();
        // 直接用实体自身 yaw 插值（防止分发器传参不含旋转），再整体放大 1.4 倍到终极汽车尺寸
        float bodyYaw = MathHelper.lerp(tickDelta, entity.prevYaw, entity.getYaw());
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));
        matrices.scale(1.4f, 1.4f, 1.4f);

        // 先画不透明件（轮胎、车灯）
        VertexConsumer solid = vertexConsumers.getBuffer(
                RenderLayer.getEntitySolid(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));
        // 轮胎：煤块贴图，4 个
        box(matrices, solid, tire, light, -0.56f, 0.0f, -0.65f, -0.38f, 0.34f, -0.4f);
        box(matrices, solid, tire, light, 0.38f, 0.0f, -0.65f, 0.56f, 0.34f, -0.4f);
        box(matrices, solid, tire, light, -0.56f, 0.0f, 0.4f, -0.38f, 0.34f, 0.65f);
        box(matrices, solid, tire, light, 0.38f, 0.0f, 0.4f, 0.56f, 0.34f, 0.65f);
        // 前大灯 / 后尾灯
        box(matrices, solid, white, light, -0.34f, 0.3f, -0.75f, -0.16f, 0.46f, -0.7f);
        box(matrices, solid, white, light, 0.16f, 0.3f, -0.75f, 0.34f, 0.46f, -0.7f);
        box(matrices, solid, red, light, -0.34f, 0.3f, 0.7f, -0.16f, 0.46f, 0.75f);
        box(matrices, solid, red, light, 0.16f, 0.3f, 0.7f, 0.34f, 0.46f, 0.75f);

        // 半透明件（粘液车身、玻璃挡风、车尾）
        VertexConsumer translucent = vertexConsumers.getBuffer(
                RenderLayer.getEntityTranslucent(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));
        // 主车身
        box(matrices, translucent, slime, light, -0.45f, 0.18f, -0.7f, 0.45f, 0.62f, 0.7f);
        // 前挡风玻璃
        box(matrices, translucent, glass, light, -0.4f, 0.62f, -0.48f, 0.4f, 0.98f, -0.4f);
        // 车尾（座椅靠背/后备箱）
        box(matrices, translucent, slime, light, -0.4f, 0.62f, 0.4f, 0.4f, 0.88f, 0.5f);

        matrices.pop();
    }

    /** 以 (x1,y1,z1)-(x2,y2,z2) 画一个贴方块贴图的长方体。 */
    private static void box(MatrixStack matrices, VertexConsumer buf, Sprite sprite, int light,
                            float x1, float y1, float z1, float x2, float y2, float z2) {
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f pos = entry.getPositionMatrix();
        Matrix3f norm = entry.getNormalMatrix();
        float u1 = sprite.getMinU(), u2 = sprite.getMaxU();
        float v1 = sprite.getMinV(), v2 = sprite.getMaxV();

        // 下 -Y
        face(buf, pos, norm, light, u1, v1, u2, v2, 0, -1, 0,
                x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        // 上 +Y
        face(buf, pos, norm, light, u1, v1, u2, v2, 0, 1, 0,
                x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        // 前 -Z
        face(buf, pos, norm, light, u1, v1, u2, v2, 0, 0, -1,
                x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        // 后 +Z
        face(buf, pos, norm, light, u1, v1, u2, v2, 0, 0, 1,
                x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        // 左 -X
        face(buf, pos, norm, light, u1, v1, u2, v2, -1, 0, 0,
                x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        // 右 +X
        face(buf, pos, norm, light, u1, v1, u2, v2, 1, 0, 0,
                x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
    }

    private static void face(VertexConsumer buf, Matrix4f pos, Matrix3f norm, int light,
                             float u1, float v1, float u2, float v2,
                             float nx, float ny, float nz,
                             float ax, float ay, float az,
                             float bx, float by, float bz,
                             float cx, float cy, float cz,
                             float dx, float dy, float dz) {
        vert(buf, pos, norm, light, u1, v1, nx, ny, nz, ax, ay, az);
        vert(buf, pos, norm, light, u1, v2, nx, ny, nz, bx, by, bz);
        vert(buf, pos, norm, light, u2, v2, nx, ny, nz, cx, cy, cz);
        vert(buf, pos, norm, light, u2, v1, nx, ny, nz, dx, dy, dz);
    }

    private static void vert(VertexConsumer buf, Matrix4f pos, Matrix3f norm, int light,
                             float u, float v, float nx, float ny, float nz,
                             float x, float y, float z) {
        buf.vertex(pos, x, y, z)
                .color(1.0f, 1.0f, 1.0f, 1.0f)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(norm, nx, ny, nz)
                .next();
    }

    @Override
    public Identifier getTexture(CarEntity entity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}
