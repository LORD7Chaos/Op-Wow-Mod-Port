package com.lord.op_wow_mod_port;

import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

@Mod.EventBusSubscriber(modid = OpWowModPort.ID)
public final class PortRecipes {
    private PortRecipes() {}

    @SubscribeEvent
    public static void register(RegistryEvent.Register<IRecipe> event) {
        addMaterials(event);
        if (PortConfig.eggRecipes) addEggs(event);
        if (PortConfig.enchantedRecipes) addEnchanted(event);
    }

    private static void addMaterials(RegistryEvent.Register<IRecipe> e) {
        ItemStack orb = new ItemStack(Content.energyOrb);
        ItemStack pane = new ItemStack(Content.energyPane);
        ItemStack block = new ItemStack(Content.energyBlock);
        NonNullList<Ingredient> unpack = NonNullList.create();
        unpack.add(Ingredient.fromStacks(block));
        e.getRegistry().register(new ShapelessRecipes("", new ItemStack(Content.energyOrb, 9), unpack)
                .setRegistryName(OpWowModPort.ID, "energy_orb_from_block"));
        shape(e, "energy_block", block, "AAA/AAA/AAA", orb);
        shape(e, "energy_glass", new ItemStack(Content.energyGlass), "BBB/BAB/BBB", pane, any(Blocks.GLASS));
        shape(e, "spiral_energy_glass", new ItemStack(Content.spiralGlass), "ABB/BAB/BBB", any(Blocks.GLASS), pane);
        shape(e, "energy_pane", pane, "A A/ A /A A", orb);
        shape(e, "legendary_knife", new ItemStack(Content.knife), "   / A / B ", orb, new ItemStack(Items.BLAZE_ROD));
        shape(e, "legendary_scythe", new ItemStack(Content.scythe), "AA / B / B ", pane, any(Blocks.OBSIDIAN));
        shape(e, "legendary_sword", new ItemStack(Content.sword), " A / A / B ", block, pane);
        shape(e, "legendary_bow", new ItemStack(Content.bow), " AB/C B/ AB", block, new ItemStack(Items.STRING), pane);
        shape(e, "legendary_helmet", new ItemStack(Content.helmet), "ABA/A A/   ", block, pane);
        shape(e, "legendary_chestplate", new ItemStack(Content.chestplate), "A A/ABA/AAA", block, pane);
        shape(e, "legendary_leggings", new ItemStack(Content.leggings), "AAA/B B/A A", block, pane);
        shape(e, "legendary_boots", new ItemStack(Content.boots), "B B/A A/   ", block, pane);
    }

    private static void addEggs(RegistryEvent.Register<IRecipe> e) {
        egg(e, "creeper", new ItemStack(Items.GUNPOWDER));
        egg(e, "skeleton", new ItemStack(Items.BONE));
        egg(e, "spider", new ItemStack(Items.STRING));
        egg(e, "zombie", new ItemStack(Items.ROTTEN_FLESH));
        egg(e, "slime", new ItemStack(Items.SLIME_BALL));
        egg(e, "ghast", new ItemStack(Items.GHAST_TEAR));
        egg(e, "zombie_pigman", new ItemStack(Items.GOLD_NUGGET));
        egg(e, "enderman", new ItemStack(Items.ENDER_PEARL));
        egg(e, "cave_spider", new ItemStack(Items.SPIDER_EYE));
        egg(e, "silverfish", new ItemStack(Items.CLAY_BALL));
        egg(e, "blaze", new ItemStack(Items.BLAZE_ROD));
        egg(e, "magma_cube", new ItemStack(Items.MAGMA_CREAM));
        egg(e, "bat", new ItemStack(Items.FEATHER));
        egg(e, "witch", new ItemStack(Items.SUGAR));
        egg(e, "pig", new ItemStack(Items.PORKCHOP));
        egg(e, "sheep", any(Blocks.WOOL));
        egg(e, "cow", new ItemStack(Items.BEEF));
        egg(e, "chicken", new ItemStack(Items.CHICKEN));
        egg(e, "squid", new ItemStack(Items.DYE, 1, 0));
        egg(e, "wolf", new ItemStack(Items.ARROW));
        egg(e, "mooshroom", new ItemStack(Items.MUSHROOM_STEW));
        egg(e, "ocelot", new ItemStack(Items.FISH, 1, 0));
        egg(e, "horse", new ItemStack(Items.LEATHER));
        egg(e, "villager", new ItemStack(Items.EMERALD));
    }

    private static void egg(RegistryEvent.Register<IRecipe> e, String mob, ItemStack input) {
        ItemStack result = new ItemStack(Items.SPAWN_EGG);
        ItemMonsterPlacer.applyEntityIdToItemStack(result, new ResourceLocation("minecraft", mob));
        shape(e, "spawn_" + mob, result, "   / AA/ AA", input);
    }

    private static void addEnchanted(RegistryEvent.Register<IRecipe> e) {
        ItemStack diamonds = any(Blocks.DIAMOND_BLOCK);
        ItemStack rod = new ItemStack(Items.BLAZE_ROD);
        shape(e, "enchanted_diamond_sword", enchanted(Items.DIAMOND_SWORD, 100, Enchantments.FIRE_ASPECT, Enchantments.SHARPNESS, Enchantments.UNBREAKING),
                " B / B / A ", rod, diamonds);
        shape(e, "enchanted_bow", enchanted(Items.BOW, 100, Enchantments.POWER, Enchantments.FLAME, Enchantments.INFINITY, Enchantments.UNBREAKING),
                "BA /B C/BA ", diamonds, rod, any(Blocks.EMERALD_BLOCK));
        shape(e, "enchanted_diamond_chestplate", enchanted(Items.DIAMOND_CHESTPLATE, 127, Enchantments.UNBREAKING, Enchantments.PROTECTION),
                "A A/AAA/AAA", diamonds);
        shape(e, "enchanted_diamond_leggings", enchanted(Items.DIAMOND_LEGGINGS, 127, Enchantments.PROTECTION, Enchantments.UNBREAKING, Enchantments.PROJECTILE_PROTECTION),
                "AAA/A A/A A", diamonds);
        shape(e, "enchanted_diamond_boots", enchanted(Items.DIAMOND_BOOTS, 127, Enchantments.PROTECTION, Enchantments.UNBREAKING, Enchantments.FEATHER_FALLING),
                "   /A A/A A", diamonds);
        shape(e, "enchanted_diamond_helmet", enchanted(Items.DIAMOND_HELMET, 127, Enchantments.RESPIRATION, Enchantments.UNBREAKING, Enchantments.PROTECTION),
                "AAA/A A/   ", diamonds);
    }

    private static ItemStack enchanted(Item item, int level, Enchantment... enchantments) {
        ItemStack stack = new ItemStack(item);
        for (Enchantment enchantment : enchantments) stack.addEnchantment(enchantment, level);
        return stack;
    }

    private static ItemStack any(Block block) {
        return new ItemStack(block, 1, OreDictionary.WILDCARD_VALUE);
    }

    private static void shape(RegistryEvent.Register<IRecipe> e, String name, ItemStack output, String pattern, ItemStack... keys) {
        String[] rows = pattern.split("/", -1);
        NonNullList<Ingredient> ingredients = NonNullList.withSize(9, Ingredient.EMPTY);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                char c = rows[y].charAt(x);
                if (c != ' ') ingredients.set(y * 3 + x, Ingredient.fromStacks(keys[c - 'A'].copy()));
            }
        }
        e.getRegistry().register(new ShapedRecipes("", 3, 3, ingredients, output.copy()).setRegistryName(OpWowModPort.ID, name));
    }
}
