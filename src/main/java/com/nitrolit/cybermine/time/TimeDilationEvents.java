package com.nitrolit.cybermine.time;

import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class TimeDilationEvents {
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
            NBTTagCompound persisted = player.getEntityData().getCompoundTag("PlayerPersisted");
            NBTTagCompound equipment = persisted.getCompoundTag("CyberMineEquipment");
            String[] installed = new String[CyberwareNetwork.SLOT_KEYS.length];
            for (int i = 0; i < installed.length; i++) {
                installed[i] = equipment.getString(CyberwareNetwork.SLOT_KEYS[i]);
            }
            CyberwareNetwork.CHANNEL.sendTo(
                    new CyberwareNetwork.SyncMessage(installed, CyberwareNetwork.getScripts(player)), player);
        }
    }
}
