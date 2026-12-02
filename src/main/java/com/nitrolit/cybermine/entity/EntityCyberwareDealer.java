package com.nitrolit.cybermine.entity;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.World;

/** Villager-based dealer rendered with CyberMine's custom texture. */
public class EntityCyberwareDealer extends EntityVillager {
    public EntityCyberwareDealer(World world) {
        super(world);
        setCustomNameTag("Кибернетический торговец");
        setAlwaysRenderNameTag(true);
    }
}
