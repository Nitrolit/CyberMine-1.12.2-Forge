package com.nitrolit.cybermine.item;

import com.nitrolit.cybermine.CyberMine;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

import java.util.List;

public class CyberMineItem extends Item {
    private final String descriptionKey;

    public CyberMineItem(String name, String descriptionKey) {
        this.descriptionKey = descriptionKey;
        setRegistryName(CyberMine.MODID, name);
        setUnlocalizedName(CyberMine.MODID + "." + name);
        setCreativeTab(CreativeTabs.MISC);
        setMaxStackSize(1);
    }

    @Override
    public void addInformation(ItemStack stack, World worldIn, List<String> tooltip,
                               net.minecraft.client.util.ITooltipFlag flagIn) {
        tooltip.add(I18n.translateToLocal(descriptionKey));
        tooltip.add(I18n.translateToLocal("tooltip.cybermine.cyberware"));
    }
}
