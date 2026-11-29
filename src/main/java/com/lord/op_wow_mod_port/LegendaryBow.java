package com.lord.op_wow_mod_port;

import net.minecraft.item.ItemBow;

final class LegendaryBow extends ItemBow {
    LegendaryBow() {
        setMaxStackSize(1);
        setMaxDamage(PortConfig.bowDurability);
        setFull3D();
    }
}
