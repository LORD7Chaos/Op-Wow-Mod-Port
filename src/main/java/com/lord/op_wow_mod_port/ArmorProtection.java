package com.lord.op_wow_mod_port;

import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = OpWowModPort.ID)
public final class ArmorProtection {
    private ArmorProtection() {}

    @SubscribeEvent
    public static void protect(LivingHurtEvent event) {
        if (!PortConfig.legacyArmor || event.getSource().isUnblockable()) return;
        long raw = 0;
        for (ItemStack stack : event.getEntityLiving().getArmorInventoryList()) {
            if (stack.getItem() instanceof LegendaryArmor) {
                raw += ((LegendaryArmor) stack.getItem()).rawProtection;
            }
        }
        if (raw >= 25) event.setAmount(0F);
    }
}
