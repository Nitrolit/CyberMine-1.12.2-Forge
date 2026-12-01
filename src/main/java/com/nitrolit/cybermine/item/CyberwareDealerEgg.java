package com.nitrolit.cybermine.item;

import com.nitrolit.cybermine.CyberMine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CyberwareDealerEgg extends Item {
    public static final String DEALER_NAME = "Кибернетический торговец";

    public CyberwareDealerEgg() {
        setRegistryName(CyberMine.MODID, "cyberware_dealer_egg");
        setUnlocalizedName(CyberMine.MODID + ".cyberware_dealer_egg");
        setMaxStackSize(16);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                     EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            BlockPos spawnPos = pos.offset(facing);
            EntityVillager villager = new EntityVillager(world);
            villager.setPosition(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
            villager.setCustomNameTag(DEALER_NAME);
            villager.setAlwaysRenderNameTag(true);
            world.spawnEntity(villager);
            if (!player.capabilities.isCreativeMode) {
                player.getHeldItem(hand).shrink(1);
            }
        }
        return EnumActionResult.SUCCESS;
    }
}
