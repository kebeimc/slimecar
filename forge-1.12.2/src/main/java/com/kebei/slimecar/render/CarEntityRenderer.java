package com.kebei.slimecar.render;

import com.kebei.slimecar.entity.CarEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/**
 * 3D 小车渲染：用原版方块贴图（粘液块车身 + 玻璃挡风 + 煤块轮胎）拼出一辆正常小车。
 * 模型空间里车头朝 -Z，配合 (180 - yaw) 旋转与原版实体朝向一致。
 */
@SideOnly(Side.CLIENT)
public class CarEntityRenderer extends Render<CarEntity> {

    public CarEntityRenderer(RenderManager renderManager) {
        super(renderManager);
        this.shadowSize = 0.7f;
    }

    @Override
    public void doRender(CarEntity entity, double x, double y, double z, float entityYaw, float partialTicks) {
        TextureMap map = Minecraft.getMinecraft().getTextureMapBlocks();
        TextureAtlasSprite slime = sprite(map, "minecraft:blocks/slime_block", "blocks/slime_block");
        TextureAtlasSprite tire = sprite(map, "minecraft:blocks/coal_block", "blocks/coal_block");
        TextureAtlasSprite glass = sprite(map, "minecraft:blocks/glass", "blocks/glass");
        TextureAtlasSprite white = sprite(map, "minecraft:blocks/white_concrete", "blocks/white_concrete");
        TextureAtlasSprite red = sprite(map, "minecraft:blocks/red_concrete", "blocks/red_concrete");

        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        GlStateManager.translate((float) x, (float) y, (float) z);

        // 用实体自身 yaw 插值，再整体放大 1.4 倍
        float delta = entity.rotationYaw - entity.prevRotationYaw;
        while (delta > 180f) {
            delta -= 360f;
        }
        while (delta < -180f) {
            delta += 360f;
        }
        float bodyYaw = entity.prevRotationYaw + delta * partialTicks;
        GlStateManager.rotate(180.0f - bodyYaw, 0f, 1f, 0f);
        GlStateManager.scale(1.4f, 1.4f, 1.4f);
        this.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);

        // 不透明件（轮胎、车灯）
        box(tire, -0.56f, 0.0f, -0.65f, -0.38f, 0.34f, -0.4f);
        box(tire, 0.38f, 0.0f, -0.65f, 0.56f, 0.34f, -0.4f);
        box(tire, -0.56f, 0.0f, 0.4f, -0.38f, 0.34f, 0.65f);
        box(tire, 0.38f, 0.0f, 0.4f, 0.56f, 0.34f, 0.65f);
        box(white, -0.34f, 0.3f, -0.75f, -0.16f, 0.46f, -0.7f);
        box(white, 0.16f, 0.3f, -0.75f, 0.34f, 0.46f, -0.7f);
        box(red, -0.34f, 0.3f, 0.7f, -0.16f, 0.46f, 0.75f);
        box(red, 0.16f, 0.3f, 0.7f, 0.34f, 0.46f, 0.75f);

        // 半透明件（粘液车身、玻璃挡风、车尾）
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        box(slime, -0.45f, 0.18f, -0.7f, 0.45f, 0.62f, 0.7f);   // 主车身
        box(glass, -0.4f, 0.62f, -0.48f, 0.4f, 0.98f, -0.4f);    // 前挡风玻璃
        box(slime, -0.4f, 0.62f, 0.4f, 0.4f, 0.88f, 0.5f);       // 车尾
        GlStateManager.disableBlend();

        GlStateManager.enableCull();
        GlStateManager.popMatrix();
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    /** 以 (x1,y1,z1)-(x2,y2,z2) 画一个贴方块贴图的长方体。 */
    private static void box(TextureAtlasSprite sprite,
                            float x1, float y1, float z1, float x2, float y2, float z2) {
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        float u1 = sprite.getMinU(), u2 = sprite.getMaxU();
        float v1 = sprite.getMinV(), v2 = sprite.getMaxV();

        // 下 -Y
        face(buf, u1, v1, u2, v2, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        // 上 +Y
        face(buf, u1, v1, u2, v2, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        // 前 -Z
        face(buf, u1, v1, u2, v2, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        // 后 +Z
        face(buf, u1, v1, u2, v2, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        // 左 -X
        face(buf, u1, v1, u2, v2, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        // 右 +X
        face(buf, u1, v1, u2, v2, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1);

        Tessellator.getInstance().draw();
    }

    private static void face(BufferBuilder buf, float u1, float v1, float u2, float v2,
                             float ax, float ay, float az,
                             float bx, float by, float bz,
                             float cx, float cy, float cz,
                             float dx, float dy, float dz) {
        buf.pos(ax, ay, az).tex(u1, v1).endVertex();
        buf.pos(bx, by, bz).tex(u1, v2).endVertex();
        buf.pos(cx, cy, cz).tex(u2, v2).endVertex();
        buf.pos(dx, dy, dz).tex(u2, v1).endVertex();
    }

    private static TextureAtlasSprite sprite(TextureMap map, String... keys) {
        for (String key : keys) {
            TextureAtlasSprite s = map.getAtlasSprite(key);
            if (s != null && !"missingno".equals(s.getIconName())) {
                return s;
            }
        }
        return map.getAtlasSprite(keys[0]);
    }

    @Override
    protected ResourceLocation getEntityTexture(CarEntity entity) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }
}
