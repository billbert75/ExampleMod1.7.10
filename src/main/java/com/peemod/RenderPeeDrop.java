package com.peemod;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Draws a small flat-shaded yellow cube, no texture needed. */
public class RenderPeeDrop extends Render {
    private static final double S = 0.06D; // half size of the cube

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glTranslated(x, y + entity.height / 2.0F, z);

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);

        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();

        // top (brightest)
        t.setColorOpaque_F(1.00F, 0.95F, 0.25F);
        t.addVertex(-S, S, -S);
        t.addVertex(-S, S, S);
        t.addVertex(S, S, S);
        t.addVertex(S, S, -S);

        // sides
        t.setColorOpaque_F(0.90F, 0.80F, 0.15F);
        t.addVertex(-S, -S, -S);
        t.addVertex(-S, S, -S);
        t.addVertex(S, S, -S);
        t.addVertex(S, -S, -S);

        t.addVertex(-S, -S, S);
        t.addVertex(S, -S, S);
        t.addVertex(S, S, S);
        t.addVertex(-S, S, S);

        t.setColorOpaque_F(0.80F, 0.70F, 0.10F);
        t.addVertex(-S, -S, -S);
        t.addVertex(-S, -S, S);
        t.addVertex(-S, S, S);
        t.addVertex(-S, S, -S);

        t.addVertex(S, -S, -S);
        t.addVertex(S, S, -S);
        t.addVertex(S, S, S);
        t.addVertex(S, -S, S);

        // bottom (darkest)
        t.setColorOpaque_F(0.65F, 0.55F, 0.05F);
        t.addVertex(-S, -S, -S);
        t.addVertex(S, -S, -S);
        t.addVertex(S, -S, S);
        t.addVertex(-S, -S, S);

        t.draw();

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationBlocksTexture;
    }
}
