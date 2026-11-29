package com.lord.op_wow_mod_port;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.BlockRenderLayer;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(modid = OpWowModPort.ID)
public final class Content {
    static final List<Block> BLOCKS = new ArrayList<>();
    static final List<Item> ITEMS = new ArrayList<>();
    static Block energyOre, energyBlock, energyGlass, spiralGlass;
    static Item energyOrb, energyPane, sword, knife, scythe, bow, helmet, chestplate, leggings, boots;

    private Content() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        energyOre = block("energy_ore", "Core Ore", Material.IRON, 2F, false);
        energyBlock = block("energy_block", "Core Block", Material.IRON, 5F, false);
        energyGlass = block("energy_glass", "Core Glass", Material.GLASS, 0F, true);
        spiralGlass = block("spiral_energy_glass", "Spiral Core Glass", Material.GLASS, 0F, true);
        for (Block b : BLOCKS) event.getRegistry().register(b);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        for (Block b : BLOCKS) {
            ItemBlock item = new ItemBlock(b);
            item.setRegistryName(b.getRegistryName());
            ITEMS.add(item);
        }
        energyOrb = item(new Item().setMaxStackSize(16), "energy_orb", "Core Orb", CreativeTabs.MATERIALS);
        energyPane = item(new Item().setMaxStackSize(16), "energy_pane", "Core Pane", CreativeTabs.MATERIALS);
        sword = weapon("legendary_sword", "Lengend Sword", "OPWOW_SWORD", PortConfig.swordDamage);
        knife = weapon("legendary_knife", "Lengend Knife", "OPWOW_KNIFE", PortConfig.knifeDamage);
        scythe = weapon("legendary_scythe", "Lengend Scythe", "OPWOW_SCYTHE", PortConfig.scytheDamage);
        bow = item(new LegendaryBow(), "legendary_bow", "bowLegend", CreativeTabs.COMBAT);
        ItemArmor.ArmorMaterial material = EnumHelper.addArmorMaterial("OPWOW_CORE", OpWowModPort.ID + ":tutorial",
                PortConfig.armorDurability, new int[]{PortConfig.bootsArmor, PortConfig.legsArmor, PortConfig.chestArmor, PortConfig.helmetArmor},
                10, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0F);
        helmet = armor(material, EntityEquipmentSlot.HEAD, "legendary_helmet", "helmetLegend", PortConfig.helmetArmor);
        chestplate = armor(material, EntityEquipmentSlot.CHEST, "legendary_chestplate", "chestplateLegend", PortConfig.chestArmor);
        leggings = armor(material, EntityEquipmentSlot.LEGS, "legendary_leggings", "legsLegend", PortConfig.legsArmor);
        boots = armor(material, EntityEquipmentSlot.FEET, "legendary_boots", "bootsLegend", PortConfig.bootsArmor);
        for (Item i : ITEMS) event.getRegistry().register(i);
    }

    private static Block block(String id, String translation, Material material, float hardness, boolean cutout) {
        Block b = new EnergyBlock(material, cutout).setHardness(hardness).setTranslationKey(translation)
                .setCreativeTab(cutout ? CreativeTabs.DECORATIONS : CreativeTabs.BUILDING_BLOCKS);
        b.setRegistryName(OpWowModPort.ID, id);
        BLOCKS.add(b);
        return b;
    }

    private static Item item(Item i, String id, String translation, CreativeTabs tab) {
        i.setRegistryName(OpWowModPort.ID, id);
        i.setTranslationKey(translation);
        i.setCreativeTab(tab);
        ITEMS.add(i);
        return i;
    }

    private static Item weapon(String id, String translation, String material, float damage) {
        Item.ToolMaterial m = EnumHelper.addToolMaterial(material, 5, -1, 100F, damage, 10);
        return item(new LegendarySword(m, damage), id, translation, CreativeTabs.COMBAT);
    }

    private static Item armor(ItemArmor.ArmorMaterial material, EntityEquipmentSlot slot, String id, String translation, int points) {
        return item(new LegendaryArmor(material, slot, points), id, translation, CreativeTabs.COMBAT);
    }

    private static final class EnergyBlock extends Block {
        private final boolean cutout;
        EnergyBlock(Material material, boolean cutout) {
            super(material);
            this.cutout = cutout;
        }
        @Override @SideOnly(Side.CLIENT)
        public BlockRenderLayer getBlockLayer() {
            return cutout ? BlockRenderLayer.CUTOUT : BlockRenderLayer.SOLID;
        }
    }
}
