package com.nitrolit.cybermine.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Client-only stage-one hallucination. It never adds an entity to the world.
 * Only the local client receives the activation packet, so other players see
 * the real mob and the server's entity state is never modified.
 */
public final class HallucinationClient {
    private static HallucinationClient INSTANCE;
    private final Random RANDOM = new Random();
    private final Map<UUID, Integer> targets = new HashMap<UUID, Integer>();
    private int delayTicks;
    private int remainingTicks;
    private int pendingStage = 1;
    private boolean renderingIllusion;

    public HallucinationClient() { INSTANCE = this; }

    public static void startStageOneForLocalPlayer() {
        if (INSTANCE != null) INSTANCE.beginStageOne();
    }

    public static void startStageTwoForLocalPlayer() {
        if (INSTANCE != null) INSTANCE.beginStageTwo();
    }

    public void beginStageOne() { beginHallucination(1); }

    public void beginStageTwo() { beginHallucination(2); }

    private void beginHallucination(int stage) {
        targets.clear();
        delayTicks = 20 + RANDOM.nextInt(41);
        remainingTicks = 0;
        pendingStage = stage;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) {
            clear();
            return;
        }

        if (delayTicks > 0) {
            delayTicks--;
            if (delayTicks == 0) chooseTarget(mc.world, mc.player);
            return;
        }

        if (remainingTicks > 0) {
            remainingTicks--;
            if (remainingTicks == 0) clear();
        }
    }

    private void chooseTarget(World world, Entity player) {
        List<EntityLivingBase> candidates = new ArrayList<EntityLivingBase>();
        for (Entity entity : world.loadedEntityList) {
            if (!(entity instanceof EntityPig || entity instanceof EntityCow || entity instanceof EntityVillager)) continue;
            if (player.getDistanceSq(entity) <= 12.0D * 12.0D) candidates.add((EntityLivingBase) entity);
        }
        if (candidates.isEmpty()) {
            clear();
            return;
        }
        int limit = pendingStage >= 2 ? 3 : 1;
        while (!candidates.isEmpty() && targets.size() < limit) {
            int nearestIndex = 0;
            double nearestDistance = Double.MAX_VALUE;
            for (int i = 0; i < candidates.size(); i++) {
                double distance = player.getDistanceSq(candidates.get(i));
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearestIndex = i;
                }
            }
            EntityLivingBase selected = candidates.remove(nearestIndex);
            targets.put(selected.getUniqueID(), RANDOM.nextInt(3));
        }
        remainingTicks = 100 + RANDOM.nextInt(101);
    }

    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre<EntityLivingBase> event) {
        if (renderingIllusion || targets.isEmpty() || remainingTicks <= 0) return;
        EntityLivingBase real = event.getEntity();
        Integer replacement = targets.get(real.getUniqueID());
        if (replacement == null) return;

        EntityLivingBase illusion = createReplacement(real, replacement.intValue());
        if (illusion == null) return;

        event.setCanceled(true);
        renderingIllusion = true;
        try {
            illusion.setPositionAndRotation(real.posX, real.posY, real.posZ,
                    real.rotationYaw, real.rotationPitch);
            illusion.prevPosX = real.prevPosX;
            illusion.prevPosY = real.prevPosY;
            illusion.prevPosZ = real.prevPosZ;
            illusion.lastTickPosX = real.lastTickPosX;
            illusion.lastTickPosY = real.lastTickPosY;
            illusion.lastTickPosZ = real.lastTickPosZ;
            illusion.rotationYawHead = real.rotationYawHead;
            illusion.renderYawOffset = real.renderYawOffset;
            Minecraft.getMinecraft().getRenderManager().renderEntityStatic(
                    illusion, event.getPartialRenderTick(), false);
        } finally {
            renderingIllusion = false;
        }
    }

    private EntityLivingBase createReplacement(EntityLivingBase real, int replacement) {
        World world = real.world;
        switch (replacement) {
            case 0: return new EntitySpider(world);
            case 1: return new EntityZombie(world);
            default: return new EntityCreeper(world);
        }
    }

    private void clear() {
        targets.clear();
        delayTicks = 0;
        remainingTicks = 0;
    }
}
