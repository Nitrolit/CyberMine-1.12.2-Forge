package com.nitrolit.cybermine.network;

import com.nitrolit.cybermine.ability.AbilityManager;
import com.nitrolit.cybermine.cyberpsychosis.CyberpsychosisManager;
import com.nitrolit.cybermine.client.CyberwareClientState;
import com.nitrolit.cybermine.client.HallucinationClient;
import com.nitrolit.cybermine.client.TimeDilationClientState;
import com.nitrolit.cybermine.item.CyberMineItem;
import com.nitrolit.cybermine.item.ModItems;
import com.nitrolit.cybermine.time.TimeDilationState;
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
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class CyberwareNetwork {
    public static final String[] SLOT_KEYS = {"nervous_system", "operating_system", "arms", "face"};
    public static final String[] SLOT_LABELS = {"Нервная система", "Операционная система", "Руки", "Лицо"};
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("cybermine");
    private static final String SCRIPTS_KEY = "CyberMineScripts";
    private static final String SCRIPT_REGEN_KEY = "CyberMineScriptRegenTicks";
    private static final String PHYSICAL_LEVEL_KEY = "CyberMinePhysicalUpgradeLevel";
    private static final String UPGRADE_KILLS_KEY = "CyberMinePhysicalUpgradeKills";

    private CyberwareNetwork() { }

    public static void init() {
        CHANNEL.registerMessage(ActionHandler.class, ActionMessage.class, 0, Side.SERVER);
        CHANNEL.registerMessage(SyncHandler.class, SyncMessage.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(TimeDilationSyncHandler.class, TimeDilationSyncMessage.class, 2, Side.CLIENT);
        CHANNEL.registerMessage(HallucinationStartHandler.class, HallucinationStartMessage.class, 3, Side.CLIENT);
    }

    public static void requestSync() { CHANNEL.sendToServer(new ActionMessage((byte) 0, -1, "")); }
    public static void equip(int slot, Item item) { CHANNEL.sendToServer(new ActionMessage((byte) 1, slot, item.getRegistryName().toString())); }
    public static void remove(int slot) { CHANNEL.sendToServer(new ActionMessage((byte) 2, slot, "")); }
    public static void toggleTimeDilation() { CHANNEL.sendToServer(new ActionMessage((byte) 3, -1, "")); }
    public static void requestDoubleJump() { CHANNEL.sendToServer(new ActionMessage((byte) 4, -1, "")); }

    private static void recordSuccessfulAbility(EntityPlayerMP player) {
        if (CyberpsychosisManager.recordAbilityUse(player)) {
            CHANNEL.sendTo(new HallucinationStartMessage(CyberpsychosisManager.getStage(player)), player);
        }
    }

    private static NBTTagCompound getEquipment(EntityPlayerMP player) {
        return getPersisted(player).getCompoundTag("CyberMineEquipment");
    }

    private static NBTTagCompound getPersisted(EntityPlayerMP player) {
        NBTTagCompound root = player.getEntityData();
        NBTTagCompound persisted = root.getCompoundTag("PlayerPersisted");
        root.setTag("PlayerPersisted", persisted);
        return persisted;
    }

    public static int getScripts(EntityPlayerMP player) {
        NBTTagCompound persisted = getPersisted(player);
        if (!persisted.hasKey(SCRIPTS_KEY)) persisted.setInteger(SCRIPTS_KEY, 7);
        return persisted.getInteger(SCRIPTS_KEY);
    }

    private static void setScripts(EntityPlayerMP player, int scripts) {
        getPersisted(player).setInteger(SCRIPTS_KEY, Math.max(0, Math.min(7, scripts)));
    }

    public static int getPhysicalUpgradeLevel(EntityPlayerMP player) {
        return Math.max(0, Math.min(1, getPersisted(player).getInteger(PHYSICAL_LEVEL_KEY)));
    }

    public static int getPhysicalUpgradeKills(EntityPlayerMP player) {
        return Math.max(0, Math.min(9, getPersisted(player).getInteger(UPGRADE_KILLS_KEY)));
    }

    public static boolean tickScriptRegeneration(EntityPlayerMP player) {
        NBTTagCompound persisted = getPersisted(player);
        int scripts = getScripts(player);
        if (scripts >= 7) {
            persisted.setInteger(SCRIPT_REGEN_KEY, 0);
            return false;
        }
        int ticks = persisted.getInteger(SCRIPT_REGEN_KEY) + 1;
        if (ticks >= 200) {
            persisted.setInteger(SCRIPT_REGEN_KEY, 0);
            setScripts(player, scripts + 1);
            return true;
        }
        persisted.setInteger(SCRIPT_REGEN_KEY, ticks);
        return false;
    }

    /** Sends this player's authoritative installed implants and ability progress to their client. */
    public static void syncPlayerState(EntityPlayerMP player) {
        NBTTagCompound persisted = getPersisted(player);
        NBTTagCompound equipment = persisted.getCompoundTag("CyberMineEquipment");
        String[] installed = new String[SLOT_KEYS.length];
        for (int i = 0; i < installed.length; i++) {
            String itemId = equipment.getString(SLOT_KEYS[i]);
            Item item = null;
            if (!itemId.isEmpty()) {
                try {
                    item = Item.REGISTRY.getObject(new ResourceLocation(itemId));
                } catch (IllegalArgumentException ignored) {
                    // Corrupt/outdated saved IDs are treated as empty slots.
                }
            }
            if (!(item instanceof CyberMineItem) || ModItems.getSlot(item) != i) {
                equipment.removeTag(SLOT_KEYS[i]);
                installed[i] = "";
            } else {
                installed[i] = item.getRegistryName().toString();
            }
        }
        persisted.setTag("CyberMineEquipment", equipment);
        int level = Math.max(0, Math.min(1, persisted.getInteger(PHYSICAL_LEVEL_KEY)));
        int kills = Math.max(0, Math.min(9, persisted.getInteger(UPGRADE_KILLS_KEY)));
        persisted.setInteger(PHYSICAL_LEVEL_KEY, level);
        persisted.setInteger(UPGRADE_KILLS_KEY, kills);
        CHANNEL.sendTo(new SyncMessage(installed, getScripts(player), level, kills,
                AbilityManager.isDoubleJumpUsed(player)), player);
        sendTimeDilationSync(player);
    }

    private static void sendTimeDilationSync(EntityPlayerMP player) {
        CHANNEL.sendTo(new TimeDilationSyncMessage(TimeDilationState.isActive(),
                TimeDilationState.getDenominator(), TimeDilationState.getBankedSeconds()), player);
    }

    public static void broadcastTimeDilation() {
        CHANNEL.sendToAll(new TimeDilationSyncMessage(TimeDilationState.isActive(),
                TimeDilationState.getDenominator(), TimeDilationState.getBankedSeconds()));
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
            if (message.action == 0) { syncPlayerState(player); return; }
            if (message.action == 4) {
                if (AbilityManager.tryActivateDoubleJump(player)) {
                    recordSuccessfulAbility(player);
                    syncPlayerState(player);
                }
                return;
            }
            if (message.action == 3) {
                if (TimeDilationState.isActive()) {
                    if (!TimeDilationState.isOwnedBy(player.getUniqueID())) {
                        player.sendMessage(new TextComponentString("Замедление времени уже активно у другого игрока."));
                        return;
                    }
                    TimeDilationState.deactivateEarly();
                    broadcastTimeDilation();
                    syncPlayerState(player);
                    return;
                }
                int[] settings = getSandevistanSettings(player);
                if (settings == null) {
                    player.sendMessage(new TextComponentString("Для замедления времени установите сандевистан в слот операционной системы."));
                    return;
                }
                int scripts = getScripts(player);
                if (scripts < 4) {
                    player.sendMessage(new TextComponentString("Недостаточно скриптов: для активации нужно 4."));
                    return;
                }
                setScripts(player, scripts - 4);
                TimeDilationState.activate(settings[0], settings[1], player.getUniqueID());
                recordSuccessfulAbility(player);
                broadcastTimeDilation();
                syncPlayerState(player);
                return;
            }
            if (message.slot < 0 || message.slot >= SLOT_KEYS.length) return;
            NBTTagCompound equipment = getEquipment(player);
            NBTTagCompound persisted = getPersisted(player);

            if (message.action == 1) {
                Item item;
                try {
                    item = Item.REGISTRY.getObject(new ResourceLocation(message.itemId));
                } catch (IllegalArgumentException ignored) {
                    return;
                }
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
                        syncPlayerState(player);
                        return;
                    }
                }
                player.sendMessage(new TextComponentString("Для установки имплант должен быть в инвентаре."));
            } else if (message.action == 2) {
                String itemId = equipment.getString(SLOT_KEYS[message.slot]);
                if (itemId.isEmpty()) return;
                Item item;
                try {
                    item = Item.REGISTRY.getObject(new ResourceLocation(itemId));
                } catch (IllegalArgumentException ignored) {
                    item = null;
                }
                if (item != null) {
                    ItemStack stack = new ItemStack(item);
                    if (!player.inventory.addItemStackToInventory(stack)) player.dropItem(stack, false);
                }
                equipment.removeTag(SLOT_KEYS[message.slot]);
                persisted.setTag("CyberMineEquipment", equipment);
                player.getEntityData().setTag("PlayerPersisted", persisted);
                player.inventory.markDirty();
                syncPlayerState(player);
            }
        }

        private int[] getSandevistanSettings(EntityPlayerMP player) {
            String installed = getEquipment(player).getString(SLOT_KEYS[1]);
            if (installed.isEmpty()) return null;
            Item item;
            try {
                item = Item.REGISTRY.getObject(new ResourceLocation(installed));
            } catch (IllegalArgumentException ignored) {
                return null;
            }
            if (item == ModItems.SANDEVISTAN_APOGEE) return new int[] {2, 12};
            if (item == ModItems.ZETATECH_SANDEVISTAN) return new int[] {8, 7};
            if (item == ModItems.MILITECH_SONG) return new int[] {7, 5};
            return null;
        }
    }

    public static class SyncMessage implements IMessage {
        private String[] installed = new String[SLOT_KEYS.length];
        private int scripts = 7;
        private int physicalLevel;
        private int upgradeKills;
        private boolean doubleJumpUsed;
        public SyncMessage() { }
        public SyncMessage(String[] values, int scripts) { this(values, scripts, 0, 0); }
        public SyncMessage(String[] values, int scripts, int physicalLevel, int upgradeKills) {
            this(values, scripts, physicalLevel, upgradeKills, false);
        }
        public SyncMessage(String[] values, int scripts, int physicalLevel, int upgradeKills, boolean doubleJumpUsed) {
            installed = values; this.scripts = scripts; this.physicalLevel = physicalLevel;
            this.upgradeKills = upgradeKills; this.doubleJumpUsed = doubleJumpUsed;
        }
        @Override public void toBytes(ByteBuf buf) {
            for (String value : installed) ByteBufUtils.writeUTF8String(buf, value == null ? "" : value);
            buf.writeInt(scripts); buf.writeInt(physicalLevel); buf.writeInt(upgradeKills); buf.writeBoolean(doubleJumpUsed);
        }
        @Override public void fromBytes(ByteBuf buf) {
            for (int i = 0; i < installed.length; i++) installed[i] = ByteBufUtils.readUTF8String(buf);
            scripts = buf.readInt(); physicalLevel = buf.readInt(); upgradeKills = buf.readInt(); doubleJumpUsed = buf.readBoolean();
        }
    }

    public static class SyncHandler implements IMessageHandler<SyncMessage, IMessage> {
        @Override public IMessage onMessage(final SyncMessage message, MessageContext context) {
            net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(() ->
                    CyberwareClientState.setPlayerState(message.installed, message.scripts,
                            message.physicalLevel, message.upgradeKills, message.doubleJumpUsed));
            return null;
        }
    }

    /** Stage-change signal; hallucination details stay local to the affected client. */
    public static class HallucinationStartMessage implements IMessage {
        private int stage;
        public HallucinationStartMessage() { }
        public HallucinationStartMessage(int stage) { this.stage = stage; }
        @Override public void toBytes(ByteBuf buf) { buf.writeInt(stage); }
        @Override public void fromBytes(ByteBuf buf) { stage = buf.readInt(); }
    }

    public static class HallucinationStartHandler implements IMessageHandler<HallucinationStartMessage, IMessage> {
        @Override public IMessage onMessage(final HallucinationStartMessage message, MessageContext context) {
            net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(() -> {
                if (message.stage >= 2) HallucinationClient.startStageTwoForLocalPlayer();
                else if (message.stage == 1) HallucinationClient.startStageOneForLocalPlayer();
            });
            return null;
        }
    }

    public static class TimeDilationSyncMessage implements IMessage {
        private boolean active;
        private int denominator;
        private int bankedSeconds;
        public TimeDilationSyncMessage() { }
        public TimeDilationSyncMessage(boolean active, int denominator, int bankedSeconds) {
            this.active = active; this.denominator = denominator; this.bankedSeconds = bankedSeconds;
        }
        @Override public void toBytes(ByteBuf buf) { buf.writeBoolean(active); buf.writeInt(denominator); buf.writeInt(bankedSeconds); }
        @Override public void fromBytes(ByteBuf buf) { active = buf.readBoolean(); denominator = buf.readInt(); bankedSeconds = buf.readInt(); }
    }

    public static class TimeDilationSyncHandler implements IMessageHandler<TimeDilationSyncMessage, IMessage> {
        @Override public IMessage onMessage(final TimeDilationSyncMessage message, MessageContext context) {
            net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(() ->
                    TimeDilationClientState.update(message.active, message.denominator, message.bankedSeconds));
            return null;
        }
    }
}
