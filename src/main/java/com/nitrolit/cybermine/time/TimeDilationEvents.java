package com.nitrolit.cybermine.time;

import com.nitrolit.cybermine.item.ModItems;
import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class TimeDilationEvents {
    private static final String PERSISTED = "PlayerPersisted";
    private static final String EQUIPMENT = "CyberMineEquipment";
    private static final String UPGRADE_KILLS = "CyberMinePhysicalUpgradeKills";
    private static final String PHYSICAL_LEVEL = "CyberMinePhysicalUpgradeLevel";
    private static final String SPRINT_TICKS = "CyberMineSprintTicks";

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote
                || event.world.provider.getDimension() != 0) return;
        if (TimeDilationState.tickServer()) {
            CyberwareNetwork.broadcastTimeDilation();
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote
                || !(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        if (CyberwareNetwork.tickScriptRegeneration(player)) {
            NBTTagCompound persisted = getPersisted(player);
            NBTTagCompound equipment = persisted.getCompoundTag(EQUIPMENT);
            String[] installed = new String[CyberwareNetwork.SLOT_KEYS.length];
            for (int i = 0; i < installed.length; i++) {
                installed[i] = equipment.getString(CyberwareNetwork.SLOT_KEYS[i]);
            }
            CyberwareNetwork.CHANNEL.sendTo(
                    new CyberwareNetwork.SyncMessage(installed, CyberwareNetwork.getScripts(player)), player);
        }
        tickSprintEnhancement(player);
    }

    /** Each ten hostile kills with a speedware implant grant its one permanent upgrade. */
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving().getAttackingEntity() instanceof EntityPlayerMP)
                || !(event.getEntityLiving() instanceof IMob)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving().getAttackingEntity();
        NBTTagCompound persisted = getPersisted(player);
        String operatingSystem = persisted.getCompoundTag(EQUIPMENT)
                .getString(CyberwareNetwork.SLOT_KEYS[1]);
        if (!isSprintImplant(operatingSystem)) return;

        int kills = persisted.getInteger(UPGRADE_KILLS) + 1;
        int level = Math.min(1, persisted.getInteger(PHYSICAL_LEVEL));
        if (level == 0 && kills >= 10) {
            level = 1;
            kills = 0;
            player.sendMessage(new net.minecraft.util.text.TextComponentString(
                    "Физическая система улучшена: ускорение сандевистана усилено."));
        }
        persisted.setInteger(UPGRADE_KILLS, kills);
        persisted.setInteger(PHYSICAL_LEVEL, level);
    }

    private void tickSprintEnhancement(EntityPlayerMP player) {
        NBTTagCompound persisted = getPersisted(player);
        if (!player.isSprinting()) {
            persisted.setInteger(SPRINT_TICKS, 0);
            return;
        }

        String operatingSystem = persisted.getCompoundTag(EQUIPMENT)
                .getString(CyberwareNetwork.SLOT_KEYS[1]);
        SprintProfile profile = profileFor(operatingSystem);
        if (profile == null) {
            persisted.setInteger(SPRINT_TICKS, 0);
            return;
        }

        int ticks = persisted.getInteger(SPRINT_TICKS) + 1;
        if (ticks >= profile.intervalTicks) {
            ticks = 0;
            int upgradeLevel = Math.min(1, persisted.getInteger(PHYSICAL_LEVEL));
            int amplifier = Math.min(4, profile.baseAmplifier + upgradeLevel * profile.upgradeAmplifier);
            // Refresh frequently while sprinting; the short effect expires naturally after stopping.
            player.addPotionEffect(new PotionEffect(MobEffects.SPEED, profile.intervalTicks + 4,
                    amplifier, false, true));
        }
        persisted.setInteger(SPRINT_TICKS, ticks);
    }

    private static NBTTagCompound getPersisted(EntityPlayerMP player) {
        NBTTagCompound root = player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag(PERSISTED);
        root.setTag(PERSISTED, persisted);
        return persisted;
    }

    private static boolean isSprintImplant(String id) {
        return id.equals(idOf(ModItems.SANDEVISTAN_APOGEE))
                || id.equals(idOf(ModItems.ZETATECH_SANDEVISTAN))
                || id.equals(idOf(ModItems.MILITECH_SONG));
    }

    private static SprintProfile profileFor(String id) {
        if (id.equals(idOf(ModItems.SANDEVISTAN_APOGEE))) return new SprintProfile(2, 2, 1);
        if (id.equals(idOf(ModItems.ZETATECH_SANDEVISTAN))) return new SprintProfile(6, 1, 1);
        if (id.equals(idOf(ModItems.MILITECH_SONG))) return new SprintProfile(8, 2, 2);
        return null;
    }

    private static String idOf(net.minecraft.item.Item item) {
        return item.getRegistryName() == null ? "" : item.getRegistryName().toString();
    }

    private static final class SprintProfile {
        private final int intervalTicks;
        private final int baseAmplifier;
        private final int upgradeAmplifier;

        private SprintProfile(int intervalTicks, int baseAmplifier, int upgradeAmplifier) {
            this.intervalTicks = intervalTicks;
            this.baseAmplifier = baseAmplifier;
            this.upgradeAmplifier = upgradeAmplifier;
        }
    }
}
