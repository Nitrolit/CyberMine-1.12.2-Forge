package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.CyberMine;
import com.nitrolit.cybermine.entity.EntityCyberwareDealer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

/** Renders the NPC as a human-shaped character using the supplied player-style skin. */
public class RenderCyberwareDealer extends RenderBiped<EntityCyberwareDealer> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(CyberMine.MODID, "textures/entity/riper_doc.png");

    public RenderCyberwareDealer(RenderManager renderManager) {
        super(renderManager, new ModelBiped(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCyberwareDealer entity) {
        return TEXTURE;
    }
}
