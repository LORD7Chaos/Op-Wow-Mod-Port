package com.lord.op_wow_mod_port;

import com.electrifiedded.archaiclib.original.OriginalModAssets;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = OpWowModPort.ID, name = "Op Wow Mod Port", version = "@{MOD_VERSION}",
        dependencies = "required-after:archaiclib@[1.40.1,)", acceptedMinecraftVersions = "[1.12.2]")
public final class OpWowModPort {
    public static final String ID = "op_wow_mod_port";
    public static final String ORIGINAL_URL = "https://www.curseforge.com/minecraft/mc-mods/op-wow-1-7-10/files/2273794";

    @Mod.EventHandler
    public void construction(FMLConstructionEvent event) {
        OriginalModAssets.mapDomain(ID, "yourmodsname");
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        PortConfig.load(event.getSuggestedConfigurationFile());
        OriginalModAssets.setGameDir(event.getModConfigurationDirectory().getParentFile());
        OriginalModAssets.require(ID, "OP WOW MOD(1.7.10)", "OP WOW MOD(1.7.10)-1.0.jar", ORIGINAL_URL, "yourmodsname");
        GameRegistry.registerWorldGenerator(new EnergyGeneration(), 0);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameRegistry.addSmelting(Content.energyOre, new ItemStack(Content.energyOrb), PortConfig.smeltingExperience);
    }
}
