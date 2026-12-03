package com.lord.op_wow_mod_port;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

final class PortConfig {
    static boolean generateOre = true, legacyArmor = true;
    static boolean eggRecipes = true, enchantedRecipes = true;
    static int attempts = 20, veinSize = 50, minY = 0, maxY = 256;
    static int[] dimensions = {0};
    static int weaponDurability = 1000000000, armorDurability = -1, bowDurability = -1;
    static float swordDamage = 1.0E34F, knifeDamage = 10F, scytheDamage = 1000F;
    static float smeltingExperience = 1000F;
    static float attackSpeed = 1.6F, bowArrowSpeed = 20F;
    static int helmetArmor = 300000000, chestArmor = 800000000, legsArmor = 600000000, bootsArmor = 300000000;

    private PortConfig() {}

    static void load(File file) {
        Configuration c = new Configuration(file);
        c.load();
        String g = "world_generation";
        generateOre = c.getBoolean("enabled", g, true, "Generate Energy Ore in new chunks.");
        attempts = c.getInt("attemptsPerChunk", g, 20, 0, 512, "Number of ore placement attempts per chunk, not guaranteed veins.");
        veinSize = c.getInt("veinSize", g, 50, 1, 512, "Size parameter for each ore vein.");
        minY = c.getInt("minY", g, 0, 0, 255, "Minimum starting height, inclusive.");
        maxY = c.getInt("maxYExclusive", g, 256, 1, 256, "Maximum starting height, exclusive.");
        dimensions = c.get(g, "dimensions", new int[]{0}, "Dimension IDs in which ore may generate. Only the Overworld in the original.").getIntList();
        if (maxY <= minY) {
            maxY = minY + 1;
            c.get(g, "maxYExclusive", 256).set(maxY);
        }
        String w = "weapons";
        swordDamage = c.getFloat("swordMaterialDamage", w, 1.0E34F, 0F, Float.MAX_VALUE, "Raw legendary sword material damage. True damage on a fully charged hit bypasses the vanilla attack attribute cap and standard damage reductions.");
        knifeDamage = c.getFloat("knifeMaterialDamage", w, 10F, 0F, Float.MAX_VALUE, "Raw knife material damage.");
        scytheDamage = c.getFloat("scytheMaterialDamage", w, 1000F, 0F, Float.MAX_VALUE, "Raw scythe material damage.");
        weaponDurability = c.getInt("meleeDurability", w, 1000000000, 0, Integer.MAX_VALUE, "Maximum damage value of the legendary knife and scythe. The legendary sword is always unbreakable. Zero is unlimited.");
        bowDurability = c.getInt("bowDurability", w, -1, -1, Integer.MAX_VALUE, "Bow durability; -1 or 0 is unlimited.");
        bowArrowSpeed = c.getFloat("bowArrowSpeed", w, 20F, 0.1F, 64F, "Initial legendary bow projectile speed in blocks per tick. Vanilla bow maximum is 3. Gravity and spread are disabled.");
        c.getCategory(w).remove("classicSwing");
        attackSpeed = c.getFloat("attackSpeed", w, 1.6F, 0.1F, 1024F, "Melee attacks per second for the legendary sword, knife and scythe.");
        String ar = "armor";
        armorDurability = c.getInt("durabilityFactor", ar, -1, -1, 1000000, "Material durability multiplier; -1 or 0 is unlimited.");
        helmetArmor = c.getInt("helmetProtection", ar, 300000000, 0, 800000000, "Raw armor points.");
        chestArmor = c.getInt("chestplateProtection", ar, 800000000, 0, 800000000, "Raw armor points.");
        legsArmor = c.getInt("leggingsProtection", ar, 600000000, 0, 800000000, "Raw armor points.");
        bootsArmor = c.getInt("bootsProtection", ar, 300000000, 0, 800000000, "Raw armor points.");
        legacyArmor = c.getBoolean("legacyProtection", ar, true, "Make armor-protected damage zero at 25 or more raw armor points, approximating the original overpowered protection. Does not block armor-bypassing damage.");
        eggRecipes = c.getBoolean("spawnEggRecipes", "recipes", true, "Enable all 24 original spawn egg recipes.");
        enchantedRecipes = c.getBoolean("enchantedEquipmentRecipes", "recipes", true, "Enable all six original enchanted diamond equipment recipes.");
        smeltingExperience = c.getFloat("energyOreExperience", "recipes", 1000F, 0F, 1000000F, "XP awarded per smelted Energy Ore.");
        if (c.hasChanged()) c.save();
    }
}
