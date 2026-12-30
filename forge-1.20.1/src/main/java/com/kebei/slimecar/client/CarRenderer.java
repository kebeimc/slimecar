package com.kebei.slimecar.client;

import com.kebei.slimecar.entity.CarEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** 3D 小车：用原版方块贴图拼出车身、玻璃、轮胎、车灯。 */
public class CarRenderer extends EntityRenderer<CarEntity> {
    private static final ResourceLocation SLIME = new ResourceLocation("minecraft", "textures/block/slime_block.png");
    private static final ResourceLocation TIRE_TEX = new ResourceLocation("minecraft", "textures/block/coal_block.png");
    private static final ResourceLocation GLASS = new ResourceLocation("minecraft", "textures/block/glass.png");
    private static final ResourceLocation WHITE = new ResourceLocation("minecraft", "textures/block/white_concrete.png");
    private static final ResourceLocation RED = new ResourceLocation("minecraft", "textures/block/red_concrete.png");

    public CarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.7f;
    }

    @Override
    public ResourceLocation getTextureLocation(CarEntity entity) {
        return SLIME;
    }

    @Override
    public void render(CarEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - yaw));
        poseStack.scale(1.4f, 1.4f, 1.4f);
        Matrix4f matrix = poseStack.last().pose();

        VertexConsumer tire = buffers.getBuffer(RenderType.entitySolid(TIRE_TEX));
        box(tire, matrix, packedLight, -0.56f, 0.0f, -0.65f, -0.38f, 0.34f, -0.4f);
        box(tire, matrix, packedLight, 0.38f, 0.0f, -0.65f, 0.56f, 0.34f, -0.4f);
        box(tire, matrix, packedLight, -0.56f, 0.0f, 0.4f, -0.38f, 0.34f, 0.65f);
        box(tire, matrix, packedLight, 0.38f, 0.0f, 0.4f, 0.56f, 0.34f, 0.65f);

        VertexConsumer white = buffers.getBuffer(RenderType.entitySolid(WHITE));
        box(white, matrix, packedLight, -0.34f, 0.3f, -0.75f, -0.16f, 0.46f, -0.7f);
        box(white, matrix, packedLight, 0.16f, 0.3f, -0.75f, 0.34f, 0.46f, -0.7f);

        VertexConsumer red = buffers.getBuffer(RenderType.entitySolid(RED));
        box(red, matrix, packedLight, -0.34f, 0.3f, 0.7f, -0.16f, 0.46f, 0.75f);
        box(red, matrix, packedLight, 0.16f, 0.3f, 0.7f, 0.34f, 0.46f, 0.75f);

        VertexConsumer body = buffers.getBuffer(RenderType.entityTranslucent(SLIME));
        box(body, matrix, packedLight, -0.45f, 0.18f, -0.7f, 0.45f, 0.62f, 0.7f);
        box(body, matrix, packedLight, -0.4f, 0.62f, 0.4f, 0.4f, 0.88f, 0.5f);

        VertexConsumer glass = buffers.getBuffer(RenderType.entityTranslucent(GLASS));
        box(glass, matrix, packedLight, -0.4f, 0.62f, -0.48f, 0.4f, 0.98f, -0.4f);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffers, packedLight);
    }

    private static void box(VertexConsumer buf, Matrix4f m, int light,
                            float x1, float y1, float z1, float x2, float y2, float z2) {
        quad(buf, m, light, 0, -1, 0, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        quad(buf, m, light, 0, 1, 0, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        quad(buf, m, light, 0, 0, -1, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        quad(buf, m, light, 0, 0, 1, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        quad(buf, m, light, -1, 0, 0, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        quad(buf, m, light, 1, 0, 0, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
    }

    private static void quad(VertexConsumer buf, Matrix4f m, int light, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        vertex(buf, m, light, 0f, 1f, nx, ny, nz, ax, ay, az);
        vertex(buf, m, light, 0f, 0f, nx, ny, nz, bx, by, bz);
        vertex(buf, m, light, 1f, 0f, nx, ny, nz, cx, cy, cz);
        vertex(buf, m, light, 1f, 1f, nx, ny, nz, dx, dy, dz);
    }

    private static void vertex(VertexConsumer buf, Matrix4f m, int light, float u, float v,
                               float nx, float ny, float nz, float x, float y, float z) {
        buf.vertex(m, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(nx, ny, nz)
                .endVertex();
    }
}
