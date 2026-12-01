package com.nitrolit.cybermine.network;

import com.nitrolit.cybermine.item.CyberMineItem;
import com.nitrolit.cybermine.item.ModItems;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;

public final class CyberwareNetwork {
    public static final String[] SLOT_KEYS = {"nervous_system", "operating_system", "arms", "face"};
    public static final String[] SLOT_LABELS = {"Нервная система", "Операционная система", "Руки", "Лицо"};
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("cybermine");

    private CyberwareNetwork() { }

    public static void init() {
        CHANNEL.registerMessage(ActionHandler.class, ActionMessage.class, 0, Side.SERVER);
        CHANNEL.registerMessage(SyncHandler.class, SyncMessage.class, 1, Side.CLIENT);
    }

    public static void requestSync() {
        CHANNEL.sendToServer(new ActionMessage((byte) 0, -1, ""));
    }

    public static void equip(int slot, Item item) {
        CHANNEL.sendToServer(new ActionMessage((byte) 1, slot, item.getRegistryName().toString()));
    }

    public static void remove(int slot) {
        CHANNEL.sendToServer(new ActionMessage((byte) 2, slot, ""));
    }

    private static NBTTagCompound getEquipment(EntityPlayerMP player) {
        NBTTagCompound root = player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag("PlayerPersisted");
        NBTTagCompound equipment = persisted.getCompoundTag("CyberMineEquipment");
        return equipment;
    }

    private static void sendSync(EntityPlayerMP player) {
        NBTTagCompound equipment = getEquipment(player);
        String[] installed = new String[SLOT_KEYS.length];
        for (int i = 0; i < installed.length; i++) installed[i] = equipment.getString(SLOT_KEYS[i]);
        CHANNEL.sendTo(new SyncMessage(installed), player);
    }

    public static class ActionMessage implements IMessage {
        private byte action;
        private int slot;
        private String itemId;
        public ActionMessage() { }
        public ActionMessage(byte action, int slot, String itemId) { this.action = action; this.slot = slot; this.itemId = itemId; }
        @Override public void toBytes(ByteBuf buf) { buf.writeByte(action); buf.writeInt(slot); ByteBufUtils.writeUTF8String(buf, itemId); }
        @Override public void fromBytes(ByteBuf buf) { action = buf.readByte(); slot = buf.readInt(); itemId = ByteBufUtils.readUTF8String(buf); }
    }

    public static class ActionHandler implements IMessageHandler<ActionMessage, IMessage> {
        @Override public IMessage onMessage(final ActionMessage message, final MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> handle(player, message));
            return null;
        }

        private void handle(EntityPlayerMP player, ActionMessage message) {
            if (message.action == 0) { sendSync(player); return; }
            if (message.slot < 0 || message.slot >= SLOT_KEYS.length) return;
            NBTTagCompound equipment = getEquipment(player);
            NBTTagCompound persisted = player.getEntityData().getCompoundTag("PlayerPersisted");

            if (message.action == 1) {
                Item item = Item.REGISTRY.getObject(new ResourceLocation(message.itemId));
                if (!(item instanceof CyberMineItem) || ModItems.getSlot(item) != message.slot) return;
                if (!equipment.getString(SLOT_KEYS[message.slot]).isEmpty()) {
                    player.sendMessage(new TextComponentString("Этот слот уже занят. Сначала снимите установленный имплант."));
                    return;
                }
                for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                    ItemStack stack = player.inventory.getStackInSlot(i);
                    if (!stack.isEmpty() && stack.getItem() == item) {
                        stack.shrink(1);
                        equipment.setString(SLOT_KEYS[message.slot], item.getRegistryName().toString());
                        persisted.setTag("CyberMineEquipment", equipment);
                        player.getEntityData().setTag("PlayerPersisted", persisted);
                        player.inventory.markDirty();
                        sendSync(player);
                        return;
                    }
                }
            } else if (message.action == 2) {
                String itemId = equipment.getString(SLOT_KEYS[message.slot]);
                if (itemId.isEmpty()) return;
                Item item = Item.REGISTRY.getObject(new ResourceLocation(itemId));
                if (item != null) {
                    ItemStack stack = new ItemStack(item);
                    if (!player.inventory.addItemStackToInventory(stack)) player.dropItem(stack, false);
                }
                equipment.removeTag(SLOT_KEYS[message.slot]);
                persisted.setTag("CyberMineEquipment", equipment);
                player.getEntityData().setTag("PlayerPersisted", persisted);
                player.inventory.markDirty();
                sendSync(player);
            }
        }
    }

    public static class SyncMessage implements IMessage {
        private String[] installed = new String[SLOT_KEYS.length];
        public SyncMessage() { }
        public SyncMessage(String[] values) { installed = values; }
        @Override public void toBytes(ByteBuf buf) { for (String value : installed) ByteBufUtils.writeUTF8String(buf, value == null ? "" : value); }
        @Override public void fromBytes(ByteBuf buf) { for (int i = 0; i < installed.length; i++) installed[i] = ByteBufUtils.readUTF8String(buf); }
    }

    public static class SyncHandler implements IMessageHandler<SyncMessage, IMessage> {
        @Override public IMessage onMessage(final SyncMessage message, MessageContext context) {
            net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(() ->
                    com.nitrolit.cybermine.client.CyberwareClientState.setInstalled(message.installed));
            return null;
        }
    }
}
