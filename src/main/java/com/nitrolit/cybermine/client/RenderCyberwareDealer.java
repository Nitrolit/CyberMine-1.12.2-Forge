package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.CyberMine;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;

/** Uses the supplied ripperdoc texture while reusing the vanilla villager model. */
public class RenderCyberwareDealer extends RenderVillager {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(CyberMine.MODID, "textures/entity/riper_doc.png");

    public RenderCyberwareDealer(RenderManager renderManager) {
        super(renderManager);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityVillager entity) {
        return TEXTURE;
    }
}
